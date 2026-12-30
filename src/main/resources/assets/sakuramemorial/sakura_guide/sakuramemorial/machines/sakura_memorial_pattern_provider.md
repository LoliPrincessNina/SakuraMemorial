---
navigation:
  title: Sakura Memorial Pattern Provider
  icon: sakuramemorial:sakura_memorial_pattern_provider
  parent: sakuramemorial/machines/index.md
  position: 23
item_ids:
  - sakuramemorial:sakura_memorial_pattern_provider
---
# Sakura Memorial Pattern Provider

<ItemImage id="sakuramemorial:sakura_memorial_pattern_provider" scale="3" />

A **54-slot (9×6)** ME Pattern Provider purpose-built for Sakura Memorial machines, large-stack recipes, Sakura Memorial Special Materials, and Somnium Planisphere Sub-CPUs.

## At a Glance
| Feature | Details |
| :--- | :--- |
| Pattern Slots | 54 slots (9×6, scrollable with GUI Length selector) + a 9-slot Return Inventory underneath |
| Channels | **Uses 1 channel** |
| Idle Drain | 2 AE/t |
| Push Direction | Defaults to **All Sides**; right-click with a wrench to cycle the push face (clicked face → opposite face → all sides) |
| Wrench | Right-click to cycle push direction; Sneak + Right-click to dismantle |

## Key Features
- **Atomic Full-Batch Dispatch**: Before pushing a craft, the provider checks that every ingredient (items, fluids, chemicals, and Sakura Memorial Special Materials) will fit into the target machine; if anything doesn't fit, the whole batch is held back so recipes never jam halfway.
- **Full Sakura Machine Compatibility**: Handles stacks larger than 64, delivers Blank Modules into machine input slots properly, and works seamlessly with the Sakura Dreamweaver's internal storage.
- **Return Inventory & CPU-First Returns**: Features a **9-slot Return Inventory** below the 54 pattern slots for incoming outputs; items and fluids returned to the Pattern Provider route directly to active crafting CPUs first.
- **Left Sidebar Wing**:
  - **?** — Open this guide page
  - **GUI Length** — Adjust visible pattern rows (Short / Medium / Tall / Full) with a draggable scrollbar
  - **Blocking Mode** — Avoid pushing while the target already holds ingredients
  - **Lock Crafting Mode** — Off / Lock until primary result returns / Lock on Redstone High / Lock on Redstone Low
  - **Pattern Access Terminal** — Show or hide this provider in Pattern Access Terminals
  - **Priority** — Open the Priority panel (`±1 / ±10 / ±100 / ±1000` or direct input)
  - **Unlock** — Appears when locked to manually clear the active lock

## Crafting
<RecipeFor id="sakuramemorial:sakura_memorial_pattern_provider" />
