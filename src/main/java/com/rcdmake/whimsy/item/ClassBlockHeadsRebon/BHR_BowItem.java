package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 本模组两把弓的<b>共享实现</b>：把「拉弓时长」与「满蓄初速度」参数化。
 *
 * <h2>原版弓的两个硬数字（26.2，已对 jar 核过）</h2>
 * <ul>
 *   <li>{@code BowItem.MAX_DRAW_DURATION = 20} tick = 1 秒；</li>
 *   <li>满蓄射出速度 {@code pow * 3.0F}，{@code pow} 满值 1 → <b>3.0 格/tick</b>。
 *       20 tick/秒、1 格 = 1 米 → 60 m/s（与用户给的「原版 60 m/s」完全一致）。</li>
 * </ul>
 * <p>原版 {@link BowItem#releaseUsing} 里写死了 {@code getPowerForTime(timeHeld)}（除以 20）
 * 和 {@code pow * 3.0F}；要改这两个数，只能覆写 {@code releaseUsing}。
 *
 * <h2>为什么不是「改一个字段」</h2>
 * <p>{@code getPowerForTime} 是 <b>static</b>（{@code BowItem.getPowerForTime(int)}），
 * 不可覆写；26.2 也没有「弓蓄力时长 / 初速度」的数据组件
 * （{@code DataComponents} 里没有对应项，已核对）。所以按项目的能力阶梯，
 * 这一层只能走「覆写本类方法」（第 2 级）：照抄原版 {@code releaseUsing} 的流程，
 * 只把「20 tick」与「3.0 格/tick」换成两个构造参数。
 *
 * <h2>客户端拉弓动画</h2>
 * <p>拉弓三帧是<b>数据驱动</b>的：{@code items/<id>.json} 里
 * {@code property: "minecraft:use_duration"} + {@code scale}。
 * 原版弓 {@code scale = 0.05}（1/20）在 20 tick 时到 1.0；
 * 本模组的弓按 {@code scale = 1 / drawTicks} 生成（见 {@code ItemModelGenerator#BOW_DRAW_TICKS}），
 * 于是「拉满」的视觉时机与实际蓄力一致。
 */
public abstract class BHR_BowItem extends BowItem {

	/** 拉满所需的 tick 数（原版弓 20）。 */
	private final int drawTicks;

	/** 满蓄时箭矢的初速度（格/tick；原版弓 3.0，即 60 m/s）。 */
	private final float maxArrowSpeed;

	/** 拉弓时是否按蓄力进度收窄 FOV（原版弓会，最多 15%）。 */
	private final boolean fovZoom;

	/**
	 * @param properties     物品属性（{@code ModRegister} 递进来的那份，已带 id）
	 * @param drawTicks      拉满所需 tick 数
	 * @param maxArrowSpeed  满蓄初速度（格/tick）
	 * @param fovZoom        拉弓时是否收窄 FOV
	 */
	protected BHR_BowItem(Item.Properties properties, int drawTicks, float maxArrowSpeed, boolean fovZoom) {
		super(properties);
		this.drawTicks = drawTicks;
		this.maxArrowSpeed = maxArrowSpeed;
		this.fovZoom = fovZoom;
	}

	/** 拉满所需 tick 数（客户端动画与蓄力公式共用）。 */
	public int drawTicks() {
		return this.drawTicks;
	}

	/** 满蓄初速度（格/tick）。 */
	public float maxArrowSpeed() {
		return this.maxArrowSpeed;
	}

	/** 拉弓时是否按蓄力进度收窄 FOV（客户端 {@code BHR_BowFovMixin} 读它）。 */
	public boolean hasFovZoom() {
		return this.fovZoom;
	}

	/**
	 * 本弓的蓄力曲线：与原版 {@link BowItem#getPowerForTime(int)} 同一个形状，
	 * 只把「20 tick 到 1.0」换成「{@link #drawTicks} tick 到 1.0」。
	 *
	 * <pre>
	 *   p = t / drawTicks
	 *   p = (p² + 2p) / 3      ← 原版曲线：前期涨得快，末段收得慢
	 *   p = min(p, 1)
	 * </pre>
	 */
	public float powerForTime(int timeHeld) {
		float pow = timeHeld / (float) this.drawTicks;
		pow = (pow * pow + pow * 2.0F) / 3.0F;
		return Math.min(pow, 1.0F);
	}

	/**
	 * 松手发射：逐行照抄原版 {@code BowItem#releaseUsing}，
	 * 只有两处换成参数 —— 蓄力曲线与 {@code pow * maxArrowSpeed}。
	 */
	@Override
	public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity entity, int remainingTime) {
		if (entity instanceof Player player) {
			ItemStack projectile = player.getProjectile(itemStack);
			if (projectile.isEmpty()) {
				return false;
			}

			int timeHeld = this.getUseDuration(itemStack, entity) - remainingTime;
			float pow = this.powerForTime(timeHeld);
			if (pow < 0.1F) {
				return false;
			}

			List<ItemStack> firedProjectiles = draw(itemStack, projectile, player);
			if (level instanceof ServerLevel serverLevel && !firedProjectiles.isEmpty()) {
				// 原版这里写的是 pow * 3.0F（满蓄 60 m/s）；本模组按材质给不同的满蓄速度
				this.shoot(serverLevel, player, player.getUsedItemHand(), itemStack, firedProjectiles,
						pow * this.maxArrowSpeed, 1.0F, pow == 1.0F, null);
			}

			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F,
					1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + pow * 0.5F);
			player.awardStat(Stats.ITEM_USED.get(this));
			return true;
		}
		return false;
	}
}
