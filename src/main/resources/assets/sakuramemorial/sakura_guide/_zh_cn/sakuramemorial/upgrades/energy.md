---
navigation:
  title: 能量卡
  icon: sakuramemorial:basic_energy_card
  parent: sakuramemorial/upgrades/index.md
  position: 3
item_ids:
  - sakuramemorial:basic_energy_card
  - sakuramemorial:advanced_energy_card
  - sakuramemorial:elite_energy_card
  - sakuramemorial:ultimate_energy_card
  - sakuramemorial:absolute_energy_card
  - sakuramemorial:supreme_energy_card
  - sakuramemorial:cosmic_energy_card
  - sakuramemorial:infinite_energy_card
---
# 能量卡

扩大机器 **内部电池容量**，并提高每 tick 的充放电速度。

| 卡片 | 内部容量 | 每 tick 最大传输 |
| :--- | :--- | :--- |
| （没有卡） | 32,000 AE | 容量的 25%（8,000 AE/t） |
| <ItemLink id="sakuramemorial:basic_energy_card" /> | 256K AE | 容量的 25% |
| <ItemLink id="sakuramemorial:advanced_energy_card" /> | 2.05M AE | 容量的 25% |
| <ItemLink id="sakuramemorial:elite_energy_card" /> | 16.4M AE | 容量的 25% |
| <ItemLink id="sakuramemorial:ultimate_energy_card" /> | 131M AE | 容量的 25% |
| <ItemLink id="sakuramemorial:absolute_energy_card" /> | 1.05G AE | **容量的 50%** |
| <ItemLink id="sakuramemorial:supreme_energy_card" /> | 8.39G AE | 容量的 50% |
| <ItemLink id="sakuramemorial:cosmic_energy_card" /> | 67.1G AE | 容量的 50% |
| <ItemLink id="sakuramemorial:infinite_energy_card" /> | 537G AE | **容量的 100%** |

## 我需要能量卡吗？
- **抵消加速能耗惩罚**：每安装 1 张能量卡，可 **抵消 1 张相同等级 [加速卡](acceleration.md) 带来的额外能量惩罚**，保留完整加速效果的同时回归原本耗能！
- **接著有电的 ME 网络时**：机器电不够会直接从网络拿，能量卡也能作为缓冲。
- **只用 FE 或电池供电时**：能量卡能让机器存更多电、充电更快，非常有用。
- **繁樱聚能仪**：能量卡会提高它的存储量与最大输出速度。

> 💡 一个配方所需的总能量比内部容量还大也没关系，机器会自动暂时放大电池来容纳它，不会卡住。

> ⚠️ 拿掉能量卡导致容量变小时，多出来的电会先送回 ME 网络，送不回去的部分会消失。

## 龙之进化特别加成
在 [繁樱构筑仪](../machines/sakura_fabricator.md) 放 **龙之进化聚合模块**，并装上至少 1 张 **悖论无限能量卡**，内部容量会依模块等级暴增：
基础 **2G** → 飞龙 **200G** → 神龙 **20T** → 混沌 **2E** AE！

## 合成
- 基础：<ItemLink id="sakuramemorial:blank_sakura_card" /> + AE2 **能源卡**（无序）。
- 高级以上：8 张前一阶能量卡 围绕 1 张 <ItemLink id="sakuramemorial:blank_sakura_memorial_card" />。

<RecipeFor id="sakuramemorial:basic_energy_card" />
