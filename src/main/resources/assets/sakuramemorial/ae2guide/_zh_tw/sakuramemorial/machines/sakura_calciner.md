---
navigation:
  title: 繁櫻鍛冶儀
  icon: sakuramemorial:sakura_calciner
  parent: sakuramemorial/index.md
  position: 41
---
# 繁櫻鍛冶儀

高速 AE2 燒煉機器，配備 **4×4 輸入** 與 **4×4 輸出** 槽。每次處理週期會**同時對所有 16 個輸入槽獨立執行燒煉**，以 **10 AE/tick** 處理原版烹飪與冶煉配方，並支援通用機械（Mekanism）電力熔爐與末影接口（EnderIO）單物品燒煉配方。

## 可用模塊與解鎖配方

| 可用模塊 | 解鎖配方類型 | 需求聯動模組 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:furnace_module" /> | 熔爐燒煉配方 | - |
| <ItemLink id="sakuramemorial:blast_furnace_module" /> | 高爐冶煉配方 | - |
| <ItemLink id="sakuramemorial:smoker_module" /> | 煙熏爐烹調配方 | - |
| <ItemLink id="sakuramemorial:campfire_module" /> | 營火烹飪配方 | - |
| <ItemLink id="sakuramemorial:mekanism_smelting_module" /> | 電力熔爐燒煉配方 | `mekanism` |
| <ItemLink id="sakuramemorial:enderio_smelting_module" /> | 合金爐單物品燒煉配方 | `enderio` |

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

<RecipeFor id="sakuramemorial:sakura_calciner" />

## 基礎模塊合成配方

<RecipeFor id="sakuramemorial:furnace_module" />

<RecipeFor id="sakuramemorial:blast_furnace_module" />

<RecipeFor id="sakuramemorial:smoker_module" />

<RecipeFor id="sakuramemorial:campfire_module" />
