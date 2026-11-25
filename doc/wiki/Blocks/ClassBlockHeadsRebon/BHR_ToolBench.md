# 工具台（方块）

> 类：`BHR_ToolBench`　注册名：`bhr_toolbench`　模块：BHR
> 状态：**2026-12 新增**
> 父级：`Blocks.CRAFTING_TABLE`（`ofFullCopy`），`instabreak()` + 木质音效

## 基本

- 中文名：工具台　英文名：Tool Bench
- 创造模式物品栏：方块愚者（`bhr_general`）→ 其他方块，紧挨木工台
- 定位：BHR 的第四台**工作面**（内核见 [工作面](../Misc/工作面.md)），只换配方表、无燃料
- 等级：**1~7**（贴图 `toolbench_side_1..7` / `toolbench_top_1..7`，每级独立）
- 界面：复用 `textures/gui/container/workbench.png`（没有单独画 GUI）

## 构造（属性表）

| 项 | 值 |
| --- | --- |
| 父级 | 工作台 `Blocks.CRAFTING_TABLE` |
| 硬度 / 爆炸抗性 | 父级，`instabreak()` |
| 音效 | 按等级：L1 泥坯（`PACKED_MUD`）、L2 石头、L3 铜、L4~5 铁、L6~7 金属（金块用 `METAL`）、8+ 下界合金（未来） |
| 渲染 | 整方块 `cube_bottom_top`：顶/底 `toolbench_top_N`、侧面 `toolbench_side_N` |
| 方块状态 | `level`（共用 1~29 属性，本台夹到 1~7；8~29 的变体回退到 `bhr_toolbench_7` 模型） |
| 方块物品 | 带 `workbench_level` 组件原型值 1；挖下 / 放下保持等级，异级不堆叠 |

## 配方

目录：`data/richards-whimsy-mod/bhr_recipe/bhr_toolbench/`
普通模式在根目录（`expert: false`），专家模式在 `expert/` 子目录（`expert: true`）。
**普通 = Stick + 少量金属；专家 = 木板 + 皮革 / 宝石**（与 Blockheads 的难度方向一致）。

### 普通模式

| 等级 | 产物 | 材料 | 耗时 |
| --- | --- | --- | --- |
| 1 | 燧石锹 `bhr_flint_shovel` | 木棍×1 + 燧石×2 | 40s |
| 1 | 燧石锄 `bhr_flint_hoe`（Machete） | 木棍×1 + 燧石×2 | 40s |
| 1 | 燧石斧 `bhr_flint_axe` | 木棍×1 + 燧石×3 | 40s |
| 1 | 燧石镐 `bhr_flint_pickaxe` | 木棍×1 + 燧石×5 | 40s |
| 1 | 燧石矛 `bhr_flint_spear` | 木棍×1 + 燧石×1 | 40s |
| 1 | 升级 → L2 | Stone×5（`#minecraft:stone_crafting_materials`） | 80s |
| 2 | 石斧 / 石镐 / 石锹 | 木棍×1 + Stone×3 / 5 / 2 | 60s |
| 2 | 铜弓 `bhr_copper_bow` | 木棍×5 + 铜锭×5 + 线×1 | 60s |
| 2 | 升级 → L3 | 青铜锭×5 | 80s |
| 3 | 青铜镐 / 锄 / 剑 | 木棍×1 + 青铜×5 / 2 / 3 | 70s |
| 3 | 锡锹 `bhr_tin_shovel` | 木棍×1 + 锡锭×2 | 70s |
| 3 | 升级 → L4 | 铁锭×5 | 80s |
| 4 | 铁镐 / 锄 / 剑 / 斧 | 木棍×1 + 铁×5 / 2 / 3 / 3 | 80s |
| 4 | 升级 → L5 | 钢锭×5 | 80s |
| 5 | 钢镐 `bhr_steel_pickaxe` | 木棍×1 + 钢锭×5 | 100s |
| 5 | 剪刀 `minecraft:shears` | 铁锭×2 | 100s |
| 5 | 升级 → L6 | 金锭×5 | 80s |
| 6 | 愚人金锹 / 镐 | 木棍×1 + 金锭×2 / 5 | 120s |
| 6 | 愚人金弓 `bhr_golden_bow` | 木棍×5 + 金锭×5 | 120s |
| 6 | 升级 → L7 | 钛锭×5 | 120s |
| 7 | 钛剑 / 钛镐 | 木棍×1 + 钛锭×3 / 5 | 180s |

### 专家模式

| 等级 | 产物 | 材料 | 耗时 |
| --- | --- | --- | --- |
| 1 | 燧石五件（锹 / 锄 / 斧 / 镐 / 矛） | 木板×2 + 燧石（4 / 4 / 6 / 10 / 2）+ 亚麻×1 | 40s |
| 1 | 升级 → L2 | 紫锂辉×1 + Stone×10 + 线×5 | 180s |
| 2 | 石斧 / 石镐 / 石锹 | 木板×2 + Stone（6 / 10 / 4）+ 线×1 | 60s |
| 2 | 铜弓 | 木板×5 + 铜锭×5 + 线×10 | 60s |
| 2 | 升级 → L3 | 蓝宝石×1 + 青铜锭×5 + 皮革×5 | 180s |
| 3 | 青铜镐 / 锄 / 剑 | 木板×2 + 青铜（10 / 4 / 6）+ 皮革×2 | 70s |
| 3 | 锡锹 | 木板×2 + 锡锭×4 + 皮革×2 | 70s |
| 3 | 升级 → L4 | 祖母绿×1 + 铁锭×5 | 180s |
| 4 | 铁镐 / 锄 / 剑 / 斧 | 木板×2 + 铁（10 / 4 / 6 / 6）+ 皮革×2 | 80s |
| 4 | 升级 → L5 | 红刚玉×1 + 钢锭×5 + 皮革×5 | 180s |
| 5 | 钢镐 | 木板×2 + 钢锭×10 + 皮革×2 | 100s |
| 5 | 剪刀 | 铁锭×2 | 100s |
| 5 | 升级 → L6 | 宝石钻石×1 + 金锭×5 + 皮革×5 | 180s |
| 6 | 愚人金锹 / 镐 | 木板×2 + 金锭（4 / 10）+ 皮革×2 | 120s |
| 6 | 愚人金弓 | 木板×5 + 金锭×5 | 120s |
| 6 | 升级 → L7 | 宝石钻石×10 + 钛锭×5 + 碳纤维×10 | 180s |
| 7 | 钛剑 / 钛镐 | 钢锭×2 + 钛锭（6 / 10）+ 碳纤维×10 | 180s |

## 配方口径（按用户确认的改动）

1. **Stone**：指 `minecraft:cobblestone` / `cobbled_deepslate` / `blackstone` / `richards-whimsy-mod:bhr_cobbleslate`。
   前三个在原版 `#minecraft:stone_crafting_materials` 里，本项目把 `bhr_cobbleslate` 追加进该标签，
   所有“Stone”配方统一写 `"tag": "minecraft:stone_crafting_materials"`。
   顺带把制作台的 `upgrade_1_to_11` 与石斧 / 石镐 / 石锹（普通 + 专家）也改成同一标签。
2. **Wood**：`"tag": "minecraft:planks"`。
3. **Spade → Shovel**：燧石锹 / 石锹 / 锡锹 / 愚人金锹。
4. **Machete → Hoe**：燧石锄 / 青铜锄 / 铁锄（原表没有青铜 / 燧石锄以外的对应物）。
5. **Copper Bow & Arrows → 铜弓**：去掉全部 Dodo Feather；普通模式 `Stick×50 → ×5`，
   专家模式 `Stick×50 → 木板×5`；线保留（普通 ×1 / 专家 ×10）。
6. **Gold → 愚人金**：Gold Spade / Pickaxe / Bow → `bhr_golden_shovel` / `bhr_golden_pickaxe` / `bhr_golden_bow`；
   Gold Bow 的 Poison 与箭一并去掉（模组没有毒箭物品）。
7. **Crowbar**：没有对应物品，整条不写。
8. **Razor → 剪刀**：材料改为**铁锭×2**（不再用钢锭 / Yak Horn），普通与专家一致。
9. **碳纤维**（`bhr_carbon_fiber`）：新增物品，专家模式 L6→L7 升级与钛剑 / 钛镐要用。
10. **亚麻**（`bhr_flax`）：新增物品，专家模式燧石五件要用。

## 获取方式

- **不做本体配方**（用户决定）：只能创造模式 / `/give` 获取。

## 资源

| 类型 | 文件 |
| --- | --- |
| 贴图 | `textures/block/bhr/toolbench_side_1..7.png`、`toolbench_top_1..7.png`（美术提供） |
| 模型 | `models/block/bhr_toolbench_1..7.json`（`cube_bottom_top`） |
| blockstate | `blockstates/bhr_toolbench.json`（29 个 level 变体，8~29 回退到 7 号模型） |
| 物品模型定义 | `items/bhr_toolbench.json`（datagen 生成：`select` + `workbench_level`，case 1~7） |
| 界面 | 复用 `textures/gui/container/workbench.png` |
| 新物品 | `bhr_flax`（`flax.png`）、`bhr_carbon_fiber`（`carbon_fiber.png`） |

## 登记点

1. ✅ 主类 `RichardsWhimsyMod.onInitialize()` → `BHR_ToolBench.OnInit();`（方块区）
2. ✅ `datagen/BlockStateGenerator` —— 不登记（`level` 多状态，blockstate 手写）
3. ✅ `ItemModelGenerator.COMPONENT_SELECT_ITEMS` —— `bhr_toolbench` → `block/bhr_toolbench_` 1~7
4. ✅ `BHR_LangEntries`（方块 + 方块物品 + 界面标题）
5. ✅ `item/BHR_CreativeTabs`（其他方块；亚麻 / 碳纤维进材料组）
6. ✅ 资源（贴图 / 模型 / blockstate / items）
7. ✅ 配方（普通 30 条 + 专家 30 条，含升级）
8. ✅ 客户端 `RichardsWhimsyModClient` 把 `WorkingSurfaceScreen` 接到本台菜单类型
9. ✅ Stone 标签 `data/minecraft/tags/item/stone_crafting_materials.json` 追加 `bhr_cobbleslate`
