package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 愚人金镐（{@code bhr_golden_pickaxe}）—— 挖掘速度与附魔照抄金镐，挖掘等级照抄铁镐，耐久 200。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li>攻击伤害 <b>1.0</b>、攻速 <b>-2.8</b>（原版金镐同值）；</li>
 *   <li>材质 {@link BHR_MetalToolMaterials#GOLDEN_ALLOY}：速度 12.0 / +0 / 附魔 22（金档），
 *       不可掉落标签 {@code INCORRECT_FOR_IRON_TOOL}（挖掘等级同铁，能挖钻石矿），
 *       <b>耐久 200</b>（金档 32、铁档 250，200 为自定义值）；</li>
 *   <li>修理材料：金锭（复用原版 {@code #minecraft:gold_tool_materials}）。</li>
 * </ul>
 *
 * <h2>为什么是普通 {@link Item}</h2>
 * <p>26.2 没有 {@code PickaxeItem}，镐的全部语义在 {@code Item.Properties#pickaxe(...)}；
 * 原版金镐也是 {@code new Item(...)}。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/golden_pickaxe.png} + {@code models/item/bhr_golden_pickaxe.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/pickaxes.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_GoldenPickaxe extends Item {

	/** 攻击伤害基准值（原版金镐 1.0）。 */
	public static final float ATTACK_DAMAGE = 1.0F;

	/** 攻击速度基准值（原版金镐 -2.8）。 */
	public static final float ATTACK_SPEED = -2.8F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_GOLDEN_PICKAXE;

	public BHR_GoldenPickaxe(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_GOLDEN_PICKAXE = ModRegister.registerItem("bhr_golden_pickaxe",
				properties -> new BHR_GoldenPickaxe(goldenPickaxeProperties(properties)));
	}

	/** 装配：挖掘标签 / 耐久 / 附魔 / 属性全部由材质声明搞定。 */
	public static Item.Properties goldenPickaxeProperties(Item.Properties properties) {
		return properties.pickaxe(BHR_MetalToolMaterials.GOLDEN_ALLOY, ATTACK_DAMAGE, ATTACK_SPEED);
	}
}
