package com.rcdmake.whimsy.portal;

import com.rcdmake.whimsy.RichardsWhimsyMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 传送界面的服务端网络层 + 开界面入口。
 *
 * <h2>时序</h2>
 * <pre>
 * 右键门 → openMenu(菜单) → 立刻发 ListPayload（一次全量的目标 + 每项价格）
 * 客户端点某行 → SelectPayload(uuid) → 服务端反查 + 校验 + 传送
 * </pre>
 * 目标列表与菜单是两件事：菜单只负责「玩家还站在门旁」这个绑定关系，
 * 列表走独立 payload（理由见 {@link BHR_PortalPayloads}）。
 */
public final class BHR_PortalNetworking {

	private BHR_PortalNetworking() {
	}

	/** 注册两个服务端方向的包 + 各自的处理器（主类 {@code OnInit} 调用）。 */
	public static void OnInit() {
		PayloadTypeRegistry.clientboundPlay().register(
				BHR_PortalPayloads.ListPayload.TYPE, BHR_PortalPayloads.ListPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(
				BHR_PortalPayloads.SelectPayload.TYPE, BHR_PortalPayloads.SelectPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(
				BHR_PortalPayloads.RenamePayload.TYPE, BHR_PortalPayloads.RenamePayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(BHR_PortalPayloads.SelectPayload.TYPE,
				(payload, context) -> handleSelect(context.player(), payload));
		ServerPlayNetworking.registerGlobalReceiver(BHR_PortalPayloads.RenamePayload.TYPE,
				(payload, context) -> handleRename(context.player(), payload));

		// 启动自检：**强制走一遍 SavedData 的加载路径**（读文件 / 建默认实例 / 解码 codec），
		// 并把条数打进日志。与本工程 `[vanilla] 启动自检` 同一个思路 ——
		// 让「存档结构写错」在服务器启动的第一秒就暴露，而不是等玩家右键门才崩。
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			BHR_PortalNetwork network = BHR_PortalNetwork.get(server);
			RichardsWhimsyMod.LOGGER.info("[portal] 启动自检：传送网络索引 {} 个终点", network.size());
		});
	}

	/**
	 * 打开某扇门的传送界面，并把目标列表发给玩家。
	 *
	 * @param anchorPos 门的下半格
	 * @param basePos   底座坐标（临时门传 {@code anchorPos.below()} 占位即可）
	 * @param temporary 是否是时间水晶开的临时门
	 * @param tier      本门等级（普通门 = 底座等级；临时门传最低档）
	 */
	public static void open(ServerPlayer player, ServerLevel level, BlockPos anchorPos, BlockPos basePos,
			boolean temporary, int tier) {
		BHR_PortalNetwork network = BHR_PortalNetwork.get(level.getServer());
		// 临时门永不入索引；普通门在这里 upsert 一次（覆盖 /setblock、结构生成等漏网场景）
		String selfName;
		if (!temporary) {
			selfName = network.register(level.dimension(), basePos, tier).displayName();
		} else {
			selfName = anchorPos.toShortString();
		}

		final String title = selfName;
		// 临时门在标题上标出来：它不能当终点，玩家需要有这个预期
		Component menuTitle = temporary
				? Component.translatable("gui.bhr.portal.temporary").append(" ").append(title)
				: Component.literal(title);
		player.openMenu(new SimpleMenuProvider(
				(containerId, inventory, ignored) -> new BHR_PortalMenu(
						containerId, inventory,
						ContainerLevelAccess.create(level, anchorPos),
						basePos, temporary, title),
				menuTitle));

		sendList(player, level, basePos, temporary, selfName);
	}

	/** 组装并下发目标列表。 */
	public static void sendList(ServerPlayer player, ServerLevel level, BlockPos basePos, boolean temporary,
			String selfName) {
		BHR_PortalNetwork network = BHR_PortalNetwork.get(level.getServer());
		int held = BHR_PortalTeleport.countCrystals(player);

		List<BHR_PortalPayloads.Entry> entries = new ArrayList<>();
		for (BHR_PortalNode node : network.destinationsFrom(level.dimension(), basePos)) {
			BHR_PortalCostMath.Breakdown breakdown = BHR_PortalCost.breakdown(
					level.dimension(), basePos, temporary, node.dimension(), node.basePos());
			boolean sameDimension = node.dimension().equals(level.dimension());
			entries.add(new BHR_PortalPayloads.Entry(
					node.id(),
					node.displayName(),
					node.dimension().identifier().toString(),
					node.tier(),
					breakdown.displayDistance(),
					breakdown.cost(),
					held >= breakdown.cost(),
					sameDimension));
		}
		// 同维度优先，其次按距离近到远，最后按名字 —— 界面上稳定、可预期
		entries.sort(Comparator
				.comparing((BHR_PortalPayloads.Entry entry) -> !entry.sameDimension())
				.thenComparingInt(BHR_PortalPayloads.Entry::distance)
				.thenComparing(BHR_PortalPayloads.Entry::name));

		ServerPlayNetworking.send(player,
				new BHR_PortalPayloads.ListPayload(selfName, !temporary, List.copyOf(entries)));
	}

	// ── 收包处理 ──

	private static void handleSelect(ServerPlayer player, BHR_PortalPayloads.SelectPayload payload) {
		// 防伪造：玩家必须还开着传送菜单
		if (!(player.containerMenu instanceof BHR_PortalMenu menu)) {
			return;
		}
		ServerLevel level = levelOf(player);
		if (level == null) {
			return;
		}
		BHR_PortalNode destination = BHR_PortalNetwork.get(level.getServer())
				.find(payload.id()).orElse(null);
		if (destination == null) {
			player.sendOverlayMessage(Component.translatable("gui.bhr.portal.result.target_gone"));
			return;
		}
		BHR_PortalTeleport.SourcePortal source = new BHR_PortalTeleport.SourcePortal(
				level.dimension(), menu.basePos(), menu.temporary());
		BHR_PortalTeleport.Result result = BHR_PortalTeleport.teleport(player, source, destination);
		if (result.isSuccess()) {
			player.sendOverlayMessage(Component.translatable("gui.bhr.portal.result.ok"));
		} else {
			player.sendOverlayMessage(result.toComponent());
			// 失败时刷新列表（可能刚因为买不起/目标消失而需要更新置灰状态）
			sendList(player, level, menu.basePos(), menu.temporary(), menu.selfName());
		}
	}

	private static void handleRename(ServerPlayer player, BHR_PortalPayloads.RenamePayload payload) {
		if (!(player.containerMenu instanceof BHR_PortalMenu menu)) {
			return;
		}
		ServerLevel level = levelOf(player);
		if (level == null || menu.temporary()) {
			return;
		}
		BHR_PortalNetwork network = BHR_PortalNetwork.get(level.getServer());
		// 改名不动等级：按位置找到既有节点再改，避免为了 register 而需要一个 tier 参数
		BHR_PortalNode node = network.findByPosition(level.dimension(), menu.basePos()).orElse(null);
		if (node == null) {
			return;
		}
		network.rename(node.id(), payload.name());
		player.sendOverlayMessage(Component.translatable("gui.bhr.portal.renamed"));
		// 只重发列表（不动菜单）：界面标题取自 payload 的 selfName，重发即可刷新。
		// 这里**不能**再 openMenu —— 玩家已经开着一个菜单，重开会让客户端闪一下，
		// 也可能撞上「容器已打开」的检查。
		String renamed = network.findByPosition(level.dimension(), menu.basePos())
				.map(BHR_PortalNode::displayName).orElse(menu.selfName());
		sendList(player, level, menu.basePos(), menu.temporary(), renamed);
	}

	private static ServerLevel levelOf(ServerPlayer player) {
		return player.level() instanceof ServerLevel level ? level : null;
	}
}
