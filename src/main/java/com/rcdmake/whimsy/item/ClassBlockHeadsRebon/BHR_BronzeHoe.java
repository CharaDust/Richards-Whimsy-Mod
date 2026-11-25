package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;

/**
 * 青铜锄（{@code bhr_bronze_hoe}）—— 数值逐项照抄原版铜锄。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li>攻击伤害 <b>-1.0</b>、攻速 <b>-2.0</b>（{@code Items.COPPER_HOE} 同值，
 *       注意锄的伤害基准是负数，与其它工具不同）；</li>
 *   <li>材质 {@link BHR_MetalToolMaterials#BRONZE}：耐久 190 / 速度 5.0 / +1 / 附魔 13（铜档）；</li>
 *   <li>修理材料：青铜锭。</li>
 * </ul>
 *
 * <h2>为什么继承 {@link HoeItem}</h2>
 * <p>锄地 / 给营火与蜡烛去皮的右键行为在 {@code HoeItem#useOn}；26.2 仍有这个类，原版铜锄也走它。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}　②☑ 创造栏（工具组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/bronze_hoe.png} + {@code models/item/bhr_bronze_hoe.json}</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/hoes.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_BronzeHoe extends HoeItem {

	/** 攻击伤害基准值（原版铜锄 -1.0）。 */
	public static final float ATTACK_DAMAGE = -1.0F;

	/** 攻击速度基准值（原版铜锄 -2.0）。 */
	public static final float ATTACK_SPEED = -2.0F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_BRONZE_HOE;

	public BHR_BronzeHoe(Item.Properties properties) {
		super(BHR_MetalToolMaterials.BRONZE, ATTACK_DAMAGE, ATTACK_SPEED, properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_BRONZE_HOE = ModRegister.registerItem("bhr_bronze_hoe", BHR_BronzeHoe::new);
	}
}
