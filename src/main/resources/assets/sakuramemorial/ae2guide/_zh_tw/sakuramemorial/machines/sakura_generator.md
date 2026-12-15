---
navigation:
  title: 繁櫻發電儀
  icon: sakuramemorial:sakura_generator
  parent: sakuramemorial/index.md
  position: 18
item_ids:
  - sakuramemorial:sakura_generator
---
# 繁櫻發電儀

可直接向 ME 網路注入 AE 能量的 24 格並行雙模式發電機（24 格固體燃料欄 + 1 個燃料流體槽）。

## 發電機制
- **無燃料被動發電**：即使沒有任何燃料，也能穩定向 ME 網路輸出 **100 AE/t**。
- **並行燃燒與防刷電**：依據並行卡等級同時點燃並即時扣除最多 **256 份** 固體／流體燃料（每份流體 100 mB），剩餘燃燒時間持久化儲存於 NBT，杜絕取出刷電。
- **燃料支援**：
  - **固體燃料**：任意可燃固體物品（24 格物品欄嚴格拒絕桶裝燃料與帶返還容器的物品）。
  - **流體燃料**：原版岩漿（20 ticks/mB）、任意可燃桶裝流體、`#c:fuels`／`#c:liquid_fuels`，以及 Ender IO 與 Actually Additions 的各類燃料油。

## 適配升級卡
- **加速卡**：提升燃燒速率與單 tick 追加輸出（總能量嚴格守恆）。
- **並行卡**：提升單輪同時點燃消耗的燃料份數（最高 256x）。
- **能量卡**：提升內部能量緩存上限與最大輸出速率。
- **容量卡**：同步擴展流體槽上限（最高 8,192,000 mB）與 24 格固體燃料堆疊上限（最高 8,192）。

## 合成配方

<RecipeFor id="sakuramemorial:sakura_generator" />
