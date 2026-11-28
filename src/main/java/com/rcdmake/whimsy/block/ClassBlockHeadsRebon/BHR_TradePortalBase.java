package com.rcdmake.whimsy.block.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_WorkBenchLevel;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_PortalTier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.ArrayList;
import java.util.List;

/**
 * 交易传送门底座（{@code bhr_trade_portal_base}）—— 3 格高交易传送门的基座。
 *
 * <h2>它不是工作面</h2>
 * <p>普通传送门的底座 {@link BHR_PortalBase} 继承 {@code WorkingSurfaceBlock}（带方块实体、
 * 合成、升级、界面）；交易传送门底座<b>只继承 {@link Block}</b> —— 它不合成、没有容器、
 * 本轮只有「等级 + 放置 + 破坏」三件事。将来接交易逻辑时再按需加方块实体。
 *
 * <h2>结构</h2>
 * <pre>
 *   y+2  bhr_portal[trade=true, half=upper]   ← 交易传送门机体（上片）
 *   y+1  bhr_portal[trade=true, half=lower]   ← 交易传送门机体（下片）
 *   y    bhr_trade_portal_base[tier=1..6]     ← 本方块
 * </pre>
 * 机体与普通传送门<b>共用同一个方块</b>（{@code bhr_portal}），靠 {@code trade} 状态区分模型；
 * 这样「拆一半带走另一半 / 拆底座带走门 / 拆门带走底座」这套逻辑只有一份实现，
 * 不会在两套结构之间漂移。机体的贴图不分等级（{@code trade_portal_bottom/top} 各一张），
 * 所以 {@code tier} 只影响底座外观。
 *
 * <h2>六档</h2>
 * <p>等级与普通传送门同一套档位（{@link BHR_PortalTier}：初始 / 紫锂辉 / 蓝宝石 / 祖母绿 /
 * 红刚玉 / 宝石钻石），方块状态 {@code tier} 选模型，物品上的等级靠共用的
 * {@code workbench_level} 组件携带（掉落 / 放置 / 描述行「等级：N」都因此白送）。
 *
 * <h2>破坏</h2>
 * <ul>
 *   <li><b>拆底座</b> → 静默拆掉上面两片机体，底座本身正常掉落（带等级的底座物品）；</li>
 *   <li><b>拆机体</b> → 机体把底座交回 {@link #onPortalBroken}，底座一起被拆掉并掉落。</li>
 * </ul>
 */
public class BHR_TradePortalBase extends Block implements BHR_PortalHost {

	/** 注册路径（方块与其方块物品同名，分属两个注册表）。 */
	public static final String REGISTRY_NAME = "bhr_trade_portal_base";

	/** 等级（1~6），与普通传送门同一套档位。 */
	public static final IntegerProperty TIER =
			IntegerProperty.create("tier", BHR_PortalTier.MIN, BHR_PortalTier.MAX);

	/** 方块本体（在 {@link #OnInit()} 里赋值）。 */
	public static Block BHR_TRADE_PORTAL_BASE;

	/** 方块物品（掉落、选取方块与创造栏都要它的实例）。 */
	public static Item BHR_TRADE_PORTAL_BASE_ITEM;

	/** 属性：瞬间破坏、活塞推不动、紫水晶音效（与普通传送门底座同手感）。 */
	public static BlockBehaviour.Properties tradeBaseProperties() {
		return BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)
				.instabreak()
				.pushReaction(PushReaction.BLOCK)
				.sound(SoundType.AMETHYST);
	}

	public BHR_TradePortalBase(BlockBehaviour.Properties properties) {
		super(properties);
		// ⚠️ IntegerProperty 的默认值取「第一个合法值」，这里显式钉成最低档，
		// 免得 /setblock 不带属性时造出一个等级不明的底座。
		this.registerDefaultState(this.defaultBlockState().setValue(TIER, BHR_PortalTier.MIN));
	}

	/** 注册（顺序即依赖顺序）：方块 → 方块物品。 */
	public static void OnInit() {
		BHR_TRADE_PORTAL_BASE = new BHR_TradePortalBase(
				tradeBaseProperties().setId(ModRegister.blockKey(REGISTRY_NAME)));
		ModRegister.registerBlock(REGISTRY_NAME, BHR_TRADE_PORTAL_BASE);

		BHR_TRADE_PORTAL_BASE_ITEM = ModRegister.register(REGISTRY_NAME,
				new BlockItem(BHR_TRADE_PORTAL_BASE, new Item.Properties()
						.setId(ModRegister.itemKey(REGISTRY_NAME))
						.component(BHR_WorkBenchLevel.component(),
								new BHR_WorkBenchLevel.Level(BHR_PortalTier.MIN))));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(TIER);
	}

	/**
	 * 放置：先检查 1×1×3 体积（全为空气 / 洞穴空气），不满足整体拒绝。
	 *
	 * <p>体积判据与普通传送门底座共用 {@link BHR_PortalBase#canPlaceBaseAt} ——
	 * 两者都是「底座 + 两格机体」的同一形状。
	 */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		if (!BHR_PortalBase.canPlaceBaseAt(context.getLevel(), context.getClickedPos())) {
			return null;
		}
		return this.defaultBlockState()
				.setValue(TIER, BHR_PortalTier.clamp(BHR_WorkBenchLevel.levelOf(context.getItemInHand())));
	}

	/** 底座落地后再补两片交易机体（此时底座已在，机体的 canSurvive 才成立）。 */
	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity by, ItemStack itemStack) {
		super.setPlacedBy(level, pos, state, by, itemStack);
		if (level.isClientSide()) {
			return;
		}
		BHR_Portal.placePair(level, pos.above(), state.getValue(TIER), false, true);
	}

	/** 掉落一件带当前等级的底座物品。 */
	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		List<ItemStack> drops = new ArrayList<>(1);
		ItemStack stack = new ItemStack(this);
		BHR_WorkBenchLevel.set(stack, state.getValue(TIER));
		drops.add(stack);
		return drops;
	}

	/** 创造模式中键取到的是同等级的那一件。 */
	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		ItemStack stack = new ItemStack(this);
		BHR_WorkBenchLevel.set(stack, state.getValue(TIER));
		return stack;
	}

	/** 拆底座：上方两片机体跟着消失（静默拆，不回调机体的钩子，所以不会反向再拆底座）。 */
	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		BHR_Portal.removePairSilently(level, pos.above());
	}

	/**
	 * 机体被拆时的回调：交易传送门没有「世界初始底座 / 自愈」这一说，直接连底座一起拆掉，
	 * 底座走正常掉落（带等级的底座物品）。
	 */
	@Override
	public void onPortalBroken(ServerLevel level, BlockPos basePos, BlockState baseState) {
		level.destroyBlock(basePos, true, null, 512);
	}
}
