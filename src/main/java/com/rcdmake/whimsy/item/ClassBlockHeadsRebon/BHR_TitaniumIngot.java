package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 钛锭（{@code bhr_titanium_ingot}）—— 钛制工具的原料。
 *
 * <p>白板材料物品（贴图 {@code textures/item/bhr/titanium_ingot.png} 已就位）。
 * 冶炼来源属于「获取方式」阶段，与配方一起统一处理，本轮不做。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（物品阶段，<b>必须早于钛镐 / 钛剑</b> —— 修复标签引用它）</li>
 *   <li>②☑ 创造栏（材料组）　③☑ 中英语言条目</li>
 *   <li>④☑ 贴图 {@code textures/item/bhr/titanium_ingot.png} + 模型 {@code item/generated}</li>
 *   <li>⑤☑ 修复标签 {@code data/richards-whimsy-mod/tags/item/titanium_tool_materials.json}</li>
 *   <li>配方 / 获取方式：本阶段不做</li>
 * </ul>
 */
public class BHR_TitaniumIngot extends Item {

	/** 钛锭本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_TITANIUM_INGOT;

	public BHR_TitaniumIngot(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_TITANIUM_INGOT = ModRegister.registerItem("bhr_titanium_ingot", BHR_TitaniumIngot::new);
	}
}
