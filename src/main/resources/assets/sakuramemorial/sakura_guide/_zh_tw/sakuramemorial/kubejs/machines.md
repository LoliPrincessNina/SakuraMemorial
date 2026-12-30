---
navigation:
  title: 各機器支援表
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/kubejs/index.md
  position: 4
---
# 各機器支援表

寫配方前，先確認機器有沒有對應的格子或儲罐。**配方的原料不能超過機器的格數，流體、AE 鍵與化學品也只能用在具備對應槽位的機器上。**

## 單方塊機器
- `sakura_dreamweaver`：物品格（入／出）：16／16 ｜ 流體（入／出）：多流體入／出（經 AE 鍵） ｜ AE 鍵（`generic_key_*`）：✅ 16／16 ｜ 化學品（`chemical_*`）：✅（需 `appmek`） ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：✅ **完整支援**
- `sakura_forger`：物品格（入／出）：16／16 ｜ 流體（入／出）：❌／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：❌ ｜ KubeJS 支援：✅ 推薦
- `sakura_polymerizer`：物品格（入／出）：4／4 ｜ 流體（入／出）：✅／✅ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：✅ 推薦
- `sakura_refluentor`：物品格（入／出）：16／16 ｜ 流體（入／出）：✅／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：✅ 推薦
- `sakura_calciner`：物品格（入／出）：16／16 ｜ 流體（入／出）：❌／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：✅ 推薦
- `sakura_disintegrator`：物品格（入／出）：16／16 ｜ 流體（入／出）：✅／✅ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：✅ 推薦
- `sakura_phasor`：物品格（入／出）：16／16 ｜ 流體（入／出）：✅／✅ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：✅ 1／1（需 `mekanism`） ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：✅ 推薦
- `sakura_synthesizer`：物品格（入／出）：16／16 ｜ 流體（入／出）：❌／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：✅ 推薦
- `sakura_collapsor`：物品格（入／出）：16／8 ｜ 流體（入／出）：✅／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：✅ 推薦
- `sakura_fabricator`：物品格（入／出）：81／9 ｜ 流體（入／出）：❌／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：✅ 推薦
- `sakura_germinator`：物品格（入／出）：0／16 ｜ 流體（入／出）：✅／✅ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：✅ 4 格 ｜ 功能槽：✅ ｜ KubeJS 支援：✅（用 `.catalyst()`）
- `sakura_vacuum_station`：物品格（入／出）：4／4 ｜ 流體（入／出）：❌／✅ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：✅ 輸出（需 `mekanism`） ｜ 催化劑：❌ ｜ 功能槽：❌ ｜ KubeJS 支援：⚠️ 進階
- `sakura_bottling_station`：物品格（入／出）：4／4 ｜ 流體（入／出）：✅／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：✅ 輸入（需 `mekanism`） ｜ 催化劑：❌ ｜ 功能槽：❌ ｜ KubeJS 支援：⚠️ 進階
- `sakura_tideveil`：物品格（入／出）：0／32 ｜ 流體（入／出）：✅／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：✅ 1 格 ｜ 功能槽：❌ ｜ KubeJS 支援：⚠️ 進階
- `sakura_emporium`：物品格（入／出）：16／16 ｜ 流體（入／出）：❌／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：✅ ｜ KubeJS 支援：⚠️ 需設定白名單
- `sakura_mixer`：物品格（入／出）：4／3 ｜ 流體（入／出）：✅ 僅收水／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：❌ ｜ KubeJS 支援：❌ 不建議
- `sakura_harmonizer`：物品格（入／出）：16／16 ｜ 流體（入／出）：❌／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：❌ ｜ KubeJS 支援：❌ 不讀取自訂配方
- `sakura_starbreaker`：物品格（入／出）：16／16 ｜ 流體（入／出）：❌／❌ ｜ AE 鍵（`generic_key_*`）：❌ ｜ 化學品（`chemical_*`）：❌ ｜ 催化劑：❌ ｜ 功能槽：🔧 工具槽 ｜ KubeJS 支援：❌ 不讀取自訂配方


## 多方塊：永凍聖殿（`permafrost_pantheon`）
- `permafrost_pantheon`：物品：✅ 不限格數 ｜ 多流體：✅ ｜ AE 鍵（`generic_key_*`）：✅（樣板模式） ｜ 化學品（`chemical_*`）：✅（樣板模式 + `appmek`） ｜ 專屬參數：`.order()`、 `.minTier()`、 `.requirement()` ｜ KubeJS 支援：✅ **完整支援**


## 重點說明
- **繁櫻織夢儀（`sakura_dreamweaver`）**：具備 16+16 物品格與 4×4（16+16）**AE2 Generic Key 格**。完整支援 `.genericKeyInputs()`／`.genericKeyOutputs()`、多流體輸入（`.fluidInput()` + `.fluidInputs()`）、流體輸出（`.fluidOutput()`）以及 Mekanism 化學品（`.chemicalInput(s)`／`.chemicalOutput(s)` 或 `SakuraKey.chemicalKey(...)`，需同時安裝 `mekanism` 與 `appmek`）。織夢儀沒有催化劑槽。
- **永凍聖殿（`permafrost_pantheon`）**：
  - **純物品／流體配方** 可同時在 **ME 樣板模式** 與 **手動 I/O 單元模式**（物品／流體輸入輸出單元）運作。
  - 包含 **`generic_key_inputs`／`generic_key_outputs`** 或 **`chemical_input(s)`／`chemical_output(s)`** 的配方需透過 **ME 樣板模式**（連接至 ME 網路的樣板單元）執行，其中化學品會透過 Applied Mekanistics 的 `MekanismKey` 匹配與輸出。
- **化學品儲罐機器（`sakura_phasor`、`sakura_bottling_station`、`sakura_vacuum_station`）**：安裝 Mekanism 時，`sakura_phasor` 具備 1 個化學品輸入槽與 1 個輸出槽、`sakura_bottling_station` 僅有 1 個輸入槽、`sakura_vacuum_station` 僅有 1 個輸出槽（管道／儲罐交互不需 `appmek`；安裝 `appmek` 後可搭配 AE 輸出卡自動回流至 ME）。在這三台機器撰寫自訂配方時，請遵守各機器的化學品槽位配置。
- **催化劑（`.catalyst()`）**：只有 **繁櫻培育儀** 和 **繁櫻汐影儀** 有催化劑格。在其他機器加上催化劑，配方會永遠無法執行。
- **繁櫻培育儀**：沒有一般物品輸入格，配方的「原料陣列」請留空 `[]`，改用 `.catalyst()` 指定催化劑（不會消耗）。
- **繁櫻百匯儀**：只有在玩家設定白名單後才會運作，且功能槽需要放空白模塊（或村民工作站方塊物品 ID）。
- **繁櫻碎星儀與繁櫻共鳴儀**：採用專屬的工具破壞方塊／共鳴邏輯，不會執行自訂的 `SakuraMachineRecipe`。

## 配方的優先順序
單方塊機器尋找配方時：
1. 如果玩家啟用了 **白名單**：只找產物符合白名單的配方。
2. 否則先找 **資料包／KubeJS 配方**（你寫的配方優先！）。
3. 都沒有才退回模組內建的「動態配方」（例如自動讀取原版熔爐、Mekanism 的配方）。

因此你可以用 KubeJS 配方 **覆蓋** 內建行為，例如在繁櫻鍛冶儀新增「粗鐵 → 2 鐵錠」的熔爐配方，就會優先於原版的「粗鐵 → 1 鐵錠」。
