package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 燧石镐（{@code bhr_flint_pickaxe}）—— 愚者模式里代替木镐的入门镐。
 *
 * <h2>规格（逐项照抄原版木镐，见 {@link BHR_FlintToolMaterial}）</h2>
 * <ul>
 *   <li>耐久 59 / 挖掘速度 2.0 / 附魔能力 15，攻击伤害 <b>1.0</b>、攻速 <b>-2.8</b>；</li>
 *   <li>修理材料：燧石；采掘等级同木镐（挖不动需要石制工具及以上的方块）。</li>
 * </ul>
 *
 * <h2>为什么是普通 {@link Item} 而不是 {@code PickaxeItem}</h2>
 * <p>26.2 <b>没有</b> {@code PickaxeItem}（已对 26.2 jar 核验）：镐的全部语义都在
 * {@code Item.Properties#pickaxe(material, 伤害, 攻速)} 组件里
 * （{@code DataComponents.TOOL} + {@code WEAPON} + 属性修饰符）。
 * 原版 {@code Items.WOODEN_PICKAXE} 本身就是 {@code new Item(...)}，这里照抄同一条路。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/flint_pickaxe.png} + {@code models/item/bhr_flint_pickaxe.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/pickaxes.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_FlintPickaxe extends Item {

	/** 攻击伤害基准值（原版木镐 1.0）。 */
	public static final float ATTACK_DAMAGE = 1.0F;

	/** 攻击速度基准值（原版木镐 -2.8）。 */
	public static final float ATTACK_SPEED = -2.8F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_FLINT_PICKAXE;

	public BHR_FlintPickaxe(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）：材质在层 4 一次性套上去。 */
	public static void OnInit() {
		BHR_FLINT_PICKAXE = ModRegister.registerItem("bhr_flint_pickaxe",
				properties -> new BHR_FlintPickaxe(flintPickaxeProperties(properties)));
	}

	/** 装配：镐的挖掘标签、耐久、附魔与属性全部由材质声明搞定。 */
	public static Item.Properties flintPickaxeProperties(Item.Properties properties) {
		return properties.pickaxe(BHR_FlintToolMaterial.FLINT, ATTACK_DAMAGE, ATTACK_SPEED);
	}
}
