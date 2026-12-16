---
navigation:
  title: 繁櫻坍縮儀
  icon: sakuramemorial:sakura_collapsor
  parent: sakuramemorial/index.md
  position: 43
---
# 繁櫻坍縮儀

高吞吐物質坍縮壓縮機器，配備 **24 格輸入槽（6×4）** 與 3 格輸出槽。

## 可用模塊與解鎖配方

| 可用模塊 | 解鎖配方類型 | 需求聯動模組 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:matter_ball_module" /> | 256 鵝卵石 → 1 物質球 | - |
| <ItemLink id="sakuramemorial:singularity_module" /> | 64 物質球 → 1 奇點 | - |
| <ItemLink id="sakuramemorial:singularity_block_module" /> | 32 奇點 → 1 奇點立方 | Data Energistics |
| <ItemLink id="sakuramemorial:ec_compressor_module" /> | 量子壓縮機奇點（支援 >64 累積進度緩存，催化劑不消耗） | Extended Crafting |
| <ItemLink id="sakuramemorial:avaritia_compressor_module" /> | 中子態素壓縮機奇點（支援 >64 累積進度緩存） | Re-Avaritia |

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

<RecipeFor id="sakuramemorial:sakura_collapsor" />

## 基礎模塊合成配方

<RecipeFor id="sakuramemorial:matter_ball_module" />

<RecipeFor id="sakuramemorial:singularity_module" />
