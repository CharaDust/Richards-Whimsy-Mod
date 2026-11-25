package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * 金属工具材质（锡 / 青铜 / 钢）。
 *
 * <h2>三套材质的来源</h2>
 * <table border="1">
 *   <tr><th>材质</th><th>照抄原版</th><th>耐久 / 速度 / 伤害加成 / 附魔</th><th>修复标签</th></tr>
 *   <tr><td>{@link #TIN}</td><td>{@code ToolMaterial.COPPER}（铜档）</td><td>190 / 5.0 / +1 / 13</td>
 *       <td>{@code richards-whimsy-mod:tin_tool_materials}（锡锭）</td></tr>
 *   <tr><td>{@link #BRONZE}</td><td>{@code ToolMaterial.COPPER}（铜档）</td><td>190 / 5.0 / +1 / 13</td>
 *       <td>{@code richards-whimsy-mod:bronze_tool_materials}（青铜锭）</td></tr>
 *   <tr><td>{@link #STEEL}</td><td>{@code ToolMaterial.IRON}（铁档）</td>
 *       <td><b>500</b>（铁 250 的两倍）/ 6.0 / +2 / 14</td>
 *       <td>{@code richards-whimsy-mod:steel_tool_materials}（钢锭）</td></tr>
 * </table>
 *
 * <p>不可掉落标签分别沿用铜 / 铁的（{@code INCORRECT_FOR_COPPER_TOOL} / {@code INCORRECT_FOR_IRON_TOOL}），
 * 即采掘等级与对应原版材质完全一致；只有耐久（钢）与修复标签是自定义的。
 *
 * <h2>为什么单独建一份材质类</h2>
 * <p>26.2 的 {@code ToolMaterial} 是 record（不是注册表条目），可以直接 {@code new}；
 * 它把「耐久 / 速度 / 伤害加成 / 附魔 / 修复标签」打包在一起，被
 * {@code Item.Properties#pickaxe/axe/hoe/shovel/sword} 消费。
 * 想「数值同原版、修复用自家锭」，只能给一份自己的 record ——
 * 直接复用 {@code COPPER} / {@code IRON} 会连修复材料一起抄成铜锭 / 铁锭。
 *
 * <p>⚠️ 与 {@link BHR_FlintToolMaterial} 同一个前提：材质里的修复标签会在注册物品时被
 * {@code acquireBootstrapRegistrationLookup(...).getOrThrow(tag)} 解析，
 * 所以这三个 tag 文件必须存在，且条目对应的锭**必须已经注册**（顺序见主类物品区）。
 */
public final class BHR_MetalToolMaterials {

	/** 锡工具修复标签路径（{@code data/richards-whimsy-mod/tags/item/<path>.json}）。 */
	public static final String TIN_REPAIR_TAG_PATH = "tin_tool_materials";

	/** 青铜工具修复标签路径。 */
	public static final String BRONZE_REPAIR_TAG_PATH = "bronze_tool_materials";

	/** 钢工具修复标签路径。 */
	public static final String STEEL_REPAIR_TAG_PATH = "steel_tool_materials";

	/** 钛工具修复标签路径。 */
	public static final String TITANIUM_REPAIR_TAG_PATH = "titanium_tool_materials";

	/** 锡：用锡锭修。 */
	public static final TagKey<Item> TIN_TOOL_MATERIALS =
			TagKey.create(Registries.ITEM, ModRegister.id(TIN_REPAIR_TAG_PATH));

	/** 青铜：用青铜锭修。 */
	public static final TagKey<Item> BRONZE_TOOL_MATERIALS =
			TagKey.create(Registries.ITEM, ModRegister.id(BRONZE_REPAIR_TAG_PATH));

	/** 钢：用钢锭修。 */
	public static final TagKey<Item> STEEL_TOOL_MATERIALS =
			TagKey.create(Registries.ITEM, ModRegister.id(STEEL_REPAIR_TAG_PATH));

	/** 钛：用钛锭修。 */
	public static final TagKey<Item> TITANIUM_TOOL_MATERIALS =
			TagKey.create(Registries.ITEM, ModRegister.id(TITANIUM_REPAIR_TAG_PATH));

	/** 锡工具材质：数值照抄铜档，修理用锡锭。 */
	public static final ToolMaterial TIN = new ToolMaterial(
			BlockTags.INCORRECT_FOR_COPPER_TOOL,
			190,     // 耐久（铜档 190）
			5.0F,    // 挖掘速度（铜档 5.0）
			1.0F,    // 攻击伤害加成（铜档 +1）
			13,      // 附魔能力（铜档 13）
			TIN_TOOL_MATERIALS);

	/** 青铜工具材质：数值照抄铜档，修理用青铜锭。 */
	public static final ToolMaterial BRONZE = new ToolMaterial(
			BlockTags.INCORRECT_FOR_COPPER_TOOL,
			190,
			5.0F,
			1.0F,
			13,
			BRONZE_TOOL_MATERIALS);

	/**
	 * 钢工具材质：除了耐久，其余照抄铁档；耐久 = 铁镐 250 的 2 倍 = 500。
	 *
	 * <p>「铁镐的 2 倍」按 {@code ToolMaterial.IRON.durability()}（250）计算，
	 * 不是按铁工具的任意单件再乘 —— 26.2 里工具耐久由材质统一给，铁档就是 250。
	 */
	public static final ToolMaterial STEEL = new ToolMaterial(
			BlockTags.INCORRECT_FOR_IRON_TOOL,
			500,     // 耐久（铁档 250 × 2）
			6.0F,    // 挖掘速度（铁档 6.0）
			2.0F,    // 攻击伤害加成（铁档 +2）
			14,      // 附魔能力（铁档 14）
			STEEL_TOOL_MATERIALS);

	/**
	 * 愚人金工具材质：挖掘速度 / 附魔照抄金档，挖掘等级照抄铁档，耐久 200。
	 *
	 * <ul>
	 *   <li>不可掉落标签 {@code INCORRECT_FOR_IRON_TOOL}（＝挖掘等级同铁，能挖钻石矿）；</li>
	 *   <li>耐久 <b>200</b>（金档只有 32，铁档 250 —— 这是自定义值）；</li>
	 *   <li>挖掘速度 <b>12.0</b>（金档）、攻击伤害加成 <b>0.0</b>（金档）、附魔能力 <b>22</b>（金档）；</li>
	 *   <li>修理材料用<b>金锭</b>：直接复用原版 {@code #minecraft:gold_tool_materials}（内容只有金锭）。</li>
	 * </ul>
	 */
	public static final ToolMaterial GOLDEN_ALLOY = new ToolMaterial(
			BlockTags.INCORRECT_FOR_IRON_TOOL,
			200,     // 耐久（自定义：金 32 / 铁 250 之间）
			12.0F,   // 挖掘速度（金档 12.0）
			0.0F,    // 攻击伤害加成（金档 0.0）
			22,      // 附魔能力（金档 22）
			ItemTags.GOLD_TOOL_MATERIALS);

	/** 钛工具材质：全部照抄钻石档（耐久 1561 / 速度 8.0 / +3 / 附魔 10），修理用钛锭。 */
	public static final ToolMaterial TITANIUM = new ToolMaterial(
			BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
			1561,    // 耐久（钻石档 1561）
			8.0F,    // 挖掘速度（钻石档 8.0）
			3.0F,    // 攻击伤害加成（钻石档 +3）
			10,      // 附魔能力（钻石档 10）
			TITANIUM_TOOL_MATERIALS);

	private BHR_MetalToolMaterials() {
	}
}
