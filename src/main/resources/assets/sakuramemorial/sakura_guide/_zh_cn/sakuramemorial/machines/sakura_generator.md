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
| 燃料槽 | 1 个（液体燃料） |
| 功能槽 | 无 |
| 电力输出 | 送进 ME 网络、充电池槽内的物品、以及从任何一面输出 FE |

## 发电规则
- **基础发电**：永远 **100 AE/t**（不需要燃料）。
- **燃料加成**：每份燃料燃烧期间，每 tick 额外 **+20 AE**。
  - 例：1 个煤炭（燃烧 1,600 tick）= 额外 32,000 AE。
  - 液体燃料以 **100 mB 为 1 份**。熔岩每 mB = 20 燃烧 tick，所以 1 桶熔岩 = 400,000 AE！
- **内部电池满了** 会自动停机（包含基础发电），不浪费燃料。

## 支持的燃料
- **固体**：任何能放进熔炉烧的物品。⚠️ **桶子和会留下容器的物品不能放进燃料格**，请改倒进燃料槽。
- **液体**：熔岩、有“燃料桶”的流体、`#c:fuels`／`#c:liquid_fuels` 标签的流体，以及 Ender IO（Hootch、火之水、火箭燃料……）、Actually Additions（菜籽油系列）等。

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
