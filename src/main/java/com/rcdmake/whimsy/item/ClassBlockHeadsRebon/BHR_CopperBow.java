package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * 铜弓（{@code bhr_copper_bow}）—— 拉弓慢、箭更快的铜制弓。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li><b>拉满 2 秒</b>（40 tick，原版弓 20 tick）；</li>
 *   <li><b>满蓄初速度 90 m/s</b> = 4.5 格/tick（原版弓 3.0 格/tick = 60 m/s）；</li>
 *   <li>耐久 <b>428</b>、附魔能力 1（同原版弓的 1）；</li>
 *   <li>修理材料：<b>铜</b>（{@code minecraft:copper_ingot}，注意不是青铜锭）。</li>
 * </ul>
 *
 * <h2>为什么继承 {@link BHR_BowItem}</h2>
 * <p>蓄力时长与初速度要参数化，而原版 {@code getPowerForTime} 是 static、也没有对应数据组件，
 * 只能覆写 {@code releaseUsing}；共用的覆写在 {@link BHR_BowItem}，本类只报数值。
 * 箭矢白名单（{@code ARROW_ONLY}）、射箭音效、耐久消耗等全部继承原版弓。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（物品阶段）　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/copper_bow.png} / {@code _pulling_0/1/2.png}</li>
 *   <li>　　+ 模型 {@code models/item/bhr_copper_bow*.json}；
 *       {@code items/bhr_copper_bow.json} 由 datagen 生成为「使用中按蓄力切三帧」的 condition + range_dispatch</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/enchantable/bow.json} 与
 *       {@code .../enchantable/durability.json}（弓附魔 / 耐久附魔生效）</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_CopperBow extends BHR_BowItem {

	/** 拉满所需 tick 数（2 秒）。 */
	public static final int DRAW_TICKS = 40;

	/** 满蓄初速度：4.5 格/tick = 90 m/s。 */
	public static final float MAX_ARROW_SPEED = 4.5F;

	/** 耐久（原版弓 384，铜弓 428）。 */
	public static final int DURABILITY = 428;

	/** 附魔能力（同原版弓 1）。 */
	public static final int ENCHANTMENT_VALUE = 1;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_COPPER_BOW;

	public BHR_CopperBow(Item.Properties properties) {
		// 拉弓时收窄 FOV（原版弓的行为，按 40 tick 的进度收窄）
		super(properties, DRAW_TICKS, MAX_ARROW_SPEED, true);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_COPPER_BOW = ModRegister.registerItem("bhr_copper_bow",
				properties -> new BHR_CopperBow(copperBowProperties(properties)));
	}

	/** 装配：耐久 / 附魔 / 修理材料（铜）。 */
	public static Item.Properties copperBowProperties(Item.Properties properties) {
		return properties
				.durability(DURABILITY)
				.enchantable(ENCHANTMENT_VALUE)
				.repairable(Items.COPPER_INGOT);
	}
}
