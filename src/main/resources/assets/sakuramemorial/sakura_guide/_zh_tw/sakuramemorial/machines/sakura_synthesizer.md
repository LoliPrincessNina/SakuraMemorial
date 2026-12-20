---
navigation:
  title: 繁櫻模造儀
  icon: sakuramemorial:sakura_synthesizer
  parent: sakuramemorial/machines/index.md
  position: 17
item_ids:
  - sakuramemorial:sakura_synthesizer
---
# 繁櫻模造儀

<ItemImage id="sakuramemorial:sakura_synthesizer" scale="3" />

**壓印、壓縮、拆解、塑形** 一手包辦。可以當作 16 台 AE2 壓印器，也能當萬用壓縮機。

## 一眼看懂
| 項目 | 內容 |
| :--- | :--- |
| 輸入／輸出 | 16 格 ／ 16 格 |
| 功能槽 | ✅（也接受壓印模板） |
| 自動平均分配 | ✅ 支援 |

## 壓印模式：功能槽直接放壓印模板
- 任何 AE2 壓印模板（矽、邏輯、運算、工程……）→ 對應的 AE2 壓印配方。
- <ItemLink id="sakuramemorial:enlightened_astral_press" /> → 印刷輝光星宇電路。
- <ItemLink id="sakuramemorial:sakura_memorial_press" /> → 印刷繁櫻幻憶電路。
- <ItemLink id="sakuramemorial:cosmilite_press" /> → **代替任何壓印模板**！

## 模具模式
| 模塊 | 用途 |
| :--- | :--- |
| <ModuleLink group="sakuramemorial:packing_mold_2x2" /> | 萬用 2×2 壓縮（4 個 → 1 個，例如 4 石英 → 石英塊） |
| <ModuleLink group="sakuramemorial:packing_mold_3x3" /> | 萬用 3×3 壓縮（9 個 → 1 個，例如 9 鐵錠 → 鐵塊） |
| <ModuleLink group="sakuramemorial:unpacking_mold" /> | 萬用拆解（方塊 → 9 個） |
| <ModuleLink group="sakuramemorial:plate_mold" /> | 板（1 → 1）；也用於 Create 壓片配方 |
| <ModuleLink group="sakuramemorial:rod_mold" /> | 棒（1 → 2）；4 烈焰粉 → 烈焰棒、6 風彈 → 旋風棒 |
| <ModuleLink group="sakuramemorial:gear_mold" /> | 齒輪（4 → 1） |
| <ModuleLink group="sakuramemorial:coin_mold" /> | 硬幣：1 錠 → 3 枚、3 粒 → 1 枚 |
| 粒／錠／寶石／方塊／線／球模具 | 對應的塑形配方 |

> 💡 安裝 AllTheOres 時，板、棒、齒輪等模具支援更多金屬。

## 跨模組模塊
| 模塊 | 需要模組 |
| :--- | :--- |
| <ModuleLink group="extendedae:circuit_cutter" /> | ExtendedAE |
| <ModuleLink group="extendedae_plus:circuit_cutter_plus" /> | ExtendedAE Plus |
| <ModuleLink group="immersiveengineering:metal_press" /> | Immersive Engineering |
| <ModuleLink group="pneumaticcraft:assembly_drill" />、<ModuleLink group="pneumaticcraft:assembly_laser" /> | PneumaticCraft |
| <ModuleLink group="ad_astra:compressing" /> | Ad Astra |

## 小技巧
點擊進度箭頭下方的 **自動平均分配** 按鈕開啟均分後，投入或由管道／AE 輸入的原料會自動平均分散到 16 個輸入槽中（放入 [繁櫻占位符](../tools/placeholder.md) 的槽位會被跳過）。

## 合成
<RecipeFor id="sakuramemorial:sakura_synthesizer" />
