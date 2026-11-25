package com.rcdmake.whimsy.component.ClassBlockHeadsRebon;

import com.mojang.serialization.Codec;
import com.rcdmake.whimsy.ModRegister;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 工作面「上次升级消耗」组件（{@code richards-whimsy-mod:surface_upgrade_cost}）。
 *
 * <h2>它解决的问题</h2>
 * <p>工作面在世界上被升级后，打破它应当把<b>这一次升级实际消耗的材料</b>一起吐出来
 * （例如 5 圆石升到 L2 → 掉落 L2 工作面 + 5 圆石）。
 * 这些材料只属于<b>这一块</b>方块，不能写进方块状态（状态里塞不下物品列表），
 * 所以由方块实体保管；玩家用 <b>Ctrl + 中键</b>复制方块时，方块实体会被完整复制，
 * 于是这份记录也跟着物品走（见 {@code WorkingSurfaceBlock#getCloneItemStack}）。
 *
 * <h2>为什么是组件而不是 NBT</h2>
 * <p>26.2 的物品自定义数据统一走数据组件；组件能自动进 tooltip / 指令 / 创造模式复制。
 * 载荷是 {@code List<ItemStack>}（每个材料一件，数量写在 stack 里）。
 */
public final class BHR_SurfaceUpgradeCost {

	/** 组件注册路径。 */
	public static final String PATH = "surface_upgrade_cost";

	/** 组件类型本体（{@link #OnInit()} 里赋值）。 */
	private static DataComponentType<Value> component;

	private BHR_SurfaceUpgradeCost() {
	}

	/** 组件类型；未初始化时为 {@code null}（调用方要兜底）。 */
	public static DataComponentType<Value> component() {
		return component;
	}

	/** 注册组件。由 {@code BHR_WorkBench.OnInit()} 调用（必须早于任何工作面物品被创建）。 */
	public static void OnInit() {
		if (component != null) {
			return;
		}
		component = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, ModRegister.id(PATH),
				DataComponentType.<Value>builder()
						.persistent(Value.CODEC)
						.networkSynchronized(Value.STREAM_CODEC)
						.build());
	}

	/** 读组件；没有则返回空表。 */
	public static List<ItemStack> get(ItemInstance stack) {
		if (component == null || stack == null) {
			return List.of();
		}
		Value value = stack.get(component);
		return value == null ? List.of() : value.stacks();
	}

	/** 写组件；空表等于移除。 */
	public static ItemStack set(ItemStack stack, List<ItemStack> stacks) {
		if (component == null) {
			return stack;
		}
		if (stacks == null || stacks.isEmpty()) {
			stack.remove(component);
			return stack;
		}
		List<ItemStack> copy = new ArrayList<>(stacks.size());
		for (ItemStack entry : stacks) {
			if (entry != null && !entry.isEmpty()) {
				copy.add(entry.copy());
			}
		}
		if (copy.isEmpty()) {
			stack.remove(component);
			return stack;
		}
		stack.set(component, new Value(List.copyOf(copy)));
		return stack;
	}

	/** 组件载荷：一份材料清单（不可变）。 */
	public record Value(List<ItemStack> stacks) {

		/** 持久化：{@code [{"id":...,"count":...}, ...]}。 */
		public static final Codec<Value> CODEC = ItemStack.CODEC.listOf()
				.xmap(list -> new Value(List.copyOf(list)), Value::stacks);

		/** 网络同步：走 NBT（与持久化同一份 codec）。 */
		public static final net.minecraft.network.codec.StreamCodec<
				net.minecraft.network.RegistryFriendlyByteBuf, Value> STREAM_CODEC =
				ByteBufCodecs.fromCodecWithRegistries(CODEC);
	}
}
