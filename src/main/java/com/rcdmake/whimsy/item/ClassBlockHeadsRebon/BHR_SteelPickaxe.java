package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 钢镐（{@code bhr_steel_pickaxe}）—— 数值照抄原版铁镐，但耐久为铁镐的 2 倍。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li>攻击伤害 <b>1.0</b>、攻速 <b>-2.8</b>（{@code Items.IRON_PICKAXE} 同值）；</li>
 *   <li>材质 {@link BHR_MetalToolMaterials#STEEL}：速度 6.0 / +2 / 附魔 14（铁档），
 *       <b>耐久 500 = 铁档 250 × 2</b>；采掘等级同铁（{@code INCORRECT_FOR_IRON_TOOL}）；</li>
 *   <li>修理材料：钢锭。</li>
 * </ul>
 *
 * <h2>为什么是普通 {@link Item}</h2>
 * <p>同 {@link BHR_BronzePickaxe}：26.2 没有 {@code PickaxeItem}，镐的语义在
 * {@code Properties#pickaxe(...)}。原版 {@code IRON_PICKAXE} 也是 {@code new Item(...)}。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（<b>必须晚于 {@link BHR_SteelIngot}</b>：修复标签引用钢锭）</li>
 *   <li>②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/steel_pickaxe.png} + {@code models/item/bhr_steel_pickaxe.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/pickaxes.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_SteelPickaxe extends Item {

	/** 攻击伤害基准值（原版铁镐 1.0）。 */
	public static final float ATTACK_DAMAGE = 1.0F;

	/** 攻击速度基准值（原版铁镐 -2.8）。 */
	public static final float ATTACK_SPEED = -2.8F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_STEEL_PICKAXE;

	public BHR_SteelPickaxe(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_STEEL_PICKAXE = ModRegister.registerItem("bhr_steel_pickaxe",
				properties -> new BHR_SteelPickaxe(steelPickaxeProperties(properties)));
	}

	/** 装配：耐久 500 来自 {@link BHR_MetalToolMaterials#STEEL}，这里只报伤害 / 攻速。 */
	public static Item.Properties steelPickaxeProperties(Item.Properties properties) {
		return properties.pickaxe(BHR_MetalToolMaterials.STEEL, ATTACK_DAMAGE, ATTACK_SPEED);
	}
}
