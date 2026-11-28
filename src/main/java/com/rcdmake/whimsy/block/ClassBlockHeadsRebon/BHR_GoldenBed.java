package com.rcdmake.whimsy.block.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_BedTier;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * 金床（{@code bhr_golden_bed}）—— 愚者模式的第五档（最高档）床。
 *
 * <p>与木床（{@link BHR_WoodenBed}）的差别<b>只有档位</b>：本类同样<b>一行业务覆写都没有</b>，
 * 放置 / 双格联动 / 入睡 / 起床 / 重生点 / 邻居规则全部继承 {@link BedBlock}。
 * 数值差异全部在 {@link BHR_BedTier#GOLD}，靠方块标签 {@code richards-whimsy-mod:fool_bed_gold}
 * 判档（{@link BHR_BedTier#of} 每 tick 读一次方块状态），本类里不要写任何数值。
 *
 * <table border="1">
 *   <caption>金床（{@code GOLD}）与木床（{@code WOODEN}）的差异</caption>
 *   <tr><th>项目</th><th>金床</th><th>木床</th></tr>
 *   <tr><td>精力补充（每世界 tick）</td><td>10 点</td><td>1.5 点</td></tr>
 *   <tr><td>20× 加速下补满耗时</td><td>5 秒</td><td>33 秒</td></tr>
 *   <tr><td>睡满奖励（黄条）</td><td>20000（一条满黄条）</td><td>2400</td></tr>
 *   <tr><td>睡眠时精力条箭头数</td><td>5 个</td><td>3 个</td></tr>
 * </table>
 *
 * <h2>美术</h2>
 * <ul>
 *   <li>模型：{@code models/block/bhr_golden_bed_{head,foot}.json}（Blockbench 导出后手工修过，
 *       见各自文件里的注释：补 {@code template_bed} 父级、命名空间、{@code #missing} 面、
 *       以及羊毛贴图换成原版 {@code minecraft:block/{black,white}_wool}）；</li>
 *   <li>贴图：{@code textures/block/bhr/golden_bed_{head,foot}_{end,side,up}.png}（自有）+
 *       原版羊毛（黑白各一张，**不复制**进本模组）；</li>
 *   <li>物品图标：{@code ItemModelGenerator} 的复合模型（床头 + 床脚平移 1 格拼成一张床）。</li>
 * </ul>
 *
 * <h2>两个与木床相同的「必须知道」</h2>
 * <ol>
 *   <li><b>构造器要多一个 {@link DyeColor}</b>：{@code BedBlock(DyeColor, Properties)}；
 *       金床取 {@link DyeColor#YELLOW}（只进地图颜色，外观全部来自模型）；</li>
 *   <li><b>方块物品必须是 {@link BedItem}</b>，不能用 {@code BlockItem}：
 *       {@code BedItem#placeBlock} 用的是 flags 26（带 {@code UPDATE_KNOWN_SHAPE}），
 *       先落的床脚才不会在 {@code setPlacedBy} 补床头之前被自己的 {@code updateShape} 删掉。</li>
 * </ol>
 */
public class BHR_GoldenBed extends BedBlock {

	/** 注册名（方块与方块物品同名）。 */
	public static final String REGISTRY_NAME = "bhr_golden_bed";

	/**
	 * 床的「颜色」。
	 *
	 * <p>{@link BedBlock} 的构造器强制要一个 {@link DyeColor}；金床取 {@code YELLOW}。
	 * 它只被 {@code BedBlock#getColor()} 读（写数据包 codec / 地图颜色），
	 * 模型的贴图与渲染都不经过它。
	 */
	private static final DyeColor COLOR = DyeColor.YELLOW;

	/** 方块本体，在 {@link #OnInit()} 里赋值。 */
	public static Block BHR_GOLDEN_BED;

	/** 属性：完整复制原版<b>黄色床</b>（{@code Blocks.BED.pick(DyeColor.YELLOW)}，26.2 是 ColorCollection）。 */
	public static BlockBehaviour.Properties goldenBedProperties() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.BED.pick(DyeColor.YELLOW));
	}

	public BHR_GoldenBed(DyeColor color, BlockBehaviour.Properties properties) {
		super(color, properties);
	}

	/** 注册方块与方块物品。顺序：先方块、后物品（方块物品要引用方块实例）。 */
	public static void OnInit() {
		BHR_GOLDEN_BED = ModRegister.registerBlock(REGISTRY_NAME,
				new BHR_GoldenBed(COLOR,
						goldenBedProperties().setId(ModRegister.blockKey(REGISTRY_NAME))));

		ModRegister.register(REGISTRY_NAME,
				new BedItem(BHR_GOLDEN_BED,
						new Item.Properties().setId(ModRegister.itemKey(REGISTRY_NAME)).stacksTo(1)));
	}
}
