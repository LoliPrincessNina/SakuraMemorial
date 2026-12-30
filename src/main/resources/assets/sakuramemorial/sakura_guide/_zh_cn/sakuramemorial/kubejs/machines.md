---
navigation:
  title: 各机器支持表
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/kubejs/index.md
  position: 4
---
# 各机器支持表

写配方前，先确认机器有没有对应的格子或储罐。**配方的原料不能超过机器的格数，流体、AE 键与化学品也只能用在具备对应槽位的机器上。**

## 单方块机器
- `sakura_dreamweaver`：物品格（入／出）：16／16 ｜ 流体（入／出）：多流体入／出（经 AE 键） ｜ AE 键（`generic_key_*`）：✅ 16／16 ｜ 化学品（`chemical_*`）：✅（需 `appmek`） ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：✅ **完整支持**
- `sakura_forger`：物品格（入／出）：16／16 ｜ 流体（入／出）：❌／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：❌ ｜ KubeJS 支持：✅ 推荐
- `sakura_polymerizer`：物品格（入／出）：4／4 ｜ 流体（入／出）：✅／✅ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：✅ 推荐
- `sakura_refluentor`：物品格（入／出）：16／16 ｜ 流体（入／出）：✅／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：✅ 推荐
- `sakura_calciner`：物品格（入／出）：16／16 ｜ 流体（入／出）：❌／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：✅ 推荐
- `sakura_disintegrator`：物品格（入／出）：16／16 ｜ 流体（入／出）：✅／✅ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：✅ 推荐
- `sakura_phasor`：物品格（入／出）：16／16 ｜ 流体（入／出）：✅／✅ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：✅ 1／1（需 `mekanism`） ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：✅ 推荐
- `sakura_synthesizer`：物品格（入／出）：16／16 ｜ 流体（入／出）：❌／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：✅ 推荐
- `sakura_collapsor`：物品格（入／出）：16／8 ｜ 流体（入／出）：✅／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：✅ 推荐
- `sakura_fabricator`：物品格（入／出）：81／9 ｜ 流体（入／出）：❌／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：✅ 推荐
- `sakura_germinator`：物品格（入／出）：0／16 ｜ 流体（入／出）：✅／✅ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：✅ 4 格 ｜ 功能槽：✅ ｜ KubeJS 支持：✅（用 `.catalyst()`）
- `sakura_vacuum_station`：物品格（入／出）：4／4 ｜ 流体（入／出）：❌／✅ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：✅ 输出（需 `mekanism`） ｜ 催化剂：❌ ｜ 功能槽：❌ ｜ KubeJS 支持：⚠️ 进阶
- `sakura_bottling_station`：物品格（入／出）：4／4 ｜ 流体（入／出）：✅／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：✅ 输入（需 `mekanism`） ｜ 催化剂：❌ ｜ 功能槽：❌ ｜ KubeJS 支持：⚠️ 进阶
- `sakura_tideveil`：物品格（入／出）：0／32 ｜ 流体（入／出）：✅／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：✅ 1 格 ｜ 功能槽：❌ ｜ KubeJS 支持：⚠️ 进阶
- `sakura_emporium`：物品格（入／出）：16／16 ｜ 流体（入／出）：❌／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：✅ ｜ KubeJS 支持：⚠️ 需设置白名单
- `sakura_mixer`：物品格（入／出）：4／3 ｜ 流体（入／出）：✅ 仅收水／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：❌ ｜ KubeJS 支持：❌ 不建议
- `sakura_harmonizer`：物品格（入／出）：16／16 ｜ 流体（入／出）：❌／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：❌ ｜ KubeJS 支持：❌ 不读取自定义配方
- `sakura_starbreaker`：物品格（入／出）：16／16 ｜ 流体（入／出）：❌／❌ ｜ AE 键（`generic_key_*`）：❌ ｜ 化学品（`chemical_*`）：❌ ｜ 催化剂：❌ ｜ 功能槽：🔧 工具槽 ｜ KubeJS 支持：❌ 不读取自定义配方


## 多方块：永冻圣殿（`permafrost_pantheon`）
- `permafrost_pantheon`：物品：✅ 不限格数 ｜ 多流体：✅ ｜ AE 键（`generic_key_*`）：✅（样板模式） ｜ 化学品（`chemical_*`）：✅（样板模式 + `appmek`） ｜ 专属参数：`.order()`、 `.minTier()`、 `.requirement()` ｜ KubeJS 支持：✅ **完整支持**


## 重点说明
- **繁樱织梦仪（`sakura_dreamweaver`）**：具备 16+16 物品格与 4×4（16+16）**AE2 Generic Key 格**。完整支持 `.genericKeyInputs()`／`.genericKeyOutputs()`、多流体输入（`.fluidInput()` + `.fluidInputs()`）、流体输出（`.fluidOutput()`）以及 Mekanism 化学品（`.chemicalInput(s)`／`.chemicalOutput(s)` 或 `SakuraKey.chemicalKey(...)`，需同时安装 `mekanism` 与 `appmek`）。织梦仪没有催化剂槽。
- **永冻圣殿（`permafrost_pantheon`）**：
  - **纯物品／流体配方** 可同时在 **ME 样板模式** 与 **手动 I/O 单元模式**（物品／流体输入输出单元）运作。
  - 包含 **`generic_key_inputs`／`generic_key_outputs`** 或 **`chemical_input(s)`／`chemical_output(s)`** 的配方需通过 **ME 样板模式**（连接至 ME 网络的样板单元）执行，其中化学品会通过 Applied Mekanistics 的 `MekanismKey` 匹配与输出。
- **化学品储罐机器（`sakura_phasor`、`sakura_bottling_station`、`sakura_vacuum_station`）**：安装 Mekanism 时，`sakura_phasor` 具备 1 个化学品输入槽与 1 个输出槽、`sakura_bottling_station` 仅有 1 个输入槽、`sakura_vacuum_station` 仅有 1 个输出槽（管道／储罐交互不需 `appmek`；安装 `appmek` 后可搭配 AE 输出卡自动回流至 ME）。在这三台机器撰写自定义配方时，请遵守各机器的化学品槽位配置。
- **催化剂（`.catalyst()`）**：只有 **繁樱培育仪** 和 **繁樱汐影仪** 有催化剂格。在其他机器加上催化剂，配方会永远无法执行。
- **繁樱培育仪**：没有一般物品输入格，配方的“原料数组”请留空 `[]`，改用 `.catalyst()` 指定催化剂（不会消耗）。
- **繁樱百汇仪**：只有在玩家设置白名单后才会运作，且功能槽需要放空白模块（或村民工作站方块物品 ID）。
- **繁樱碎星仪与繁樱共鸣仪**：采用专属的工具破坏方块／共鸣逻辑，不会执行自定义的 `SakuraMachineRecipe`。

## 配方的优先顺序
单方块机器寻找配方时：
1. 如果玩家启用了 **白名单**：只找产物符合白名单的配方。
2. 否则先找 **数据包／KubeJS 配方**（你写的配方优先！）。
3. 都没有才退回模组内建的“动态配方”（例如自动读取原版熔炉、Mekanism 的配方）。

因此你可以用 KubeJS 配方 **覆盖** 内建行为，例如在繁樱锻冶仪新增“粗铁 → 2 铁锭”的熔炉配方，就会优先于原版的“粗铁 → 1 铁锭”。
