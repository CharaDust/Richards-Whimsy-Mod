package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;

/**
 * 燧石锹（{@code bhr_flint_shovel}）—— 愚者模式里代替木锹的入门锹。
 *
 * <h2>规格（逐项照抄原版木锹，见 {@link BHR_FlintToolMaterial}）</h2>
 * <ul>
 *   <li>耐久 59 / 挖掘速度 2.0 / 附魔能力 15，攻击伤害 <b>1.5</b>、攻速 <b>-3.0</b>；</li>
 *   <li>修理材料：燧石；采掘等级同木锹。</li>
 * </ul>
 *
 * <h2>为什么继承 {@link ShovelItem}</h2>
 * <p>「把草方块 / 土径铲成土径 / 耕地这一类路径」的右键行为在 {@code ShovelItem#useOn}；
 * 26.2 仍有这个类，原版木锹也走它，所以直接继承，不重写任何逻辑。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/flint_shovel.png} + {@code models/item/bhr_flint_shovel.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/shovels.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_FlintShovel extends ShovelItem {

	/** 攻击伤害基准值（原版木锹 1.5）。 */
	public static final float ATTACK_DAMAGE = 1.5F;

	/** 攻击速度基准值（原版木锹 -3.0）。 */
	public static final float ATTACK_SPEED = -3.0F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_FLINT_SHOVEL;

	public BHR_FlintShovel(Item.Properties properties) {
		super(BHR_FlintToolMaterial.FLINT, ATTACK_DAMAGE, ATTACK_SPEED, properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_FLINT_SHOVEL = ModRegister.registerItem("bhr_flint_shovel", BHR_FlintShovel::new);
	}
}
