package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 燧石矛（{@code bhr_flint_spear}）—— 愚者模式里代替木矛的入门长矛。
 *
 * <h2>规格：九个 float 逐字照抄原版木矛（{@code Items.WOODEN_SPEAR}，已对 26.2 jar 核验）</h2>
 * <pre>
 *   spear(材质, 0.65F, 0.7F, 0.75F, 5.0F, 14.0F, 10.0F, 5.1F, 15.0F, 4.6F)
 *              冲刺时长 伤害倍率 延迟 下马时间 下马阈值 击退时间 击退阈值 命中时间 命中阈值
 * </pre>
 * <p>耐久 59 / 附魔能力 15 由材质给出（同木）；攻击伤害 = 0 + 材质加成 = 同木矛。
 *
 * <h2>为什么是普通 {@link Item}</h2>
 * <p>26.2 的长矛<b>没有</b> {@code SpearItem} 类：冲刺 / 下马 / 击退 / 穿透的全套语义
 * 都是 {@code Properties#spear(...)} 挂上去的组件
 * （{@code KINETIC_WEAPON} / {@code PIERCING_WEAPON} / {@code ATTACK_RANGE} /
 * {@code SWING_ANIMATION} / {@code MINIMUM_ATTACK_CHARGE} / {@code USE_EFFECTS}）。
 * 原版 {@code Items.WOODEN_SPEAR} 本身就是 {@code new Item(...)}，这里照抄。
 *
 * <h2>⚠️ 音效差异（明确接受）</h2>
 * <p>{@code Properties#spear} 用 {@code material == ToolMaterial.WOOD} 选音效，
 * 材质不是 WOOD 就落回金属那套（{@code SPEAR_USE/HIT/ATTACK}）。
 * 燧石矛因此听起来像铁矛 —— 想改只能把音效那一层从原版方法里拆出来（Mixin），当前不做。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/flint_spear.png} + {@code flint_spear_in_hand.png}</li>
 *   <li>　　+ 模型 {@code models/item/bhr_flint_spear.json}（GUI）与 {@code _in_hand.json}
 *       （手持，{@code parent: minecraft:item/spear_in_hand}）</li>
 *   <li>　　{@code items/bhr_flint_spear.json} 由 datagen 生成为 {@code display_context} 的 select
 *       （见 {@code ItemModelGenerator#SPEAR_DISPLAY_CONTEXT_ITEMS}）</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/spears.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_FlintSpear extends Item {

	/** 冲刺动画时长（秒制，原版木矛 0.65）。 */
	public static final float ATTACK_DURATION = 0.65F;

	/** 冲刺伤害倍率（原版木矛 0.7）。 */
	public static final float DAMAGE_MULTIPLIER = 0.7F;

	/** 冲刺生效延迟（秒制，原版木矛 0.75）。 */
	public static final float DELAY = 0.75F;

	/** 下马判定时长（秒制，原版木矛 5.0）。 */
	public static final float DISMOUNT_TIME = 5.0F;

	/** 下马判定阈值（原版木矛 14.0）。 */
	public static final float DISMOUNT_THRESHOLD = 14.0F;

	/** 击退判定时长（秒制，原版木矛 10.0）。 */
	public static final float KNOCKBACK_TIME = 10.0F;

	/** 击退判定阈值（原版木矛 5.1）。 */
	public static final float KNOCKBACK_THRESHOLD = 5.1F;

	/** 伤害判定时长（秒制，原版木矛 15.0）。 */
	public static final float DAMAGE_TIME = 15.0F;

	/** 伤害判定阈值（原版木矛 4.6）。 */
	public static final float DAMAGE_THRESHOLD = 4.6F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_FLINT_SPEAR;

	public BHR_FlintSpear(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）：长矛的九个参数在层 4 一次性套上去。 */
	public static void OnInit() {
		BHR_FLINT_SPEAR = ModRegister.registerItem("bhr_flint_spear",
				properties -> new BHR_FlintSpear(flintSpearProperties(properties)));
	}

	/** 装配：长矛全套组件（耐久 / 附魔 / 修复 / 冲刺 / 穿透 / 攻击距离 / 动画）都由这一行给。 */
	public static Item.Properties flintSpearProperties(Item.Properties properties) {
		return properties.spear(BHR_FlintToolMaterial.FLINT, ATTACK_DURATION, DAMAGE_MULTIPLIER, DELAY,
				DISMOUNT_TIME, DISMOUNT_THRESHOLD, KNOCKBACK_TIME, KNOCKBACK_THRESHOLD,
				DAMAGE_TIME, DAMAGE_THRESHOLD);
	}
}
