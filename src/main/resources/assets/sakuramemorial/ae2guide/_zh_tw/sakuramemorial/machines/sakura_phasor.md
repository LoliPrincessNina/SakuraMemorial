---
navigation:
  title: 繁櫻嬗變儀
  icon: sakuramemorial:sakura_phasor
  parent: sakuramemorial/index.md
  position: 40
---
# 繁櫻嬗變儀

相態轉換機器，採用左右鏡像佈局：**輸入流體槽 → 輸入化學品槽 → 輸入 3×3 物品槽 → 進度箭頭 → 輸出 3×3 物品槽 → 輸出化學品槽 → 輸出流體槽**。

## 可用模塊與解鎖配方

| 可用模塊 | 解鎖配方類型 | 需求聯動模組 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:melting_module" /> | 固體 → 流體（熔融岩漿/黏液、本模組熔融流體及全 7 形態固體的等量熔融：粒 10 / 幣 30 / 棒 45 / 粉·錠·寶石·板 90 / 齒輪 360 / 塊 810 mB 與 2× 粗礦） | - / AllTheOres |
| <ItemLink id="sakuramemorial:solidification_module" /> | 流體 → 固體（凝固） | - |
| <ItemLink id="sakuramemorial:ball_mold" /> / <ItemLink id="sakuramemorial:nugget_mold" /> / <ItemLink id="sakuramemorial:coin_mold" /> / <ItemLink id="sakuramemorial:ingot_mold" /> / <ItemLink id="sakuramemorial:gem_mold" /> / <ItemLink id="sakuramemorial:block_mold" /> | 熔融流體鑄造 → 岩漿/黏液球（250 mB）與塊（1000/2250 mB）、粒（10 mB）、硬幣（30 mB）、錠/寶石（90 mB）、方塊（810 mB） | - / AllTheOres |
| <ItemLink id="sakuramemorial:vaporization_module" /> | 流體 → 氣體（旋轉凝縮機蒸發） | Mekanism |
| <ItemLink id="sakuramemorial:condensation_module" /> | 氣體 → 流體（旋轉凝縮機冷凝） | Mekanism |
| <ItemLink id="sakuramemorial:sublimation_module" /> | 固體 → 氣體（化學氧化） | Mekanism |
| <ItemLink id="sakuramemorial:deposition_module" /> | 氣體 → 固體（化學結晶） | Mekanism |
| <ItemLink id="sakuramemorial:reaction_chamber_module" /> | 反應室配方 | AdvancedAE |
| <ItemLink id="sakuramemorial:eco_working_station_module" /> | ECO 小工作站配方 | ECO |
| <ItemLink id="sakuramemorial:eco_large_working_station_module" /> | ECO 大工作站純淨配方（不含第三方聯動條件） | ECO |
| <ItemLink id="sakuramemorial:entropy_reaction_chamber_module" /> | 熵變反應室配方 | AE2 Crystal Science |
| <ItemLink id="sakuramemorial:metallurgic_infuser_module" /> | 冶金灌注配方 | Mekanism |
| <ItemLink id="sakuramemorial:osmium_compressor_module" /> | 鋨壓縮配方 | Mekanism |
| <ItemLink id="sakuramemorial:purification_chamber_module" /> | 淨化配方 | Mekanism |
| <ItemLink id="sakuramemorial:chemical_injection_chamber_module" /> | 化學壓射配方 | Mekanism |
| <ItemLink id="sakuramemorial:chemical_dissolution_chamber_module" /> | 化學溶解配方 | Mekanism |
| <ItemLink id="sakuramemorial:chemical_washer_module" /> | 化學清洗配方 | Mekanism |
| <ItemLink id="sakuramemorial:pressurized_reaction_chamber_module" /> | 加壓反應配方 | Mekanism |
| <ItemLink id="sakuramemorial:isotopic_centrifuge_module" /> | 同位素離心（支援輻射化學品） | Mekanism |
| <ItemLink id="sakuramemorial:nutritional_liquifier_module" /> | 營養液化配方 | Mekanism |
| <ItemLink id="sakuramemorial:pigment_extractor_module" /> | 顏料提取配方 | Mekanism |
| <ItemLink id="sakuramemorial:painting_machine_module" /> | 上色配方 | Mekanism |
| <ItemLink id="sakuramemorial:solar_neutron_activator_module" /> | 太陽能中子活化（支援輻射化學品） | Mekanism |
| <ItemLink id="sakuramemorial:antiprotonic_nucleosynthesizer_module" /> | 反質子核合成配方 | Mekanism |
| <ItemLink id="sakuramemorial:chemical_infuser_module" /> | 雙槽化學灌注配方 | Mekanism |
| <ItemLink id="sakuramemorial:electrolytic_separator_module" /> | 電解分離配方（雙化學品輸出） | Mekanism |
| <ItemLink id="sakuramemorial:pigment_mixer_module" /> | 雙槽顏料混合配方 | Mekanism |
| <ItemLink id="sakuramemorial:thermal_evaporation_module" /> | 熱力蒸發塔流體配方 | Mekanism |
| <ItemLink id="sakuramemorial:sps_module" /> | SPS 超臨界移相器（1,000 mB 釙 → 1 mB 反物質） | Mekanism |
| <ItemLink id="sakuramemorial:canola_press_module" /> | 油菜壓榨機榨油配方 | Actually Additions |
| <ItemLink id="sakuramemorial:fermenting_barrel_module" /> | 發酵桶流體配方 | Actually Additions |
| <ItemLink id="sakuramemorial:genesis_synthesizer_module" /> | 創世合成儀配方 | Applied Generators |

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

<RecipeFor id="sakuramemorial:sakura_phasor" />

## 基礎模塊合成配方

<RecipeFor id="sakuramemorial:melting_module" />

<RecipeFor id="sakuramemorial:solidification_module" />

<RecipeFor id="sakuramemorial:decomposition_module" />
