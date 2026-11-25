package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 钛镐（{@code bhr_titanium_pickaxe}）—— 全部照抄原版钻石镐。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li>攻击伤害 <b>1.0</b>、攻速 <b>-2.8</b>（{@code Items.DIAMOND_PICKAXE} 同值）；</li>
 *   <li>材质 {@link BHR_MetalToolMaterials#TITANIUM}：耐久 1561 / 速度 8.0 / +3 / 附魔 10（钻石档），
 *       不可掉落标签 {@code INCORRECT_FOR_DIAMOND_TOOL}（挖掘等级同钻石）；</li>
 *   <li>修理材料：<b>钛锭</b>（不是钻石，见用户确认）。</li>
 * </ul>
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（<b>必须晚于 {@link BHR_TitaniumIngot}</b>：修复标签引用钛锭）</li>
 *   <li>②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/titanium_pickaxe.png} + {@code models/item/bhr_titanium_pickaxe.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/pickaxes.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_TitaniumPickaxe extends Item {

	/** 攻击伤害基准值（原版钻石镐 1.0）。 */
	public static final float ATTACK_DAMAGE = 1.0F;

	/** 攻击速度基准值（原版钻石镐 -2.8）。 */
	public static final float ATTACK_SPEED = -2.8F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_TITANIUM_PICKAXE;

	public BHR_TitaniumPickaxe(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_TITANIUM_PICKAXE = ModRegister.registerItem("bhr_titanium_pickaxe",
				properties -> new BHR_TitaniumPickaxe(titaniumPickaxeProperties(properties)));
	}

	/** 装配：钻石档的全部数值来自材质，这里只报伤害 / 攻速。 */
	public static Item.Properties titaniumPickaxeProperties(Item.Properties properties) {
		return properties.pickaxe(BHR_MetalToolMaterials.TITANIUM, ATTACK_DAMAGE, ATTACK_SPEED);
	}
}
