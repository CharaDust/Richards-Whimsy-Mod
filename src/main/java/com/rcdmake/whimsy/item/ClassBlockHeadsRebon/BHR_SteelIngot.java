package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 钢锭（{@code bhr_steel_ingot}）—— 钢制工具的原料。
 *
 * <p>本轮做成<b>白板材料物品</b>（贴图 {@code textures/item/bhr/steel_ingot.png} 已就位）。
 * 冶炼来源（铁 + 煤 → 钢之类）属于「获取方式」阶段，与配方一起统一处理，本轮不做。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（物品阶段，<b>必须早于钢镐</b> —— 钢镐的修复标签引用它）</li>
 *   <li>②☑ 创造栏 {@code BHR_CreativeTabs}（材料组）</li>
 *   <li>③☑ 中英 {@code BHR_LangEntries}　④☑ 贴图 {@code textures/item/bhr/steel_ingot.png}
 *       + 模型 {@code models/item/bhr_steel_ingot.json}（{@code item/generated}）；
 *       {@code items/bhr_steel_ingot.json} 由 datagen 生成</li>
 *   <li>⑤☑ 修复标签 {@code data/richards-whimsy-mod/tags/item/steel_tool_materials.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_SteelIngot extends Item {

	/** 钢锭本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_STEEL_INGOT;

	public BHR_SteelIngot(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_STEEL_INGOT = ModRegister.registerItem("bhr_steel_ingot", BHR_SteelIngot::new);
	}
}
