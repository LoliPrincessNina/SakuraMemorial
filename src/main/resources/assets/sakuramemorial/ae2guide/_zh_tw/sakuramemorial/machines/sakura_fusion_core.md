---
navigation:
  title: 繁櫻聚合核心
  icon: sakuramemorial:sakura_fusion_core
  parent: sakuramemorial/index.md
  position: 50
---
# 繁櫻聚合核心

*（需安裝 **龍之研究 Draconic Evolution** —— 未安裝時自動隱藏）*

高速 AE2 單方塊聚合合成機器，配備 **9×4（36 格）加總輸入槽** 與 **2×4（8 格）輸出槽**，以 AE 能量替代龍之研究的多方塊聚合合成裝置。

## 可用模具與解鎖配方

在 **繁櫻迴流儀** 的功能槽放入 <ItemLink id="sakuramemorial:blank_module" /> 後逐級遞進製作。高階模具**向下相容**所有低階聚合配方：

| 可用模具 | 解鎖聚合等級 | 迴流儀合成材料 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:basic_fusion_mold" /> | 基礎（Draconium） | 空白模具 × 1 + 基礎注入器 × 36 |
| <ItemLink id="sakuramemorial:wyvern_fusion_mold" /> | 飛龍（及以下） | 模具: 基礎聚合 × 1 + 飛龍注入器 × 36 |
| <ItemLink id="sakuramemorial:draconic_fusion_mold" /> | 神龍（及以下） | 模具: 飛龍聚合 × 1 + 神龍注入器 × 36 |
| <ItemLink id="sakuramemorial:chaotic_fusion_mold" /> | 混沌（全等級） | 模具: 神龍聚合 × 1 + 混沌注入器 × 36 |

- **輸入加總檢索引擎**：自動將 36 格輸入槽內的同類物品按數量加總後統一匹配配方（支援堆疊或分散擺放）。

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

<RecipeFor id="sakuramemorial:sakura_fusion_core" />
