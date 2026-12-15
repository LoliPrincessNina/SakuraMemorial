---
navigation:
  title: 繁櫻解絡儀
  icon: sakuramemorial:sakura_disintegrator
  parent: sakuramemorial/index.md
  position: 45
---
# 繁櫻解絡儀

多模組粉碎與分解機器，配備 3×3 輸入/輸出槽與流體槽。

## 可用模塊與解鎖配方

| 可用模塊 | 解鎖配方類型 | 需求聯動模組 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:ae_crushing_module" /> | AE2 壓印器單物品粉碎與本模組粉碎配方（含烈焰棒 → 4 烈焰粉、旋風棒 → 6 風彈） | - |
| <ItemLink id="sakuramemorial:decomposition_module" /> | 處理器與繁櫻幻憶合金分解配方 | - |
| <ItemLink id="sakuramemorial:mekanism_crushing_module" /> | 粉碎機（Crusher）配方 | Mekanism |
| <ItemLink id="sakuramemorial:enderio_crushing_module" /> | SAG 磨粉機（SAG Mill）配方 | Ender IO |
| <ItemLink id="sakuramemorial:actually_additions_crushing_module" /> | 粉碎機（Crusher）配方（含副產物） | Actually Additions |
| <ItemLink id="sakuramemorial:meteorite_dissociator_module" /> | 隕石解離配方 | ECOP |
| <ItemLink id="sakuramemorial:crystal_pulverizer_module" /> | 水晶粉碎機配方 | AE2 Crystal Science |
| <ItemLink id="sakuramemorial:pulse_centrifuge_module" /> | 脈衝離心機配方 | AE2 Crystal Science |
| <ItemLink id="sakuramemorial:precision_sawmill_module" /> | 精密鋸木機配方（支援副產物概率產出） | Mekanism |
| <ItemLink id="sakuramemorial:recycler_module" /> | 回收機配方（支援概率產出） | Mekanism: MoreMachine |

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

<RecipeFor id="sakuramemorial:sakura_disintegrator" />

## 基礎模塊合成配方

<RecipeFor id="sakuramemorial:ae_crushing_module" />
