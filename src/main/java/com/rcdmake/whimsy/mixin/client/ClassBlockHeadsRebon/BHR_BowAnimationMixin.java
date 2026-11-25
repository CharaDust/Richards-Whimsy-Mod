package com.rcdmake.whimsy.mixin.client.ClassBlockHeadsRebon;

import com.llamalad7.mixinextras.sugar.Local;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_BowItem;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * 让第一人称拉弓动画按<b>每把弓自己的拉弓时长</b>推进，而不是写死的 20 tick。
 *
 * <h2>原版怎么画拉弓的手</h2>
 * <p>在 {@code ItemInHandRenderer#submitArmWithItem} 的 {@code case BOW} 里（26.2 客户端源码，逐行读过）：
 * <pre>{@code
 * float timeHeld = itemStack.getUseDuration(player)
 *                - (player.getUseItemRemainingTicks() - frameInterp + 1.0F); // = 已拉 tick 数
 * float power = timeHeld / 20.0F;                       // ← 写死的 20
 * power = (power * power + power * 2.0F) / 3.0F;
 * if (power > 1.0F) power = 1.0F;
 * ...用 power 做位移 / 缩放 / 晃动...
 * }</pre>
 * 这个 {@code 20.0F} 是<b>字面量</b>，既不读 {@code getUseDuration}（那只是用来算 elapsed），
 * 也不读任何数据组件 —— 所以贴图三帧（数据驱动的 {@code items/*.json}）会按我们自己的
 * {@code use_duration} 阈值变，而<b>手部动画仍然是原版的 1 秒</b>：铜弓 2 秒拉弓时手 1 秒就到顶，
 * 愚人金弓 0.5 秒拉弓时手只拉到一半就放手。
 *
 * <h2>改法</h2>
 * <p>{@link BHR_BowItem} 暴露 {@code drawTicks()}；这里把该分支里的 {@code 20.0F} 换成它的值。
 * 方法里 20.0F 只出现这一处（弩走 {@code CrossbowItem.getChargeDuration}、三叉戟是 10.0F），
 * 所以不需要 ordinal 定位。非本模组的弓原样返回 20.0F。
 *
 * <p>只作用于客户端（渲染）。服务端松手时的蓄力与初速度在 {@code BHR_BowItem#releaseUsing} 里，
 * 两边用的是同一条曲线，因此「手拉满」与「箭满蓄」在同一 tick 发生。
 */
@Mixin(ItemInHandRenderer.class)
public abstract class BHR_BowAnimationMixin {

	/**
	 * @param original  原值（20.0F）
	 * @param itemStack 当前正在渲染的手持物品（方法参数，MixinExtras {@code @Local} 取）
	 * @return 本模组弓的拉弓 tick 数；其它物品保持 20.0F
	 */
	@ModifyConstant(
			method = "submitArmWithItem",
			constant = @Constant(floatValue = 20.0F))
	private float whimsy$bowDrawTicks(float original, @Local(argsOnly = true) ItemStack itemStack) {
		if (itemStack.getItem() instanceof BHR_BowItem bow) {
			return bow.drawTicks();
		}
		return original;
	}
}
