package com.rcdmake.whimsy.mixin.ClassBlockHeadsRebon;

import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_GemBlessing;
import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_GemBlessing.Blessing;
import com.rcdmake.whimsy.component.ClassBlockHeadsRebon.BHR_GemBlessing.Gem;
import com.rcdmake.whimsy.item.ClassBlockHeadsRebon.BHR_GemBlessingCrystal;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 宝石祝福晶体 → 铁砧配方：<b>左槽装备 + 右槽晶体 → 结果槽同一件装备（带祝福）</b>。
 *
 * <h2>为什么必须用 mixin</h2>
 * <p>26.2 原版没有「铁砧配方」这套数据驱动 API（那是 NeoForge 的扩展），
 * 铁砧的全部逻辑硬写死在 {@code AnvilMenu#createResult()} 里：
 * 它只认三种情况 —— 用材料修耐久、合并同名物品、附魔书加附魔 —— 其它一律出空结果。
 * 所以只能在 {@code createResult()} 的入口插一脚。
 *
 * <h2>为什么是「HEAD + 取消」而不是改某一行</h2>
 * <p>晶体既不是 {@code isValidRepairItem} 的材料，也不是与装备同名的物品，
 * 原版会在第一个分支就 {@code resultSlots.setItem(0, EMPTY); cost.set(0); return;}
 * （{@code AnvilMenu.java:153-157}），后面没有任何可以「改写」的中间值。
 * 因此这里在做<b>原版做什么之前</b>先判断本模组的配方，命中就自己写结果槽与费用并取消原方法。
 *
 * <h2>取消分支要补齐的原版副作用</h2>
 * <ol>
 *   <li>结果槽的内容（与原版写的是同一个 {@code ResultContainer}）；</li>
 *   <li>{@code cost}（等级费用，决定 {@code mayPickup} 能不能拿走、{@code onTake} 扣几级）；</li>
 *   <li>{@code repairItemCountCost}（{@code onTake} 按它右槽扣几件 —— 置 1 即「消耗一颗晶体」）；</li>
 *   <li>{@code onlyRenaming}（原版在 {@code createResult} 开头置 false，取消后就没人置了，
 *       必须自己清掉，否则会影响 {@code onTake} 的右槽处理分支）；</li>
 *   <li>{@code broadcastChanges()}（原版在方法末尾调用，取消分支必须自己调，
 *       否则结果与费用要等下一 tick 才同步到客户端）。</li>
 * </ol>
 * <p>除这几项外<b>不碰原版的任何状态</b>：左槽消耗、经验扣除、铁砧 12% 损坏概率、
 * 统计与音效全部由原版 {@code onTake} 照常处理。
 *
 * <h2>数值口径</h2>
 * <ul>
 *   <li><b>铁砧惩罚 +1</b>：结果的 {@code minecraft:repair_cost} 在左槽原值上加 1
 *       （原版这个组件就是「累计惩罚」，合成两件同名物品时也会增长）；</li>
 *   <li><b>等级费用 = 1 + 左槽原惩罚</b>：基础 1 级 + 累计惩罚，与「越修越贵」的原版手感一致；</li>
 *   <li><b>不做 40 级封顶</b>：五种祝福最多把惩罚推到 +5，费用远达不到 40，没有实际意义；</li>
 *   <li><b>同一种祝福不重复叠加</b>：左槽已有该宝石的祝福时不出结果（放行给原版，它同样给空结果）。</li>
 * </ul>
 *
 * <h2>两端一致</h2>
 * <p>{@code createResult()} 在客户端也会跑（用于本地预测结果槽）。本 mixin 只读写
 * 容器槽与 {@code cost} / {@code repairItemCountCost} 这些<b>双端都存在</b>的状态，
 * 不触碰世界与注册表，所以两端算出的结果天然一致，不需要 {@code isClientSide} 分支。
 *
 * <h2>⚠️ 为什么槽位操作要绕一层 {@link AbstractContainerMenu} 强转</h2>
 * <p>{@code getSlot(int)} 与 {@code broadcastChanges()} 都声明在父类
 * {@code ItemCombinerMenu} / {@code AbstractContainerMenu} 上，<b>不在 {@code AnvilMenu} 里</b>。
 * Mixin 的 {@code @Shadow} <b>不会</b>去父类找方法 —— 实测写法
 * {@code @Shadow public abstract Slot getSlot(int)} 在加载期直接报
 * <pre>InvalidMixinException: @Shadow method getSlot(I)Lnet/minecraft/world/inventory/Slot;
 * was not located in the target class net.minecraft.world.inventory.AnvilMenu</pre>
 * 而 {@code "required": false} 会把它降级成一条 WARN，于是功能静默失效。
 * 所以这里只对 <b>{@code AnvilMenu} 自己声明的私有字段</b>用 {@code @Shadow}，
 * 槽位与同步则通过 {@code (AbstractContainerMenu)(Object) this} 走公开 API。
 */
@Mixin(AnvilMenu.class)
public abstract class BHR_GemBlessingAnvilMixin {

	/** 等级费用槽（声明在 {@code AnvilMenu} 里，可安全 shadow）。 */
	@Shadow
	@Final
	private DataSlot cost;

	/** 右槽取走时扣几件（声明在 {@code AnvilMenu} 里，可安全 shadow）。 */
	@Shadow
	private int repairItemCountCost;

	/** 只改名的标记（声明在 {@code AnvilMenu} 里，可安全 shadow）。 */
	@Shadow
	private boolean onlyRenaming;

	@Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
	private void bhr$createBlessedResult(CallbackInfo ci) {
		// 公开 API 视图：getSlot / broadcastChanges 都从这里来（父类方法，见类注释的说明）
		AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;

		ItemStack input = menu.getSlot(AnvilMenu.INPUT_SLOT).getItem();
		ItemStack addition = menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem();
		if (input.isEmpty() || addition.isEmpty()) {
			return;
		}

		Gem gem = BHR_GemBlessingCrystal.gemOf(addition);
		if (gem == null || !BHR_GemBlessingCrystal.canBless(input)) {
			// 不是本模组的配方：交还原版（它会按自己的规则给出空结果或普通铁砧结果）
			return;
		}

		Blessing current = BHR_GemBlessing.get(input);
		Blessing base = current == null ? Blessing.NONE : current;
		if (base.has(gem)) {
			// 已经有这颗宝石的祝福：本配方不成立，让原版走它的「无结果」分支
			return;
		}

		int priorPenalty = input.getOrDefault(DataComponents.REPAIR_COST, 0);

		ItemStack result = input.copy();
		// 「同等组件的物品」：copy() 已经带上全部组件（附魔 / 名字 / 耐久 / 其它模组数据），
		// 这里只追加祝福，再把累计惩罚 +1。
		BHR_GemBlessing.set(result, base.with(gem));
		result.set(DataComponents.REPAIR_COST, priorPenalty + 1);

		menu.getSlot(AnvilMenu.RESULT_SLOT).set(result);
		this.cost.set(1 + priorPenalty);
		// 右槽按 1 件消耗（onTake 里 addition.getCount() > repairItemCountCost 才会保留剩余，
		// 所以整叠晶体放进去是逐颗消耗的）
		this.repairItemCountCost = 1;
		this.onlyRenaming = false;
		menu.broadcastChanges();
		ci.cancel();
	}
}
