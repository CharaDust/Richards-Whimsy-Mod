package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 亚麻（{@code bhr_flax}）—— 工具台专家配方与后续裁缝线的原料。
 *
 * <p>贴图 {@code textures/item/bhr/flax.png}（美术已提供）。来源（种植 / 采集）属于「获取方式」阶段，
 * 本轮只做物品与登记点。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（物品阶段，必须早于 {@code BHR_FoolRecipes.OnInit()}）</li>
 *   <li>②☑ 创造栏（材料组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/flax.png} + 模型 {@code item/generated}；
 *       {@code items/bhr_flax.json} 由 datagen 生成</li>
 *   <li>配方：工具台专家模式的燧石工具要用它（见 {@code bhr_recipe/bhr_toolbench/expert/}）</li>
 * </ul>
 */
public class BHR_Flax extends Item {

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_FLAX;

	public BHR_Flax(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_FLAX = ModRegister.registerItem("bhr_flax", BHR_Flax::new);
	}
}
