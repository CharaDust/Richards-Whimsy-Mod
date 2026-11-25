package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * 燧石工具材质（{@code richards-whimsy-mod:flint_tool_materials} 为修复标签）。
 *
 * <h2>规格</h2>
 * <p><b>数值逐项照抄原版木制工具</b>（26.2 的 {@link ToolMaterial#WOOD}，已对 jar 核过）：
 * <pre>
 *   不可掉落标签  BlockTags.INCORRECT_FOR_WOODEN_TOOL   ← 木质工具的采掘等级（砍不动铁矿石）
 *   耐久          59
 *   挖掘速度      2.0
 *   攻击伤害加成  0.0
 *   附魔能力      15
 * </pre>
 * <p>唯一与 {@code ToolMaterial.WOOD} 不同的是 {@code repairItems}：燧石工具用<b>燧石</b>修，
 * 而不是木板（见 {@code data/richards-whimsy-mod/tags/item/flint_tool_materials.json}）。
 *
 * <h2>为什么单独建材质，而不是直接用 {@code ToolMaterial.WOOD}</h2>
 * <p>26.2 的 {@code ToolMaterial} 是 <b>record</b>（不是注册表条目），可以直接 {@code new}；
 * 它的 {@code repairItems} 会在 {@code Item.Properties#pickaxe/axe/hoe/shovel} 与
 * {@code Properties#spear} 里被 {@code repairable(tag)} 消费掉。
 * 想「数值同木、修理用燧石」，就只能给一份自己的 record ——
 * 直接复用 {@code WOOD} 会连修复材料一起抄成木板。
 *
 * <h2>⚠️ 已知差异（明确接受）</h2>
 * <p>{@code Item.Properties#spear} 内部用 {@code material == ToolMaterial.WOOD} 决定音效：
 * 是 WOOD 才用 {@code SPEAR_WOOD_USE/HIT/ATTACK}，否则用金属那套。
 * 本材质不是 WOOD，所以燧石矛<b>用的是金属长矛音效</b>；
 * 要改成木质音效就得把这一层从原版方法里拆出来（写 Mixin），当前不值得。
 *
 * <h2>为什么材质类不是物品类</h2>
 * <p>它没有注册名、不进物品栏、不是 {@code Item}，只是五件工具的共享常量；
 * 按「同一条规则只有一份实现」，五件工具都从这里取 {@link #FLINT}。
 */
public final class BHR_FlintToolMaterial {

	/** 修复标签路径（{@code data/richards-whimsy-mod/tags/item/<path>.json}）。 */
	public static final String REPAIR_TAG_PATH = "flint_tool_materials";

	/**
	 * 修复材料标签：燧石工具坏了用 {@code minecraft:flint} 修。
	 *
	 * <p>⚠️ 原版在注册物品时就会把材质里的修复标签解析成 HolderSet
	 * （{@code BuiltInRegistries.acquireBootstrapRegistrationLookup}），
	 * 所以这份 tag 文件必须存在且语法正确，否则启动即抛异常。
	 */
	public static final TagKey<Item> FLINT_TOOL_MATERIALS =
			TagKey.create(Registries.ITEM, ModRegister.id(REPAIR_TAG_PATH));

	/** 燧石工具材质：数值全同木制，修理用燧石。 */
	public static final ToolMaterial FLINT = new ToolMaterial(
			BlockTags.INCORRECT_FOR_WOODEN_TOOL,
			59,      // 耐久（木制 59）
			2.0F,    // 挖掘速度（木制 2.0）
			0.0F,    // 攻击伤害加成（木制 0.0）
			15,      // 附魔能力（木制 15）
			FLINT_TOOL_MATERIALS);

	private BHR_FlintToolMaterial() {
	}
}
