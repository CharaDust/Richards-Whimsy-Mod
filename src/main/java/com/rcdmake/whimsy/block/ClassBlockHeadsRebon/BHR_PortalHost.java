package com.rcdmake.whimsy.block.ClassBlockHeadsRebon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 「门下方那个底座」的契约 —— 传送门本体只认这个接口，不认具体是哪种底座。
 *
 * <p>普通传送门的底座 {@link BHR_PortalBase} 是一台工作面（带方块实体、可合成、可升级），
 * 交易传送门的底座 {@link BHR_TradePortalBase} 完全不是工作面（本轮只有等级与放置/破坏）。
 * 两者长得一样、坏法也一样：<b>门被拆时，底座要跟着处理</b>。把这一个动作抽成接口，
 * 门方块（{@link BHR_Portal}）就不用知道底下站的是哪一种。
 *
 * <p>为什么不做成抽象类：底座那边一个继承 {@code WorkingSurfaceBlock}、一个继承 {@code Block}，
 * 没有共同的父类可插；而门这边只需要「被拆时通知一声」这一个能力，接口刚好够。
 */
public interface BHR_PortalHost {

	/**
	 * 门被拆掉时的回调。
	 *
	 * @param level     服务端世界
	 * @param basePos   底座位置
	 * @param baseState 底座当前状态（调用方已保证它就是这个底座方块）
	 */
	void onPortalBroken(ServerLevel level, BlockPos basePos, BlockState baseState);
}
