# AGENTS.md — 先读这一节，再动手

## 0. 身份（覆盖一切路径推断）

- 本项目是 **Minecraft 26.2 的 Fabric 模组**：Java 25 · Loom 1.18.2 · Loader 0.19.5 · Fabric API 0.161.0+26.2 · Gradle 9.7.1。
- 仓库目录名里的 `1.20.4` 是 2024 年建项目时的历史遗留，**不是目标版本，也不是 Forge**。
- **禁止**凭目录名、「1.20.4」字样、`build/libs` 里的旧 jar，或 `src/main/javaref/` 推断版本 / 加载器 / Java 版本。
- 版本事实的唯一权威：
  - `gradle.properties:13-15` — `minecraft_version=26.2` / `loader_version=0.19.5` / `loom_version=1.18.2`
  - `src/main/resources/fabric.mod.json:30-32` — `fabricloader >=0.19.5` / `minecraft ~26.2` / `java >=25`
  - `build.gradle:194,205-206` — `options.release = 25` / `JavaVersion.VERSION_25`

  当前三者一致指向 26.2 与 Java 25。若发现互相矛盾，**以文件为准**，并先向用户报告，不要自行「修正」。

## 1. 已知误导源（读到即视为历史资料）

| 位置 | 实情 |
| --- | --- |
| `doc/agent/**/01-环境勘察报告.md`、`02-升级路线图-1.20.4-to-26.2.md`、`02-前置条件缺口分析.md` | 升级前的勘察与方案，使命已完成。现状见 `doc/agent/deepseek/09-26.2骨架交付报告.md` |
| `src/main/javaref/`（87 个 `.java`，未跟踪） | 1.20.4 旧代码，只作对照参考；不参与编译、不进 jar，**不要照抄其 API 用法** |
| `build/libs/*1.20.4*.jar`、`.gradle/8.7/`、`run/logs/` | 2024–2025 年的构建残留 |
| `.github/workflows/build.yml` | Java 17/21 矩阵是 1.20.4 模板遗留，与 26.2 所需 Java 25 不符 |

## 2. 26.2 高频易错点

- 26.1 起游戏不再混淆：**没有 mappings 行，Yarn 已停更**，官方名是 `Identifier`（不是 `ResourceLocation`）。
- 资源目录单数化：`recipe`、`loot_table`、`tags/block`；物品模型定义在 `assets/<id>/items/*.json`（缺它会显示紫黑块）。
- 数据生成：`gradlew syncDatagen`（内部先跑 `runDatagen`）。`outputDirectory` **绝不能**指回 `src/main/resources` —— 会把资源目录里不在它缓存里的文件当陈旧文件删掉（实测删过 344 个）。
- 构建需要 **Java 25**；`gradle.properties:9` 指向 IntelliJ 自带 JBR 的绝对路径，换机器 / 换 IDE 版本要改。

## 3. 协作约定

- 分支：当前工作分支是 `26.2`；`main` 是旧的 1.20.4 线，**不要**切过去当基线。
- 只改被要求的范围；`doc/wiki/`（人类文档）与 `doc/agent/<其它品牌>/` 默认不动。
- 行为 / 结论类文档写进 `doc/agent/<品牌>/`，必须自包含（文件路径 + 行号、命令、外部链接）。
- 更完整的事实与出处见 [`doc/agent/00-项目事实.md`](doc/agent/00-项目事实.md)。
