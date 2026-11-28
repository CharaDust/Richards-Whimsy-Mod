package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 三种硬币（{@code bhr_copper_coin} / {@code bhr_gold_coin} / {@code bhr_platinum_coin}）
 * —— 传送门底座配方里的货币材料（The Blockheads 的 Copper / Gold / Platinum Coin）。
 *
 * <p>三枚硬币之间是「百进一」的兑换关系，配方写在
 * {@code data/richards-whimsy-mod/bhr_recipe/bhr_portal_base/}：
 * 铜币 ×100 ⇄ 金币 ×1、金币 ×100 ⇄ 铂币 ×1。
 * 本类没有任何行为 —— 兑换全靠配方。
 *
 * <h2>堆叠 99（不是原版 64，也不是 100）</h2>
 * <p>原版的 {@code minecraft:max_stack_size} 组件<b>持久化 codec 上界就是 99</b>：
 * <pre>{@code
 * // DataComponents.java:104
 * MAX_STACK_SIZE = register("max_stack_size",
 *     b -> b.persistent(ExtraCodecs.intRange(1, 99)).networkSynchronized(ByteBufCodecs.VAR_INT));
 * }</pre>
 * 写 100 能过网络同步，<b>存档却会被 validate 拒掉</b>（重进世界物品消失）。
 * 本项目试过用 mixin 放宽这个上界，2026-12 按用户要求<b>撤销</b>了 —— 改核心 codec
 * 的风险大于收益。所以三枚硬币都取 99。
 *
 * <p>「百进一」的兑换因此是<b>故意有损耗</b>的：
 * 铜币 ×100 ⇄ 金币 ×1 的上行要整整 100 枚，下行只给 <b>99</b> 枚（损耗 1 枚）。
 */
public class BHR_Coin extends Item {

	/** 堆叠上限（原版 64；这里取 26.2 组件的持久化上界 99）。 */
	public static final int MAX_STACK_SIZE = 99;

	/** 铜币。 */
	public static final String COPPER_NAME = "bhr_copper_coin";
	/** 金币。 */
	public static final String GOLD_NAME = "bhr_gold_coin";
	/** 铂币。 */
	public static final String PLATINUM_NAME = "bhr_platinum_coin";

	/** 三枚硬币本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_COPPER_COIN;
	public static Item BHR_GOLD_COIN;
	public static Item BHR_PLATINUM_COIN;

	public BHR_Coin(Item.Properties properties) {
		super(properties);
	}

	/** 注册三枚硬币。 */
	public static void OnInit() {
		BHR_COPPER_COIN = ModRegister.registerItem(COPPER_NAME,
				properties -> new BHR_Coin(properties.stacksTo(MAX_STACK_SIZE)));
		BHR_GOLD_COIN = ModRegister.registerItem(GOLD_NAME,
				properties -> new BHR_Coin(properties.stacksTo(MAX_STACK_SIZE)));
		BHR_PLATINUM_COIN = ModRegister.registerItem(PLATINUM_NAME,
				properties -> new BHR_Coin(properties.stacksTo(MAX_STACK_SIZE)));
	}
}
