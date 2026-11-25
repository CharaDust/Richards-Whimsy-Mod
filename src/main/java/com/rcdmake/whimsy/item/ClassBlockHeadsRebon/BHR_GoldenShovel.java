package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;

/**
 * 愚人金锹（{@code bhr_golden_shovel}）—— 挖掘速度与附魔照抄金锹，挖掘等级照抄铁，耐久 200。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li>攻击伤害 <b>1.5</b>、攻速 <b>-3.0</b>（原版金锹同值）；</li>
 *   <li>材质 {@link BHR_MetalToolMaterials#GOLDEN_ALLOY}：速度 12.0 / +0 / 附魔 22（金档），
 *       挖掘等级同铁（{@code INCORRECT_FOR_IRON_TOOL}），耐久 <b>200</b>；</li>
 *   <li>修理材料：金锭。</li>
 * </ul>
 *
 * <h2>为什么继承 {@link ShovelItem}</h2>
 * <p>铲土径的右键行为在 {@code ShovelItem#useOn}，原版金锹也走它；数值由父类构造器套进
 * {@code Properties#shovel(...)}。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/golden_shovel.png} + {@code models/item/bhr_golden_shovel.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/shovels.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_GoldenShovel extends ShovelItem {

	/** 攻击伤害基准值（原版金锹 1.5）。 */
	public static final float ATTACK_DAMAGE = 1.5F;

	/** 攻击速度基准值（原版金锹 -3.0）。 */
	public static final float ATTACK_SPEED = -3.0F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_GOLDEN_SHOVEL;

	public BHR_GoldenShovel(Item.Properties properties) {
		super(BHR_MetalToolMaterials.GOLDEN_ALLOY, ATTACK_DAMAGE, ATTACK_SPEED, properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_GOLDEN_SHOVEL = ModRegister.registerItem("bhr_golden_shovel", BHR_GoldenShovel::new);
	}
}
