---
navigation:
  title: 繁櫻培育儀
  icon: sakuramemorial:sakura_germinator
  parent: sakuramemorial/machines/index.md
  position: 14
item_ids:
  - sakuramemorial:sakura_germinator
---
# 繁櫻培育儀

<ItemImage id="sakuramemorial:sakura_germinator" scale="3" />

**種水晶、種植物** 的機器。放進去的「種子」（催化劑）**不會被消耗**，可以無限產出！

## 一眼看懂
| 項目 | 內容 |
| :--- | :--- |
| 催化劑格 | 4 格（每格獨立加工，**不消耗**） |
| 輸出 | 16 格 |
| 流體槽 | 1 輸入 + 1 輸出（種植物時通常需要水） |
| 功能槽 | ✅ |
| 自動平均分配 | ✅ 支援（平均分配催化劑） |

## 水晶培育
把 **水晶塊** 或 **母岩** 放進催化劑格，再用模塊決定要長出什麼：

| 模塊 | 產出 | 普通水晶塊 | 母岩 |
| :--- | :--- | :--- | :--- |
| <ModuleLink group="sakuramemorial:crystal" /> | 水晶 | 1 個 | **4 個** |
| <ModuleLink group="sakuramemorial:crystal_dust" /> | 水晶粉 | 1 個 | **4 個** |
| <ModuleLink group="sakuramemorial:crystal_cluster" /> | 水晶簇 | ❌ | 1 個 |
| <ModuleLink group="sakuramemorial:large_crystal_bud" /> | 大型水晶芽 | ❌ | 1 個 |
| <ModuleLink group="sakuramemorial:medium_crystal_bud" /> | 中型水晶芽 | ❌ | 1 個 |
| <ModuleLink group="sakuramemorial:small_crystal_bud" /> | 小型水晶芽 | ❌ | 1 個 |

每次培育消耗 1,500 AE、100 tick。除了繁櫻水晶，也 **自動支援** 紫水晶、AE2 賽特斯石英，以及許多 AE2 附屬模組的水晶（AE2 Gravity Tech、Data Energistics、AE2 Lightning Tech、AE2 Crystal Science、Applied Generators、ExtendedAE、ECO、Time Tech、Molecular Manipulator……）。

## 植物種植
| 模塊 | 用途 | 需要模組 |
| :--- | :--- | :--- |
| <ModuleLink group="sakuramemorial:planting" /> | 樹苗、種子、花、水生植物、珊瑚……自動適配原版與模組植物 | — |
| <ModuleLink group="immersiveengineering:cloche" /> | 鐘罩 | Immersive Engineering |

- 樹苗會產出原木、樹葉等；種子會產出作物。
- **櫻花樹苗** 會額外產出 **繁櫻染料**！
- **苔蘚方塊** 會長出原版對苔蘚使用骨粉的所有產物（包含苔蘚方塊、苔蘚地毯、芒草、高草、杜鵑叢與開花的杜鵑叢）。
- **幽匿方塊** 會長出幽匿系列方塊（幽匿方塊、幽匿脈絡、幽匿感測器、幽匿催發體與幽匿尖嘯體）。
- 也支援 Mystical Agriculture 的種子（產出精華）。

## 催化劑與升級卡
催化劑格預設 **每格只能放 1 個**，每格每次產出 1 份。想要更多？
1. 裝 [容量卡](../upgrades/capacity.md) 提高催化劑格上限（最多 65,536）。
2. 裝 [並行卡](../upgrades/parallel.md)：每格的並行份數 = min(並行數, 該格催化劑數量)。

## 合成
<RecipeFor id="sakuramemorial:sakura_germinator" />
