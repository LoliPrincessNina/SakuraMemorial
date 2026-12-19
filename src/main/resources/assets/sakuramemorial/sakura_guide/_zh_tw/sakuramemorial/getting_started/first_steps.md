---
navigation:
  title: 第一步：從櫻花到第一台機器
  icon: minecraft:cherry_sapling
  parent: sakuramemorial/getting_started/index.md
  position: 2
---
# 第一步：從櫻花到第一台機器

這一頁會帶你從「剛找到櫻花樹」一路走到「做出第一台繁櫻機器並讓它動起來」。跟著做就對了！

## 步驟 1：找到櫻花樹林 🌸
櫻花樹林（Cherry Grove）是原版生物群系，通常在山上。收集：
- **櫻花樹葉**（用剪刀剪）
- **粉紅色花瓣**
- **櫻花樹苗**

## 步驟 2：做出繁櫻染料
4 片櫻花樹葉放四個角、4 份粉紅色花瓣放四個邊、1 棵櫻花樹苗放中間，一次就能得到 **16 個** 染料！

<RecipeFor id="sakuramemorial:sakura_dye" />

## 步驟 3：做出繁櫻錠
繁櫻染料 + 4 銅錠 + 2 鐵錠 + 1 金錠（無序合成）。

<RecipeFor id="sakuramemorial:sakura_ingot" />

## 步驟 4：做出繁櫻琉璃與繁櫻機器核心
繁櫻琉璃需要 AE2 的 **石英玻璃**；機器核心需要 AE2 的 **石英塊**。

<RecipeFor id="sakuramemorial:sakura_riuri" />

<RecipeFor id="sakuramemorial:sakura_machine_core" />

## 步驟 5：取得星宇錠
星宇錠是製作機器外殼的金屬，有兩條路：
- **合成**：1 顆下界之星 + 8 個 AE2 天空石粉 → **64 個** 星宇粉；再用 1 星宇粉 + 1 獄髓錠 → 1 星宇錠。
- **免費刷粉**：在 **下界** 的 **最高建築高度**，放一個 **面朝上** 的 AE2 **ME 破壞面板**（接上 ME 網路），它會像在主世界產生天空石粉一樣，持續產生 **星宇粉**！

<RecipeFor id="sakuramemorial:astral_dust" />

<RecipeFor id="sakuramemorial:astral_ingot" />

> 💡 **省錢技巧**：等你做出 [繁櫻迴流儀](../machines/sakura_refluentor.md) 後，可以用 **1000 mB 熔岩 + 1 星宇粉 + 1 鐵錠** 製作星宇錠，不必再消耗獄髓錠！（功能槽放空白模塊即可）

## 步驟 6：做出空白模塊與繁櫻匠作站
<ItemLink id="sakuramemorial:blank_module" /> 是所有模塊的原料；<ItemLink id="sakuramemorial:sakura_forger" /> 則是把空白模塊「寫入」成各種功能模塊的機器。

<RecipeFor id="sakuramemorial:blank_module" />

<RecipeFor id="sakuramemorial:sakura_forger" />

## 步驟 7：讓機器通電 ⚡
任選一種方式：
1. **接上 ME 網路**（推薦）：用 ME 線纜把機器接到「有電」的 ME 網路即可，不佔頻道。
2. **接 FE 能源線**：任何一面都能輸入 FE，**2 FE = 1 AE**。
3. **放電池**：在能量條下方的綠色閃電格放一顆充好電的 AE/FE 電池。

把滑鼠移到機器介面左側的能量條上，可以看到目前電量和 ME 網路是否連線。

## 步驟 8：做出你的第一個模塊
1. 打開繁櫻匠作站。
2. 放入 **1 個空白模塊** + **16 個繁櫻染料** + **64 個粉紅色染料**。
3. 等進度條跑完，就得到 <ModuleLink group="sakuramemorial:dyeing" />！

> 💡 不知道某個模塊要放什麼？在 JEI 裡查詢那個模塊（按 **`R`**）就能看到匠作站配方；大多數跨模組模塊的配方是「空白模塊 + 16 台原本那個模組的機器」。

## 下一步
- 想知道機器介面上每個格子的用途？→ [機器操作入門](machine_basics.md)
- 想知道接下來做什麼？→ [進度路線圖](progression.md)
