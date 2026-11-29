package com.rcdmake.whimsy.misc.ClassBlockHeadsRebon;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * 传送门等级（{@code 1~6}）—— 底座与传送门<b>共用同一套档位</b>。
 *
 * <h2>六个档位</h2>
 * <table border="1">
 *   <caption>等级对照</caption>
 *   <tr><th>值</th><th>中文</th><th>英文</th><th>宝石</th></tr>
 *   <tr><td>1</td><td>初始</td><td>Initial</td><td>—（不消耗宝石）</td></tr>
 *   <tr><td>2</td><td>紫锂辉</td><td>Amethyst</td><td>bhr_gem_amethyst</td></tr>
 *   <tr><td>3</td><td>蓝宝石</td><td>Sapphire</td><td>bhr_gem_sapphire</td></tr>
 *   <tr><td>4</td><td>祖母绿</td><td>Emerald</td><td>minecraft:emerald</td></tr>
 *   <tr><td>5</td><td>红刚玉</td><td>Ruby</td><td>bhr_gem_ruby</td></tr>
 *   <tr><td>6</td><td>宝石钻石</td><td>Gem Diamond</td><td>bhr_gem_diamond</td></tr>
 * </table>
 *
 * <h2>为什么等级落在「方块状态」上</h2>
 * <p>与工作面同理：等级同时决定<b>模型变体</b>（{@code blockstates/} 按状态查表）与
 * <b>掉落的物品组件</b>，两件事都发生在「引擎按状态查表」的路径上，所以不能放方块实体。
 * 底座复用 {@code WorkingSurfaceBlock.LEVEL}（1~29，{@link #MAX} 由
 * {@code WorkingSurfaceSpec#levelMax()} 夹取），传送门则用自己的
 * {@code tier}（1~6）—— 两者用 {@link #clamp(int)} 对齐。
 *
 * <h2>命名</h2>
 * <p>语言键 {@code bhr.portal.tier.1 ~ 6}。物品名走
 * {@code item.richards-whimsy-mod.bhr_portal_base}（{@code %s} = 等级名），
 * 于是玩家在物品栏里看到的是「紫锂辉传送门底座」而不是「传送门底座」。
 */
public final class BHR_PortalTier {

	/** 最低等级（初始）。 */
	public static final int MIN = 1;

	/** 最高等级（宝石钻石）。 */
	public static final int MAX = 6;

	/** 档位数量。 */
	public static final int COUNT = MAX - MIN + 1;

	private BHR_PortalTier() {
	}

	/** 把任意整数夹进 1~6。 */
	public static int clamp(int tier) {
		return Mth.clamp(tier, MIN, MAX);
	}

	/** 等级名的语言键（{@code bhr.portal.tier.N}）。 */
	public static String nameKey(int tier) {
		return "bhr.portal.tier." + clamp(tier);
	}

	/** 等级名的可翻译文本（给物品名 / 界面标题当参数用）。 */
	public static Component name(int tier) {
		return Component.translatable(nameKey(tier));
	}

	/** 对应的贴图 / 模型编号后缀（{@code 1~6}）。 */
	public static int suffix(int tier) {
		return clamp(tier);
	}

	/**
	 * 等级对应的文字颜色 —— 传送界面里目标门名字的底色。
	 *
	 * <p>配色与宝石一致（见 {@code BHR_GemBlessing}）：初始档是白色，其余五档对应五颗宝石。
	 * 用户给的是十六进制，正好等于原版 {@link ChatFormatting} 的常量：
	 * {@code #ff55ff = LIGHT_PURPLE}、{@code #5555ff = BLUE}、{@code #55ff55 = GREEN}、
	 * {@code #ff5555 = RED}、{@code #55ffff = AQUA}。
	 *
	 * @param tier 等级（会被夹到 1~6；越界值按最高档上色，不抛异常）
	 */
	public static ChatFormatting color(int tier) {
		return switch (clamp(tier)) {
			case 2 -> ChatFormatting.LIGHT_PURPLE;   // #ff55ff 紫锂辉
			case 3 -> ChatFormatting.BLUE;           // #5555ff 蓝宝石
			case 4 -> ChatFormatting.GREEN;          // #55ff55 祖母绿
			case 5 -> ChatFormatting.RED;            // #ff5555 红刚玉
			case 6 -> ChatFormatting.AQUA;           // #55ffff 宝石钻石
			default -> ChatFormatting.WHITE;         // 1 = 初始/基础
		};
	}
}
