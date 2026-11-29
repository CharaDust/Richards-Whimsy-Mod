package com.rcdmake.whimsy.portal;

import com.rcdmake.whimsy.ModRegister;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 传送界面的三个网络包。
 *
 * <h2>为什么目标列表走单独 payload，而不是塞进菜单的 {@code ContainerData}</h2>
 * <p>{@code ContainerData} 是 {@code int[]} 定长同步，列表条数每次开界面都不同；
 * 硬塞进去就要自己编码字符串与 UUID，还不如直接发一个包。
 * 这也是 Waystones 的做法（它同样用独立包下发已知石碑列表）。
 *
 * <h2>三个包</h2>
 * <ul>
 *   <li>{@link ListPayload}（S→C）：一次全量的可去目标 + 每项的<b>价格</b>；</li>
 *   <li>{@link SelectPayload}（C→S）：只发一个 UUID，服务端自己反查真身；</li>
 *   <li>{@link RenamePayload}（C→S）：改名。</li>
 * </ul>
 *
 * <h2>客户端绝不自己算钱</h2>
 * <p>{@link ListPayload.Entry#cost()} 是<b>服务端算好</b>的最终价格。客户端只负责显示与置灰，
 * 否则公式一改两边就会漂移（而且改价必须由服务端说了算）。
 */
public final class BHR_PortalPayloads {

	private BHR_PortalPayloads() {
	}

	/** 列表里的一行。价格与「买不买得起」都由服务端算好。 */
	public record Entry(
			UUID id,
			String name,
			String dimension,
			int tier,
			int distance,
			int cost,
			boolean affordable,
			boolean sameDimension
	) {
	}

	/**
	 * 服务端 → 客户端：传送目标列表（全量）。
	 *
	 * <p>只带界面真正会用到的四样东西：本门名称（输入框初值）、能否改名、目标行、以及每行的价格。
	 * 刻意<b>不</b>带「持有多少水晶 / 本门是否临时」——前者由 {@link Entry#affordable()} 已经表达完，
	 * 后者写在菜单标题里，多传一份就是没用的线格式负担。
	 */
	public record ListPayload(
			String selfName,
			boolean canRename,
			List<Entry> entries
	) implements CustomPacketPayload {

		public static final CustomPacketPayload.Type<ListPayload> TYPE =
				new CustomPacketPayload.Type<>(ModRegister.id("portal_list"));

		/** 单个字符串上限（名称 / 维度 id）。 */
		public static final int MAX_STRING = 128;

		public static final StreamCodec<RegistryFriendlyByteBuf, ListPayload> CODEC = StreamCodec.of(
				(buffer, payload) -> {
					buffer.writeUtf(payload.selfName(), MAX_STRING);
					buffer.writeBoolean(payload.canRename());
					buffer.writeVarInt(payload.entries().size());
					for (Entry entry : payload.entries()) {
						buffer.writeLong(entry.id().getMostSignificantBits());
						buffer.writeLong(entry.id().getLeastSignificantBits());
						buffer.writeUtf(entry.name(), MAX_STRING);
						buffer.writeUtf(entry.dimension(), MAX_STRING);
						buffer.writeVarInt(entry.tier());
						buffer.writeVarInt(entry.distance());
						buffer.writeVarInt(entry.cost());
						buffer.writeBoolean(entry.affordable());
						buffer.writeBoolean(entry.sameDimension());
					}
				},
				buffer -> {
					String selfName = buffer.readUtf(MAX_STRING);
					boolean canRename = buffer.readBoolean();
					int count = buffer.readVarInt();
					List<Entry> entries = new ArrayList<>(count);
					for (int i = 0; i < count; i++) {
						UUID id = new UUID(buffer.readLong(), buffer.readLong());
						String name = buffer.readUtf(MAX_STRING);
						String dimension = buffer.readUtf(MAX_STRING);
						int tier = buffer.readVarInt();
						int distance = buffer.readVarInt();
						int cost = buffer.readVarInt();
						boolean affordable = buffer.readBoolean();
						boolean sameDimension = buffer.readBoolean();
						entries.add(new Entry(id, name, dimension, tier, distance, cost,
								affordable, sameDimension));
					}
					return new ListPayload(selfName, canRename, entries);
				});

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** 客户端 → 服务端：我选了这个终点。 */
	public record SelectPayload(UUID id) implements CustomPacketPayload {

		public static final CustomPacketPayload.Type<SelectPayload> TYPE =
				new CustomPacketPayload.Type<>(ModRegister.id("portal_select"));

		public static final StreamCodec<RegistryFriendlyByteBuf, SelectPayload> CODEC = StreamCodec.of(
				(buffer, payload) -> {
					buffer.writeLong(payload.id().getMostSignificantBits());
					buffer.writeLong(payload.id().getLeastSignificantBits());
				},
				buffer -> new SelectPayload(new UUID(buffer.readLong(), buffer.readLong())));

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** 客户端 → 服务端：给本门改名（空串 = 清空回退成坐标）。 */
	public record RenamePayload(String name) implements CustomPacketPayload {

		public static final CustomPacketPayload.Type<RenamePayload> TYPE =
				new CustomPacketPayload.Type<>(ModRegister.id("portal_rename"));

		public static final StreamCodec<RegistryFriendlyByteBuf, RenamePayload> CODEC = StreamCodec.of(
				(buffer, payload) -> buffer.writeUtf(payload.name(), BHR_PortalNode.MAX_NAME_LENGTH),
				buffer -> new RenamePayload(buffer.readUtf(BHR_PortalNode.MAX_NAME_LENGTH)));

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
