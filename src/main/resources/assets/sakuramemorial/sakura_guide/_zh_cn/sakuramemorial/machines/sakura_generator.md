---
navigation:
  title: 繁樱聚能仪
  icon: sakuramemorial:sakura_generator
  parent: sakuramemorial/machines/index.md
  position: 1
item_ids:
  - sakuramemorial:sakura_generator
---
# 繁樱聚能仪

<ItemImage id="sakuramemorial:sakura_generator" scale="3" />

烧燃料发电的发电机。**就算没有燃料，也会稳定产生 100 AE/t！**

## 一眼看懂
| 项目 | 内容 |
| :--- | :--- |
| 燃料格 | 32 格（任何可烧的固体燃料） |
| 冷却液槽 | 1 个（位于能量槽右侧、燃料槽左侧，用于提升发电效率） |
| 燃料槽 | 1 个（液体燃料） |
| 化学燃料槽 | 1 个（位于液体槽右侧，兼容 Mekanism 化学品管道／容器输入；未安装 Mekanism 时自动禁用） |
| 功能槽 | 无 |
| 电力输出 | 送进 ME 网络、充电池槽内的物品、以及从任何一面输出 FE |

## 发电规则
- **基础发电**：永远 **100 AE/t**（不需要燃料）。
- **燃料加成**：每份燃料燃烧期间，每 tick 额外 **+20 AE**。
  - 例：1 个煤炭（燃烧 1,600 tick）= 额外 32,000 AE。
  - 液体燃料以 **100 mB 为 1 份**。熔岩每 mB = 20 燃烧 tick，所以 1 桶熔岩 = 400,000 AE！
  - 化学燃料以 **10 mB 为 1 份**（不足 10 mB 时按剩余量消耗），支持并行燃烧并同样享受冷却液倍率加成。
- **内部电池满了** 会自动停机（包含基础发电），不浪费燃料与冷却液。

## 冷却液增效机制
在**冷却液槽**（位于能量槽右侧、燃料槽左侧）中注入冷却液，可直接倍增发电机的整体工作效率（基础发电与燃料发电均生效）：

| 冷却液 | 发电效率倍率 |
| :--- | :--- |
| 水 | **1.5 倍** |
| [细雪流体](../materials/coins_and_fluids.md)（<ItemLink id="sakuramemorial:powder_snow_bucket" />） | **4 倍** |
| [霜华灵液](../materials/glacial_prism.md)（<ItemLink id="sakuramemorial:glacial_aether_bucket" />） | **16 倍** |

> 💡 完整支持的燃料与冷却液清单可直接在 **JEI** 中查看。

## 支持的燃料
- **生物燃料（高优先级）**：任何带有 `#c:fuels/bio` 标签的物品（如 Mekanism 的生物燃料）会**优先于普通熔炉燃料**识别，参考 Mekanism Generators 生物发电机效率（每份提供 14,000 AE，即 700 燃烧 tick），避免被误按低效普通熔炉燃料消耗。
- **固体**：任何能放进熔炉烧的物品。⚠️ **桶子和会留下容器的物品不能放进燃料格**，请改倒进燃料槽。
- **液体**：熔岩、有“燃料桶”的流体、`#c:fuels`／`#c:liquid_fuels` 标签的流体，以及 Ender IO（Hootch、火之水、火箭燃料……）、Actually Additions（菜籽油系列）等。
- **化学品（需安装 Mekanism）**：适配 Mekanism Generators 燃气发电机可用的化学品燃料（如**乙烯**、**氢气**等，自动读取 Mekanism 化学燃料数据映射），通过液体槽右侧的**化学燃料槽**输入，支持管道自动抽取并完整享受冷却液增效与并行机制。

## 升级卡效果
| 卡片 | 效果 |
| :--- | :--- |
| 加速卡 | 燃料烧得更快、每 tick 发电更多（每份燃料总发电量 **不变**） |
| 并行卡 | 同时点燃更多份燃料（最多 65,536 份） |
| 能量卡 | 内部电池更大、输出速度更快 |
| 容量卡 | 燃料格堆叠上限、燃料槽容量变大 |
| AE 输出卡 | ❌ 不能使用 |

红石模式也能控制它的开关（包含基础发电）。界面上会显示目前发电量，例如“100 + 400 AE/t”。

## 合成
<RecipeFor id="sakuramemorial:sakura_generator" />
