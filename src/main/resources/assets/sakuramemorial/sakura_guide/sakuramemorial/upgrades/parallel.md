---
navigation:
  title: Parallel Cards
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
# Parallel Cards

Lets a machine craft **multiple copies of the same recipe at once**. Same time, multiplied output!

| Card | Max Copies per Craft |
| :--- | :--- |
| (No card) | 1 |
| <ItemLink id="sakuramemorial:basic_parallel_card" /> | 4 |
| <ItemLink id="sakuramemorial:advanced_parallel_card" /> | 16 |
| <ItemLink id="sakuramemorial:elite_parallel_card" /> | 64 |
| <ItemLink id="sakuramemorial:ultimate_parallel_card" /> | 256 |
| <ItemLink id="sakuramemorial:absolute_parallel_card" /> | 1,024 |
| <ItemLink id="sakuramemorial:supreme_parallel_card" /> | 4,096 |
| <ItemLink id="sakuramemorial:cosmic_parallel_card" /> | 16,384 |
| <ItemLink id="sakuramemorial:infinite_parallel_card" /> | 65,536 |

## Things to Keep in Mind
- Actual batch size is limited by **available ingredients**, **fluid amount**, and **output space**.
- Energy cost scales linearly with batch size (4 copies cost 4× the power).
- To run huge batches at once, pair these with [Capacity Cards](capacity.md) — otherwise each slot tops out at 64 items.

## Per-Slot Parallel Machines
These machines process **each input slot independently**, letting every slot run in parallel at the same time:
- <ItemLink id="sakuramemorial:sakura_calciner" /> (16 slots)
- <ItemLink id="sakuramemorial:sakura_disintegrator" /> (16 slots)
- <ItemLink id="sakuramemorial:sakura_germinator" /> (4 Catalyst Slots)

Turn on [Auto-Balance](../automation/whitelist_redstone.md) to spread ingredients evenly across every slot for top speed!

## Special Machines
- **Sakura Generator**: parallel count = how many fuel items burn at the same time.
- **Sakura Bottling Station / Vacuum Station**: for regular containers, transfers 1,000 mB × parallel count per operation.

## Crafting
- Base tier: <ItemLink id="sakuramemorial:blank_sakura_memorial_card" /> + Heart of the Sea + Nether Star + End Crystal (shapeless).
- Advanced and above: surround 1 Blank Sakura Memorial Card with 8 cards of the previous tier.

<RecipeFor id="sakuramemorial:basic_parallel_card" />
