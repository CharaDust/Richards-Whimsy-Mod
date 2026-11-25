package com.rcdmake.whimsy.block.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_WorkBenchLevel;
import com.rcdmake.whimsy.surface.WorkingSurfaceBlock;
import com.rcdmake.whimsy.surface.WorkingSurfaceEntity;
import com.rcdmake.whimsy.surface.WorkingSurfaceMenu;
import com.rcdmake.whimsy.surface.WorkingSurfaceSpec;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * 工具台（{@code bhr_toolbench}）—— BHR 模块的第四台<b>工作面</b>。
 *
 * <p>公共逻辑全部在 {@code com.rcdmake.whimsy.surface}（等级状态、掉落、开界面、配方选择、进度、存档、
 * 菜单、界面），本类只声明差异：
 * <ul>
 *   <li>注册名 {@code bhr_toolbench}，等级 <b>1~7</b>（对应贴图 {@code toolbench_side_1..7}
 *       与 {@code toolbench_top_1..7}，每级独立）；</li>
 *   <li>无燃料；界面底图复用 {@code workbench.png}（工具台没有单独画 GUI）；</li>
 *   <li>配方目录 {@code data/richards-whimsy-mod/bhr_recipe/bhr_toolbench/}，
 *       普通模式在根目录、专家模式在 {@code expert/} 子目录。</li>
 * </ul>
 *
 * <h2>等级外观</h2>
 * <p>每级一套「侧面 + 顶底」贴图，所以 7 个模型都是普通 {@code cube_bottom_top}，
 * 只在贴图上换号码；{@code blockstates/bhr_toolbench.json} 与这 7 个模型都是手写的
 * （多状态方块，datagen 不猜）。
 */
public class BHR_ToolBench extends WorkingSurfaceBlock {

	/** 注册路径（方块与方块物品同名）。 */
	public static final String REGISTRY_NAME = "bhr_toolbench";

	/** 等级上限（贴图 1~7，配方最高 L7）。 */
	public static final int LEVEL_MAX = 7;

	/** 本机规格：7 级、无燃料、workbench 底图、面板不右移。 */
	public static final WorkingSurfaceSpec SPEC = new WorkingSurfaceSpec(
			REGISTRY_NAME,
			"textures/gui/container/workbench.png",
			LEVEL_MAX,
			0, 0, 0,
			0,
			null);

	/** 等级状态属性（与其它工作面共用同一个属性对象）。 */
	public static final IntegerProperty LEVEL = WorkingSurfaceBlock.LEVEL;

	/** 方块本体（在 {@link #OnInit()} 里赋值）。 */
	public static Block BHR_TOOL_BENCH;

	/** 方块物品（带等级组件）。 */
	public static BlockItem BHR_TOOL_BENCH_ITEM;

	/** 属性：复制原版工作台，瞬间破坏 + 木声（工具台外观按等级变，音效统一木质）。 */
	public static BlockBehaviour.Properties toolBenchProperties() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)
				.instabreak()
				.sound(SoundType.WOOD);
	}

	public BHR_ToolBench(BlockBehaviour.Properties properties) {
		super(properties, SPEC);
	}

	/**
	 * 音效按等级分档（用户指定）：
	 * L1 泥坯、L2 石头、L3 铜、L4~5 铁、L6~7 金属（金块用 {@code METAL}）、8 以上下界合金（未来）。
	 */
	@Override
	protected SoundType getSoundType(net.minecraft.world.level.block.state.BlockState state) {
		int level = state.getValue(LEVEL);
		if (level <= 1) {
			return SoundType.PACKED_MUD;
		}
		if (level == 2) {
			return SoundType.STONE;
		}
		if (level == 3) {
			return SoundType.COPPER;
		}
		if (level <= 5) {
			return SoundType.IRON;
		}
		if (level <= 7) {
			return SoundType.METAL;
		}
		return SoundType.NETHERITE_BLOCK;
	}

	/** 注册（顺序即依赖顺序）：组件 → 方块 → 方块物品 → 方块实体类型 → 菜单类型。 */
	public static void OnInit() {
		// 等级组件与制作台共用，已由 BHR_WorkBench.OnInit() 先行注册；
		// 这里仍调一次幂等的 OnInit()，保证单独调用本类时也不会 NPE。
		BHR_WorkBenchLevel.OnInit();

		BHR_TOOL_BENCH = new BHR_ToolBench(toolBenchProperties().setId(ModRegister.blockKey(REGISTRY_NAME)));
		ModRegister.registerBlock(REGISTRY_NAME, BHR_TOOL_BENCH);
		BHR_TOOL_BENCH_ITEM = ModRegister.register(REGISTRY_NAME,
				new BlockItem(BHR_TOOL_BENCH, new Item.Properties()
						.setId(ModRegister.itemKey(REGISTRY_NAME))
						.component(BHR_WorkBenchLevel.component(), new BHR_WorkBenchLevel.Level(1))));

		WorkingSurfaceEntity.registerType(REGISTRY_NAME, BHR_TOOL_BENCH);
		WorkingSurfaceMenu.register(SPEC);
	}
}
