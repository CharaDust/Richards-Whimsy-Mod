package com.rcdmake.whimsy.item.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.ModRegister;
import com.rcdmake.whimsy.block.ClassBlockHeadsRebon.BHR_Portal;
import com.rcdmake.whimsy.misc.ClassBlockHeadsRebon.BHR_PortalTier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 时间水晶（{@code bhr_time_crystal}）—— 制作台加速用的消耗品。
 *
 * <h2>规格</h2>
 * <ul>
 *   <li><b>最大堆叠 99</b>（不是原版的 64）—— 用 {@code Item.Properties#stacksTo(99)}；
 *       99 是 26.2 {@code minecraft:max_stack_size} 组件持久化 codec 的硬上界
 *       （{@code DataComponents.java:104}），再高就存不进存档；</li>
 *   <li>每个水晶可跳过 <b>10 秒</b>制作时间（{@link #SECONDS_PER_CRYSTAL}）；</li>
 *   <li>放在制作台界面右下角的「时间水晶放置处」，退出界面时会<b>立即退回背包</b>（背包满则留在原地）。</li>
 * </ul>
 *
 * <h2>为什么是普通 {@link Item} 的子类</h2>
 * <p>它目前没有任何右键行为、组件或额外数据（堆叠上限是属性层的事），
 * 但按项目约定「单独物品单独成类」仍然独立一个类 —— 将来加组件（比如按等级分档）时不必挪位置。
 *
 * <h2>登记点</h2>
 * <ul>
 *   <li>①☑ 主类 {@code OnInit()}（物品阶段）　②☑ 创造栏 {@code BHR_CreativeTabs}（「其他物品」组）</li>
 *   <li>③☑ 中英 {@code BHR_LangEntries}　④☑ 贴图 {@code textures/item/bhr/time_crystal.png}
 *       + 模型 {@code models/item/bhr_time_crystal.json}（{@code item/generated} + layer0）；
 *       {@code items/bhr_time_crystal.json} 由 datagen 生成</li>
 * </ul>
 */
public class BHR_TimeCrystal extends Item {

	/** 最大堆叠数（刻意大于原版 64；99 是 26.2 组件持久化 codec 的上界）。 */
	public static final int MAX_STACK_SIZE = 99;

	/** 每个水晶能跳过的制作时间（秒）。 */
	public static final int SECONDS_PER_CRYSTAL = 10;

	/** 物品本体，在 {@link #OnInit()} 里赋值。 */
	public static Item BHR_TIME_CRYSTAL;

	public BHR_TimeCrystal(Item.Properties properties) {
		super(properties);
	}

	/**
	 * 注册（物品阶段）。
	 *
	 * <p>⚠️ 堆叠上限<b>必须</b>在注册时套到 {@code ModRegister} 递进来的那份 {@code Item.Properties} 上：
	 * 它内部已经调用过 {@code setId(key)}，自己另外 {@code new Item.Properties()} 会丢掉物品 id
	 * （26.2 会直接抛 {@code NullPointerException: Item id not set}）。
	 * 实测踩过：早期版本另起了一份属性，游戏里水晶最大堆叠仍是 64。
	 */
	public static void OnInit() {
		BHR_TIME_CRYSTAL = ModRegister.registerItem("bhr_time_crystal",
				properties -> new BHR_TimeCrystal(properties.stacksTo(MAX_STACK_SIZE)));
	}

	/**
	 * 潜行右键地面 → 放一个<b>临时传送门</b>（固定初始级、120 秒后自灭、无底座、零掉落）。
	 *
	 * <h2>为什么是 {@code useOn} 而不是 {@code use}</h2>
	 * <p>需求是「潜行点击<b>地面</b>」：{@code useOn} 拿得到被点方块的坐标与面，
	 * 直接 {@code getClickedPos().relative(getClickedFace())} 就是门下半该在的位置。
	 * 用 {@code use} 的话还要自己从视线里做一次射线检测。
	 *
	 * <h2>两端的分工</h2>
	 * <p>客户端先返回 {@code SUCCESS}（不做事），服务端才真正放门并扣一颗水晶；
	 * 放不下（体积被占 / 脚下不是实心）时服务端返回 {@code FAIL}，客户端据此回滚预测。
	 *
	 * <p>门本身由 {@link BHR_Portal#placeTemporary} 负责体积检查与计划刻，
	 * 这里只处理「消耗一颗水晶」这件事。
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null || !player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		Level level = context.getLevel();
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		BlockPos lowerPos = context.getClickedPos().relative(context.getClickedFace());
		if (!BHR_Portal.placeTemporary(level, lowerPos, BHR_PortalTier.MIN)) {
			return InteractionResult.FAIL;
		}

		ItemStack stack = context.getItemInHand();
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		return InteractionResult.SUCCESS;
	}
}
