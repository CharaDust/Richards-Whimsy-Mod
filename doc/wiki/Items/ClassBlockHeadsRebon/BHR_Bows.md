# 弓（两种）
{`bhr_copper_bow` / `bhr_golden_bow`}
## 特点简介
两把自定义弓：**铜弓**（慢拉、快箭）与**愚人金弓**（快拉、慢箭）。
注册名里愚人金用 `golden`，但游戏内名称是 **愚人金弓 / Fool's Gold Bow** ——
愚人金在本模组里是**含金合金**，不是黄铁矿（英文不要写成 Pyrite）。
配方本阶段不做。

## 原版基准与换算（26.2，已对 jar 核过）
| 项 | 原版弓 | 铜弓 | 愚人金弓 |
| --- | --- | --- | --- |
| 拉满时长 | 20 tick = **1 秒** | 40 tick = **2 秒** | 10 tick = **0.5 秒** |
| 满蓄初速度 | `pow * 3.0` = 3.0 格/tick = **60 m/s** | 4.5 格/tick = **90 m/s** | 2.25 格/tick = **45 m/s** |
| 耐久 | 384 | **428** | **255** |
| 附魔能力 | 1 | 1 | **21**（见下） |
| 修理材料 | 无（弓 + 弓铁砧合并） | **铜锭** | **金锭** |
| 拉弓时移动 | 速度 ×0.2，不可疾跑 | 同原版 | **不减速，仍不可疾跑**（`USE_EFFECTS`） |
| 模型三帧阈值 | `use_duration` × 0.05 → 0.65 / 0.9 | × 0.025（40 tick 拉满） | × 0.1（10 tick 拉满） |

> 原版代码里满蓄速度是 `3.0F`（格/tick），乘 20 tick/秒 = 60 格/秒；
> 1 格按 1 米算即 60 m/s —— 与需求给的「原版 60 m/s」一致。
> 25.5 tick/s 之类的说法不适用，26.2 固定 20 tick/秒。

### 愚人金弓的附魔能力 = 21（力量 V 门槛 +1）
26.2 的附魔台在 `EnchantmentHelper#selectEnchantment` 里这样算「选择成本」：
<pre>
  slot3（15 书架）基础成本 30
  cost += 1 + randInt(v/4 + 1) + randInt(v/4 + 1)     ← 附魔能力加成
  cost  = round(cost × (1 ± 15%))                      ← 浮动
  力量 V 的成本窗口 = 41 ~ 56
</pre>
按用户选定口径（不计 ±15% 浮动，只取随机加成的最大值）：
`30 + 1 + 2 × floor(v/4) ≥ 41` → `v ≥ 20`，最小整数 20，**+1 = 21**。

## 实现
- 共享基类 `item/ClassBlockHeadsRebon/BHR_BowItem.java`（`extends BowItem`）：
  - 原版 `BowItem.getPowerForTime(int)` 是 **static**、不可覆写，26.2 也没有「蓄力时长 / 初速度」的数据组件，
    所以只能覆写 `releaseUsing(...)`（能力阶梯第 2 级）；
  - 覆写内容逐行照抄原版，只把「除以 20」换成「除以 `drawTicks`」、`pow * 3.0F` 换成 `pow * maxArrowSpeed`；
  - 蓄力曲线形状不变：`p = (t/d)² + 2(t/d)` 再除以 3，封顶 1。
- 两个条目类只报数字：
  - `BHR_CopperBow`：`DRAW_TICKS = 40`、`MAX_ARROW_SPEED = 4.5F`、耐久 428、`repairable(Items.COPPER_INGOT)`；
  - `BHR_GoldenBow`：`DRAW_TICKS = 10`、`MAX_ARROW_SPEED = 2.25F`、耐久 255、附魔 21、
    `repairable(Items.GOLD_INGOT)`，并挂 `USE_EFFECTS = new UseEffects(false, true, 1.0F)`
    （**不减速、不可疾跑**）。
- 箭矢白名单、射箭音效、耐久消耗、箭的拾取规则等全部继承原版 `BowItem`。

## 资源
- 贴图（8 张，美术已提供）：`textures/item/bhr/{copper,golden}_bow.png` 与 `_pulling_0/1/2.png`。
- 模型（8 个）：`models/item/bhr_{copper,golden}_bow*.json`，全部 `parent: minecraft:item/bow`
  并覆盖 `layer0`（与原版 `bow_pulling_N` 的写法一致，靠父模型拿手持视角变换）。
- `items/bhr_{copper,golden}_bow.json` 由 datagen 生成：
  `condition(using_item)` + `range_dispatch(use_duration)` 三帧，
  `scale = 1 / drawTicks`（见 `ItemModelGenerator#BOW_DRAW_TICKS` 与 `writeBowModel`）。
- 物品标签：`data/minecraft/tags/item/enchantable/bow.json`（弓附魔）
  与 `.../enchantable/durability.json`（耐久附魔）——两者都追加了这两把弓。

## 备注
- ⚠️ 客户端拉弓动画的「拉满」时刻由 `items/*.json` 的 `scale` 决定，必须等于 `1 / drawTicks`；
  若沿用原版 0.05，铜弓会在 1 秒就显示拉满（但实际仍要 2 秒），愚人金弓反之。
- 箭速只影响松手那一刻的初速度；之后仍是原版箭矢的弹道（重力 / 阻力），
  所以「90 m/s」是初速，不是全程匀速。
- 不为弓写配方（用户决定），获取方式留到「获取方式」阶段统一处理。

## 原版弓的动画 / FOV 是怎么做的（26.2 源码调查）
| 表现 | 实现位置 | 是组件吗 |
| --- | --- | --- |
| 手持姿势（第一/第三人称的「举弓」） | `BowItem#getUseAnimation` 覆写返回 `ItemUseAnimation.BOW`；`ItemInHandRenderer` / `AvatarRenderer` 按这个枚举分派 | ❌ 类方法，不是组件 |
| 拉弓三帧贴图 | `assets/<ns>/items/<id>.json` 的 `condition(using_item)` + `range_dispatch(use_duration)`，`scale = 1/drawTicks` | ✅ 纯数据（物品模型定义） |
| 第一人称手部拉弓进度 | `ItemInHandRenderer#submitArmWithItem` 的 `case BOW`：`power = timeHeld / 20.0F`，随后 `(p²+2p)/3` 并 clamp | ❌ **写死 20.0F 字面量**，不读组件、也不读 `getUseDuration` 的返回值（后者只用来算 elapsed） |
| 移动减速 / 能否疾跑 | 客户端 `LocalPlayer` 读 `DataComponents.USE_EFFECTS`（`UseEffects(canSprint, interactVibrations, speedMultiplier)`），缺省 `DEFAULT = (false, true, 0.2)` | ✅ 组件（缺省就有默认值） |
| 拉弓 FOV 收窄 | `AbstractClientPlayer#getFieldOfViewModifier`：`getUseItem().is(Items.BOW)` → `scale = ticks/20`，`modifier *= 1 - scale² * 0.15` | ❌ 写死认原版弓物品 + 写死 20 |

### 本模组的两处客户端修复
1. **手部动画**：`mixin/client/ClassBlockHeadsRebon/BHR_BowAnimationMixin`
   —— 对 `ItemInHandRenderer#submitArmWithItem` 里的 `20.0F` 用 `@ModifyConstant`，
   命中 `BHR_BowItem` 时返回 `bow.drawTicks()`（铜弓 40、愚人金弓 10），其它物品原样 20。
   于是「手拉满」与「箭满蓄」在同一 tick 发生。
2. **FOV**：`mixin/client/ClassBlockHeadsRebon/BHR_BowFovMixin`
   —— 在 `AbstractClientPlayer#getFieldOfViewModifier` 的 `RETURN` 处，对本模组的弓按
   `progress = ticks/drawTicks` 追加 `1 - progress² * 0.15` 的收窄（与原版同一曲线）。
   愚人金弓 `hasFovZoom() == false`，**完全不收窄**（用户要求）。
   玩家把「视角效果」调到 0 时（`effectScale == 0`）不做任何改动。

> ⚠️ 这两个 mixin 在 `richards-whimsy-mod.mixins.json` 的 `client` 段登记；
> `defaultRequire = 1`，目标方法/常量对不上会在客户端启动时直接崩，不会静默失效。
> 已在开发客户端实测：`AbstractClientPlayer` 与 `ItemInHandRenderer` 强制加载均无注入错误。

> 📌 **移动速度（2026-12 更新）**：铜弓没设 `USE_EFFECTS`，走 `UseEffects.DEFAULT`
> （不可疾跑、速度 ×0.2），与原版弓一致；愚人金弓设了
> `component(DataComponents.USE_EFFECTS, new UseEffects(false, true, 1.0F))`
> —— **拉弓不减速、但仍不可疾跑**（用户要求）。
