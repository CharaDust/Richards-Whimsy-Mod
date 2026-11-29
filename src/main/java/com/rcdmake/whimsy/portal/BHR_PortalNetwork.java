package com.rcdmake.whimsy.portal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rcdmake.whimsy.ModRegister;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_PortalTier;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 全服传送门索引（{@code SavedData}）。
 *
 * <h2>为什么要有索引</h2>
 * <p>传送界面的目标列表必须能列出<b>当前没有加载的区块</b>里的门 —— 遍历方块实体做不到这件事。
 * 所以维护一份存档级的索引：登记发生在放置/自愈，注销发生在拆除，查询时直接读表。
 * 代价是索引会陈旧（区块没加载时被拆掉的门还会留在表里），这由传送前的方块校验兜底
 * （校验失败顺手 {@link #unregister} 清掉）。
 *
 * <h2>为什么挂在 {@code MinecraftServer} 上</h2>
 * <p>26.2 的 {@code MinecraftServer.getDataStorage()} 返回<b>全服共用</b>的
 * {@code SavedDataStorage}（不是每个维度各一份）。挂在它上面，主世界 / 下界 / 末地 / 模组维度
 * 看到的是同一张表 —— 这正是跨维度传送需要的前提。
 * <p>⚠️ 若改挂在某个 {@code ServerLevel#getDataStorage()} 上，会出现「在下界看不到主世界的门」。
 *
 * <h2>26.2 的 {@code SavedData} 形态（已对 26.2 的 minecraft-common.jar 与 Waystones 26.2 实现核验）</h2>
 * <ul>
 *   <li>{@code net.minecraft.world.level.saveddata.SavedData} 只是一个带 {@code dirty} 标志的普通类，
 *       <b>没有</b> {@code save}/{@code load} 抽象方法 —— 序列化完全由 {@link SavedDataType} 里的
 *       {@link Codec} 驱动；</li>
 *   <li>{@code SavedDataType(Identifier, Supplier, Codec, DataFixTypes)}；</li>
 *   <li>入口是 {@code MinecraftServer#getDataStorage().computeIfAbsent(SavedDataType)}。</li>
 * </ul>
 * 因此本类是可变的（内部 {@code Map}），改完调 {@link #setDirty()}。
 *
 * <h2>不进索引的东西</h2>
 * <ul>
 *   <li><b>临时门</b>（时间水晶开的、120 秒自灭、无底座）—— 它是「出发站」不是「终点站」，
 *       由 {@link #destinationsFrom} 天然排除（索引里压根没有它）；</li>
 *   <li><b>交易传送门</b>（{@code bhr_trade_portal_base}）—— 那是另一套玩法，不进传送网络。</li>
 * </ul>
 */
public class BHR_PortalNetwork extends SavedData {

	/** 存档文件名（省略命名空间）。 */
	public static final String REGISTRY_NAME = "portal_network";

	public static final Codec<BHR_PortalNetwork> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			BHR_PortalNode.CODEC.listOf().optionalFieldOf("portals", List.of())
					.forGetter(network -> List.copyOf(network.byId.values()))
	).apply(instance, BHR_PortalNetwork::new));

	/**
	 * 存档类型。
	 *
	 * <p>{@code DataFixTypes.LEVEL}：本模组没有自己的 DataFixer 条目，借用「世界级数据」这一档。
	 * 原版 fixer 只按原版字段名（{@code Player} / {@code DataVersion} 等）工作，
	 * 不会碰我们自定义的 {@code portals} 列表。
	 */
	public static final SavedDataType<BHR_PortalNetwork> TYPE = new SavedDataType<>(
			ModRegister.id(REGISTRY_NAME),
			BHR_PortalNetwork::new,
			CODEC,
			DataFixTypes.LEVEL);

	/** 主键 → 节点（{@link LinkedHashMap}：列表顺序 = 登记顺序，界面上稳定不跳）。 */
	private final Map<UUID, BHR_PortalNode> byId = new LinkedHashMap<>();

	/** 反序列化用（空表）。 */
	public BHR_PortalNetwork() {
	}

	/** 反序列化用（有内容）。 */
	private BHR_PortalNetwork(List<BHR_PortalNode> nodes) {
		for (BHR_PortalNode node : nodes) {
			this.byId.put(node.id(), node);
		}
	}

	/** 取全服索引（不存在则新建并挂在存档上）。 */
	public static BHR_PortalNetwork get(MinecraftServer server) {
		// computeIfAbsent 的泛型形态随版本变过，这里显式经 SavedData 中转再强转，两种签名都成立。
		SavedData data = server.getDataStorage().computeIfAbsent(TYPE);
		return (BHR_PortalNetwork) data;
	}

	// ── 登记 / 注销 ──

	/**
	 * 登记一个底座（<b>upsert</b>）。
	 *
	 * <p>语义有三条：
	 * <ol>
	 *   <li><b>同位置已存在就复用原 UUID</b> —— 这是「世界初始底座自愈」的关键：
	 *       门被拆后重建必须保留玩家起的名字，所以不能每次新建；</li>
	 *   <li><b>顺手刷新等级</b> —— 索引里存着 {@code tier}（界面要按等级上色），
	 *       而目标的区块可能没加载、读不到方块状态，所以等级必须随登记一起更新；</li>
	 *   <li>找不到才新建。</li>
	 * </ol>
	 *
	 * @param tier 该底座当前的等级（{@code 1~6}，会被 {@code BHR_PortalTier#clamp} 夹取）
	 * @return 该位置对应的节点（新建的，或已存在的）
	 */
	public BHR_PortalNode register(ResourceKey<Level> dimension, BlockPos basePos, int tier) {
		BlockPos immutable = basePos.immutable();
		int clampedTier = BHR_PortalTier.clamp(tier);
		for (BHR_PortalNode existing : this.byId.values()) {
			if (existing.dimension().equals(dimension) && existing.basePos().equals(immutable)) {
				if (existing.tier() == clampedTier) {
					return existing;
				}
				BHR_PortalNode updated = existing.withTier(clampedTier);
				this.byId.put(updated.id(), updated);
				this.setDirty();
				return updated;
			}
		}
		BHR_PortalNode node = new BHR_PortalNode(
				UUID.randomUUID(), dimension, immutable, "", clampedTier);
		this.byId.put(node.id(), node);
		this.setDirty();
		return node;
	}

	/** 按坐标注销（拆底座 / 拆门时调用；不存在则什么都不做）。 */
	public void unregister(ResourceKey<Level> dimension, BlockPos basePos) {
		boolean removed = this.byId.values().removeIf(
				node -> node.dimension().equals(dimension) && node.basePos().equals(basePos));
		if (removed) {
			this.setDirty();
		}
	}

	// ── 查询 ──

	public Optional<BHR_PortalNode> find(UUID id) {
		return Optional.ofNullable(this.byId.get(id));
	}

	public Optional<BHR_PortalNode> findByPosition(ResourceKey<Level> dimension, BlockPos basePos) {
		return this.byId.values().stream()
				.filter(node -> node.dimension().equals(dimension) && node.basePos().equals(basePos))
				.findFirst();
	}

	/** 全部节点（只读副本，列表界面按它排序/分页）。 */
	public List<BHR_PortalNode> all() {
		return List.copyOf(this.byId.values());
	}

	/**
	 * 按「名称」或「UUID」找节点（命令用；界面永远走 UUID，不会走这里）。
	 *
	 * <p>名称匹配是大小写不敏感的完全匹配，同名时取登记顺序靠前的那个。
	 */
	public Optional<BHR_PortalNode> findByNameOrId(String query) {
		try {
			return this.find(UUID.fromString(query));
		} catch (IllegalArgumentException notAUuid) {
			// 不是 UUID，按名字找
		}
		String needle = query.strip();
		for (BHR_PortalNode node : this.byId.values()) {
			if (node.hasName() && node.name().equalsIgnoreCase(needle)) {
				return Optional.of(node);
			}
			if (node.displayName().equalsIgnoreCase(needle)) {
				return Optional.of(node);
			}
		}
		return Optional.empty();
	}

	public int size() {
		return this.byId.size();
	}

	/**
	 * 某扇门能去的所有终点。
	 *
	 * @param fromDimension 出发门所在维度
	 * @param fromBasePos   出发门底座坐标（会被排除掉，避免「传送到自己」）
	 */
	public List<BHR_PortalNode> destinationsFrom(ResourceKey<Level> fromDimension, BlockPos fromBasePos) {
		List<BHR_PortalNode> result = new ArrayList<>(this.byId.size());
		for (BHR_PortalNode node : this.byId.values()) {
			boolean self = node.dimension().equals(fromDimension) && node.basePos().equals(fromBasePos);
			if (!self) {
				result.add(node);
			}
		}
		return result;
	}

	// ── 改名 ──

	/**
	 * 改名。
	 *
	 * @return 改完之后的节点；节点不存在时返回 {@code empty}
	 */
	public Optional<BHR_PortalNode> rename(UUID id, String rawName) {
		BHR_PortalNode existing = this.byId.get(id);
		if (existing == null) {
			return Optional.empty();
		}
		BHR_PortalNode renamed = existing.withName(BHR_PortalNode.normalizeName(rawName));
		this.byId.put(id, renamed);
		this.setDirty();
		return Optional.of(renamed);
	}
}
