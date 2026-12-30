---
navigation:
  title: 永冻星霜
  icon: sakuramemorial:stellar_permafrost_bucket
  parent: sakuramemorial/materials/index.md
  position: 9
item_ids:
  - sakuramemorial:stellar_permafrost_bucket
---
# 永冻星霜

<ItemImage id="sakuramemorial:stellar_permafrost_bucket" scale="3" />

**永冻星霜**（<ItemLink id="sakuramemorial:stellar_permafrost_bucket" />）是繁樱幻忆的终局 **T3 冷却液**——深邃星蓝与极寒冰白交织的微发光超低温流体，内部悬浮着细碎的星尘与冰晶。

## 合成方式
在 [繁樱织梦仪](../machines/sakura_dreamweaver.md) 的功能槽放入 <ItemLink id="sakuramemorial:blank_module" />：
- **流体输入**：**4,000 mB** <ItemLink id="sakuramemorial:glacial_aether_bucket" />（霜华灵液）+ **1,000 mB** <ItemLink id="sakuramemorial:powder_snow_bucket" />（细雪流体，纯流体输入、无需额外消耗铁桶）
- **物品输入**：**1×** <ItemLink id="sakuramemorial:miracle_matter" />（奇迹物质）+ **1×** <ItemLink id="sakuramemorial:sakura_dye" />（繁樱染料）
- **流体输出**：**1,000 mB 永冻星霜**

## 用途与专属限制
- **星界聚能塔专属 T3 冷却液**：输入至 [星界聚能塔](../multiblocks/astral_convergence_spire.md) 背墙的 <ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" /> 中使用。
  - **发电效能倍率**：**`×64`**（最高消耗优先级：`T3 → T2 → T1`，耗尽后自动无缝降级）
  - **消耗速率**：**`125 mB / 秒`**（每 **20 ticks** 扣除一次）
- **终局合成流体**：用于制作 <ItemLink id="sakuramemorial:miracle_wafer" />、<ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" /> 以及各类 **溟瀚阶** 多方块单元。
- **禁止用于普通繁樱聚能仪**：永冻星霜的超低温能级远超小型单方块设备承受极限，**无法输入普通 [繁樱聚能仪](../machines/sakura_generator.md)**（普通发电机仅支持水与霜华灵液）。
- **世界内特性**：倒出后拥有 **15 级亮度**，且会对站在其中的生物持续施加如同细雪般的极寒冻伤效果。
