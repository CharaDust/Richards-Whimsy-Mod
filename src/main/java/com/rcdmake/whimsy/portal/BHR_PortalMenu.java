package com.rcdmake.whimsy.portal;

import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Portal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/**
 * 传送界面（服务端权威的容器菜单）。
 *
 * <h2>它是「无槽位菜单」</h2>
 * <p>这个界面没有任何物品槽，菜单唯一职责是<b>把玩家绑定到某一扇门</b>：
 * <ul>
 *   <li>{@link #stillValid} —— 玩家走远 / 门被拆，界面自动关闭；</li>
 *   <li>接收选择包时用它做「你确实还开着这扇门的界面」的校验（防伪造包）；</li>
 *   <li>提供出发门上下文（维度 / 底座坐标 / 是否临时）算价。</li>
 * </ul>
 *
 * <h2>它绑定的是「门的下半格」，算价用的是「底座坐标」</h2>
 * <p>{@link #access} 绑在门<b>下半格</b>（{@link #stillValid} 用它，临时门也有这一格）；
 * {@link #basePos} 是<b>底座</b>（算价与索引主键用它）。临时门没有底座，
 * 此时 {@code basePos} 只是「下半格再往下一格」的占位值，
 * 真正的语义由 {@code temporary} 标志决定 —— 计费层只看 {@code temporary}，不看底座。
 */
public class BHR_PortalMenu extends AbstractContainerMenu {

	/** 注册路径。 */
	public static final String REGISTRY_NAME = "bhr_portal";

	/** 玩家离门超过这个距离（格）界面就关。 */
	private static final double MAX_DISTANCE_SQR = 36.0;

	/** 已注册的菜单类型（{@link #OnInit()} 里赋值）。 */
	private static MenuType<BHR_PortalMenu> type;

	private final ContainerLevelAccess access;
	private final BlockPos basePos;
	private final boolean temporary;
	private final String selfName;

	/** 服务端构造（开界面时用）。 */
	public BHR_PortalMenu(int containerId, Inventory inventory, ContainerLevelAccess access,
			BlockPos basePos, boolean temporary, String selfName) {
		super(type(), containerId);
		this.access = access;
		this.basePos = basePos.immutable();
		this.temporary = temporary;
		this.selfName = selfName;
	}

	/** 客户端构造（{@code MenuType} 只会传这两个参数）。 */
	public BHR_PortalMenu(int containerId, Inventory inventory) {
		super(type(), containerId);
		this.access = ContainerLevelAccess.NULL;
		this.basePos = BlockPos.ZERO;
		this.temporary = false;
		this.selfName = "";
	}

	/** 注册菜单类型（主类 {@code OnInit} 调用，必须在客户端 {@code MenuScreens.register} 之前）。 */
	public static void OnInit() {
		type = com.rcdmake.whimsy.ModRegister.registerMenuType(REGISTRY_NAME,
				(containerId, inventory) -> new BHR_PortalMenu(containerId, inventory));
	}

	/** 取已注册的类型。 */
	public static MenuType<BHR_PortalMenu> type() {
		if (type == null) {
			throw new IllegalStateException("传送菜单类型未注册");
		}
		return type;
	}

	public BlockPos basePos() {
		return this.basePos;
	}

	public boolean temporary() {
		return this.temporary;
	}

	public String selfName() {
		return this.selfName;
	}

	/** 无槽位菜单：Shift 点击不搬运任何东西。 */
	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}

	/** 玩家还在门旁、门还在 —— 否则界面自动关闭。 */
	@Override
	public boolean stillValid(Player player) {
		return this.access.evaluate((level, pos) -> {
			boolean isPortal = level.getBlockState(pos).is(BHR_Portal.BHR_PORTAL);
			boolean near = player.distanceToSqr(
					pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= MAX_DISTANCE_SQR;
			return isPortal && near;
		}, false);
	}
}
