---
navigation:
  title: 加速卡
  icon: sakuramemorial:basic_acceleration_card
  parent: sakuramemorial/upgrades/index.md
  position: 1
item_ids:
  - sakuramemorial:basic_acceleration_card
  - sakuramemorial:advanced_acceleration_card
  - sakuramemorial:elite_acceleration_card
  - sakuramemorial:ultimate_acceleration_card
  - sakuramemorial:absolute_acceleration_card
  - sakuramemorial:supreme_acceleration_card
  - sakuramemorial:cosmic_acceleration_card
  - sakuramemorial:infinite_acceleration_card
---
# 加速卡

让机器 **做得更快**。但天下没有白吃的午餐：速度变快的同时，**每次加工消耗的总能量也会增加**。

| 卡片 | 速度 | 每次加工耗能 |
| :--- | :--- | :--- |
| （没有卡） | 1 倍 | 1 倍 |
| <ItemLink id="sakuramemorial:basic_acceleration_card" /> | 2 倍 | 1.5 倍 |
| <ItemLink id="sakuramemorial:advanced_acceleration_card" /> | 4 倍 | 2 倍 |
| <ItemLink id="sakuramemorial:elite_acceleration_card" /> | 8 倍 | 4 倍 |
| <ItemLink id="sakuramemorial:ultimate_acceleration_card" /> | 16 倍 | 6 倍 |
| <ItemLink id="sakuramemorial:absolute_acceleration_card" /> | 32 倍 | 10 倍 |
| <ItemLink id="sakuramemorial:supreme_acceleration_card" /> | 64 倍 | 16 倍 |
| <ItemLink id="sakuramemorial:cosmic_acceleration_card" /> | 128 倍 | 24 倍 |
| <ItemLink id="sakuramemorial:infinite_acceleration_card" /> | **固定 1 tick 完成** | 32 倍 |

## 白话解释
- 一个原本要 200 tick（10 秒）的配方，装上基础加速卡后只要 100 tick。
- 但它的总耗能变成 1.5 倍，而且在一半的时间内用完，所以 **每秒耗电** 会变成原本的 **3 倍**。
- 加工时间最少 1 tick；**悖论无限加速卡** 会让任何配方都在 1 tick 内完成（Jade 会显示“⚡ 超频”）。
- **省电技巧**：每安装 1 张 **同等级** 的 [能量卡](energy.md)，可以抵消 1 张同等级加速卡带来的能量惩罚！

## 特殊机器
- **繁樱凝能仪**：每格充电速度 = 500 AE/t × 速度倍率；悖论无限加速卡等于瞬间充满。不额外增加耗能。
- **繁樱聚能仪**：燃料烧得更快、每 tick 发电更多，但 **每份燃料的总发电量不变**。

## 合成
- 基础：<ItemLink id="sakuramemorial:blank_sakura_card" /> + AE2 **加速卡**（无序）。
- 高级以上：8 张前一阶加速卡 围绕 1 张 <ItemLink id="sakuramemorial:blank_sakura_memorial_card" />。

<RecipeFor id="sakuramemorial:basic_acceleration_card" />

<RecipeFor id="sakuramemorial:advanced_acceleration_card" />
