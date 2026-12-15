---
navigation:
  title: 繁樱发电仪
  icon: sakuramemorial:sakura_generator
  parent: sakuramemorial/index.md
  position: 18
item_ids:
  - sakuramemorial:sakura_generator
---
# 繁樱发电仪

可直接向 ME 网络注入 AE 能量的 24 格并行双模式发电机（24 格固体燃料栏 + 1 个燃料流体槽）。

## 发电机制
- **无燃料被动发电**：即使没有任何燃料，也能稳定向 ME 网络输出 **100 AE/t**。
- **并行燃烧与防刷电**：依据并行卡等级同时点燃并即时扣除最多 **256 份** 固体／流体燃料（每份流体 100 mB），剩余燃烧时间持久化存储于 NBT，杜绝取出刷电。
- **燃料支持**：
  - **固体燃料**：任意可燃固体物品（24 格物品栏严格拒绝桶装燃料与带返还容器的物品）。
  - **流体燃料**：原版岩浆（20 ticks/mB）、任意可燃桶装流体、`#c:fuels`／`#c:liquid_fuels`，以及 Ender IO 与 Actually Additions 的各类燃料油。

## 适配升级卡
- **加速卡**：提升燃烧速率与单 tick 追加输出（总能量严格守恒）。
- **并行卡**：提升单轮同时点燃消耗的燃料份数（最高 256x）。
- **能量卡**：提升内部能量缓存上限与最大输出速率。
- **容量卡**：同步扩展流体槽上限（最高 8,192,000 mB）与 24 格固体燃料堆叠上限（最高 8,192）。

## 合成配方

<RecipeFor id="sakuramemorial:sakura_generator" />
