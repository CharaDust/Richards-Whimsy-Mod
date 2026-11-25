package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;

/**
 * 燧石锄（{@code bhr_flint_hoe}）—— 愚者模式里代替木锄的入门锄。
 *
 * <h2>规格（逐项照抄原版木锄，见 {@link BHR_FlintToolMaterial}）</h2>
 * <ul>
 *   <li>耐久 59 / 挖掘速度 2.0 / 附魔能力 15，攻击伤害 <b>0.0</b>、攻速 <b>-3.0</b>；</li>
 *   <li>修理材料：燧石；采掘等级同木锄。</li>
 * </ul>
 *
 * <h2>为什么继承 {@link HoeItem}</h2>
 * <p>「锄地」与「给营火 / 蜡烛去皮」的右键行为在 {@code HoeItem#useOn}，不在属性里；
 * 26.2 仍有这个类（{@code SwordItem} / {@code PickaxeItem} 才被删掉），直接继承。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/flint_hoe.png} + {@code models/item/bhr_flint_hoe.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/hoes.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_FlintHoe extends HoeItem {

	/** 攻击伤害基准值（原版木锄 0.0）。 */
	public static final float ATTACK_DAMAGE = 0.0F;

	/** 攻击速度基准值（原版木锄 -3.0）。 */
	public static final float ATTACK_SPEED = -3.0F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_FLINT_HOE;

	public BHR_FlintHoe(Item.Properties properties) {
		super(BHR_FlintToolMaterial.FLINT, ATTACK_DAMAGE, ATTACK_SPEED, properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_FLINT_HOE = ModRegister.registerItem("bhr_flint_hoe", BHR_FlintHoe::new);
	}
}
