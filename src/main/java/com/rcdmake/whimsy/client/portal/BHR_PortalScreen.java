package com.rcdmake.whimsy.client.portal;

import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_PortalTier;
import com.rcdmake.whimsy.portal.BHR_PortalMenu;
import com.rcdmake.whimsy.portal.BHR_PortalNode;
import com.rcdmake.whimsy.portal.BHR_PortalPayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/**
 * 传送界面 —— <b>全部使用原版控件</b>（{@link Button} + {@link EditBox}），不自绘列表。
 *
 * <h2>为什么改成原版控件</h2>
 * <p>第一版是自己算坐标 + {@code graphics.fill/text} 画出来的列表：绘制、命中矩形、悬停高亮、
 * 分页箭头全都要手写，调一次间距就要对四组常量。原版 {@code Button} 自带悬停/按下/禁用外观与
 * 点击回调，{@code EditBox} 自带光标、选词、粘贴 —— 这些都不该由模组重写。
 *
 * <h2>布局</h2>
 * <pre>
 *   标题（名称 · 页码 · 持有水晶）   ← 交给 AbstractContainerScreen 默认绘制
 *   [ 目标 A · 主世界 · 120 格 · 10 ]  ← 每行一个 Button
 *   [ 目标 B · 下界   · 800 格 · 21 ]
 *   ...
 *   [ ◀ ]                    [ ▶ ]
 *   [ 名称输入框 ......... ] [ 保存 ]
 * </pre>
 *
 * <h2>数据流</h2>
 * <p>列表来自 {@link BHR_PortalClientData}（服务端下发）。包可能晚于界面创建到达，
 * 所以 {@link #containerTick()} 每 tick 比对版本号，变了就 {@code rebuildWidgets()} 重建控件。
 * 价格与能否负担一律用服务端给的值，客户端没有任何算式。
 */
public class BHR_PortalScreen extends AbstractContainerScreen<BHR_PortalMenu> {

	private static final int PANEL_WIDTH = 220;
	private static final int PANEL_HEIGHT = 200;

	private static final int ROWS_PER_PAGE = 6;
	private static final int ROW_HEIGHT = 19;
	private static final int ROW_GAP = 1;
	private static final int MARGIN = 8;

	/** 第一行按钮的 y（相对面板顶部）。 */
	private static final int LIST_TOP = 24;

	/** 背景色（唯一的自绘：一层半透明底，免得按钮直接浮在世界画面上）。 */
	private static final int COLOR_BACKDROP = 0xC0101010;

	/** 控件所对应的列表版本号；-1 = 还没建过。 */
	private int builtRevision = -1;

	/** 当前页（0 基）。 */
	private int page;

	/** 名称输入框（只有「有底座的普通门」才有）。 */
	private EditBox nameBox;

	public BHR_PortalScreen(BHR_PortalMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, PANEL_WIDTH, PANEL_HEIGHT);
		this.inventoryLabelY = 10_000;   // 无背包区
	}

	// ── 生命周期 ──

	@Override
	protected void init() {
		super.init();
		this.buildWidgets();
	}

	/** 列表版本变了就重建控件。 */
	@Override
	protected void containerTick() {
		super.containerTick();
		if (BHR_PortalClientData.revision() != this.builtRevision) {
			this.rebuildWidgets();
		}
	}

	/** 按当前页与缓存建控件（{@link #init()} 与 {@code rebuildWidgets()} 都会走到）。 */
	private void buildWidgets() {
		this.builtRevision = BHR_PortalClientData.revision();
		BHR_PortalPayloads.ListPayload data = BHR_PortalClientData.latest();

		// 注意：26.2 的 Screen#title 是 final，不能在数据到达后改写。
		// 所以标题固定用菜单标题（= 本门名称），页码折进翻页按钮的标签里，
		// 全程不自己画文字，也不自己画列表。
		int rowX = this.leftPos + MARGIN;
		int rowWidth = PANEL_WIDTH - MARGIN * 2;

		// 目标行
		List<BHR_PortalPayloads.Entry> all = data.entries();
		int from = this.page * ROWS_PER_PAGE;
		int to = Math.min(all.size(), from + ROWS_PER_PAGE);
		int row = 0;
		for (int index = from; index < to; index++) {
			BHR_PortalPayloads.Entry entry = all.get(index);
			int y = this.topPos + LIST_TOP + row * (ROW_HEIGHT + ROW_GAP);
			Button button = Button.builder(this.labelFor(entry), pressed -> this.select(entry))
					.bounds(rowX, y, rowWidth, ROW_HEIGHT)
					.build();
			// 维度 / 距离 / 花费只在悬浮时显示：按钮本身只留名字，一眼扫过去不挤
			button.setTooltip(Tooltip.create(this.tooltipFor(entry)));
			this.addRenderableWidget(button);
			row++;
		}

		// 空列表：放一个不响应点击的按钮当提示（比自绘一行字更省事，外观也统一）
		if (all.isEmpty()) {
			Button empty = Button.builder(Component.translatable("gui.bhr.portal.empty"), pressed -> {
			}).bounds(rowX, this.topPos + LIST_TOP, rowWidth, ROW_HEIGHT).build();
			empty.active = false;
			this.addRenderableWidget(empty);
		}

		// 翻页（只有一页时不画）。页码直接写进按钮标签，省掉一行自绘文字。
		if (this.pageCount() > 1) {
			int pagerY = this.topPos + PANEL_HEIGHT - 44;
			this.addRenderableWidget(Button.builder(
							Component.translatable("gui.bhr.portal.prev", this.page + 1, this.pageCount()),
							pressed -> this.turnPage(-1))
					.bounds(rowX, pagerY, 70, ROW_HEIGHT)
					.build());
			this.addRenderableWidget(Button.builder(
							Component.translatable("gui.bhr.portal.next", this.page + 1, this.pageCount()),
							pressed -> this.turnPage(1))
					.bounds(rowX + rowWidth - 70, pagerY, 70, ROW_HEIGHT)
					.build());
		}

		// 命名（只有有底座的普通门才给）
		if (data.canRename()) {
			int nameY = this.topPos + PANEL_HEIGHT - 22;
			this.nameBox = new EditBox(this.font, rowX, nameY, rowWidth - 50, 16,
					Component.translatable("gui.bhr.portal.rename"));
			this.nameBox.setMaxLength(BHR_PortalNode.MAX_NAME_LENGTH);
			this.nameBox.setValue(data.selfName());
			this.addRenderableWidget(this.nameBox);
			this.addRenderableWidget(Button.builder(
							Component.translatable("gui.bhr.portal.save"),
							pressed -> this.saveName())
					.bounds(rowX + rowWidth - 46, nameY - 1, 46, 18)
					.build());
		} else {
			this.nameBox = null;
		}
	}

	/**
	 * 按钮标签 = <b>只有门名</b>，按等级上色；买不起则整行灰掉（灰色优先于等级色）。
	 *
	 * <p>26.2 的 {@code Button} 在渲染时会把标签的样式带上 —— 组件自带颜色优先于控件的高亮色，
	 * 所以鼠标悬停变黄不会把等级色盖掉。
	 */
	private Component labelFor(BHR_PortalPayloads.Entry entry) {
		ChatFormatting color = entry.affordable()
				? BHR_PortalTier.color(entry.tier())
				: ChatFormatting.GRAY;
		return Component.literal(entry.name()).withStyle(color);
	}

	/** 悬浮提示：维度 / 距离 / 花费。 */
	private Component tooltipFor(BHR_PortalPayloads.Entry entry) {
		Component dimension = entry.sameDimension()
				? Component.translatable("gui.bhr.portal.same_dimension")
				: Component.literal(shortDimension(entry.dimension()));
		return Component.translatable("gui.bhr.portal.tooltip",
				dimension, entry.distance(), entry.cost());
	}

	/** 维度 id 只留路径部分（{@code minecraft:the_nether → the_nether}）。 */
	private static String shortDimension(String dimension) {
		int colon = dimension.indexOf(':');
		return colon >= 0 ? dimension.substring(colon + 1) : dimension;
	}

	// ── 交互 ──

	private void select(BHR_PortalPayloads.Entry entry) {
		if (!entry.affordable()) {
			return;
		}
		ClientPlayNetworking.send(new BHR_PortalPayloads.SelectPayload(entry.id()));
	}

	private void turnPage(int delta) {
		int target = this.page + delta;
		if (target < 0 || target >= this.pageCount()) {
			return;
		}
		this.page = target;
		this.rebuildWidgets();
	}

	private void saveName() {
		if (this.nameBox == null) {
			return;
		}
		ClientPlayNetworking.send(new BHR_PortalPayloads.RenamePayload(this.nameBox.getValue()));
	}

	private int pageCount() {
		int size = BHR_PortalClientData.latest().entries().size();
		return Math.max(1, (size + ROWS_PER_PAGE - 1) / ROWS_PER_PAGE);
	}

	// ── 绘制（只保留一层底 + 默认标题） ──

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fill(this.leftPos - 4, this.topPos - 4,
				this.leftPos + PANEL_WIDTH + 4, this.topPos + PANEL_HEIGHT + 4, COLOR_BACKDROP);
		// 不调 super：父类会按容器底图去画图集，本界面没有专属纹理
	}

	/** 本界面没有物品槽，别让父类画背包区。 */
	@Override
	protected void extractSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
	}
}
