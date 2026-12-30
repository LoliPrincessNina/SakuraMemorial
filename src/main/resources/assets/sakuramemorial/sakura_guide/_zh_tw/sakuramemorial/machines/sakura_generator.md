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
| 冷卻液槽 | 1 個（位於能量槽右側、燃料槽左側，用於提升發電效率） |
| 燃料槽 | 1 個（液體燃料） |
| 化學燃料槽 | 1 個（位於液體槽右側，相容 Mekanism 化學品管線／容器輸入；未安裝 Mekanism 時自動停用） |
| 功能槽 | 無 |
| 電力輸出 | 送進 ME 網路、充電池槽內的物品、以及從任何一面輸出 FE |

## 發電規則
- **基礎發電**：永遠 **100 AE/t**（不需要燃料）。
- **燃料加成**：每份燃料燃燒期間，每 tick 額外 **+20 AE**。
  - 例：1 個煤炭（燃燒 1,600 tick）= 額外 32,000 AE。
  - 液體燃料以 **100 mB 為 1 份**。熔岩每 mB = 20 燃燒 tick，所以 1 桶熔岩 = 400,000 AE！
  - 化學燃料以 **10 mB 為 1 份**（不足 10 mB 時按剩餘量消耗），支援並行燃燒並同樣享有冷卻液倍率加成。
- **內部電池滿了** 會自動停機（包含基礎發電），不浪費燃料與冷卻液。

## 冷卻液增效機制
在**冷卻液槽**（位於能量槽右側、燃料槽左側）中注入冷卻液，可直接倍增發電機的整體工作效率（基礎發電與燃料發電均生效）：

| 冷卻液 | 發電效率倍率 |
| :--- | :--- |
| 水 | **1.5 倍** |
| [細雪流體](../materials/coins_and_fluids.md)（<ItemLink id="sakuramemorial:powder_snow_bucket" />） | **4 倍** |
| [霜華靈液](../materials/glacial_prism.md)（<ItemLink id="sakuramemorial:glacial_aether_bucket" />） | **16 倍** |

> 💡 完整支援的燃料與冷卻液清單可直接於 **JEI** 中查看。

## 支援的燃料
- **生物燃料（高優先級）**：任何帶有 `#c:fuels/bio` 標籤的物品（如 Mekanism 的生物燃料）會**優先於普通熔爐燃料**識別，參考 Mekanism Generators 生物發電機效率（每份提供 14,000 AE，即 700 燃燒 tick），避免被誤按低效普通熔爐燃料消耗。
- **固體**：任何能放進熔爐燒的物品。⚠️ **桶子和會留下容器的物品不能放進燃料格**，請改倒進燃料槽。
- **液體**：熔岩、有「燃料桶」的流體、`#c:fuels`／`#c:liquid_fuels` 標籤的流體，以及 Ender IO（Hootch、火之水、火箭燃料……）、Actually Additions（菜籽油系列）等。
- **化學品（需安裝 Mekanism）**：適配 Mekanism Generators 燃氣發電機可用的化學品燃料（如**乙烯**、**氫氣**等，自動讀取 Mekanism 化學燃料資料映射），透過液體槽右側的**化學燃料槽**輸入，支援管線自動抽取並完整享有冷卻液增效與並行機制。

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
