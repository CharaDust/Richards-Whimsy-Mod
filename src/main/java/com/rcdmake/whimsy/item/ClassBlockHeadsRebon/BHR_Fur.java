package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.item.Item;

/**
 * 皮毛（{@code bhr_fur}）—— 金床的原料（The Blockheads 的 {@code Fur}，二进制 id 121）。
 *
 * <p>本身没有右键行为、没有组件、没有耐久：它只是一件材料，
 * 用途写在配方数据里（{@code data/richards-whimsy-mod/bhr_recipe/bhr_portal_base/} 的金床配方：
 * 金块 + 皮毛 + 时间水晶）。
 *
 * <p><b>堆叠 64</b>（原版默认）—— 需求里没给特殊堆叠数，所以不调
 * {@code Item.Properties#stacksTo}。注意 26.2 的 {@code MAX_STACK_SIZE} 组件
 * 持久化 codec 是 {@code intRange(1, 99)}（{@code DataComponents.java:104}），
 * 想超过 99 就在存档里存不住，见 {@link BHR_Coin} 的类注释。
 */
public class BHR_Fur extends Item {

	/** 注册名。 */
	public static final String REGISTRY_NAME = "bhr_fur";

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_FUR;

	public BHR_Fur(Item.Properties properties) {
		super(properties);
	}

	/** 注册（物品阶段）。 */
	public static void OnInit() {
		BHR_FUR = ModRegister.registerItem(REGISTRY_NAME, BHR_Fur::new);
	}
}
