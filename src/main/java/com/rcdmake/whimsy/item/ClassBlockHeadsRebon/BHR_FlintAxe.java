package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;

/**
 * 燧石斧（{@code bhr_flint_axe}）—— 愚者模式里代替木斧的入门斧。
 *
 * <h2>规格（逐项照抄原版木斧，见 {@link BHR_FlintToolMaterial}）</h2>
 * <ul>
 *   <li>耐久 59 / 挖掘速度 2.0 / 附魔能力 15，攻击伤害 <b>6.0</b>、攻速 <b>-3.2</b>；</li>
 *   <li>修理材料：燧石（{@code minecraft:flint}）；</li>
 *   <li>采掘等级同木斧（{@code INCORRECT_FOR_WOODEN_TOOL}）。</li>
 * </ul>
 *
 * <h2>为什么继承 {@link AxeItem}</h2>
 * <p>26.2 的「去皮原木 / 去锈铜块」这一类右键行为在 {@code AxeItem#useOn} 里，
 * 不在 {@code Item.Properties} 上——不继承就只能用 Mixin 补，违反能力阶梯。
 * 斧的数值由父类构造器套进 {@code Properties#axe(...)}，本类只报常量。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（物品阶段）　②☑ 创造栏 {@code BHR_CreativeTabs}（工具组）</li>
 *   <li>③☑ 中英 {@code BHR_LangEntries}　④☑ 贴图 {@code textures/item/bhr/flint_axe.png}
 *       + 模型 {@code models/item/bhr_flint_axe.json}（{@code item/handheld}）；
 *       {@code items/bhr_flint_axe.json} 由 datagen 生成</li>
 *   <li>⑤☑ 物品标签 {@code data/minecraft/tags/item/axes.json}（附魔与工具判定要用）</li>
 *   <li>配方 / 获取方式：本阶段不做（用户确定「配方以后再说」）</li>
 * </ul>
 */
public class BHR_FlintAxe extends AxeItem {

	/** 攻击伤害基准值（原版木斧 6.0）。 */
	public static final float ATTACK_DAMAGE = 6.0F;

	/** 攻击速度基准值（原版木斧 -3.2）。 */
	public static final float ATTACK_SPEED = -3.2F;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_FLINT_AXE;

	public BHR_FlintAxe(Item.Properties properties) {
		super(BHR_FlintToolMaterial.FLINT, ATTACK_DAMAGE, ATTACK_SPEED, properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_FLINT_AXE = ModRegister.registerItem("bhr_flint_axe", BHR_FlintAxe::new);
	}
}
