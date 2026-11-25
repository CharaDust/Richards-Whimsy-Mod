package com.rcdmake.whimsy.mixin.client.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_BowItem;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让本模组的弓在拉弓时收窄 FOV（原版弓会，最多 15%）。
 *
 * <h2>原版怎么实现</h2>
 * <p>{@code AbstractClientPlayer#getFieldOfViewModifier(firstPerson, effectScale)}（26.2 客户端源码）：
 * <pre>{@code
 * if (this.isUsingItem()) {
 *    if (this.getUseItem().is(Items.BOW)) {                    // ← 写死认原版弓
 *       float scale = Math.min(this.getTicksUsingItem() / 20.0F, 1.0F);
 *       modifier *= 1.0F - Mth.square(scale) * 0.15F;
 *    } else if (firstPerson && this.isScoping()) { return 0.1F; }
 * }
 * return Mth.lerp(effectScale, 1.0F, modifier);
 * }</pre>
 * 判定是 {@code is(Items.BOW)}，本模组的弓不是那个物品，所以整段不触发 ——
 * 这就是「拉弓 FOV 不变」的原因。收窄量同样写死 20 tick，需要按各自的拉弓时长换算。
 *
 * <h2>改法</h2>
 * <p>在 {@code RETURN} 处对<b>本模组的弓</b>再乘一次收窄系数：
 * {@code extra = 1 - (ticks/drawTicks)² * 0.15}，与 {@code BHR_BowItem#powerForTime} 同一个进度。
 * 因为原版返回的是 {@code lerp(effectScale, 1, modifier)}，要先反推出未插值的 modifier、
 * 乘完再按 {@code effectScale} 插值回去；{@code effectScale == 0}（玩家关掉 FOV 效果）时直接不动。
 *
 * <p>{@link BHR_BowItem#hasFovZoom()} 为 {@code false} 的弓（愚人金弓）完全不加这一段。
 */
@Mixin(AbstractClientPlayer.class)
public abstract class BHR_BowFovMixin {

	@Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
	private void whimsy$bowFovZoom(boolean firstPerson, float effectScale,
			CallbackInfoReturnable<Float> cir) {
		AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
		// effectScale = 0 表示玩家在设置里关掉了「视角效果」，此时不该有任何缩放
		if (!self.isUsingItem() || effectScale < 1.0E-4F) {
			return;
		}
		if (!(self.getUseItem().getItem() instanceof BHR_BowItem bow) || !bow.hasFovZoom()) {
			return;
		}

		float progress = Math.min(self.getTicksUsingItem() / (float) bow.drawTicks(), 1.0F);
		float extra = 1.0F - progress * progress * 0.15F;

		// 反推：base = 1 + effectScale * (modifier - 1)  =>  modifier = (base - 1) / effectScale + 1
		float base = cir.getReturnValueF();
		float modifier = (base - 1.0F) / effectScale + 1.0F;
		cir.setReturnValue(1.0F + effectScale * (modifier * extra - 1.0F));
	}
}
