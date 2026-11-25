# 燧石工具（五件）
{`bhr_flint_axe` / `bhr_flint_pickaxe` / `bhr_flint_shovel` / `bhr_flint_hoe` / `bhr_flint_spear`}
## 特点简介
愚者模式里**代替木制工具**的入门工具组：斧、镐、锹、锄、矛，共 **5 件**。
**没有燧石剑**（明确排除）——剑不在本次范围内。
数值逐项照抄原版木制工具；耐久 59、挖掘速度 2.0、附魔能力 15、攻击伤害/攻速与原版同名木制工具一致。
获取方式（配方）本阶段不做，见「获取方式」。

## 构造（共享材质 `ToolMaterial`）
| 条目 | 值 | 与 `ToolMaterial.WOOD` 的差异 |
| --- | --- | --- |
| 不可掉落标签 | `BlockTags.INCORRECT_FOR_WOODEN_TOOL` | 相同（采掘等级同木） |
| 耐久 | 59 | 相同 |
| 挖掘速度 | 2.0 | 相同 |
| 攻击伤害加成 | 0.0 | 相同 |
| 附魔能力 | 15 | 相同 |
| 修复材料 | 燧石（`minecraft:flint`） | **不同**：木制用 `#minecraft:wooden_tool_materials`（木板） |

材质常量在 `item/ClassBlockHeadsRebon/BHR_FlintToolMaterial.java`（不是注册表条目，直接 `new ToolMaterial(...)`）。
修复标签：`data/richards-whimsy-mod/tags/item/flint_tool_materials.json`（内含 `minecraft:flint`）。

## 五件工具
| 物品 | 注册名 | 父类 | 攻击伤害 / 攻速（原版木制同值） | 模型 |
| --- | --- | --- | --- | --- |
| 燧石斧 | `bhr_flint_axe` | `AxeItem`（去皮原木等右键行为继承） | 6.0 / -3.2 | `item/handheld` |
| 燧石镐 | `bhr_flint_pickaxe` | `Item`（26.2 无 `PickaxeItem`，语义在 `Properties#pickaxe`） | 1.0 / -2.8 | `item/handheld` |
| 燧石锹 | `bhr_flint_shovel` | `ShovelItem`（铲土径） | 1.5 / -3.0 | `item/handheld` |
| 燧石锄 | `bhr_flint_hoe` | `HoeItem`（锄地 / 给营火去皮） | 0.0 / -3.0 | `item/handheld` |
| 燧石矛 | `bhr_flint_spear` | `Item`（26.2 无 `SpearItem`，语义在 `Properties#spear`） | 同木矛（九个 float 逐字照抄 `Items.WOODEN_SPEAR`） | GUI + 手持双模型 |

## 获取方式
- **待定**：本阶段只做物品与全部登记点（模型 / 语言 / 物品栏 / 贴图 / 标签），配方按用户决定「以后再说」。
- 「愚者模式代替木制工具」当前的落地方式 = 提供这五件更高一级的替代物；
  原版木制工具**保留**，没有覆盖原版配方、也没有替换掉落（硬替换方案未采纳）。

## 资源
- 贴图：`textures/item/bhr/flint_axe.png`、`flint_pickaxe.png`、`flint_shovel.png`、`flint_hoe.png`、
  `flint_spear.png`、`flint_spear_in_hand.png`（美术已提供）。
- 模型：`models/item/bhr_flint_*.json`（`minecraft:item/handheld`）；长矛另有
  `bhr_flint_spear.json`（GUI，`item/generated`）与 `bhr_flint_spear_in_hand.json`
  （`parent: minecraft:item/spear_in_hand`）。
- `items/bhr_flint_*.json` 由 datagen 生成；长矛是 `display_context` 的 `select`
  （`ItemModelGenerator#SPEAR_DISPLAY_CONTEXT_ITEMS`），其余是普通 `minecraft:model`。
- 物品标签：五件分别进 `data/minecraft/tags/item/{axes,pickaxes,shovels,hoes,spears}.json`
  —— 决定附魔（效率 / 耐久 / 锋利等按原版标签生效）与工具归类。

## 备注
- ⚠️ **燧石矛用金属长矛音效**：`Item.Properties#spear` 内部用 `material == ToolMaterial.WOOD` 选音效，
  燧石材质不是 `WOOD`，于是落回 `SPEAR_USE/HIT/ATTACK`。要改只能把音效那层拆出来写 Mixin，当前不做。
- 自定义材质里的 `repairItems` 会在注册时被解析成 HolderSet（`acquireBootstrapRegistrationLookup`），
  所以修复标签文件**必须存在**；已实测 `runServer` 启动通过、无标签报错。
- 斧 / 锹 / 锄的右键行为（去皮、铲平、锄地）在原版类里，所以这三件继承 `AxeItem` / `ShovelItem` / `HoeItem`；
  镐与矛在 26.2 没有对应子类，直接 `Item` + `Properties` 组件（与原版 `Items.WOODEN_*` 写法一致）。
