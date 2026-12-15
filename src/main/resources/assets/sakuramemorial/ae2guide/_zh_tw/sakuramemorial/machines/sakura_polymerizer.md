---
navigation:
  title: 繁櫻匯鑄儀
  icon: sakuramemorial:sakura_polymerizer
  parent: sakuramemorial/index.md
  position: 46
---
# 繁櫻匯鑄儀

三輸入組裝與合金熔鑄機器，配備 3 格輸入槽與 3×3 輸出槽。

## 可用模塊與解鎖配方

| 可用模塊 | 解鎖配方類型 | 需求聯動模組 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:processor_module" /> | AE2 壓印器 3 輸入處理器組裝配方 | - |
| <ItemLink id="sakuramemorial:alloying_module_2x" /> | 雙材料合金冶煉配方 | Ender IO / Mekanism |
| <ItemLink id="sakuramemorial:alloying_module_3x" /> | 三材料合金熔鑄（繁櫻幻憶合金；安裝 Ender IO 時亦適配三料合金） | - / Ender IO / Mekanism: MoreMachine |
| <ItemLink id="sakuramemorial:ecop_processor_assembler_module" /> | ECOP 處理器組裝機配方 | ECOP |
| <ItemLink id="sakuramemorial:circuit_etcher_module" /> | 電路蝕刻機配方 | AE2 Crystal Science |
| <ItemLink id="sakuramemorial:crystal_aggregator_module" /> | 水晶聚合器配方 | AE2 Crystal Science |

## 適用升級卡效果

本機器配備 **1 個專用 AE 輸出卡槽** 與 **4 個通用升級槽**（同類升級卡取已安裝的最高等級生效）：

| 升級類別 | 基礎（無升級） | 基礎級 | 高級 | 精英 | 終極 |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **加速卡** | 1× 速度（1× 耗電） | 2× 速度（1.5× 耗電） | 8× 速度（4× 耗電） | 32× 速度（12× 耗電） | **固定 1 tick**（32× 耗電） |
| **並行卡** | 1× 並行 | 4× 並行 | 16× 並行 | 64× 並行 | 256× 並行 |
| **能量卡** | 16K AE（500 AE/t） | 400K AE（4K AE/t） | 4M AE（40K AE/t） | 32M AE（320K AE/t） | 256M AE（2.56M AE/t） |
| **容量卡** | 64 物品 / 64B 儲罐 | 128 物品 / 128B 儲罐 | 512 物品 / 512B 儲罐 | 2,048 物品 / 2,048B 儲罐 | 8,192 物品 / 8,192B 儲罐 |

**AE 輸出卡**（專用槽位）：配方完成後自動將輸出物品、流體與化學品（需安裝 `appmek`）送入 ME 網路，並解鎖介面手動 manual input/output export icon buttons (Blue = Inputs, Orange = Outputs) 匯出按鈕。

## 合成配方

<RecipeFor id="sakuramemorial:sakura_polymerizer" />

## 基礎模塊合成配方

<RecipeFor id="sakuramemorial:alloying_module_2x" />

<RecipeFor id="sakuramemorial:alloying_module_3x" />

<RecipeFor id="sakuramemorial:processor_module" />
