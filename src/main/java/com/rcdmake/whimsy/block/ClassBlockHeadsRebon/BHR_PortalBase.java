package com.rcdmake.whimsy.block.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_WorkBenchLevel;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_PortalTier;
import com.rcdmake.whimsy.portal.BHR_PortalNetwork;
import com.rcdmake.whimsy.surface.WorkingSurfaceBlock;
import com.rcdmake.whimsy.surface.WorkingSurfaceEntity;
import com.rcdmake.whimsy.surface.WorkingSurfaceMenu;
import com.rcdmake.whimsy.surface.WorkingSurfaceSpec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/**
 * 传送门底座（{@code bhr_portal_base}）—— BHR 模块的又一台<b>工作面</b>，
 * 同时是 3 格高传送门的「基座」。
 *
 * <h2>它是什么</h2>
 * <p>方块本身占 1 格，合成逻辑与制作台 / 木工台 / 工具台同源：等级状态、放置取等级、掉落带等级、
 * 右键开界面、配方走 {@code data/richards-whimsy-mod/bhr_recipe/bhr_portal_base/}。
 * 差异只有两条，全部落在本类里：
 * <ol>
 *   <li><b>自带 2 格高的门</b>：放下底座时连放上下两片 {@link BHR_Portal}；</li>
 *   <li><b>两种出身</b>：{@code origin=true} 是世界初始底座（挖不动、不掉落、门被拆了会自动重建），
 *       {@code origin=false} 是玩家底座。</li>
 * </ol>
 *
 * <h2>为什么用一个方块 + {@code origin} 状态，而不是两个方块</h2>
 * <p>{@code hardness} 确实写在 {@code BlockBehaviour.Properties} 上（方块级，不是状态级），
 * 但「挖不动」真正走的三个口子都能按状态覆写：
 * {@link #getDestroyProgress}（返回 0 → 生存模式进度永远不涨）、{@link #getDrops}（返回空）、
 * 以及重生逻辑本身。所以没必要为它单开一个注册方块与一份方块物品。
 * <p>注：创造模式能瞬间拆掉任何方块（{@code ServerPlayerGameMode} 在
 * {@code instabuild} 下直接 {@code destroyAndAck}，压根不看 {@code getDestroyProgress}），
 * 这与原版「硬度 -1」的手感一致 —— 世界初始底座被创造玩家拆掉后会被
 * {@link #tick} 重新盖回来。
 *
 * <h2>破坏顺序</h2>
 * <ul>
 *   <li><b>拆底座</b> → {@link #affectNeighborsAfterRemoval} 静默拆掉上面两片门，
 *       底座自身走正常掉落（{@code getDrops} 的底座物品 + 方块实体
 *       {@code preRemoveSideEffects} 吐出的材料与产物）；</li>
 *   <li><b>拆门</b> → 门把底座交回 {@link #onPortalBroken}：玩家底座被一起拆掉（同样掉落），
 *       世界底座则排一个计划刻让门在下一拍重建。</li>
 * </ul>
 */
public class BHR_PortalBase extends WorkingSurfaceBlock implements BHR_PortalHost {

	/** 注册路径（方块与其方块物品同名，分属两个注册表）。 */
	public static final String REGISTRY_NAME = "bhr_portal_base";

	/** 出身：{@code true} = 世界初始底座（挖不动、不掉落、门自愈）；{@code false} = 玩家底座。 */
	public static final BooleanProperty ORIGIN = BooleanProperty.create("origin");

	/**
	 * 本机规格：<b>6 级</b>（初始 / 紫锂辉 / 蓝宝石 / 祖母绿 / 红刚玉 / 宝石钻石）、无燃料。
	 *
	 * <p>{@code guiTexture} 暂时借用制作台底图 —— 传送界面是下一轮的事，
	 * 这里先让 {@code WorkingSurfaceMenu} 能注册、菜单能开（本轮不接右键）。
	 */
	public static final WorkingSurfaceSpec SPEC = new WorkingSurfaceSpec(
			REGISTRY_NAME,
			"textures/gui/container/workbench.png",
			BHR_PortalTier.MAX,
			0, 0, 0,
			0,
			null);

	/** 方块本体（在 {@link #OnInit()} 里赋值）。 */
	public static Block BHR_PORTAL_BASE;

	/** 方块物品（掉落、选取方块与创造栏都要它的实例）。 */
	public static Item BHR_PORTAL_BASE_ITEM;

	/**
	 * 属性：照抄原版工作台，改成「瞬间破坏」+ 紫水晶音效 + <b>活塞推不动</b>。
	 *
	 * <p>底座也必须推不动：门是两格配对结构，底座被活塞推走一格，上面两片门就失去依靠、
	 * 会在 {@code updateShape} 里整片消失 —— 等于「推一下底座就毁掉一整套传送门」。
	 * 这一档的属性与门的 {@link BHR_Portal#portalProperties()} 保持一致。
	 */
	public static BlockBehaviour.Properties baseProperties() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)
				.instabreak()
				.pushReaction(PushReaction.BLOCK)
				.sound(SoundType.AMETHYST);
	}

	public BHR_PortalBase(BlockBehaviour.Properties properties) {
		super(properties, SPEC);
		// ⚠️ 必须显式把 origin 钉成 false：BooleanProperty 的取值顺序是 (true, false)，
		// 于是 stateDefinition.any() 给出的默认值会是 origin=true —— 那样任何走
		// defaultBlockState() 的路径（/setblock 不带属性、邻居形状重建等）都会造出一个
		// 「挖不动又不掉落」的世界初始底座。父类构造器只钉了 level，没管本类的属性。
		this.registerDefaultState(this.defaultBlockState()
				.setValue(LEVEL, WorkingSurfaceSpec.LEVEL_MIN)
				.setValue(ORIGIN, false));
	}

	/** 注册（顺序即依赖顺序）：组件 → 方块 → 方块物品 → 方块实体类型 → 菜单类型。 */
	public static void OnInit() {
		// 组件必须先注册：物品在被创建时就可能读它（掉落 / 放置 / 创造栏）
		BHR_WorkBenchLevel.OnInit();

		BHR_PORTAL_BASE = new BHR_PortalBase(baseProperties().setId(ModRegister.blockKey(REGISTRY_NAME)));
		ModRegister.registerBlock(REGISTRY_NAME, BHR_PORTAL_BASE);
		BHR_PORTAL_BASE_ITEM = ModRegister.register(REGISTRY_NAME,
				new BlockItem(BHR_PORTAL_BASE, new Item.Properties()
						.setId(ModRegister.itemKey(REGISTRY_NAME))
						.component(BHR_WorkBenchLevel.component(),
								new BHR_WorkBenchLevel.Level(BHR_PortalTier.MIN))));

		WorkingSurfaceEntity.registerType(REGISTRY_NAME, BHR_PORTAL_BASE);
		WorkingSurfaceMenu.register(SPEC);
	}

	/** 状态定义：共用的 {@code level}（1~29，本机夹到 6）+ 本类新增的 {@code origin}。 */
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(ORIGIN);
	}

	/**
	 * 放置：先按需求检查 1×1×3 体积（全为空气 / 洞穴空气），不满足就<b>整体拒绝</b>
	 * （返回 {@code null} = 方块与物品都不落地）。
	 */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		if (!canPlaceBaseAt(context.getLevel(), context.getClickedPos())) {
			return null;
		}
		return super.getStateForPlacement(context).setValue(ORIGIN, false);
	}

	/** 放置成功后再补上两片门（此时底座已经落地，门的 {@code canSurvive} 才成立）。 */
	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity by, ItemStack itemStack) {
		super.setPlacedBy(level, pos, state, by, itemStack);
		if (level.isClientSide()) {
			return;
		}
		BHR_Portal.placePair(level, pos.above(), state.getValue(LEVEL), false, false);
		// 登记进全服传送索引（放置是「新终点出现」的唯一入口之一，另一条是下面 tick 里的自愈）
		if (level instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
			BHR_PortalNetwork.get(serverLevel.getServer())
					.register(serverLevel.dimension(), pos, state.getValue(LEVEL));
		}
	}

	/**
	 * 体积检查：底座 + 门的两格必须都是空气 / 洞穴空气，且不超出世界高度。
	 *
	 * <p>判据刻意<b>只认</b> {@code minecraft:air} 与 {@code minecraft:cave_air}
	 * （高草、雪层、水都算「不空」），与需求原文一致。
	 */
	public static boolean canPlaceBaseAt(LevelReader level, BlockPos basePos) {
		for (int dy = 0; dy < 3; dy++) {
			BlockPos pos = basePos.above(dy);
			if (pos.getY() > level.getMaxY()) {
				return false;
			}
			if (!BHR_Portal.isAir(level.getBlockState(pos))) {
				return false;
			}
		}
		return true;
	}

	/** 世界初始底座挖不动：进度恒为 0（= 原版硬度 -1 的手感）。 */
	@Override
	protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		return state.getValue(ORIGIN) ? 0.0F : super.getDestroyProgress(state, player, level, pos);
	}

	/** 世界初始底座不掉落；玩家底座掉一件带当前等级的底座物品。 */
	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		return state.getValue(ORIGIN) ? List.of() : super.getDrops(state, params);
	}

	/** 拆底座：上方两片门跟着消失（静默拆，不回调门的钩子，所以不会反向再拆底座）。 */
	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		// 先注销索引：这条路径同时覆盖「玩家拆」与「爆炸/指令/活塞拆」
		if (level.getServer() != null) {
			BHR_PortalNetwork.get(level.getServer()).unregister(level.dimension(), pos);
		}
		BHR_Portal.removePairSilently(level, pos.above());
	}

	/**
	 * 门被拆时的回调（由 {@link BHR_Portal#affectNeighborsAfterRemoval} 调用）。
	 *
	 * <ul>
	 *   <li>世界初始底座：底座留下，排一个计划刻，在下一拍把门<b>原等级重建</b>；</li>
	 *   <li>玩家底座：连同底座一起拆掉，底座走正常掉落（底座物品 + 内部材料）。</li>
	 * </ul>
	 */
	public void onPortalBroken(ServerLevel level, BlockPos basePos, BlockState baseState) {		if (baseState.getValue(ORIGIN)) {
			level.scheduleTick(basePos, this, 1);
		} else {
			level.destroyBlock(basePos, true, null, 512);
		}
	}

	/**
	 * 计划刻：世界初始底座的「门自愈」。
	 *
	 * <p>放在下一拍而不是当场重建，是为了让门的移除流程彻底走完再盖新的；
	 * 计划刻会随区块存档，所以哪怕拆门时区块立刻卸载，重新加载后也会补上。
	 */
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(ORIGIN)) {
			return;
		}
		BlockPos lowerPos = pos.above();
		boolean free = BHR_Portal.isAir(level.getBlockState(lowerPos))
				&& BHR_Portal.isAir(level.getBlockState(lowerPos.above()));
		if (!free) {
			// 门的位置被别的东西占了：这半拍先不重建，下一个计划刻再试
			level.scheduleTick(pos, this, 20);
			return;
		}
		BHR_Portal.placePair(level, lowerPos, state.getValue(LEVEL), false, false);
		// 自愈后重新登记：register 是幂等的，同一坐标复用原 UUID —— 玩家起的名字不会丢
		if (level.getServer() != null) {
			BHR_PortalNetwork.get(level.getServer())
					.register(level.dimension(), pos, state.getValue(LEVEL));
		}
	}

	/**
	 * 等级变化钩子（由 {@code WorkingSurfaceEntity} 在升级结算后调用）：门跟着换等级，
	 * 索引里的等级也一起刷新。
	 *
	 * <p>底座升级改的是 {@code level} 状态，门看不到这个状态，所以要显式刷一次。
	 *
	 * <p><b>这是索引里 {@code tier} 唯一的失效钩子</b>：界面的目标列表按等级上色，
	 * 而目标可能在未加载的区块里、读不到方块状态，所以等级只能靠这里回写。
	 * 将来若出现绕过本钩子的升级路径，必须同步补上回写（见 {@code BHR_PortalNode} 的说明）。
	 */
	@Override
	public void onLevelChanged(Level level, BlockPos pos, int oldLevel, int newLevel) {
		BHR_Portal.updateTier(level, pos.above(), newLevel);
		if (level instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
			BHR_PortalNetwork.get(serverLevel.getServer())
					.register(serverLevel.dimension(), pos, newLevel);
		}
	}

	/**
	 * 右键底座：先<b>补登记</b>索引，再照常打开工作面界面。
	 *
	 * <h2>为什么要在这里补登记</h2>
	 * <p>{@link #setPlacedBy} 只覆盖「玩家放下底座」。用 {@code /setblock}、结构生成、
	 * 或旧存档里已有的底座都不会走那条路，索引里就没有它们 —— 玩家会遇到
	 * 「明明有门却搜不到」。任何一次与底座的交互都顺手 upsert 一次，
	 * 代价是一次 Map 查找，覆盖所有漏网场景。
	 *
	 * <p>幂等：已登记的位置直接返回既有节点（{@link BHR_PortalNetwork#register} 保 UUID）。
	 */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hitResult) {
		if (level instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
			BHR_PortalNetwork.get(serverLevel.getServer())
					.register(serverLevel.dimension(), pos, state.getValue(LEVEL));
		}
		return super.useWithoutItem(state, level, pos, player, hitResult);
	}
}
