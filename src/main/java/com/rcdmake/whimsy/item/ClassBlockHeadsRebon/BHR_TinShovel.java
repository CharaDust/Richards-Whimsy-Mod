package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;

/**
 * 锡锹（{@code bhr_tin_shovel}）—— 数值逐项照抄原版铜锹。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li>攻击伤害 <b>1.5</b>、攻速 <b>-3.0</b>（{@code Items.COPPER_SHOVEL} 同值）；</li>
 *   <li>材质 {@link BHR_MetalToolMaterials#TIN}：耐久 190 / 速度 5.0 / +1 / 附魔 13（铜档），
 *       采掘等级同铜（{@code INCORRECT_FOR_COPPER_TOOL}）；</li>
 *   <li>修理材料：锡锭。</li>
 * </ul>
 *
 * <h2>为什么继承 {@link ShovelItem}</h2>
 * <p>铲土径这类右键行为在 {@code ShovelItem#useOn} 里，原版铜锹也走它；
 * 数值由父类构造器套进 {@code Properties#shovel(...)}，本类只报常量。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（物品阶段）　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/tin_shovel.png} + {@code models/item/bhr_tin_shovel.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/shovels.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_TinShovel extends ShovelItem {

	/** 攻击伤害基准值（原版铜锹 1.5）。 */
	public static final float ATTACK_DAMAGE = 1.5F;

	/** 攻击速度基准值（原版铜锹 -3.0）。 */
	public static final float ATTACK_SPEED = -3.0F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_TIN_SHOVEL;

	public BHR_TinShovel(Item.Properties properties) {
		super(BHR_MetalToolMaterials.TIN, ATTACK_DAMAGE, ATTACK_SPEED, properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_TIN_SHOVEL = ModRegister.registerItem("bhr_tin_shovel", BHR_TinShovel::new);
	}
}
