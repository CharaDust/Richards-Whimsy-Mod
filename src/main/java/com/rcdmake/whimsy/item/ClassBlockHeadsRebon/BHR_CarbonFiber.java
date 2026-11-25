package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 碳纤维（{@code bhr_carbon_fiber}）—— 工具台专家模式 L7 升级与钛工具的原料。
 *
 * <p>贴图 {@code textures/item/bhr/carbon_fiber.png}（美术已提供）。来源（烧制 / 压缩）属于
 * 「获取方式」阶段，本轮只做物品与登记点。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（物品阶段，必须早于 {@code BHR_FoolRecipes.OnInit()}）</li>
 *   <li>②☑ 创造栏（材料组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/carbon_fiber.png} + 模型 {@code item/generated}</li>
 *   <li>配方：工具台专家模式 L6→L7 升级、钛剑 / 钛镐（见 {@code bhr_recipe/bhr_toolbench/expert/}）</li>
 * </ul>
 */
public class BHR_CarbonFiber extends Item {

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_CARBON_FIBER;

	public BHR_CarbonFiber(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_CARBON_FIBER = ModRegister.registerItem("bhr_carbon_fiber", BHR_CarbonFiber::new);
	}
}
