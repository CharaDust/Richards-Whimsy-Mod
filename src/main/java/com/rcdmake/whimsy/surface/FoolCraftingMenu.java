package com.rcdmake.whimsy.surface;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 愚者模式专用「工作台」菜单 —— 只有<b>玩家背包 27 + 快捷栏 9</b>，没有合成格与结果格。
 *
 * <h2>为什么需要它</h2>
 * <p>愚者模式玩家不能使用原版工作台（用户要求）。原版 {@code CraftingMenu} 自带 3×3 合成格 +
 * 结果格，禁用它们要逐个拦截点击 / 拖拽，容易漏。这里直接换成一个「只有背包」的容器：
 * <ul>
 *   <li>没有合成格 → 玩家无处放材料，自然无法合成；</li>
 *   <li>Shift + 点击只能在背包（9~35）与快捷栏（0~8）之间移动；</li>
 *   <li>界面底图用 {@code crafting_table_glich.png}，槽位坐标与工作台 GUI 完全一致，
 *       外观上只是把九宫格遮住。</li>
 * </ul>
 *
 * <p>打开入口在 {@code BHR_FoolCraftingTable}（服务端 UseBlockCallback）。
 * 标题由调用方传入，带 {@code OBFUSCATED} 样式（用户要求「§k 前缀」）。
 */
public class FoolCraftingMenu extends AbstractContainerMenu {

	/** 主背包第一行 y（与原版工作台 GUI 一致）。 */
	public static final int INVENTORY_TOP = 84;

	/** 快捷栏 y（与原版工作台 GUI 一致）。 */
	public static final int HOTBAR_TOP = 142;

	/** 菜单类型（{@code OnInit()} 里注册）。 */
	private static MenuType<FoolCraftingMenu> type;

	public FoolCraftingMenu(int containerId, Inventory inventory) {
		super(type, containerId);
		// 主背包 27 格
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9,
						8 + col * 18, INVENTORY_TOP + row * 18));
			}
		}
		// 快捷栏 9 格
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_TOP));
		}
	}

	/** 注册菜单类型。由主类在客户端/服务端共同入口调用。 */
	public static void OnInit() {
		if (type == null) {
			type = ModRegister.registerMenuType("bhr_fool_crafting", FoolCraftingMenu::new);
		}
	}

	/** 菜单类型（客户端注册 Screen 时要用）。 */
	public static MenuType<FoolCraftingMenu> type() {
		return type;
	}

	/**
	 * Shift + 点击：只在背包与快捷栏之间搬，绝不往合成格（本菜单没有）以外的地方走。
	 *
	 * <p>槽位下标：0~26 = 主背包，27~35 = 快捷栏。
	 */
	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();
		if (index < 27) {
			if (!this.moveItemStackTo(stack, 27, 36, false)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, 0, 27, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return original;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}
}
