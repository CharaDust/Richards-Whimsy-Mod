package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_GemBlessing;
import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_GemBlessing.Gem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * 宝石祝福晶体（{@code bhr_gem_<宝石>_blessing_crystal}）—— 五种，一种宝石一颗。
 *
 * <h2>唯一的用途：在铁砧里给装备附加对应祝福</h2>
 * <p>铁砧两个输入槽：左槽放<b>装备</b>（工具 / 盔甲 / 任何有耐久的物品），右槽放一颗晶体，
 * 结果槽给出「组件与左槽完全一致、另外带上该宝石祝福」的同一件物品，
 * 并且把物品的铁砧惩罚（{@code minecraft:repair_cost}）+1。
 * 装配逻辑在 {@code mixin/ClassBlockHeadsRebon/BHR_GemBlessingAnvilMixin}，
 * 祝福本身的等级计算在 {@link BHR_GemBlessing} / {@code BHR_GemBlessingBonus}。
 *
 * <h2>为什么是五个物品而不是「一个物品 + 宝石组件」</h2>
 * <ul>
 *   <li>美术是五张独立的贴图（{@code item/bhr/gem_<宝石>_blessing_crystal.png}），
 *       五个 registry id 让 {@code models/item/*.json} 与贴图一一对应，不需要
 *       {@code minecraft:select} 那套组件驱动模型；</li>
 *   <li>铁砧里「右槽是什么晶体」直接由物品类型判定，不需要读组件、也不会出现
 *       「晶体组件被指令改坏」这种状态；</li>
 *   <li>与既有的五块宝石方块（{@code bhr_gem_*}）命名、贴图目录完全同构。</li>
 * </ul>
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（物品阶段，紧挨宝石方块之后）　②☑ 创造栏 {@code BHR_CreativeTabs}</li>
 *   <li>③☑ 中英 {@code BHR_LangEntries}　④☑ 贴图 {@code textures/item/bhr/gem_<宝石>_blessing_crystal.png}
 *       + 模型 {@code models/item/<id>.json}（{@code item/generated} + layer0）；
 *       {@code items/<id>.json} 由 datagen 生成</li>
 * </ul>
 */
public class BHR_GemBlessingCrystal extends Item {

	/** 注册名统一格式：{@code bhr_gem_<宝石>_blessing_crystal}。 */
	public static final String NAME_PREFIX = "bhr_gem_";
	public static final String NAME_SUFFIX = "_blessing_crystal";

	/** 描述栏第一行：这颗晶体把哪些附魔的等级抬高多少（{@code %s} = +1 / +2）。 */
	public static final String TOOLTIP_BONUS_KEY = "tooltip.richards-whimsy-mod.gem_blessing_crystal.bonus";

	/** 描述栏第二行的附魔名之间的分隔符（中文「、」/ 英文「, 」）。 */
	public static final String TOOLTIP_SEPARATOR_KEY = "tooltip.richards-whimsy-mod.gem_blessing_crystal.separator";

	/** 宝石 → 物品实例（在 {@link #OnInit()} 里填满；用于 `指令 / 创造栏 / 铁砧判定`）。 */
	private static final Map<Gem, Item> BY_GEM = Collections.synchronizedMap(new EnumMap<>(Gem.class));

	/** 本物品代表的宝石祝福。 */
	private final Gem gem;

	public BHR_GemBlessingCrystal(Item.Properties properties, Gem gem) {
		super(properties);
		this.gem = gem;
	}

	/** 本晶体给出的祝福。 */
	public Gem gem() {
		return this.gem;
	}

	/**
	 * 描述栏：说清这颗晶体把<b>哪几条附魔</b>的等级抬高多少。
	 *
	 * <p>两行 ——
	 * <ol>
	 *   <li>「以下附魔视为等级 +1/+2」（{@link #TOOLTIP_BONUS_KEY}，{@code %s} = 增量）；</li>
	 *   <li>附魔名，用 {@link #TOOLTIP_SEPARATOR_KEY} 连接（中文「、」，英文「, 」）。</li>
	 * </ol>
	 *
	 * <h2>附魔名从哪来</h2>
	 * <p>26.2 的附魔是<b>数据包驱动的动态注册表</b>，名字不能写死在 lang 里（数据包可以改写它）。
	 * 所以这里向 {@link Item.TooltipContext#registries()} 要一份附魔注册表，
	 * 用 {@link Enchantment} 这个 record 的 {@code description()} 取<b>已本地化</b>的名字 ——
	 * 玩家装了什么语言包，这里就显示哪国文字。
	 * <p>三种「拿不到」的情形一律<b>安静降级</b>（不显示这两行，也不报错）：
	 * 注册表不可用（{@code registries() == null}）、附魔条目不存在（数据包删了某条附魔）、
	 * 一条都解析不出来。宁可少两行，也不能让悬浮提示抛异常。
	 *
	 * <h2>为什么可以接受 {@code appendHoverText} 的 @Deprecated</h2>
	 * <p>26.2 把这个钩子标成了过时（官方方向是「描述行由组件提供」，本项目自己的
	 * {@code BHR_GemBlessing} 就是那么做的），但 {@code ItemStack#getTooltipLines} 里
	 * <b>仍然会调用它</b>（{@code ItemStack.java:868}，排在所有组件行之前）。
	 * 晶体没有专属组件 —— 这两行只取决于物品类型，不取决于任何物品数据 ——
	 * 为一个静态描述去注册一个常量载荷的组件并不划算，所以这里继续用过时但仍在生效的钩子。
	 */
	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, display, tooltip, flag);

		HolderLookup.Provider registries = context.registries();
		if (registries == null) {
			return;
		}
		HolderLookup.RegistryLookup<Enchantment> lookup = registries.lookup(Registries.ENCHANTMENT).orElse(null);
		if (lookup == null) {
			return;
		}

		MutableComponent names = Component.empty();
		boolean first = true;
		for (ResourceKey<Enchantment> key : this.gem.enchantments()) {
			Optional<Holder.Reference<Enchantment>> holder = lookup.get(key);
			if (holder.isEmpty()) {
				continue;
			}
			if (!first) {
				names.append(Component.translatable(TOOLTIP_SEPARATOR_KEY));
			}
			names.append(holder.get().value().description());
			first = false;
		}
		if (first) {
			return;
		}

		tooltip.accept(Component.translatable(TOOLTIP_BONUS_KEY, this.gem.bonus())
				.withStyle(ChatFormatting.GRAY));
		tooltip.accept(names.withStyle(ChatFormatting.DARK_GRAY));
	}

	/** 某种宝石对应的晶体物品；未注册时返回 {@code null}。 */
	public static Item of(Gem gem) {
		return BY_GEM.get(gem);
	}

	/** 物品堆是不是某颗晶体；是则返回它的宝石，否则 {@code null}。 */
	public static Gem gemOf(ItemStack stack) {
		return stack.getItem() instanceof BHR_GemBlessingCrystal crystal ? crystal.gem : null;
	}

	/**
	 * 这件物品能不能被附加祝福。
	 *
	 * <p>判据是「有耐久」：{@code minecraft:max_damage} 组件存在即视为工具 / 盔甲 / 可损耗装备
	 * （剑斧镐铲锄、弓弩三叉戟、盾、鞘翅、钓鱼竿、打火石…都在内），
	 * 石块 / 苹果这种没有耐久的堆叠物品则被挡住 —— 否则「祝福泥土」也能成立，没有意义。
	 */
	public static boolean canBless(ItemStack stack) {
		return !stack.isEmpty() && stack.has(DataComponents.MAX_DAMAGE);
	}

	/** 注册五颗晶体。由主类 {@code OnInit()} 调用（必须晚于 {@link BHR_GemBlessing#OnInit()}）。 */
	public static void OnInit() {
		for (Gem gem : Gem.ALL) {
			Item crystal = ModRegister.registerItem(itemName(gem),
					properties -> new BHR_GemBlessingCrystal(properties, gem));
			BY_GEM.put(gem, crystal);
		}
	}

	/** 某颗晶体的注册名。 */
	public static String itemName(Gem gem) {
		return NAME_PREFIX + gem.langPath() + NAME_SUFFIX;
	}
}
