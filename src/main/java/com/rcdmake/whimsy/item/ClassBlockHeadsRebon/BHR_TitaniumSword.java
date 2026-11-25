package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 钛剑（{@code bhr_titanium_sword}）—— 全部照抄原版钻石剑。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li>攻击伤害 <b>3.0</b>、攻速 <b>-2.4</b>（{@code Items.DIAMOND_SWORD} 同值，再加材质 +3）；</li>
 *   <li>材质 {@link BHR_MetalToolMaterials#TITANIUM}：耐久 1561 / 附魔 10（钻石档）；</li>
 *   <li>修理材料：<b>钛锭</b>。</li>
 * </ul>
 *
 * <h2>为什么是普通 {@link Item}</h2>
 * <p>26.2 没有 {@code SwordItem}，剑的语义全在 {@code Item.Properties#sword(...)}
 * （剑专属 TOOL 规则 / WEAPON 组件 / 挥砍节奏）；原版钻石剑也是 {@code new Item(...)}。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（晚于 {@link BHR_TitaniumIngot}）　②☑ 创造栏（工具组）</li>
 *   <li>③☑ 中英语言条目　④☑ 贴图 {@code textures/item/bhr/titanium_sword.png} + {@code models/item/bhr_titanium_sword.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/swords.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_TitaniumSword extends Item {

	/** 攻击伤害基准值（原版钻石剑 3.0）。 */
	public static final float ATTACK_DAMAGE = 3.0F;

	/** 攻击速度基准值（原版钻石剑 -2.4）。 */
	public static final float ATTACK_SPEED = -2.4F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_TITANIUM_SWORD;

	public BHR_TitaniumSword(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_TITANIUM_SWORD = ModRegister.registerItem("bhr_titanium_sword",
				properties -> new BHR_TitaniumSword(titaniumSwordProperties(properties)));
	}

	/** 装配：剑的 TOOL 规则 / 属性 / 耐久 / 附魔全部由材质 + 这两个基准值给。 */
	public static Item.Properties titaniumSwordProperties(Item.Properties properties) {
		return properties.sword(BHR_MetalToolMaterials.TITANIUM, ATTACK_DAMAGE, ATTACK_SPEED);
	}
}
