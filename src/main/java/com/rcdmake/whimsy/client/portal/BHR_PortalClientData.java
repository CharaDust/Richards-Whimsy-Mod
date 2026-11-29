package com.rcdmake.whimsy.client.portal;

import com.rcdmake.whimsy.portal.BHR_PortalPayloads;

import java.util.List;

/**
 * 客户端侧的「最新目标列表」缓存。
 *
 * <h2>为什么要一个静态缓存</h2>
 * <p>服务端的时序是「先 openMenu，再发 ListPayload」。客户端是收到菜单同步才创建
 * {@code BHR_PortalScreen} 的，包可能<b>晚于</b>界面创建到达。
 * 所以列表不能塞进界面构造器，只能放一份全局缓存 + 一个版本号：
 * 界面每帧比对版本号，变了就重建行。
 *
 * <p>这也是本工程 {@code VanillaRecipeIndex} 用的同一套思路（服务端推、客户端存、界面读）。
 */
public final class BHR_PortalClientData {

	private static volatile BHR_PortalPayloads.ListPayload latest =
			new BHR_PortalPayloads.ListPayload("", false, List.of());

	private static volatile int revision;

	private BHR_PortalClientData() {
	}

	/** 收到服务端的列表包。 */
	public static void accept(BHR_PortalPayloads.ListPayload payload) {
		latest = payload;
		revision++;
	}

	public static BHR_PortalPayloads.ListPayload latest() {
		return latest;
	}

	/** 版本号（界面用它决定要不要重建行）。 */
	public static int revision() {
		return revision;
	}
}
