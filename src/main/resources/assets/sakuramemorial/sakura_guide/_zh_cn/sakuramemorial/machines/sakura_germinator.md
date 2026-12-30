---
navigation:
  title: 繁樱培育仪
  icon: sakuramemorial:sakura_germinator
  parent: sakuramemorial/machines/index.md
  position: 14
item_ids:
  - sakuramemorial:sakura_germinator
---
# 繁樱培育仪

<ItemImage id="sakuramemorial:sakura_germinator" scale="3" />

**种水晶、种植物** 的机器。放进去的“种子”（催化剂）**不会被消耗**，可以无限产出！

## 一眼看懂
| 项目 | 内容 |
| :--- | :--- |
| 催化剂格 | 4 格（每格独立加工，**不消耗**） |
| 输出 | 16 格 |
| 流体槽 | 1 输入 + 1 输出（种植物时通常需要水） |
| 功能槽 | ✅ |
| 自动平均分配 | ✅ 支持（平均分配催化剂） |

## 水晶培育
把 **水晶块** 或 **母岩** 放进催化剂格，再用模块决定要长出什么：

| 模块 | 产出 | 普通水晶块 | 母岩 |
| :--- | :--- | :--- | :--- |
| <ModuleLink group="sakuramemorial:crystal" /> | 水晶 | 1 个 | **4 个** |
| <ModuleLink group="sakuramemorial:crystal_dust" /> | 水晶粉 | 1 个 | **4 个** |
| <ModuleLink group="sakuramemorial:crystal_cluster" /> | 水晶簇 | ❌ | 1 个 |
| <ModuleLink group="sakuramemorial:large_crystal_bud" /> | 大型水晶芽 | ❌ | 1 个 |
| <ModuleLink group="sakuramemorial:medium_crystal_bud" /> | 中型水晶芽 | ❌ | 1 个 |
| <ModuleLink group="sakuramemorial:small_crystal_bud" /> | 小型水晶芽 | ❌ | 1 个 |

每次培育消耗 1,500 AE、100 tick。除了繁樱水晶，也 **自动支持** 紫水晶、AE2 赛特斯石英，以及许多 AE2 附属模组的水晶（AE2 Gravity Tech、Data Energistics、AE2 Lightning Tech、AE2 Crystal Science、Applied Generators、ExtendedAE、ECO、Time Tech、Molecular Manipulator……）。

## 植物种植
| 模块 | 用途 | 需要模组 |
| :--- | :--- | :--- |
| <ModuleLink group="sakuramemorial:planting" /> | 树苗、种子、花、水生植物、珊瑚……自动适配原版与模组植物 | — |
| <ModuleLink group="immersiveengineering:cloche" /> | 钟罩 | Immersive Engineering |

- 树苗会产出原木、树叶等；种子会产出作物。
- **樱花树苗** 会额外产出 **繁樱染料**！
- **苔藓块** 会长出原版对苔藓使用骨粉的所有产物（包含苔藓块、苔藓地毯、矮草丛、高草丛、杜鹃花丛与盛开的杜鹃花丛）。
- **幽匿块** 会长出幽匿系列方块（幽匿块、幽匿脉络、幽匿感测体、幽匿催发体与幽匿尖啸体）。
- 也支持 Mystical Agriculture 的种子（产出精华）。

## 催化剂与升级卡
催化剂格默认 **每格只能放 1 个**，每格每次产出 1 份。想要更多？
1. 装 [容量卡](../upgrades/capacity.md) 提高催化剂格上限（最多 65,536）。
2. 装 [并行卡](../upgrades/parallel.md)：每格的并行份数 = min(并行数, 该格催化剂数量)。

## 合成
<RecipeFor id="sakuramemorial:sakura_germinator" />
