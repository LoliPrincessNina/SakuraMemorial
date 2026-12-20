---
navigation:
  title: 並行卡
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
# 並行卡

讓機器 **一次加工好幾份** 相同的配方。時間不變，產量直接翻倍！

| 卡片 | 一次最多加工 |
| :--- | :--- |
| （沒有卡） | 1 份 |
| <ItemLink id="sakuramemorial:basic_parallel_card" /> | 4 份 |
| <ItemLink id="sakuramemorial:advanced_parallel_card" /> | 16 份 |
| <ItemLink id="sakuramemorial:elite_parallel_card" /> | 64 份 |
| <ItemLink id="sakuramemorial:ultimate_parallel_card" /> | 256 份 |
| <ItemLink id="sakuramemorial:absolute_parallel_card" /> | 1,024 份 |
| <ItemLink id="sakuramemorial:supreme_parallel_card" /> | 4,096 份 |
| <ItemLink id="sakuramemorial:cosmic_parallel_card" /> | 16,384 份 |
| <ItemLink id="sakuramemorial:infinite_parallel_card" /> | 65,536 份 |

## 需要注意的地方
- 實際的份數會受到 **原料數量**、**流體量**、以及 **輸出格放不放得下** 限制。
- 耗電量和份數成正比（做 4 份就耗 4 份的電）。
- 想要一次做很多份，記得同時裝 [容量卡](capacity.md)，否則每格最多只能放 64 個原料。

## 「每格獨立並行」的機器
下面這些機器的 **每一個輸入格都是獨立加工** 的，每格各自可以並行，最後一起完成：
- <ItemLink id="sakuramemorial:sakura_calciner" />（16 格）
- <ItemLink id="sakuramemorial:sakura_disintegrator" />（16 格）
- <ItemLink id="sakuramemorial:sakura_germinator" />（4 個催化劑格）

搭配 [自動平均分配](../automation/whitelist_redstone.md) 把原料攤到每一格，效率最高！

## 特殊機器
- **繁櫻聚能儀**：並行數 = 同時點燃的燃料份數。
- **繁櫻灌裝站／真空站**：處理一般容器時，每次可轉移 1000 mB × 並行數。

## 合成
- 基礎：<ItemLink id="sakuramemorial:blank_sakura_memorial_card" /> + 海洋之心 + 下界之星 + 終界水晶（無序）。
- 高級以上：8 張前一階並行卡 圍繞 1 張空白繁櫻幻憶卡。

<RecipeFor id="sakuramemorial:basic_parallel_card" />
