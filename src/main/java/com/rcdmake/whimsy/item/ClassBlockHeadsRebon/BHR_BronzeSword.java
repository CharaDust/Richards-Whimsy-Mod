package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 青铜剑（{@code bhr_bronze_sword}）—— 数值逐项照抄原版铜剑。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li>攻击伤害 <b>3.0</b>、攻速 <b>-2.4</b>（{@code Items.COPPER_SWORD} 同值）；</li>
 *   <li>材质 {@link BHR_MetalToolMaterials#BRONZE}：耐久 190 / 附魔 13（铜档），
 *       伤害另加材质加成 +1；</li>
 *   <li>修理材料：青铜锭。</li>
 * </ul>
 *
 * <h2>为什么是普通 {@link Item}</h2>
 * <p>26.2 <b>没有</b> {@code SwordItem}（已对 jar 核验）：剑的语义全在
 * {@code Item.Properties#sword(material, 伤害, 攻速)} 里 ——
 * 剑专属的 {@code TOOL} 规则（蜘蛛网 / 瞬间破坏方块）、{@code WEAPON} 组件与挥砍节奏都由它给。
 * 原版 {@code COPPER_SWORD} 本身就是 {@code new Item(...)}。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/bronze_sword.png} + {@code models/item/bhr_bronze_sword.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/swords.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_BronzeSword extends Item {

	/** 攻击伤害基准值（原版铜剑 3.0）。 */
	public static final float ATTACK_DAMAGE = 3.0F;

	/** 攻击速度基准值（原版铜剑 -2.4）。 */
	public static final float ATTACK_SPEED = -2.4F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_BRONZE_SWORD;

	public BHR_BronzeSword(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_BRONZE_SWORD = ModRegister.registerItem("bhr_bronze_sword",
				properties -> new BHR_BronzeSword(bronzeSwordProperties(properties)));
	}

	/** 装配：剑的 TOOL 规则、耐久、附魔与属性全部由材质 + 这两个基准值给。 */
	public static Item.Properties bronzeSwordProperties(Item.Properties properties) {
		return properties.sword(BHR_MetalToolMaterials.BRONZE, ATTACK_DAMAGE, ATTACK_SPEED);
	}
}
