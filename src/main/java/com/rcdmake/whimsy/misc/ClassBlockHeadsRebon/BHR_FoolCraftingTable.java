package com.rcdmake.whimsy.misc.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.surface.FoolCraftingMenu;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/**
 * 愚者模式的「原版工作台封锁」。
 *
 * <p>愚者模式玩家右键原版工作台时：
 * <ul>
 *   <li>不打开原版 {@code CraftingMenu}，改开 {@link FoolCraftingMenu}（只有背包，没有合成格）；</li>
 *   <li>界面底图换成 {@code textures/gui/container/crafting_table_glich.png}（槽位坐标与工作台一致，
 *       九宫格被遮住）；</li>
 *   <li>标题带 {@link ChatFormatting#OBFUSCATED}（即 §k）样式。</li>
 * </ul>
 *
 * <p>用 Fabric 的 {@link UseBlockCallback} 而不是 Mixin：这是「右键方块」的公开入口，
 * 取消后原版 {@code CraftingTableBlock#useWithoutItem} 根本不会跑，且不需要碰字节码。
 * 回调在服务端处理（客户端只 PASS，等服务器发 open-screen 包），因此单机 / 多人一致。
 */
public final class BHR_FoolCraftingTable {

	private BHR_FoolCraftingTable() {
	}

	/** 注册回调。由主类在公共初始化里调用一次。 */
	public static void OnInit() {
		FoolCraftingMenu.OnInit();
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (level.isClientSide() || hand != InteractionHand.MAIN_HAND) {
				return InteractionResult.PASS;
			}
			if (!(player instanceof ServerPlayer serverPlayer)
					|| serverPlayer.gameMode() != GameType.BHR_FOOL_MODE) {
				return InteractionResult.PASS;
			}
			if (!level.getBlockState(hitResult.getBlockPos()).is(Blocks.CRAFTING_TABLE)) {
				return InteractionResult.PASS;
			}
			serverPlayer.openMenu(new SimpleMenuProvider(
					(containerId, inventory, ignored) -> new FoolCraftingMenu(containerId, inventory),
					Component.translatable("container.crafting").withStyle(ChatFormatting.OBFUSCATED)));
			return InteractionResult.SUCCESS;
		});
	}
}
