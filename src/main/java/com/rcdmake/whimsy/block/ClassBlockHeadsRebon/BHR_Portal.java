package com.rcdmake.whimsy.block.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_PortalTier;
import com.rcdmake.whimsy.portal.BHR_PortalNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * 传送门本体（{@code bhr_portal}）—— 占<b>两格</b>、由<b>一个注册方块</b>表达的门式方块。
 *
 * <h2>为什么是「一个方块 + half 属性」而不是两个方块</h2>
 * <p>底座占 1 格、门占 2 格，一共 3 个方块位置。若把上下两片各自注册成方块，
 * 等级 / 临时标记 / 模型 / 数据生成 / {@code updateShape} 全都要写两遍。
 * 原版门与床用的是同一条路：一个 Block 类 + {@link BlockStateProperties#DOUBLE_BLOCK_HALF}
 * 表示它在哪一半。于是「3 格」只对应「2 个注册方块」（{@code bhr_portal_base} + {@code bhr_portal}）。
 *
 * <h2>状态</h2>
 * <table border="1">
 *   <caption>方块状态</caption>
 *   <tr><th>属性</th><th>取值</th><th>用途</th></tr>
 *   <tr><td>{@code half}</td><td>lower / upper</td><td>门的两片；模型分别是 {@code portal_bottom_N} / {@code portal_top_N}</td></tr>
 *   <tr><td>{@code tier}</td><td>1~6</td><td>等级，与下方底座同步（底座升级时 {@link BHR_PortalBase#onLevelChanged} 会刷这里）</td></tr>
 *   <tr><td>{@code temporary}</td><td>false / true</td><td>时间水晶生成的临时门：无底座、120 秒后自灭、零掉落</td></tr>
 * </table>
 *
 * <p><b>没有朝向属性</b>：模型固定南北朝向（面板沿 X 铺开、法线指北/南、零厚度），
 * 与美术资源一致；传送门不靠走进去触发，而是右键打开界面选目标，所以朝向没有玩法意义。
 *
 * <h2>碰撞与流体</h2>
 * <p>{@code noCollision()} → 无碰撞箱；不设 {@code replaceable()} → 水与岩浆既换不掉也推不动它。
 * 轮廓箱（{@link #SHAPE}）是一个 1 像素厚的薄板，让准星命中落在这片墙上。
 *
 * <h2>放置 / 破坏的联动</h2>
 * <p>全部门由 {@link BHR_PortalBase} 放置与拆除，本类只负责「配对」与「临时门的寿命」：
 * <ul>
 *   <li>拆任意一半 → {@link #affectNeighborsAfterRemoval} 把另一半也拆掉，
 *       再把下方底座交给 {@link BHR_PortalBase#onPortalBroken}；</li>
 *   <li>拆底座 → 底座侧调用 {@link #removePairSilently}，本类的钩子<span>不会</span>被触发
 *       （静默拆除用的 flags 屏蔽了 {@code affectNeighborsAfterRemoval}），因此不会互相递归。</li>
 * </ul>
 * <p>「静默拆除」的 flags 是 {@link Block#UPDATE_CLIENTS} | {@link Block#UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS}：
 * 位 1（{@code UPDATE_NEIGHBORS}）不置位，于是 {@code LevelChunk#setBlockState} 不会回调
 * {@code affectNeighborsAfterRemoval} —— 这条是本类所有联动不递归的关键，
 * 26.2 的调用条件见 {@code LevelChunk.setBlockState} 第 312 行。
 */
public class BHR_Portal extends Block {

	/** 注册路径（门没有方块物品，所以它只占 BLOCK 注册表）。 */
	public static final String REGISTRY_NAME = "bhr_portal";

	/** 门在哪一半。 */
	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

	/** 等级（1~6）。与底座的 {@code WorkingSurfaceBlock.LEVEL} 通过 {@link BHR_PortalTier#clamp} 对齐。 */
	public static final IntegerProperty TIER =
			IntegerProperty.create("tier", BHR_PortalTier.MIN, BHR_PortalTier.MAX);

	/** 是否是时间水晶生成的临时门。 */
	public static final BooleanProperty TEMPORARY = BooleanProperty.create("temporary");

	/**
	 * 是否是<b>交易传送门</b>的机体。
	 *
	 * <p>交易传送门与普通传送门共用本方块：结构（3 格高、两片门、配对拆解）与破坏逻辑完全一样，
	 * 只有贴图与后续玩法不同。用这个状态选模型，{@code tier} 对交易机体无意义（它的贴图不分等级）。
	 */
	public static final BooleanProperty TRADE = BooleanProperty.create("trade");

	/** 临时门的寿命（tick）= 120 秒。 */
	public static final int TEMPORARY_LIFETIME_TICKS = 120 * 20;

	/** 静默拆除的更新位：同步客户端、但<b>不</b>触发邻居更新与移除钩子。 */
	public static final int SILENT_REMOVE_FLAGS =
			Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;

	/**
	 * 轮廓箱：<b>1 像素</b>厚的居中薄板（z 7.5~8.5）。
	 *
	 * <p>模型本身是<b>零厚度</b>薄片（两个 16×16 面共面在 z=8，见
	 * {@code tools/gen_portal_assets.py} 的 {@code PANEL_ELEMENT}），
	 * 轮廓箱却刻意留了 1 像素：零体积的 AABB 在射线求交里是退化情形
	 * （射线与之共面时可能判不中），留一点厚度才能稳定点中门。
	 */
	private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 7.5, 16.0, 16.0, 8.5);

	/** 方块本体（在 {@link #OnInit()} 里赋值）。 */
	public static Block BHR_PORTAL;

	/**
	 * 属性：瞬间破坏、无碰撞、无遮挡、<b>活塞推不动</b>；不设 replaceable（流体换不掉它）。
	 *
	 * <p>{@link PushReaction#BLOCK} 是「活塞撞上它就整段推不动」的那一档（原版黑曜石、
	 * 附魔台、刷怪笼用的就是它）。必须这样：门是两格一组的配对结构，
	 * 一旦被活塞推走一格，另一半会因为 {@link #canSurvive} 失败而变空气，
	 * 底座的「门自愈」与「拆门带走底座」两条链也会跟着错乱。
	 */
	public static BlockBehaviour.Properties portalProperties() {
		return BlockBehaviour.Properties.of()
				.instabreak()
				.noCollision()
				.noOcclusion()
				.pushReaction(PushReaction.BLOCK)
				.sound(SoundType.AMETHYST)
				// 自发光渲染：门在洞穴里不该是黑的（纯客户端观感，不影响玩法与光照值）
				.emissiveRendering(state -> true);
	}

	public BHR_Portal(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState()
				.setValue(HALF, DoubleBlockHalf.LOWER)
				.setValue(TIER, BHR_PortalTier.MIN)
				.setValue(TEMPORARY, false)
				.setValue(TRADE, false));
	}

	/** 注册（只注册方块本身：门没有物品形态）。 */
	public static void OnInit() {
		BHR_PORTAL = new BHR_Portal(portalProperties().setId(ModRegister.blockKey(REGISTRY_NAME)));
		ModRegister.registerBlock(REGISTRY_NAME, BHR_PORTAL);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HALF, TIER, TEMPORARY, TRADE);
	}

	/** 门没有物品：任何走物品放置的路径一律拒绝（门只由底座 / 时间水晶放）。 */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return null;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	/** 门没有物品，也不该有掉落（临时门与普通门都是）。 */
	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		return List.of();
	}

	/**
	 * 能不能站在这里。
	 * <p>下半：下方是<b>底座</b>（普通传送门底座或交易传送门底座，统一按
	 * {@link BHR_PortalHost} 判）；临时门例外（它没有底座，只要脚下是实心方块）。
	 * 下半的另一半条件（上面那一片）由 {@link #updateShape} 管，不在这里判，
	 * 否则放置过程中「先放下半、后放上半」会被自己打断。
	 */
	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
			return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER;
		}
		if (below.getBlock() instanceof BHR_PortalHost) {
			return true;
		}
		return state.getValue(TEMPORARY) && below.isFaceSturdy(level, pos.below(), Direction.UP);
	}

	/**
	 * 竖向邻居变了就重新判定存活；不满足就变成空气。
	 * <p>这条是「别人把底座/另一半拆走」时的兜底（活塞、爆炸、指令 {@code /setblock} 都走这里）；
	 * 玩家正常拆门走的是 {@link #affectNeighborsAfterRemoval}。
	 */
	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
		if (directionToNeighbour == Direction.UP || directionToNeighbour == Direction.DOWN) {
			return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
		}
		return state;
	}

	/**
	 * 任意一半被移除时：拆掉另一半，并把底座交给底座方块处理。
	 *
	 * <p>这里能安全地直接改方块，是因为<b>拆另一半走的是静默拆除</b>
	 * （{@link #removePairSilently} / {@link #SILENT_REMOVE_FLAGS}），
	 * 不会回调本方法，所以不存在「拆 A → 拆 B → 再拆 A」的递归。
	 */
	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		DoubleBlockHalf half = state.getValue(HALF);
		BlockPos partnerPos = half == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
		BlockState partner = level.getBlockState(partnerPos);
		if (partner.is(this) && partner.getValue(HALF) != half) {
			removeSilently(level, partnerPos);
		}

		// 临时门没有底座，拆了就没了
		if (state.getValue(TEMPORARY)) {
			return;
		}

		BlockPos lowerPos = half == DoubleBlockHalf.LOWER ? pos : pos.below();
		BlockPos basePos = lowerPos.below();
		BlockState baseState = level.getBlockState(basePos);
		if (baseState.getBlock() instanceof BHR_PortalHost host) {
			host.onPortalBroken(level, basePos, baseState);
		}
	}

	/** 计划刻：临时门到点自灭（只在下一半上排一次刻）。 */
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(TEMPORARY) || state.getValue(HALF) != DoubleBlockHalf.LOWER) {
			return;
		}
		removePairSilently(level, pos);
	}

	// ── 放置 / 拆除（供底座与时间水晶调用）──

	/**
	 * 放一对门（先下后上）。临时门会顺手排一个 120 秒后的计划刻。
	 *
	 * <p><b>不检查体积</b> —— 调用方负责（底座看 3 格、临时门看 2 格 + 脚下实心）。
	 *
	 * @param trade {@code true} = 交易传送门的机体（换一套贴图，{@code tier} 对它无意义）
	 */
	public static void placePair(Level level, BlockPos lowerPos, int tier, boolean temporary, boolean trade) {
		if (BHR_PORTAL == null) {
			return;
		}
		int clamped = BHR_PortalTier.clamp(tier);
		BlockState lower = BHR_PORTAL.defaultBlockState()
				.setValue(HALF, DoubleBlockHalf.LOWER)
				.setValue(TIER, clamped)
				.setValue(TEMPORARY, temporary)
				.setValue(TRADE, trade);
		BlockState upper = lower.setValue(HALF, DoubleBlockHalf.UPPER);
		level.setBlockAndUpdate(lowerPos, lower);
		level.setBlockAndUpdate(lowerPos.above(), upper);
		if (temporary && level instanceof ServerLevel serverLevel) {
			serverLevel.scheduleTick(lowerPos, BHR_PORTAL, TEMPORARY_LIFETIME_TICKS);
		}
	}

	/** 静默拆掉一对门（下面那格 → 上面那格），不触发任何移除钩子。 */
	public static void removePairSilently(ServerLevel level, BlockPos lowerPos) {
		removeSilently(level, lowerPos);
		removeSilently(level, lowerPos.above());
	}

	/** 静默拆一格<b>仅当它是门</b>（绝不误伤玩家放在这里的其它方块）。 */
	private static void removeSilently(ServerLevel level, BlockPos pos) {
		if (BHR_PORTAL == null || !level.getBlockState(pos).is(BHR_PORTAL)) {
			return;
		}
		level.setBlock(pos, Blocks.AIR.defaultBlockState(), SILENT_REMOVE_FLAGS);
	}

	/** 把一对门的等级刷成 {@code tier}（底座升级时用）。 */
	public static void updateTier(Level level, BlockPos lowerPos, int tier) {
		int clamped = BHR_PortalTier.clamp(tier);
		updateTierAt(level, lowerPos, clamped);
		updateTierAt(level, lowerPos.above(), clamped);
	}

	private static void updateTierAt(Level level, BlockPos pos, int tier) {
		BlockState state = level.getBlockState(pos);
		if (BHR_PORTAL != null && state.is(BHR_PORTAL) && state.getValue(TIER) != tier) {
			level.setBlock(pos, state.setValue(TIER, tier), Block.UPDATE_ALL);
		}
	}

	/**
	 * 放一个临时门（时间水晶）。要求两格空气、脚下实心。
	 *
	 * @return 是否放成功（失败时调用方不该扣物品）
	 */
	public static boolean placeTemporary(Level level, BlockPos lowerPos, int tier) {
		if (!canPlaceTemporary(level, lowerPos)) {
			return false;
		}
		placePair(level, lowerPos, Mth.clamp(tier, BHR_PortalTier.MIN, BHR_PortalTier.MAX), true, false);
		return true;
	}

	/** 临时门的体积检查：两格空气 + 脚下能站。 */
	public static boolean canPlaceTemporary(LevelReader level, BlockPos lowerPos) {
		for (int dy = 0; dy < 2; dy++) {
			BlockPos pos = lowerPos.above(dy);
			if (pos.getY() > level.getMaxY()) {
				return false;
			}
			if (!isAir(level.getBlockState(pos))) {
				return false;
			}
		}
		BlockPos below = lowerPos.below();
		return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
	}

	/** 「体积内是空气」的判据：只认原版空气与洞穴空气（与需求一致）。 */
	public static boolean isAir(BlockState state) {
		return state.is(Blocks.AIR) || state.is(Blocks.CAVE_AIR);
	}

	/**
	 * 右键门 → 打开传送界面（选目标 + 付费 + 传送）。
	 *
	 * <h2>为什么门负责开界面，而不是底座</h2>
	 * <p>底座已经是「工作面」（右键开合成界面），两者的交互不能共用一个入口。
	 * 需求也是「点击 {@code trade=false} 的传送门进入传送 GUI」，落点就是门本体。
	 *
	 * <h2>三种门的行为</h2>
	 * <ul>
	 *   <li>{@code trade=true}（交易传送门机体）：<b>不开</b>传送界面 —— 它属于另一套玩法；</li>
	 *   <li>普通门：开界面，并顺手把底座登记进索引；</li>
	 *   <li>临时门（{@code temporary=true}）：开界面，但<b>只作出发站</b> —— 它从不进索引，
	 *       所以任何人的目标列表里都不会出现它（需求 R4：只能传出去，不能传过来）。</li>
	 * </ul>
	 */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hitResult) {
		if (state.getValue(TRADE)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.PASS;
		}
		boolean temporary = state.getValue(TEMPORARY);
		BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
		BlockPos basePos = lowerPos.below();
		// 等级透传给界面：目标列表要按等级上色，而等级来自方块状态，只能由这里读出来
		BHR_PortalNetworking.open(serverPlayer, serverLevel, lowerPos, basePos, temporary,
				state.getValue(TIER));
		return InteractionResult.SUCCESS;
	}
}
