package com.rcdmake.whimsy.portal;

import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Portal;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_PortalBase;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_TimeCrystal;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/**
 * 传送执行器 —— 校验、收费、搬运三件事的唯一实现。
 *
 * <h2>固定顺序（不要重排）</h2>
 * <ol>
 *   <li>拒绝「传送到自己」；</li>
 *   <li>取目标 {@code ServerLevel}（维度被卸载 → {@link Result#DIMENSION_UNAVAILABLE}）；</li>
 *   <li><b>验方块</b>：底座仍是 {@link BHR_PortalBase}，上方两格仍是同一套 {@code bhr_portal}
 *       （上/下各一）。失败 → {@link Result#TARGET_GONE}，并<b>顺手清掉陈旧索引条目</b>；</li>
 *   <li>验落点：门的两格必须是空气（复用 {@link BHR_Portal#isAir}）→ {@link Result#NO_ROOM}；</li>
 *   <li><b>重算价格</b>（不信任客户端、也不信任菜单打开时算的旧值）；</li>
 *   <li>跨槽数水晶，不够 → {@link Result#NOT_ENOUGH_CRYSTALS}（<b>此步之前一个都不扣</b>）；</li>
 *   <li>{@code stopRiding()} —— 骑在船/矿车里时传送只搬玩家，坐骑会留在原地；</li>
 *   <li>扣费；</li>
 *   <li>{@code teleport(...)} 搬运；失败退款；</li>
 *   <li>{@code closeContainer()} —— 否则跨维度后界面会残留。</li>
 * </ol>
 *
 * <h2>为什么用 {@code TeleportTransition} 而不是 {@code teleportTo}</h2>
 * <p>26.2 的 {@code Entity#teleportTo(ServerLevel, double, double, double, Set, float, float, boolean)}
 * 末尾多了一个 boolean，语义没有公开文档（本工程已对 26.2 的 minecraft-common.jar 核验过签名，
 * 但猜错它会静默改变行为）。改用原版自己走的这条路：
 * {@code ServerPlayer#teleport(TeleportTransition)} ——
 * 参数全是自解释的（目标维度 / 位置 / 速度 / 朝向 / 相对轴 / 后置动作），
 * 而且 {@link TeleportTransition#PLAY_PORTAL_SOUND} 顺带把传送音效也办了。
 *
 * <h2>扣费与传送的先后</h2>
 * <p><b>先扣、失败退款</b>。第 3、4 步已经把可能失败的硬件条件查完，{@code teleport} 自身失败概率极低；
 * 「先扣后退」比「先传后扣」少一条「传到了但扣费抛异常」的路径。
 */
public final class BHR_PortalTeleport {

	private BHR_PortalTeleport() {
	}

	/** 一次传送的结果。 */
	public enum Result {
		OK("gui.bhr.portal.result.ok"),
		NOT_ENOUGH_CRYSTALS("gui.bhr.portal.result.not_enough"),
		TARGET_GONE("gui.bhr.portal.result.target_gone"),
		/**
		 * 落点被占。
		 *
		 * <p><b>目前不会返回</b>：落点就是门自己的两格，而门是无碰撞方块，
		 * 「这两格必须是门」与「这两格必须是空气」不可能同时成立（详见
		 * {@link BHR_PortalTeleport#teleport} 第 4 步的注释）。
		 * 保留这个值是为了将来若把落点改到门前空地时可以直接用，文案不必再补。
		 */
		NO_ROOM("gui.bhr.portal.result.no_room"),
		DIMENSION_UNAVAILABLE("gui.bhr.portal.result.dimension_unavailable"),
		SAME_PORTAL("gui.bhr.portal.result.same_portal");

		private final String translationKey;

		Result(String translationKey) {
			this.translationKey = translationKey;
		}

		public String translationKey() {
			return this.translationKey;
		}

		public boolean isSuccess() {
			return this == OK;
		}

		/** 提示文本；需要参数的（水晶不足）由调用方自行拼装。 */
		public Component toComponent() {
			return Component.translatable(this.translationKey);
		}
	}

	/** 「玩家此刻站在哪扇门里」—— 出发门的上下文。 */
	public record SourcePortal(ResourceKey<Level> dimension, BlockPos basePos, boolean temporary) {
	}

	/**
	 * 找出玩家脚下那扇门。
	 *
	 * @return 没站在门里时返回 {@code null}（命令/界面据此决定要不要提示「请站在传送门前」）
	 */
	public static SourcePortal sourceAt(ServerPlayer player) {
		Level level = player.level();
		if (!(level instanceof ServerLevel serverLevel)) {
			return null;
		}
		BlockPos feet = player.blockPosition();
		BlockState state = serverLevel.getBlockState(feet);
		if (!state.is(BHR_Portal.BHR_PORTAL)) {
			// 也可能站在下半格里但准星格是下半：两种都试一遍
			state = serverLevel.getBlockState(feet.below());
			if (!state.is(BHR_Portal.BHR_PORTAL)) {
				return null;
			}
			feet = feet.below();
		}
		BlockPos lowerPos = state.getValue(BHR_Portal.HALF) == DoubleBlockHalf.LOWER ? feet : feet.below();
		BlockPos basePos = lowerPos.below();
		return new SourcePortal(serverLevel.dimension(), basePos, state.getValue(BHR_Portal.TEMPORARY));
	}

	/**
	 * 从玩家当前所在的门传送出去。
	 */
	public static Result teleportFromPlayer(ServerPlayer player, BHR_PortalNode destination) {
		SourcePortal source = sourceAt(player);
		if (source == null) {
			return Result.SAME_PORTAL;
		}
		return teleport(player, source, destination);
	}

	/**
	 * 传送主体。
	 *
	 * @param source      出发门上下文（维度 / 底座坐标 / 是否临时）
	 * @param destination 终点节点
	 */
	public static Result teleport(ServerPlayer player, SourcePortal source, BHR_PortalNode destination) {
		// 1. 不能传到自己
		if (source.dimension().equals(destination.dimension())
				&& source.basePos().equals(destination.basePos())) {
			return Result.SAME_PORTAL;
		}

		var server = player.level().getServer();
		if (server == null) {
			return Result.DIMENSION_UNAVAILABLE;
		}

		// 2. 目标维度
		ServerLevel targetLevel = server.getLevel(destination.dimension());
		if (targetLevel == null) {
			return Result.DIMENSION_UNAVAILABLE;
		}

		// 3. 验方块（读出即会按需加载该区块）
		BlockPos basePos = destination.basePos();
		BlockState baseState = targetLevel.getBlockState(basePos);
		boolean intact = baseState.getBlock() instanceof BHR_PortalBase
				&& isPortalHalf(targetLevel, basePos.above(), DoubleBlockHalf.LOWER)
				&& isPortalHalf(targetLevel, basePos.above(2), DoubleBlockHalf.UPPER);
		if (!intact) {
			// 索引陈旧：顺手清掉，免得玩家下次还看到这扇已经不存在的门
			BHR_PortalNetwork.get(server).unregister(destination.dimension(), basePos);
			return Result.TARGET_GONE;
		}

		// 4. 落点
		// ⚠️ 这里**刻意不做「落点必须是空气」的检查**：落点就是门自己的那两格，
		// 而门是 noCollision() 的无碰撞方块 —— 要求它是空气，就会与第 3 步「这两格必须是门」
		// 直接矛盾，于是每次传送都返回 NO_ROOM（2026-12 踩过，正是这个 bug）。
		// 玩家落在门格里不会窒息：门没有碰撞箱，站位与穿门而过等价。
		BlockPos lower = basePos.above();

		// 5. 重算价格
		int cost = BHR_PortalCost.cost(source.dimension(), source.basePos(), source.temporary(),
				destination.dimension(), basePos);

		// 6. 跨槽数水晶（判定的位置必须在扣除之前）
		if (countCrystals(player) < cost) {
			return Result.NOT_ENOUGH_CRYSTALS;
		}

		// 7. 骑乘：传送只搬玩家本体
		player.stopRiding();

		// 8. 扣费
		if (!consumeCrystals(player, cost)) {
			return Result.NOT_ENOUGH_CRYSTALS;
		}

		// 9. 搬运
		TeleportTransition transition = new TeleportTransition(
				targetLevel,
				Vec3.atBottomCenterOf(lower),
				Vec3.ZERO,
				player.getYRot(),
				player.getXRot(),
				Set.<Relative>of(),
				TeleportTransition.PLAY_PORTAL_SOUND);
		try {
			player.teleport(transition);
		} catch (RuntimeException failure) {
			refundCrystals(player, cost);
			throw failure;
		}

		// 10. 关界面（跨维度后原界面已失效）
		if (player.containerMenu != player.inventoryMenu) {
			player.closeContainer();
		}
		return Result.OK;
	}

	// ── 方块校验 ──

	/** 某一格是否是门的指定半边。 */
	private static boolean isPortalHalf(ServerLevel level, BlockPos pos, DoubleBlockHalf half) {
		BlockState state = level.getBlockState(pos);
		return state.is(BHR_Portal.BHR_PORTAL) && state.getValue(BHR_Portal.HALF) == half;
	}

	// ── 时间水晶跨槽收支 ──

	/** 玩家身上（不含末影箱）的时间水晶总数。 */
	public static int countCrystals(ServerPlayer player) {
		Inventory inventory = player.getInventory();
		int total = 0;
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (!stack.isEmpty() && stack.is(BHR_TimeCrystal.BHR_TIME_CRYSTAL)) {
				total += stack.getCount();
			}
		}
		return total;
	}

	/** 跨槽扣指定数量；不够时一颗不扣并返回 {@code false}。 */
	public static boolean consumeCrystals(ServerPlayer player, int amount) {
		if (amount <= 0) {
			return true;
		}
		if (countCrystals(player) < amount) {
			return false;
		}
		Inventory inventory = player.getInventory();
		int remaining = amount;
		for (int slot = 0; slot < inventory.getContainerSize() && remaining > 0; slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.isEmpty() || !stack.is(BHR_TimeCrystal.BHR_TIME_CRYSTAL)) {
				continue;
			}
			int take = Math.min(remaining, stack.getCount());
			stack.shrink(take);
			remaining -= take;
		}
		return true;
	}

	/** 退款（传送抛异常时把刚扣的还回去；找不到空位就掉在地上）。 */
	private static void refundCrystals(ServerPlayer player, int amount) {
		int remaining = amount;
		while (remaining > 0) {
			int chunk = Math.min(remaining, BHR_TimeCrystal.MAX_STACK_SIZE);
			ItemStack stack = new ItemStack(BHR_TimeCrystal.BHR_TIME_CRYSTAL, chunk);
			if (!player.getInventory().add(stack)) {
				player.drop(stack, false);
			}
			remaining -= chunk;
		}
	}
}
