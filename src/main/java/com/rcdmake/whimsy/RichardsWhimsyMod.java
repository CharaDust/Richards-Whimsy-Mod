package com.rcdmake.whimsy;

import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_BeachSand;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Campfire;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Compost;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_FeederChest;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Portal;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_PortalBase;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TradePortalBase;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_ToolBench;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_WoodworkBench;
import com.rcdmake.whimsy.command.BHR_PortalCommand;
import com.rcdmake.whimsy.portal.BHR_PortalMenu;
import com.rcdmake.whimsy.portal.BHR_PortalNetworking;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_ReinforcedPlatform;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_GemAmethyst;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_GemDiamond;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_GemEmerald;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_GemRuby;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_GemSapphire;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Limestone;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_LimestoneBrick;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Marble;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_MarblePolished;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreLimestoneOil;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSlateCoal;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSlateCopper;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSlateGold;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSlateIron;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSlatePlatinum;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSlateTitanium;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSlateTin;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSlateUnknown;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSoilClay;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSoilFlint;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_OreSoilUnknown;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Slate;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_SlateCobble;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Soil;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreeDoorFruit;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreeFenceFruit;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreeFenceGateFruit;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreeLeavesPine;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreeLogPine;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreePlanksFruit;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreeSignFruit;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreeSlabFruit;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreeStairsFruit;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_TreeTrapdoorFruit;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_WorkBench;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_GoldenBed;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_WoodenBed;
import com.rcdmake.whimsy.block.ClassDEV.DEV_BlocksOther;
import com.rcdmake.whimsy.block.ClassDEV.DEV_GhostBlock;
import com.rcdmake.whimsy.block.ClassDEV.DEV_StateBoolean;
import com.rcdmake.whimsy.block.ClassDEV.DEV_StateEnum;
import com.rcdmake.whimsy.block.ClassDEV.DEV_StateEnumAxis;
import com.rcdmake.whimsy.block.ClassDEV.DEV_StateEnumFacing;
import com.rcdmake.whimsy.block.ClassDEV.DEV_StateInt;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_GlassLapis;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_GlassQuartz;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_GlassRedstone;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_LampLapis;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_LampQuartz;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_LuminousBlocks;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_SpectreLens;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_StepBlock;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_SuperLubricentIce;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_TreeLeavesSpectre;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_TreeLogSpectre;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_TreePlanksSpectre;
import com.rcdmake.whimsy.block.ClassRandomThings.RDT_TreeSaplingSpectre;
import com.rcdmake.whimsy.block.ClassWhimsyIdea.WI_Aerogel;
import com.rcdmake.whimsy.block.ClassWhimsyIdea.WI_GlassSugar;
import com.rcdmake.whimsy.block.ClassWhimsyIdea.WI_PackedPlanks;
import com.rcdmake.whimsy.block.ClassWhimsyIdea.WI_StaticCobblestone;
import com.rcdmake.whimsy.block.ClassWhimsyIdea.WI_StaticLiquidWater;
import com.rcdmake.whimsy.block.ClassWhimsyIdea.WI_SugarBlock;
import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_GemBlessing;
import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_GemBlessingBonus;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_GemBlessingCrystal;
import com.rcdmake.whimsy.item.ClassDEV.DEV_ItemsOther;
import com.rcdmake.whimsy.item.ClassDEV.DEV_HardcoreSwitcher;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_BlockHeadsIcon;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Cherry;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Coconut;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_CoffeeCherry;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_DodoApple;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Ember;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_CookedDodoMeat;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_CookedFish;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Flatbread;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Flour;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_MineralSalt;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_RawDodoMeat;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_RawFish;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_TinBucket;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_TinFoil;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_WaterTinBucket;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Lime;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Mango;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_MapleSeed;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Orange;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_PineCone;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_PricklyPear;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_TimeCrystal;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Fur;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Coin;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Worm;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_BronzeIngot;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Linen;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_TinIngot;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_FlintAxe;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_FlintHoe;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_FlintPickaxe;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_FlintShovel;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_FlintSpear;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_SteelIngot;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_TinShovel;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_BronzePickaxe;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_BronzeHoe;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_BronzeSword;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_SteelPickaxe;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_CopperBow;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_GoldenBow;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_GoldenPickaxe;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_GoldenShovel;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_TitaniumIngot;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_TitaniumPickaxe;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_TitaniumSword;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_Flax;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_CarbonFiber;
import com.rcdmake.whimsy.item.ClassRandomThings.RDT_FireHormonePotion;
import com.rcdmake.whimsy.item.ClassRandomThings.RDT_PoisonHormonePotion;
import com.rcdmake.whimsy.item.ClassWhimsyIdea.potion.WI_PlaguePotion;
import com.rcdmake.whimsy.item.ClassWhimsyIdea.potion.WI_RadiationPotion;
import com.rcdmake.whimsy.item.WhimsyPotionRegistration;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_Energy;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_Environment;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_FoodSync;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_FoolCraftingTable;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_FoolHealth;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_Happiness;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_Sleep;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_Sounds;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_GameRules;
import com.rcdmake.whimsy.statusEffect.ClassRandomThings.RDT_FireImbue;
import com.rcdmake.whimsy.statusEffect.ClassRandomThings.RDT_PoisonImbue;
import com.rcdmake.whimsy.statusEffect.ClassWhimsyIdea.WI_BioToxicity;
import com.rcdmake.whimsy.statusEffect.ClassWhimsyIdea.WI_Radioactive;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 模组主入口（双端）。
 *
 * <p>职责：把各分支类的 {@code OnInit()} 串起来。每个类自己负责注册自己那一批
 * 方块/物品（项目约定：单方块、单物品各自独立成类，主类只写一条初始化调用）。
 *
 * <p>26.2 迁移说明：
 * <ul>
 *   <li>主入口只做双端通用的事。任何引用客户端专用类（Screen / GuiGraphics 等）的逻辑
 *       必须放进 {@link RichardsWhimsyModClient}，否则专用服务端加载主类时会 ClassNotFound。</li>
 *   <li>顺序：先方块、后物品、最后创造模式物品栏——物品栏要引用前两者的产物。</li>
 * </ul>
 */
public class RichardsWhimsyMod implements ModInitializer {

	/** 模组 id，须与 fabric.mod.json 的 id 一致（必须全小写）。 */
	public static final String MOD_ID = "richards-whimsy-mod";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[{}] 正在初始化（Minecraft 26.2 / Fabric）", MOD_ID);

		// --- 游戏规则（misc：不属于任何「可放置/可使用」的模块，按模块子包归档） ---
		// BHR 的三条布尔规则在类初始化时就注册好了，这一句只是接上「专家模式开关 → 预设挡位」的协调器。
		// 顺序随意：它不依赖上面任何方块/物品的静态字段。
		BHR_GameRules.OnInit();

		// --- 愚者模式的两层生命模型（第一层 = 原版血量，第二层 = 濒死值） ---
		// 声明濒死值附件（持久化 + 按玩家自身同步），并接上进服/重生/每 tick 兜底。
		// 必须在任何玩家进服之前完成，所以放在这里（与方块/物品注册无关）。
		BHR_FoolHealth.OnInit();

		// --- 精力值：右侧第三条资源条，每 tick −1，吃东西补 ---
		// 顺序：精力值先接入 —— 它的数值是快乐值上限的一个来源（低于 8000 开始压低上限）。
		BHR_Energy.OnInit();

		// --- 睡眠系统：分组比例 / 时钟加速 / 睡眠补精力 / 跳夜平账 ---
		// 顺序无关，但它会读精力值，所以放在 BHR_Energy 之后更好读。
		BHR_Sounds.OnInit();
		BHR_Sleep.OnInit();

		// --- 环境值：右侧第四条资源条，0~100，按固定速率朝「扣分制算出的目标值」靠拢 ---
		BHR_Environment.OnInit();

		BHR_Happiness.OnInit();

		// --- 消耗度同步：原版只同步血/饥饿/饱和度，消耗度要自己推给客户端 ---
		BHR_FoodSync.OnInit();

		// --- 物品组件 ---
		// 宝石祝福（richards-whimsy-mod:gem_blessing）：5 个布尔值，把指定附魔「视为」等级 +1 / +2。
		// 必须先于任何会读附魔的东西初始化 —— 它的 mixin 从字面上就会去读这个组件。
		BHR_GemBlessing.OnInit();

		// --- 方块 ---
		DEV_BlocksOther.OnInit();
		DEV_StateBoolean.OnInit();
		DEV_StateInt.OnInit();
		DEV_StateEnum.OnInit();
		DEV_StateEnumAxis.OnInit();
		DEV_StateEnumFacing.OnInit();
		DEV_GhostBlock.OnInit();

		// --- 方块（奇思妙想 WI，由 1.20.4 迁移而来） ---
		WI_Aerogel.OnInit();
		WI_SugarBlock.OnInit();
		WI_StaticLiquidWater.OnInit();
		WI_StaticCobblestone.OnInit();
		WI_PackedPlanks.OnInit();
		WI_GlassSugar.OnInit();

		// --- 方块（随意物件 RDT，由 1.20.4 迁移而来） ---
		RDT_SuperLubricentIce.OnInit();
		RDT_GlassLapis.OnInit();
		RDT_GlassQuartz.OnInit();
		// 红石玻璃（2026-10 新增）：未激活 = 普通玻璃；收到红石信号 → triggered=true，所有实体可穿过。
		// 它是**多状态**方块（triggered 布尔），blockstate / 两个模型都是手写的
		// （不在 BlockStateGenerator.collectAll() 里声明）。
		RDT_GlassRedstone.OnInit();
		RDT_LampLapis.OnInit();
		RDT_LampQuartz.OnInit();
		RDT_StepBlock.OnInit();
		RDT_TreeLogSpectre.OnInit();
		// 通灵树的另外三块（2026-10 补齐）：木板与树叶都是「可穿过 + 顶面可站立」
		// （与通灵原木同一套，实现在 RDT_SpectrePassThrough），树叶另走原版树叶的距离枯萎机制，
		// 树苗走原版树苗的「随机刻 / 骨粉 → TreeGrower → 配置特征 JSON」这条路。
		// 顺序：四块互不依赖，但按「原木 → 木板 → 树叶 → 树苗」排更好读，也与物品栏顺序一致。
		RDT_TreePlanksSpectre.OnInit();
		RDT_TreeLeavesSpectre.OnInit();
		RDT_TreeSaplingSpectre.OnInit();
		// 通灵镜片（2026-10）：放在信标正上方，把下方信标的效果广播到全维度。
		// 它自己会顺带接上全局索引的 80 tick 校验/施放事件（RDT_SpectreLensIndex.OnInit），
		// 所以主类只需要这一条。
		RDT_SpectreLens.OnInit();
		RDT_LuminousBlocks.OnInit();

		// --- 方块（方块愚者 BHR，由 1.20.4 迁移而来） ---
		// 第一批：2 个 #wait4move 方块
		BHR_TreeLogPine.OnInit();
		// 果木木板（2026-11 新增）：照搬原版橡木木板的构造属性与标签，单状态方块。
		// 名字取自原游戏 The Blockheads —— 所有木料共用同一种木板，所以它不冠树种名。
		// 顺序紧挨松木原木，与物品栏「树木」组的排列一致（原木 → 木板 → 树叶）。
		BHR_TreePlanksFruit.OnInit();
		// 果木木料家族（2026-11）：台阶 / 楼梯 / 栅栏 / 栅栏门 / 门 / 活板门 / 告示牌。
		// 七块全部继承原版家族类（SlabBlock / StairBlock / FenceBlock / FenceGateBlock /
		// DoorBlock / TrapDoorBlock / StandingSignBlock+WallSignBlock），一行业务覆写都没有；
		// 顺序 = 物品栏「树木」组的排列（木板 → 台阶 → 楼梯 → 栅栏 → 栅栏门 → 门 → 活板门 → 告示牌），
		// 注意楼梯要读木板的状态，所以必须在 BHR_TreePlanksFruit 之后。
		BHR_TreeSlabFruit.OnInit();
		BHR_TreeStairsFruit.OnInit();
		BHR_TreeFenceFruit.OnInit();
		BHR_TreeFenceGateFruit.OnInit();
		BHR_TreeDoorFruit.OnInit();
		BHR_TreeTrapdoorFruit.OnInit();
		// 告示牌自带方块实体类型（两个方块共用一个），内部顺序：方块 → 实体类型 → 物品
		BHR_TreeSignFruit.OnInit();
		// 木床（2026-11）：表现与原版床一致（父类 BedBlock + BedItem），
		// 差异只在愚者模式的睡觉档位（方块标签 richards-whimsy-mod:fool_bed_wooden → BHR_BedTier.WOODEN）。
		// 它自带自定义模型（床头 / 床脚），blockstate 与物品复合模型都不由 datagen 猜。
		BHR_WoodenBed.OnInit();
		// 金床（2026-12）：同一套床父类，最高档（GOLD）。数值全在 BHR_BedTier.GOLD，
		// 靠方块标签 richards-whimsy-mod:fool_bed_gold 进档；本类与木床一样零业务覆写。
		BHR_GoldenBed.OnInit();
		BHR_Compost.OnInit();

		// 制作台（2026-10 新增）：29 个等级的合成方块 + 它自己的方块实体。
		// 它内部按「升物品组件 → 注册方块 → 注册方块物品 → 注册方块实体类型」的顺序做，
		// 所以这里只要一条；放在 BHR 方块区的最前面是因为它的组件要在任何物品被造出来之前就位。
		BHR_WorkBench.OnInit();

		// 简易篝火（2026-11 新增）：BHR 的第二台制作台，也是第一台**带燃料**的机器。
		// 它自带方块实体（燃料值 + 逐 tick 进度）与自己的菜单/界面（底图 fuel_workbench.png），
		// 配方走 data/richards-whimsy-mod/bhr_recipe/bhr_campfire/（目前是从制作台移过来的火把）。
		// 顺序：它不依赖制作台，但放在其后更好读（同类机器排在一起）。
		BHR_Campfire.OnInit();

		// 木工台（2026-12 新增）：制作台的「木工版」——同一套工作面内核，只是配方表不同。
		// 等级 1~3（目前只有 L1 配方），无燃料，底图复用 workbench.png。
		BHR_WoodworkBench.OnInit();

		// 加固平台（2026-12 新增）：木工台的产物，普通整方块（木 + 铁）。
		BHR_ReinforcedPlatform.OnInit();

		// 工具台（2026-12 新增）：7 级工作面，配方走 data/richards-whimsy-mod/bhr_recipe/bhr_toolbench/。
		// 用法与其他工作面一致（等级 → 界面 / 掉落 / 图标）；内部注册方块 → 方块物品 → 实体类型 → 菜单。
		BHR_ToolBench.OnInit();

		// 传送门（2026-12 新增）：3 格高的工作面 —— 最底下一格是底座（6 级工作面），上面两格是门本体。
		// 门（bhr_portal）没有任何依赖，先注册；底座要引用门的静态字段（放置/拆除/换等级），必须在其后。
		// 门是「一个方块 + half 属性」的门式结构：3 个方块位置 = 2 个注册方块。
		BHR_Portal.OnInit();
		BHR_PortalBase.OnInit();
		// 交易传送门底座（2026-12）：3 格高、6 级，但**不是工作面**（只继承 Block）。
		// 机体与普通传送门共用 bhr_portal（靠 trade 状态换贴图），所以必须在 BHR_Portal 之后注册。
		BHR_TradePortalBase.OnInit();

		// 传送网络自测命令（2026-12）：/whimsy portal list / cost / selftest / tp
		// 索引本身是 SavedData，不需要注册；命令只是它的人工观测窗口。
		BHR_PortalCommand.OnInit();

		// 传送子系统（2026-12）：菜单类型 + 三个网络包。
		// 顺序要求：菜单类型必须先于客户端 MenuScreens.register（客户端入口在 RichardsWhimsyModClient）。
		BHR_PortalMenu.OnInit();
		BHR_PortalNetworking.OnInit();

		// 喂食箱子（2026-11 新增）：27 格容器，按熔炉规则面朝玩家放置。
		// 它内部按「注册方块 → 方块物品 → 方块实体类型 → 实体加载事件」的顺序做，所以这里只要一条。
		// ⚠️ 那条 ENTITY_LOAD 事件必须早于任何动物被加载 —— 放在方块区里也满足
		//    （方块注册都发生在服务器启动之前），但不要把它挪到任何「进服之后才跑」的位置。
		// 界面复用原版三行箱子壳（ChestMenu.threeRows），没有自定义 MenuType / Screen。
		BHR_FeederChest.OnInit();

		// 第二批：5 个 #deprecated 集合类拆分成 25 个独立类（注册名对照表见 doc/agent/deepseek/06）
		// 顺序约定：家族父类必须先就位（BHR_Soil 在前，BHR_OreSoilFlint / Clay 继承它），
		// 其余按 wiki 物品栏页「包含物品」的分组顺序排列，读起来与游戏里看到的顺序一致。
		// —— 树木：松木树叶（2026-10 由其它 AI 编写的类，本批补齐登记点） ——
		BHR_TreeLeavesPine.OnInit();
		// —— 方块与矿物：切面板岩系 ——
		BHR_Slate.OnInit();
		BHR_SlateCobble.OnInit();
		BHR_OreSlateCopper.OnInit();
		BHR_OreSlateIron.OnInit();
		BHR_OreSlateTin.OnInit();
		BHR_OreSlateCoal.OnInit();
		BHR_OreSlateGold.OnInit();
		BHR_OreSlatePlatinum.OnInit();
		BHR_OreSlateTitanium.OnInit();
		BHR_OreSlateUnknown.OnInit();
		// —— 方块与矿物：红壤系（父类先于两个矿土子类） ——
		BHR_Soil.OnInit();
		BHR_OreSoilFlint.OnInit();
		BHR_OreSoilClay.OnInit();
		BHR_OreSoilUnknown.OnInit();
		// —— 方块与矿物：石灰石 / 大理石 / 海滩沙 ——
		BHR_Limestone.OnInit();
		BHR_LimestoneBrick.OnInit();
		BHR_OreLimestoneOil.OnInit();
		BHR_Marble.OnInit();
		BHR_MarblePolished.OnInit();
		BHR_BeachSand.OnInit();
		// —— 宝石（五个独立类，原来的 BHR_Gems 集合类就此退休） ——
		BHR_GemAmethyst.OnInit();
		BHR_GemSapphire.OnInit();
		BHR_GemEmerald.OnInit();
		BHR_GemRuby.OnInit();
		BHR_GemDiamond.OnInit();

		// --- 物品 ---
		DEV_ItemsOther.OnInit();
		// DEV 测试工具：极限模式切换器（右键切换存档 hardcore，见其类注释与 wiki 页）
		DEV_HardcoreSwitcher.OnInit();
		// 方块愚者（BHR）的物品：松果（种树用；由它放下第一片带激素的松木树叶）
		BHR_PineCone.OnInit();
		// BHR 物品阶段第一批：食物「石灰酸橙」（1.20.5 起的食物 = 普通构造器 + food / consumable 两个组件）
		BHR_Lime.OnInit();
		// BHR 物品阶段第二批（2026-10）：wiki 里已有独立页面的 9 件食物一次补齐。
		// 数据全部取自各自的 wiki 页组件表（nutrition / saturation / can_always_eat / consume_seconds），
		// 口径与第一批的 BHR_Lime 一致。各页的「种植」条目本轮**跳过** —— 对应的树叶/仙人掌方块尚未添加。
		BHR_DodoApple.OnInit();     // 渡渡苹果（配方等价原版苹果，方案见 wiki 备注）
		BHR_Cherry.OnInit();        // 樱桃
		BHR_Coconut.OnInit();       // 椰子
		BHR_CoffeeCherry.OnInit();  // 咖啡樱桃
		BHR_Mango.OnInit();         // 芒果
		BHR_MapleSeed.OnInit();     // 枫实
		BHR_Orange.OnInit();        // 橙子
		BHR_PricklyPear.OnInit();   // 梨果仙人掌（旧语言文件里叫「赤果」）
		BHR_Worm.OnInit();          // 愚人蠕虫（本批唯一 consume_seconds = 2.6）
		// 宝石祝福晶体（2026-12）：五颗，唯一用途是在铁砧里给装备附加对应祝福。
		// 必须晚于 BHR_GemBlessing.OnInit()（组件在更早的组件阶段就注册了）。
		BHR_GemBlessingCrystal.OnInit();
		// 方块愚者徽标：本身没有玩法功能，但两处要用它 ——
		// ① 方块愚者物品栏的标签图标；② F3+F4 切换器里「愚者模式」那一格的图标
		// （切换器图标是 ItemStack，所以必须有一件真实物品，见 BHR_FoolGameModeIconMixin）。
		BHR_BlockHeadsIcon.OnInit();
		// 时间水晶（制作台的加速消耗品，最大堆叠 999 —— 上界由 BHR_StackSizeLimitMixin 放宽）
		BHR_TimeCrystal.OnInit();
		// 传送门底座的配方材料（2026-12）：皮毛 + 三枚硬币。
		// 三者都必须早于 BHR_FoolRecipes.OnInit()（配方按 id 查物品，晚了那几条会被跳过）。
		BHR_Fur.OnInit();
		BHR_Coin.OnInit();
		// 余烬（2026-11 新增）：烈焰弹式的一次性点火消耗品 —— 手持右键点火（点亮营火/蜡烛，
		// 或在点击面外侧生成火方块），成功即扣 1 个；差别只在发射器：不发射射弹，直接投出物品。
		// 点火语义全部继承自 FireChargeItem，本类只多登记了一条「发射器直接投出」的行为。
		BHR_Ember.OnInit();

		// 篝火线（2026-11 新增）：简易篝火配方要用到的 10 件物品。
		// 顺序 = 创造栏里的显示顺序（材料在前、食物在后），且**必须早于 `BHR_FoolRecipes.OnInit()`**
		// —— 配方按 id 查物品，物品没注册的那一条会被静默跳过（见 doc/wiki/Misc/配方.md「后续规划」第 4 条）。
		// —— 材料 ——
		BHR_TinFoil.OnInit();        // 锡箔（烤鱼裹一层；专家模式升级篝火也要）
		BHR_TinBucket.OnInit();      // 锡桶（空桶；配方 container 返还物）
		BHR_WaterTinBucket.OnInit(); // 锡水桶（只能倒水，倒完变空锡桶）
		BHR_Flour.OnInit();          // 面粉（煎饼原料）
		BHR_MineralSalt.OnInit();    // 无机盐（煮水所得，煎饼原料）
		// —— 工作面线材料（2026-12）：木工台配方要用的三件 ——
		// 三件都有自己的美术资源；铜直接沿用原版 `minecraft:copper_ingot`，不再自建物品。
		// 必须早于 BHR_FoolRecipes.OnInit()：配方按 id 查物品，晚了那一条会被跳过。
		BHR_Linen.OnInit();           // 亚麻布（Linen）
		BHR_BronzeIngot.OnInit();     // 青铜锭
		BHR_TinIngot.OnInit();        // 锡锭
		// 钢锭（2026-12）：钢制工具的原料；**必须早于 BHR_SteelPickaxe** ——
		// 钢镐的修复标签引用钢锭，注册那一刻就要能解析到它。
		BHR_SteelIngot.OnInit();      // 钢锭
		// —— 工具台线材料（2026-12）——
		// 亚麻：工具台专家模式的燧石工具要用；碳纤维：专家 L7 升级与钛工具要用。
		// 两者都必须早于 BHR_FoolRecipes.OnInit()（配方按 id 查物品）。
		BHR_Flax.OnInit();            // 亚麻
		BHR_CarbonFiber.OnInit();     // 碳纤维
		// 钛锭（2026-12）：钛制工具的原料；同样必须早于钛镐 / 钛剑。
		BHR_TitaniumIngot.OnInit();   // 钛锭
		// —— 燧石工具（2026-12）：愚者模式里代替木制工具的入门工具 ——
		// 数值逐项照抄木制（材质 BHR_FlintToolMaterial.FLINT），修理用燧石；
		// 五件是斧 / 镐 / 锹 / 锄 / 矛，**没有燧石剑**（用户明确排除）。
		// 顺序 = 创造栏里的显示顺序，放在「材料」之后、「食物」之前。
		BHR_FlintAxe.OnInit();        // 燧石斧
		BHR_FlintPickaxe.OnInit();    // 燧石镐
		BHR_FlintShovel.OnInit();     // 燧石锹
		BHR_FlintHoe.OnInit();        // 燧石锄
		BHR_FlintSpear.OnInit();      // 燧石矛
		// —— 金属工具（2026-12）：数值照抄原版铜 / 铁档，修理用自家金属锭 ——
		// 锡锹照抄铜锹；青铜镐 / 锄 / 剑照抄铜镐 / 铜锄 / 铜剑；
		// 钢镐照抄铁镐，但耐久 500（铁档 250 的两倍）。
		// 全部晚于各自的锭（锡锭 / 青铜锭 / 钢锭）注册，理由同钢锭那一条注释。
		BHR_TinShovel.OnInit();       // 锡锹
		BHR_BronzePickaxe.OnInit();   // 青铜镐
		BHR_BronzeHoe.OnInit();       // 青铜锄
		BHR_BronzeSword.OnInit();     // 青铜剑
		BHR_SteelPickaxe.OnInit();    // 钢镐
		// —— 弓（2026-12）：拉弓时长与满蓄初速度都参数化，见 BHR_BowItem ——
		// 铜弓：2 秒拉满 / 90 m/s；愚人金弓：0.5 秒拉满 / 45 m/s。
		// 原版弓的基准是 1 秒 / 60 m/s（20 tick、3.0 格每 tick）。
		BHR_CopperBow.OnInit();       // 铜弓
		BHR_GoldenBow.OnInit();       // 愚人金弓（注册名用 golden，名称见语言文件）
		// —— 愚人金 / 钛工具（2026-12）——
		// 愚人金：速度与附魔照抄金、挖掘等级照抄铁、耐久 200；
		// 钛：全部照抄钻石（耐久 1561 / 速度 8.0 / +3 / 附魔 10）。
		// 钛工具必须晚于 BHR_TitaniumIngot（修复标签引用钛锭）。
		BHR_GoldenPickaxe.OnInit();   // 愚人金镐
		BHR_GoldenShovel.OnInit();    // 愚人金锹
		BHR_TitaniumPickaxe.OnInit(); // 钛镐
		BHR_TitaniumSword.OnInit();   // 钛剑
		// —— 食物 ——
		BHR_RawFish.OnInit();         // 生鱼片（2 / 0.1，参考原版生鳕鱼）
		BHR_CookedFish.OnInit();      // 熟鱼片（5 / 0.6，参考原版熟鳕鱼）
		BHR_RawDodoMeat.OnInit();     // 生渡渡鸟肉（2 / 0.3，参考原版生鸡肉）
		BHR_CookedDodoMeat.OnInit();  // 熟渡渡鸟肉（6 / 0.6，参考原版熟鸡肉）
		BHR_Flatbread.OnInit();       // 煎饼（8 / 3）

		// --- 状态效果 ---
		// 随意物件（RDT）的两种「灌注」：正面效果，本身不逐刻做事，
		// 实际行为在攻击结算里（mixin ClassRandomThings.RDT_ImbueHurtMixin →
		// statusEffect.ClassRandomThings.RDT_ImbueAttackHandler）。
		// 顺序随意：两者互不依赖，注册完即可被指令 / 药水引用。
		RDT_FireImbue.OnInit();
		RDT_PoisonImbue.OnInit();
		// 激素药水（饮用型，3 级 ×2 味）。
		// 顺序要求：两个效果的句柄必须先都就绪，注册时才能把「互斥同族」写进 consumable 组件
		// （注册后再补没意义：组件不可变；也不能用自定义 ConsumeEffect，会被序列化丢掉——
		//  两次踩坑详见 item/WhimsyPotionRegistration 类注释）。
		// 上面 RDT_FireImbue/RDT_PoisonImbue 的 OnInit() 已把两个效果注册好，这里直接注册药水即可。
		RDT_FireHormonePotion.OnInit();
		RDT_PoisonHormonePotion.OnInit();

		// 奇思妙想（WI）的两种「损伤类」效果：负面、逐刻扣血。
		// 电离辐射另有「生命值上限减少」，走原版属性修饰符钩子（add/removeAttributeModifiers），
		// 所以提前清除/喝牛奶也能把上限还回来；两者的传染行为在攻击结算里
		// （mixin ClassWhimsyIdea.WI_*HurtMixin → statusEffect.ClassWhimsyIdea.WI_*AttackHandler）。
		// 顺序随意：两个效果互不依赖。
		WI_Radioactive.OnInit();
		WI_BioToxicity.OnInit();
		// WI 的两族药水：瘟疫（生物毒性）与放射（电离辐射），各做最高的两级 × 三种形态
		// （饮用 / 喷溅 / 滞留）。这两族不参与激素互斥。
		WI_PlaguePotion.OnInit();
		WI_RadiationPotion.OnInit();

		// --- 愚者模式：原版工作台封锁（只有背包的界面） ---
		// 服务端拦截右键、换成 FoolCraftingMenu；客户端在 RichardsWhimsyModClient 里注册对应 Screen。
		BHR_FoolCraftingTable.OnInit();

		// --- 创造模式物品栏 ---
		// 必须最后：它直接引用上面注册好的方块与物品的静态字段，此刻那些字段才非 null；
		// 提前调用会让标签页里的内容全是 null（空页）或直接抛 NPE。
		ModCreativeTabs.OnInit();

		// --- 事件：宝石祝福的附魔注册表视图 ---
		// 26.2 的附魔是数据包驱动的动态注册表，BuiltInRegistries 里没有条目；
		// 「物品上没有的附魔也要能算出等级」就必须拿到 Holder，也就必须缓存一份 HolderLookup。
		// 这里只管服务端（含单人存档的内置服务端）；多人客户端的那一份在 RichardsWhimsyModClient。
		ServerLifecycleEvents.SERVER_STARTED.register(server -> BHR_GemBlessingBonus.updateLookup(server.registryAccess()));
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
			if (success) {
				// /reload 之后附魔可能整批换掉，旧 Holder 全部作废。
				BHR_GemBlessingBonus.updateLookup(server.registryAccess());
			}
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> BHR_GemBlessingBonus.clearLookup());

		// --- 愚者配方（制作台用）---
		// ⚠️ 必须放在所有方块/物品注册之后：配方文件里按 id 查物品，早于注册会解析失败。
		com.rcdmake.whimsy.recipe.ClassBlockHeadsRebon.BHR_FoolRecipes.OnInit();

		// --- 原版配方投影的传输层 ---
		// 注册 payload 类型 + 数据包重载钩子。必须在任何玩家打开工作面界面之前完成注册，
		// 所以放在初始化链的末尾就够（主类在服务器启动前执行完）。
		com.rcdmake.whimsy.surface.SurfaceNetwork.OnInit();

		LOGGER.info("[{}] 初始化完成", MOD_ID);
	}

	/**
	 * 构造本模组的资源标识符。
	 *
	 * <p>26.2 的类是 {@code net.minecraft.resources.Identifier}
	 * （1.21.11 起 mojmap 把 {@code ResourceLocation} 改成了这个名），
	 * 工厂方法是 {@code fromNamespaceAndPath}——不是 1.21 时代的 {@code of}。
	 *
	 * <p>注册用的入口在 {@link ModRegister}，这里保留一份是为了给资源路径之类
	 * 不涉及注册表的地方用。
	 */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
