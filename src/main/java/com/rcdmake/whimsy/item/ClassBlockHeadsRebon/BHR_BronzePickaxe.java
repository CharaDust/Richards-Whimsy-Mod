package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 青铜镐（{@code bhr_bronze_pickaxe}）—— 数值逐项照抄原版铜镐。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li>攻击伤害 <b>1.0</b>、攻速 <b>-2.8</b>（{@code Items.COPPER_PICKAXE} 同值）；</li>
 *   <li>材质 {@link BHR_MetalToolMaterials#BRONZE}：耐久 190 / 速度 5.0 / +1 / 附魔 13（铜档），
 *       采掘等级同铜；</li>
 *   <li>修理材料：青铜锭。</li>
 * </ul>
 *
 * <h2>为什么是普通 {@link Item}</h2>
 * <p>26.2 没有 {@code PickaxeItem}，镐的全部语义在
 * {@code Item.Properties#pickaxe(material, 伤害, 攻速)} 的组件里
 * （{@code TOOL} + {@code WEAPON} + 属性修饰符）；原版 {@code COPPER_PICKAXE} 本身就是 {@code new Item(...)}。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/bronze_pickaxe.png} + {@code models/item/bhr_bronze_pickaxe.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/pickaxes.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_BronzePickaxe extends Item {

	/** 攻击伤害基准值（原版铜镐 1.0）。 */
	public static final float ATTACK_DAMAGE = 1.0F;

	/** 攻击速度基准值（原版铜镐 -2.8）。 */
	public static final float ATTACK_SPEED = -2.8F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_BRONZE_PICKAXE;

	public BHR_BronzePickaxe(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_BRONZE_PICKAXE = ModRegister.registerItem("bhr_bronze_pickaxe",
				properties -> new BHR_BronzePickaxe(bronzePickaxeProperties(properties)));
	}

	/** 装配：挖掘标签、耐久、附魔与属性全部由材质声明搞定。 */
	public static Item.Properties bronzePickaxeProperties(Item.Properties properties) {
		return properties.pickaxe(BHR_MetalToolMaterials.BRONZE, ATTACK_DAMAGE, ATTACK_SPEED);
	}
}
