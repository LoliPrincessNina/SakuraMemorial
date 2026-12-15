---
navigation:
  title: 繁櫻模造儀
  icon: sakuramemorial:sakura_synthesizer
  parent: sakuramemorial/index.md
  position: 44
---
# 繁櫻模造儀

精密壓印、塑形與打包/拆解機器，配備 3×3 輸入與 3×3 輸出槽。

## 可用模塊與解鎖配方

| 可用模塊 | 解鎖配方類型 | 需求聯動模組 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:enlightened_astral_press" /> | 壓印印刷輝光星宇電路 | - |
| <ItemLink id="sakuramemorial:sakura_memorial_press" /> | 壓印印刷繁櫻幻憶電路 | - |
| <ItemLink id="sakuramemorial:cosmilite_press" /> | 通用壓印（可替代任意 AE2 / 本模組壓印模板） | - |
| <ItemLink id="sakuramemorial:circuit_cutter_module" /> | 電路切片機配方 | ExtendedAE |
| <ItemLink id="sakuramemorial:circuit_cutter_plus_module" /> | 超級電路切片機配方 | ExtendedAE Plus |
| <ItemLink id="sakuramemorial:packing_mold_2x2" /> / <ItemLink id="sakuramemorial:packing_mold_3x3" /> | 通用單材料 2×2（4 個）/ 3×3（9 個）工作台合成適配 | - |
| <ItemLink id="sakuramemorial:unpacking_mold" /> | 通用單材料 2×2 / 3×3 合成反向解壓配方 | - |
| <ItemLink id="sakuramemorial:plate_mold" /> / <ItemLink id="sakuramemorial:rod_mold" /> / <ItemLink id="sakuramemorial:gear_mold" /> | 板（1→1）、棒（1→2；另含 4 烈焰粉→烈焰棒、6 風彈→旋風棒）、齒輪（4→1） | - / AllTheOres |
| <ItemLink id="sakuramemorial:coin_mold" /> | 硬幣壓印：3 粒 → 1 幣，或 1 錠/寶石 → 3 幣（銅/鐵/金/鑽石/下界合金/繁櫻幻憶） | - |
| <ItemLink id="sakuramemorial:nugget_mold" /> / <ItemLink id="sakuramemorial:ingot_mold" /> / <ItemLink id="sakuramemorial:gem_mold" /> / <ItemLink id="sakuramemorial:block_mold" /> / <ItemLink id="sakuramemorial:wire_mold" /> / <ItemLink id="sakuramemorial:ball_mold" /> | 對應成型模具壓製配方 | - |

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

<RecipeFor id="sakuramemorial:sakura_synthesizer" />
