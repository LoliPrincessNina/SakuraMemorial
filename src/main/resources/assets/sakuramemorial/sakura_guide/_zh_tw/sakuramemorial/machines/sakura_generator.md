---
navigation:
  title: 繁櫻聚能儀
  icon: sakuramemorial:sakura_generator
  parent: sakuramemorial/machines/index.md
  position: 1
item_ids:
  - sakuramemorial:sakura_generator
---
# 繁櫻聚能儀

<ItemImage id="sakuramemorial:sakura_generator" scale="3" />

燒燃料發電的發電機。**就算沒有燃料，也會穩定產生 100 AE/t！**

## 一眼看懂
| 項目 | 內容 |
| :--- | :--- |
| 燃料格 | 32 格（任何可燒的固體燃料） |
| 燃料槽 | 1 個（液體燃料） |
| 功能槽 | 無 |
| 電力輸出 | 送進 ME 網路、充電池槽內的物品、以及從任何一面輸出 FE |

## 發電規則
- **基礎發電**：永遠 **100 AE/t**（不需要燃料）。
- **燃料加成**：每份燃料燃燒期間，每 tick 額外 **+20 AE**。
  - 例：1 個煤炭（燃燒 1,600 tick）= 額外 32,000 AE。
  - 液體燃料以 **100 mB 為 1 份**。熔岩每 mB = 20 燃燒 tick，所以 1 桶熔岩 = 400,000 AE！
- **內部電池滿了** 會自動停機（包含基礎發電），不浪費燃料。

## 支援的燃料
- **固體**：任何能放進熔爐燒的物品。⚠️ **桶子和會留下容器的物品不能放進燃料格**，請改倒進燃料槽。
- **液體**：熔岩、有「燃料桶」的流體、`#c:fuels`／`#c:liquid_fuels` 標籤的流體，以及 Ender IO（Hootch、火之水、火箭燃料……）、Actually Additions（菜籽油系列）等。

## 升級卡效果
| 卡片 | 效果 |
| :--- | :--- |
| 加速卡 | 燃料燒得更快、每 tick 發電更多（每份燃料總發電量 **不變**） |
| 並行卡 | 同時點燃更多份燃料（最多 65,536 份） |
| 能量卡 | 內部電池更大、輸出速度更快 |
| 容量卡 | 燃料格堆疊上限、燃料槽容量變大 |
| AE 輸出卡 | ❌ 不能使用 |

紅石模式也能控制它的開關（包含基礎發電）。介面上會顯示目前發電量，例如「100 + 400 AE/t」。

## 合成
<RecipeFor id="sakuramemorial:sakura_generator" />
