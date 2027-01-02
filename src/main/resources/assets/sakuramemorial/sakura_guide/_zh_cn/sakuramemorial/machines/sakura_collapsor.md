---
navigation:
  title: 繁樱坍缩仪
  icon: sakuramemorial:sakura_collapsor
  parent: sakuramemorial/machines/index.md
  position: 15
item_ids:
  - sakuramemorial:sakura_collapsor
---
# 繁樱坍缩仪

<ItemImage id="sakuramemorial:sakura_collapsor" scale="3" />

把大量物质 **压缩成一点**：物质球、奇点、以及其他模组的“压缩机奇点”。

## 一眼看懂
| 项目 | 内容 |
| :--- | :--- |
| 输入／输出 | 16 格 ／ 8 格 |
| 流体槽 | 1 输入（容量是一般机器的 **4 倍**） |
| 功能槽 | ✅ |

## 可用模块
| 模块 | 用途 | 需要模组 |
| :--- | :--- | :--- |
| <ModuleLink group="ae2:matter_ball" /> | **任意 256 个物品**（或 256,000 mB 任意流体）→ 1 物质球 | — |
| <ModuleLink group="ae2:singularity" /> | 物质球 → 奇点 | — |
| <ModuleLink group="data_energistics:singularity_block" /> | 奇点 → 奇点方块 | Data Energistics |
| <ModuleLink group="extendedcrafting:compressor" /> | 量子压缩机奇点 | Extended Crafting |
| <ModuleLink group="avaritia:compressor" /> | 中子态素压缩机奇点 | Re:Avaritia |

## 超大量配方也没问题
Extended Crafting 和 Avaritia 的奇点常常需要 **数千甚至数万个** 物品。坍缩仪会把投入的物品 **累积计数**（拆机器也会保留），累积到足够数量时就产出奇点。

## 防误吞保护
制作物质球时，坍缩仪默认会自动保护**工具、盔甲、附魔或改名物品、潜影盒／收纳袋等容器、充能物品、AE2 存储元件／样板、本模组模块与珍贵稀有物品**，避免不小心把贵重家当当成垃圾压掉（详细分类与额外黑白名单皆可在服务器配置中调整）。

## 合成
<RecipeFor id="sakuramemorial:sakura_collapsor" />
