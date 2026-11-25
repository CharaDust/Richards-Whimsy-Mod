# 金属工具与金属锭（十一件）
{`bhr_tin_shovel` / `bhr_bronze_pickaxe` / `bhr_bronze_hoe` / `bhr_bronze_sword` / `bhr_steel_pickaxe` / `bhr_steel_ingot` / `bhr_golden_pickaxe` / `bhr_golden_shovel` / `bhr_titanium_ingot` / `bhr_titanium_pickaxe` / `bhr_titanium_sword`}
## 特点简介
沿燧石工具之后的金属工具线：**锡锹**、**青铜镐 / 锄 / 剑**、**钢镐**、**愚人金镐 / 锹**、**钛镐 / 剑**，
外加材料 **钢锭**、**钛锭**。
数值全部照抄原版对应工具（锡锹 ← 铜锹、青铜三件 ← 铜镐 / 铜锄 / 铜剑、钢镐 ← 铁镐、
愚人金 ← 金的速度与附魔 + 铁的挖掘等级、钛 ← 钻石），例外只有两处：
钢镐耐久 = 铁镐的 2 倍；愚人金工具耐久 200。修理各用自家金属锭（愚人金用金锭）。

## 材质（`BHR_MetalToolMaterials`）
| 材质 | 照抄原版 | 不可掉落标签 | 耐久 | 速度 | 伤害加成 | 附魔 | 修复标签（内含） |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `TIN` | `ToolMaterial.COPPER` | `INCORRECT_FOR_COPPER_TOOL` | 190 | 5.0 | +1.0 | 13 | `tin_tool_materials`（锡锭） |
| `BRONZE` | `ToolMaterial.COPPER` | `INCORRECT_FOR_COPPER_TOOL` | 190 | 5.0 | +1.0 | 13 | `bronze_tool_materials`（青铜锭） |
| `STEEL` | `ToolMaterial.IRON` | `INCORRECT_FOR_IRON_TOOL` | **500**（铁 250 × 2） | 6.0 | +2.0 | 14 | `steel_tool_materials`（钢锭） |
| `GOLDEN_ALLOY` | 金的速度 / 附魔 + 铁的挖掘等级 | `INCORRECT_FOR_IRON_TOOL` | **200**（金 32 / 铁 250） | 12.0 | +0.0 | 22 | 原版 `#minecraft:gold_tool_materials`（金锭） |
| `TITANIUM` | `ToolMaterial.DIAMOND` | `INCORRECT_FOR_DIAMOND_TOOL` | 1561 | 8.0 | +3.0 | 10 | `titanium_tool_materials`（钛锭） |

> 26.2 的 `ToolMaterial` 是 record，不是注册表条目，直接 `new` 即可；数值由它打包进
> `Properties#pickaxe/hoe/shovel/sword`。

## 十一件物品
| 物品 | 注册名 | 实现 | 攻击伤害 / 攻速（原版同值） | 物品标签 |
| --- | --- | --- | --- | --- |
| 锡锹 | `bhr_tin_shovel` | `extends ShovelItem`（铲土径行为继承） | 1.5 / -3.0（铜锹） | `#minecraft:shovels` |
| 青铜镐 | `bhr_bronze_pickaxe` | `Item` + `Properties#pickaxe` | 1.0 / -2.8（铜镐） | `#minecraft:pickaxes` |
| 青铜锄 | `bhr_bronze_hoe` | `extends HoeItem`（锄地 / 去皮行为继承） | **-1.0** / -2.0（铜锄） | `#minecraft:hoes` |
| 青铜剑 | `bhr_bronze_sword` | `Item` + `Properties#sword`（26.2 无 `SwordItem`） | 3.0 / -2.4（铜剑） | `#minecraft:swords` |
| 钢镐 | `bhr_steel_pickaxe` | `Item` + `Properties#pickaxe` | 1.0 / -2.8（铁镐） | `#minecraft:pickaxes` |
| 钢锭 | `bhr_steel_ingot` | 白板 `Item`（冶炼来源待做） | — | 修复标签 `steel_tool_materials` |
| 愚人金镐 | `bhr_golden_pickaxe` | `Item` + `Properties#pickaxe` | 1.0 / -2.8（金镐） | `#minecraft:pickaxes` |
| 愚人金锹 | `bhr_golden_shovel` | `extends ShovelItem` | 1.5 / -3.0（金锹） | `#minecraft:shovels` |
| 钛锭 | `bhr_titanium_ingot` | 白板 `Item`（冶炼来源待做） | — | 修复标签 `titanium_tool_materials` |
| 钛镐 | `bhr_titanium_pickaxe` | `Item` + `Properties#pickaxe` | 1.0 / -2.8（钻石镐） | `#minecraft:pickaxes` |
| 钛剑 | `bhr_titanium_sword` | `Item` + `Properties#sword` | 3.0 / -2.4（钻石剑） | `#minecraft:swords` |

## 获取方式
- **待定**：与上一批燧石工具一致，本轮只做物品与全部登记点；配方 / 冶炼都留给「获取方式」阶段。
- 钢锭 / 钛锭目前只能通过创造栏或 `/give` 取得；锡锭 / 青铜锭是既有材料。

## 资源
- 贴图：`textures/item/bhr/tin_shovel.png`、`bronze_pickaxe.png`、`bronze_hoe.png`、`bronze_sword.png`、
  `steel_pickaxe.png`、`steel_ingot.png`、`golden_pickaxe.png`、`golden_shovel.png`、
  `titanium_ingot.png`、`titanium_pickaxe.png`、`titanium_sword.png`（美术已提供）。
- 模型：全部工具 `models/item/bhr_*.json` 用 `minecraft:item/handheld`；
  三种锭用 `minecraft:item/generated`。
- `items/bhr_*.json` 由 datagen 生成（普通 `minecraft:model`，无特殊 select）。

## 备注
- ⚠️ **注册顺序**：钢镐 / 钛镐 / 钛剑的修复标签分别引用钢锭 / 钛锭，所以主类里
  `BHR_SteelIngot.OnInit()` 必须早于 `BHR_SteelPickaxe.OnInit()`，`BHR_TitaniumIngot.OnInit()`
  必须早于两个钛工具；青铜 / 锡的锭本来就在更早的位置。修复标签在物品注册那一刻就会被
  `acquireBootstrapRegistrationLookup(...).getOrThrow(tag)` 解析，顺序错了会启动失败。
- 剑 / 镐在 26.2 没有子类，语义全在 `Properties#sword` / `#pickaxe` 的组件里；
  锹 / 锄仍有 `ShovelItem` / `HoeItem`，右键行为靠继承。
- 「青铜镐数值 copy 铜锹」按用户确认视为笔误，实际按**铜镐**抄（1.0 / -2.8）。
- 愚人金工具没写自己的修复 tag，直接复用原版 `#minecraft:gold_tool_materials`（内容只有金锭）；
  钛工具用的是本模组的 `titanium_tool_materials`（钛锭）。
