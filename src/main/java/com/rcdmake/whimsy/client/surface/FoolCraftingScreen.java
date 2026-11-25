package com.rcdmake.whimsy.client.surface;

import com.rcdmake.whimsy.ModRegister;
import com.rcdmake.whimsy.surface.FoolCraftingMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * 愚者模式的「工作台」界面 —— 底图是 {@code crafting_table_glich.png}。
 *
 * <p>底图与物品栏坐标和原版工作台完全一致，只是九宫格被遮住；
 * 菜单 {@link FoolCraftingMenu} 里本来就没有合成格，所以画面上那块区域只是背景。
 * 标题由 {@code BHR_FoolCraftingTable} 传入（带 §k / OBFUSCATED 样式）。
 */
public class FoolCraftingScreen extends AbstractContainerScreen<FoolCraftingMenu> {

	/** 底图（176×166，槽位坐标与原版工作台一致）。 */
	private static final Identifier TEXTURE =
			ModRegister.id("textures/gui/container/crafting_table_glich.png");

	public FoolCraftingScreen(FoolCraftingMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 166);
		// 与原版 CraftingScreen 相同的标题 / 背包文字坐标
		this.titleLabelX = 28;
		this.titleLabelY = 6;
		this.inventoryLabelX = 8;
		this.inventoryLabelY = 72;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int xo = (this.width - this.imageWidth) / 2;
		int yo = (this.height - this.imageHeight) / 2;
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, xo, yo,
				0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
	}
}
