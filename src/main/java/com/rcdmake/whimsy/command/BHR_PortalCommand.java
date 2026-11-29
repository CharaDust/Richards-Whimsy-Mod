package com.rcdmake.whimsy.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.rcdmake.whimsy.portal.BHR_PortalCost;
import com.rcdmake.whimsy.portal.BHR_PortalCostMath;
import com.rcdmake.whimsy.portal.BHR_PortalNetwork;
import com.rcdmake.whimsy.portal.BHR_PortalNode;
import com.rcdmake.whimsy.portal.BHR_PortalTeleport;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 传送子系统自测命令：{@code /whimsy portal <子命令>}。
 *
 * <h2>为什么正式版也保留它</h2>
 * <p>传送界面出错时，「是索引里没有这条 / 是费用算错 / 是传送执行失败」三者的排查路径完全不同。
 * 有条命令能直接打印索引与计价结果，比开界面猜快得多。带子命令的权限另见各处
 * {@code requires(...)}（本文件目前全是只读子命令，不设限）。
 *
 * <h2>已实现的子命令</h2>
 * <ul>
 *   <li>{@code list} —— 打印全服索引（维度 / 底座坐标 / 名称 / UUID）</li>
 * </ul>
 */
public final class BHR_PortalCommand {

	private BHR_PortalCommand() {
	}

	/** 注册（主类 {@code OnInit} 调用）。 */
	public static void OnInit() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				dispatcher.register(Commands.literal("whimsy")
						.then(Commands.literal("portal")
								.then(Commands.literal("list")
										.executes(context -> list(context.getSource())))
								.then(Commands.literal("selftest")
										.executes(context -> selftest(context.getSource())))
								.then(Commands.literal("cost")
										.then(Commands.argument("dimension", StringArgumentType.word())
												.then(Commands.argument("x", IntegerArgumentType.integer())
														.then(Commands.argument("z", IntegerArgumentType.integer())
																.executes(context -> cost(
																		context.getSource(),
																		StringArgumentType.getString(context, "dimension"),
																		IntegerArgumentType.getInteger(context, "x"),
																		IntegerArgumentType.getInteger(context, "z")))))))
								.then(Commands.literal("tp")
										.then(Commands.argument("target", StringArgumentType.greedyString())
												.executes(context -> tp(
														context.getSource(),
														StringArgumentType.getString(context, "target"))))))));
	}

	/** {@code /whimsy portal list} —— 打印索引内容。 */
	private static int list(CommandSourceStack source) {
		if (source.getServer() == null) {
			source.sendFailure(Component.literal("传送网络索引只在服务端可用。"));
			return 0;
		}
		BHR_PortalNetwork network = BHR_PortalNetwork.get(source.getServer());
		List<BHR_PortalNode> nodes = network.all();
		if (nodes.isEmpty()) {
			source.sendSuccess(() -> Component.literal("传送网络：索引为空（还没有任何带底座的传送门）。"), false);
			return 1;
		}
		source.sendSuccess(() -> Component.literal("传送网络：共 " + nodes.size() + " 个终点"), false);
		for (BHR_PortalNode node : nodes) {
			// ⚠️ 26.2：ResourceKey 的坐标方法叫 identifier()，1.21 时代的 location() 已不存在
			String line = "  · " + node.dimension().identifier()
					+ " @ " + node.basePos().toShortString()
					+ "  「" + node.displayName() + "」"
					+ "  " + node.id();
			source.sendSuccess(() -> Component.literal(line), false);
		}
		return nodes.size();
	}

	/**
	 * {@code /whimsy portal selftest} —— 跑 {@link BHR_PortalCost#selftest()} 的 14 条算例。
	 *
	 * <p>纯数学，不需要世界，也不需要玩家；控制台可执行。
	 */
	private static int selftest(CommandSourceStack source) {
		List<String> failures = BHR_PortalCost.selftest();
		if (failures.isEmpty()) {
			int count = BHR_PortalCost.caseCount();
			source.sendSuccess(() -> Component.literal("计价自检：" + count + " 条算例全部通过。"), false);
			return count;
		}
		source.sendSuccess(() -> Component.literal("计价自检：" + failures.size() + " 条失败"), false);
		for (String failure : failures) {
			source.sendSuccess(() -> Component.literal("  ✗ " + failure), false);
		}
		return 0;
	}

	/**
	 * {@code /whimsy portal cost <维度> <x> <z>} —— 打印从「玩家当前位置」到目标点的计价拆解。
	 *
	 * <p>维度参数接受 {@code overworld} / {@code nether} / {@code end} 三个别名，
	 * 其它值按 {@code 命名空间:路径} 解析（模组维度用这个）。出发门一律按<b>普通门</b>计
	 * （临时门的 +0.5 倍率由界面与实际传送验证，不在这里手动模拟）。
	 */
	private static int cost(CommandSourceStack source, String dimensionArg, int x, int z) {
		ResourceKey<Level> targetDimension = parseDimension(dimensionArg);
		if (targetDimension == null) {
			source.sendFailure(Component.literal("无法解析维度：" + dimensionArg));
			return 0;
		}
		ServerLevel level = source.getLevel();
		BlockPos from = BlockPos.containing(source.getPosition());
		BlockPos to = new BlockPos(x, from.getY(), z);
		BHR_PortalCostMath.Breakdown breakdown = BHR_PortalCost.breakdown(
				level.dimension(), from, false, targetDimension, to);

		source.sendSuccess(() -> Component.literal(
				"计价：" + breakdown.branch().label()
						+ "  d=" + breakdown.displayDistance()
						+ "  阶梯=" + breakdown.tiers()
						+ "  基础=" + breakdown.base()
						+ "  ×" + breakdown.multiplier()
						+ "  → " + breakdown.cost() + " 个时间水晶"), false);
		return breakdown.cost();
	}

	/**
	 * {@code /whimsy portal tp <名称或UUID>} —— 从玩家当前所在的门传送过去。
	 *
	 * <p>必须站在<b>门里</b>（临时门也可以）：出发门上下文是算价的输入之一
	 * （临时门的倍率 +0.5），凭空传送没有出发门就没有这个语义。
	 */
	private static int tp(CommandSourceStack source, String target) {
		ServerPlayer player;
		try {
			player = source.getPlayerOrException();
		} catch (Exception notAPlayer) {
			source.sendFailure(Component.literal("必须由玩家执行。"));
			return 0;
		}
		if (BHR_PortalTeleport.sourceAt(player) == null) {
			source.sendFailure(Component.literal("请先站进一扇传送门，再执行该命令。"));
			return 0;
		}
		BHR_PortalNetwork network = BHR_PortalNetwork.get(player.level().getServer());
		BHR_PortalNode destination = network.findByNameOrId(target).orElse(null);
		if (destination == null) {
			source.sendFailure(Component.literal("没有找到名为「" + target + "」的传送门。"));
			return 0;
		}
		BHR_PortalTeleport.Result result = BHR_PortalTeleport.teleportFromPlayer(player, destination);
		if (result.isSuccess()) {
			source.sendSuccess(() -> Component.literal("已传送到「" + destination.displayName() + "」。"), false);
			return 1;
		}
		source.sendFailure(result.toComponent());
		return 0;
	}

	/** 维度别名解析。 */
	private static ResourceKey<Level> parseDimension(String raw) {		return switch (raw.toLowerCase(java.util.Locale.ROOT)) {
			case "overworld", "主世界" -> Level.OVERWORLD;
			case "nether", "下界" -> Level.NETHER;
			case "end", "末地" -> Level.END;
			default -> {
				Identifier id = Identifier.tryParse(raw);
				yield id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
			}
		};
	}
}
