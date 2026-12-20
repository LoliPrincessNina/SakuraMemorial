---
navigation:
  title: 电路、处理器与压印模板
  icon: sakuramemorial:sakura_memorial_processor
  parent: sakuramemorial/materials/index.md
  position: 6
item_ids:
  - sakuramemorial:enlightened_astral_press
  - sakuramemorial:sakura_memorial_press
  - sakuramemorial:cosmilite_press
  - sakuramemorial:printed_enlightened_astral_circuit
  - sakuramemorial:printed_sakura_memorial_circuit
  - sakuramemorial:sakura_memorial_processor
---
# 电路、处理器与压印模板

<ItemImage id="sakuramemorial:sakura_memorial_processor" scale="2" />

<ItemLink id="sakuramemorial:sakura_memorial_processor" /> 是高阶机器、升级卡与能源元件的核心零件。做法和 AE2 的处理器完全一样：**压印模板 → 印刷电路 → 组装处理器**。

## 1. 取得压印模板
| 模板 | 取得方式 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_memorial_press" /> | 挖 AE2 陨石里的 **神秘方块** 会额外掉落；或用合成（需要繁樱幻忆合金与 AE2 三种处理器模板） |
| <ItemLink id="sakuramemorial:enlightened_astral_press" /> | 挖神秘方块额外掉落；或用合成（需要辉光星宇锭、硅压印模板、繁樱水晶块） |
| <ItemLink id="sakuramemorial:cosmilite_press" /> | 合成。**万用模板**，可以代替任何 AE2 或本模组的压印模板！ |

> 💡 压印模板可以在 AE2 压印器（或繁樱模造仪）用 **铁块** 复制。

<RecipeFor id="sakuramemorial:sakura_memorial_press" />

<RecipeFor id="sakuramemorial:enlightened_astral_press" />

<RecipeFor id="sakuramemorial:cosmilite_press" />

## 2. 压印电路
在 **AE2 压印器** 或 [繁樱模造仪](../machines/sakura_synthesizer.md)（功能槽直接放压印模板）：
- 繁樱幻忆压印模板 + 繁樱幻忆合金 → <ItemLink id="sakuramemorial:printed_sakura_memorial_circuit" />
- 辉光星宇压印模板 + 辉光星宇锭 → <ItemLink id="sakuramemorial:printed_enlightened_astral_circuit" />

## 3. 组装处理器
在 **AE2 压印器**，或 [繁樱汇铸仪](../machines/sakura_polymerizer.md) + <ModuleLink group="ae2:processor" />：
- 印刷繁樱幻忆电路 + <ItemLink id="sakuramemorial:glacial_prism" /> + 印刷辉光星宇电路 → **繁樱幻忆处理器**
