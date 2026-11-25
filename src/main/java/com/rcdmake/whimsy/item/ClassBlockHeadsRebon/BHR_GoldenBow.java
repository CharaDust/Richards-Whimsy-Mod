package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.UseEffects;

/**
 * 愚人金弓（{@code bhr_golden_bow}）—— 拉弓极快、箭较慢的合金弓。
 *
 * <p>注册名里用 {@code golden}（与贴图 {@code golden_bow*} 一致），
 * 但游戏内名称是「愚人金弓」/「Fool's Gold Bow」。
 * <b>愚人金在本模组里是一种含金合金，不是黄铁矿</b> —— 英文名不要写成 Pyrite，
 * 中文也不要写成「黄铁矿弓」。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li><b>拉满 0.5 秒</b>（10 tick，原版弓 20 tick）；</li>
 *   <li><b>满蓄初速度 45 m/s</b> = 2.25 格/tick（原版弓 3.0 格/tick = 60 m/s）；</li>
 *   <li>耐久 <b>255</b>、附魔能力 1（同原版弓的 1）；</li>
 *   <li>修理材料：<b>金锭</b>（{@code minecraft:gold_ingot}）。</li>
 * </ul>
 *
 * <h2>为什么继承 {@link BHR_BowItem}</h2>
 * <p>同 {@link BHR_CopperBow}：蓄力曲线与初速度只能覆写 {@code releaseUsing}，
 * 共有实现收在 {@link BHR_BowItem}。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/golden_bow.png} / {@code _pulling_0/1/2.png}</li>
 *   <li>　　+ 模型 {@code models/item/bhr_golden_bow*.json}；
 *       {@code items/bhr_golden_bow.json} 由 datagen 生成（scale = 1/10）</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/enchantable/bow.json} 与
 *       {@code .../enchantable/durability.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_GoldenBow extends BHR_BowItem {

	/** 拉满所需 tick 数（0.5 秒）。 */
	public static final int DRAW_TICKS = 10;

	/** 满蓄初速度：2.25 格/tick = 45 m/s。 */
	public static final float MAX_ARROW_SPEED = 2.25F;

	/** 耐久（原版弓 384，愚人金弓 255）。 */
	public static final int DURABILITY = 255;

	/**
	 * 附魔能力：<b>21</b>。
	 *
	 * <p>用户要求「刚好能一次附魔到力量 V 的最小整数 +1」，按 26.2 的
	 * {@code EnchantmentHelper#selectEnchantment} 实际公式算：
	 * <pre>
	 *   slot3（15 书架）基础成本 30
	 *   cost += 1 + randInt(v/4 + 1) + randInt(v/4 + 1)      ← 附魔能力加成
	 *   cost  = round(cost * (1 + (u1+u2-1) * 0.15))         ← 浮动
	 *   力量 V 的成本窗口 = 41 ~ 56
	 * </pre>
	 * 不计 ±15% 浮动、只取随机加成的最大值：{@code 30 + 1 + 2*(floor(v/4)) ≥ 41}
	 * → {@code v ≥ 20}，最小整数 20，+1 = <b>21</b>（用户选定口径）。
	 */
	public static final int ENCHANTMENT_VALUE = 21;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_GOLDEN_BOW;

	public BHR_GoldenBow(Item.Properties properties) {
		// 拉弓不收窄 FOV（用户要求：愚人金弓拉弓可以不改变 FOV）
		super(properties, DRAW_TICKS, MAX_ARROW_SPEED, false);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_GOLDEN_BOW = ModRegister.registerItem("bhr_golden_bow",
				properties -> new BHR_GoldenBow(goldenBowProperties(properties)));
	}

	/**
	 * 装配：耐久 / 附魔 / 修理材料（金锭）/ 使用中的移动规则。
	 *
	 * <p>{@code USE_EFFECTS} 三个参数 = {@code (canSprint, interactVibrations, speedMultiplier)}：
	 * 这里 {@code (false, true, 1.0F)} —— <b>不减速，但不可疾跑</b>。
	 * 缺省值 {@code UseEffects.DEFAULT = (false, true, 0.2)}，即原版弓那种「速度 ×0.2」。
	 */
	public static Item.Properties goldenBowProperties(Item.Properties properties) {
		return properties
				.durability(DURABILITY)
				.enchantable(ENCHANTMENT_VALUE)
				.component(DataComponents.USE_EFFECTS, new UseEffects(false, true, 1.0F))
				.repairable(Items.GOLD_INGOT);
	}
}
