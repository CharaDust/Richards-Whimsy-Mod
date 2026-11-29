package com.rcdmake.whimsy.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 传送计费的 <b>Minecraft 适配层</b>：把 {@code ResourceKey<Level>} 映射成
 * {@link BHR_PortalCostMath.DimKind}，把 {@link BlockPos} 拆成 x/z，然后全部委托给纯数学内核。
 *
 * <h2>本类刻意不含任何算式</h2>
 * <p>数值口径、分支判定、回归算例都在 {@link BHR_PortalCostMath} 里 —— 那个类零 Minecraft 依赖，
 * 可以不开游戏直接跑（{@code java -cp build/classes/java/main ...BHR_PortalCostMath}）。
 * 这里只做类型转换，所以「改了公式忘了改测试」这种漂移不可能发生。
 *
 * <h2>用法</h2>
 * <pre>{@code
 * int cost = BHR_PortalCost.cost(fromDim, fromBasePos, fromIsTemporary, toDim, toBasePos);
 * }</pre>
 */
public final class BHR_PortalCost {

	private BHR_PortalCost() {
	}

	/** 维度 → 数学种类。 */
	public static BHR_PortalCostMath.DimKind kindOf(ResourceKey<Level> dimension) {
		if (dimension.equals(Level.OVERWORLD)) {
			return BHR_PortalCostMath.DimKind.OVERWORLD;
		}
		if (dimension.equals(Level.NETHER)) {
			return BHR_PortalCostMath.DimKind.NETHER;
		}
		if (dimension.equals(Level.END)) {
			return BHR_PortalCostMath.DimKind.END;
		}
		return BHR_PortalCostMath.DimKind.OTHER;
	}

	/**
	 * 计价。
	 *
	 * @param fromDimension  出发门所在维度
	 * @param fromBasePos    出发门<b>底座</b>坐标
	 * @param fromTemporary  出发门是否是时间水晶开的临时门（倍率 +0.5）
	 * @param toDimension    终点门所在维度
	 * @param toBasePos      终点门底座坐标
	 */
	public static BHR_PortalCostMath.Breakdown breakdown(
			ResourceKey<Level> fromDimension, BlockPos fromBasePos, boolean fromTemporary,
			ResourceKey<Level> toDimension, BlockPos toBasePos) {
		return BHR_PortalCostMath.calculate(
				fromDimension.equals(toDimension),
				kindOf(fromDimension), fromBasePos.getX(), fromBasePos.getZ(),
				kindOf(toDimension), toBasePos.getX(), toBasePos.getZ(),
				fromTemporary);
	}

	/** 只要价格时用这个。 */
	public static int cost(ResourceKey<Level> fromDimension, BlockPos fromBasePos, boolean fromTemporary,
			ResourceKey<Level> toDimension, BlockPos toBasePos) {
		return breakdown(fromDimension, fromBasePos, fromTemporary, toDimension, toBasePos).cost();
	}

	/** 跑 14 条回归算例（转发）。 */
	public static List<String> selftest() {
		return BHR_PortalCostMath.selftest();
	}

	/** 算例条数。 */
	public static int caseCount() {
		return BHR_PortalCostMath.caseCount();
	}
}
