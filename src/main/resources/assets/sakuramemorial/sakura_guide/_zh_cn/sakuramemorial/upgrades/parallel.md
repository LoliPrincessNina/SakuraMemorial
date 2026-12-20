---
navigation:
  title: 并行卡
  icon: sakuramemorial:basic_parallel_card
  parent: sakuramemorial/upgrades/index.md
  position: 2
item_ids:
  - sakuramemorial:basic_parallel_card
  - sakuramemorial:advanced_parallel_card
  - sakuramemorial:elite_parallel_card
  - sakuramemorial:ultimate_parallel_card
  - sakuramemorial:absolute_parallel_card
  - sakuramemorial:supreme_parallel_card
  - sakuramemorial:cosmic_parallel_card
  - sakuramemorial:infinite_parallel_card
---
# 并行卡

让机器 **一次加工好几份** 相同的配方。时间不变，产量直接翻倍！

| 卡片 | 一次最多加工 |
| :--- | :--- |
| （没有卡） | 1 份 |
| <ItemLink id="sakuramemorial:basic_parallel_card" /> | 4 份 |
| <ItemLink id="sakuramemorial:advanced_parallel_card" /> | 16 份 |
| <ItemLink id="sakuramemorial:elite_parallel_card" /> | 64 份 |
| <ItemLink id="sakuramemorial:ultimate_parallel_card" /> | 256 份 |
| <ItemLink id="sakuramemorial:absolute_parallel_card" /> | 1,024 份 |
| <ItemLink id="sakuramemorial:supreme_parallel_card" /> | 4,096 份 |
| <ItemLink id="sakuramemorial:cosmic_parallel_card" /> | 16,384 份 |
| <ItemLink id="sakuramemorial:infinite_parallel_card" /> | 65,536 份 |

## 需要注意的地方
- 实际的份数会受到 **原料数量**、**流体量**、以及 **输出格放不放得下** 限制。
- 耗电量和份数成正比（做 4 份就耗 4 份的电）。
- 想要一次做很多份，记得同时装 [容量卡](capacity.md)，否则每格最多只能放 64 个原料。

## “每格独立并行”的机器
下面这些机器的 **每一个输入格都是独立加工** 的，每格各自可以并行，最后一起完成：
- <ItemLink id="sakuramemorial:sakura_calciner" />（16 格）
- <ItemLink id="sakuramemorial:sakura_disintegrator" />（16 格）
- <ItemLink id="sakuramemorial:sakura_germinator" />（4 个催化剂格）

搭配 [自动平均分配](../automation/whitelist_redstone.md) 把原料摊到每一格，效率最高！

## 特殊机器
- **繁樱聚能仪**：并行数 = 同时点燃的燃料份数。
- **繁樱灌装站／真空站**：处理一般容器时，每次可转移 1000 mB × 并行数。

## 合成
- 基础：<ItemLink id="sakuramemorial:blank_sakura_memorial_card" /> + 海洋之心 + 下界之星 + 末影水晶（无序）。
- 高级以上：8 张前一阶并行卡 围绕 1 张空白繁樱幻忆卡。

<RecipeFor id="sakuramemorial:basic_parallel_card" />
