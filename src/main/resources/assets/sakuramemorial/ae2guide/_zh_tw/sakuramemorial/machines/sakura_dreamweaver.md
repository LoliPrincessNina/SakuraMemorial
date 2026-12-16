---
navigation:
  title: 繁櫻織夢儀
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/index.md
  position: 22
item_ids:
  - sakuramemorial:sakura_dreamweaver
  - sakuramemorial:lightning_assembly_module
  - sakuramemorial:lightning_simulation_module
  - sakuramemorial:overload_processing_module
  - sakuramemorial:data_reassembler_module
  - sakuramemorial:data_integrated_charger_module
  - sakuramemorial:gravity_factory_module
  - sakuramemorial:create_compacting_module
  - sakuramemorial:create_compacting_heated_module
  - sakuramemorial:create_compacting_superheated_module
  - sakuramemorial:create_mixing_module
  - sakuramemorial:create_mixing_heated_module
  - sakuramemorial:create_mixing_superheated_module
  - sakuramemorial:create_sequenced_assembly_module
---

# 繁櫻織夢儀（Sakura Dreamweaver）

**繁櫻織夢儀**是本模組專為「多型態 AE 鍵」與跨模組高階合成打造的旗艦級多功機器，能同時處理物品、流體與各類非物品／非流體 AE 鍵。

## 槽位配置與專屬擴展槽
- **雙輸入／雙輸出流體槽**：兩側各提供 2 個獨立流體儲罐，不可存入相同流體。
- **2×4 專屬 AE 鍵槽（輸入與輸出各 8 格）**：僅接受非物品、非流體的 AE 鍵（[特殊材料](../ae_keys.md)、化學品、閃電、數據能源 AE 鍵、引力子等），保留化學品儲罐互動與 AE 輸出卡回流。
- **4×4 物品輸入／輸出槽**：對稱配置，支援容量卡擴容與並行處理。
- **倍增卡槽（進度箭頭上方）**：放入數據能源的**倍增卡**（`data_energistics:multiplication_card`），所有數據能源配方自動享有 **2× 產出**（物品、流體、AE 鍵同步翻倍）與 **1.5× 能耗**。
- **閃電坍縮矩陣槽（進度箭頭下方）**：放入閃電科技的**閃電坍縮矩陣**（`ae2lt:lightning_collapse_matrix`），在 AE2LT 配方中允許以 **8× 高壓閃電**等量替代 **1× 超高壓閃電**。

## 預設配方（空白模塊）
在功能槽放入 <ItemLink id="sakuramemorial:blank_module" /> 時：
- `1× 繁櫻錠` ＋ `1,000 繁櫻幻憶` → `1× 繁櫻幻憶合金`
- `1× 繁櫻塊` ＋ `8,000 繁櫻幻憶` → `1× 繁櫻幻憶塊`

## 跨模組適配模塊
- **閃電科技（AE2LT）**：閃電裝配室模塊、閃電模擬室模塊、過載處理工廠模塊
- **數據能源（Data Energistics）**：數據重組器模塊、整合數據充能器模塊
- **引力科技（AE2 GVT）**：引力加工廠模塊
- **Mekanism（雙化學品配方）**：化學灌注機模塊、電解分離器模塊、顏料混合機模塊
- **機械動力（Create）**：
  - **動力塑形與動力攪拌**（常溫 / 加熱 / 超熱 3 檔嚴格不降級模塊；塑形自動排除 2×2/3×3 打包重複配方並展示於織夢儀 JEI 頁；攪拌註冊為原 JEI 頁催化劑）。
  - **序列組裝**（`create_sequenced_assembly_module`）：支援 ≤2 種流體的序列組裝配方，合併循環步驟並保留機率輸出池，展示於織夢儀 JEI 頁。

## 合成配方

<RecipeFor id="sakuramemorial:sakura_dreamweaver" />
