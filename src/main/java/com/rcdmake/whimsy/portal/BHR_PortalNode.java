package com.rcdmake.whimsy.portal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_PortalTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * 传送网络里的一个节点 —— 即「一套带底座的传送门」。
 *
 * <h2>它记什么、不记什么</h2>
 * <p>记：主键、维度、底座坐标、名称、<b>等级</b>。
 *
 * <h2>为什么等级又被放回来了（2026-12 第二轮）</h2>
 * <p>第一版刻意不存 {@code tier}，理由是「方块状态会变，索引里的副本会过期」。
 * 但界面需要<b>按等级给目标上色</b>，而目标往往在未加载的区块里 —— 为了读一个方块状态去加载
 * 几十个区块是不可接受的。所以等级必须进索引，代价是必须有一条<b>失效钩子</b>：
 * <ul>
 *   <li>写入：放置底座、世界底座自愈、任意一次与底座交互、开界面时，都走
 *       {@link BHR_PortalNetwork#register(ResourceKey, BlockPos, int)} 刷新；</li>
 *   <li>失效：底座升级的唯一路径是 {@code WorkingSurfaceEntity} 升级结算 →
 *       {@code BHR_PortalBase#onLevelChanged}，那里会回写索引。</li>
 * </ul>
 * 只要所有等级变化都经过 {@code onLevelChanged}，索引里的等级就是准的。
 * <b>若将来出现绕过该钩子的升级路径，必须同步补上回写。</b>
 *
 * <h2>坐标语义</h2>
 * <p>{@link #basePos} 是<b>底座</b>那一格，不是门。门永远在 {@code basePos.above()} 与
 * {@code basePos.above(2)}（见 {@code BHR_Portal} 的 {@code HALF} 状态）。
 * 这样「一套门」只需要一个坐标就能定位，和其他需要底座的东西口径一致。
 *
 * <h2>存档</h2>
 * <p>{@link #CODEC} 供 {@link BHR_PortalNetwork} 的 {@code SavedData} 序列化；除 {@code id}/{@code pos}/
 * {@code dimension} 外的字段都带默认值，旧存档缺字段也能读出来。
 */
public record BHR_PortalNode(
		UUID id,
		ResourceKey<Level> dimension,
		BlockPos basePos,
		String name,
		int tier
) {

	/** 名称长度上限（同时用于 GUI 的输入框与命令）。 */
	public static final int MAX_NAME_LENGTH = 24;

	public static final Codec<BHR_PortalNode> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			UUIDUtil.CODEC.fieldOf("id").forGetter(BHR_PortalNode::id),
			ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(BHR_PortalNode::dimension),
			BlockPos.CODEC.fieldOf("pos").forGetter(BHR_PortalNode::basePos),
			Codec.STRING.optionalFieldOf("name", "").forGetter(BHR_PortalNode::name),
			// 旧存档没有 tier：缺省按最低档读出来，不会因为缺字段整个索引读不出来
			Codec.INT.optionalFieldOf("tier", BHR_PortalTier.MIN).forGetter(BHR_PortalNode::tier)
	).apply(instance, BHR_PortalNode::new));

	/** 是否已被玩家命名（未命名的门在列表里显示坐标）。 */
	public boolean hasName() {
		return !this.name.isEmpty();
	}

	/** 换名字（record 不可变，所以返回新实例）。 */
	public BHR_PortalNode withName(String newName) {
		return new BHR_PortalNode(this.id, this.dimension, this.basePos, newName, this.tier);
	}

	/** 换等级（底座升级 / 重新登记时用）。 */
	public BHR_PortalNode withTier(int newTier) {
		return new BHR_PortalNode(this.id, this.dimension, this.basePos, this.name,
				BHR_PortalTier.clamp(newTier));
	}

	/** 规范化名称：去首尾空白 + 截断到 {@link #MAX_NAME_LENGTH}。 */
	public static String normalizeName(String raw) {
		if (raw == null) {
			return "";
		}
		String trimmed = raw.strip();
		return trimmed.length() > MAX_NAME_LENGTH ? trimmed.substring(0, MAX_NAME_LENGTH) : trimmed;
	}

	/** 列表与命令里显示的名字：优先玩家起的名字，否则回退成「维度 坐标」。 */
	public String displayName() {
		if (this.hasName()) {
			return this.name;
		}
		return this.basePos.getX() + ", " + this.basePos.getY() + ", " + this.basePos.getZ();
	}
}
