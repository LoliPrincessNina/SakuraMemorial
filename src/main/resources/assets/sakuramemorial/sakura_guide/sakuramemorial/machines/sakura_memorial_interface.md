---
navigation:
  title: Sakura Memorial Interface
  icon: sakuramemorial:sakura_memorial_interface
  parent: sakuramemorial/machines/index.md
  position: 24
item_ids:
  - sakuramemorial:sakura_memorial_interface
---
# Sakura Memorial Interface

<ItemImage id="sakuramemorial:sakura_memorial_interface" scale="3" />

A high-capacity ME Interface with **36 Config filter slots + 36 Storage buffer slots (9×4)**, supporting massive per-slot stock limits without overflowing.

## At a Glance
| Feature | Details |
| :--- | :--- |
| Config / Storage Slots | 36 paired slots (9×4, paged or expanded via GUI Length) |
| Channels | **Uses 1 channel** |
| Idle Drain | 2 AE/t |
| Supported Types | Items, Fluids, Sakura Memorial Special Materials, and Mekanism Chemicals (when Applied Mekanistics is installed) |
| Wrench | Sneak + Right-click with an AE2 wrench to dismantle |

## Key Features
- **CPU-First Returns**: When external machines or pipes push outputs back into the Interface, it delivers them straight to waiting AE2 Crafting CPUs and Somnium Planisphere Sub-CPUs first before storing any remainder in the ME Network or local buffer.
- **Auto-Return Excess**: Periodically matches storage buffers to configured stock levels and returns surplus contents back to CPUs or ME Storage.
- **Controls**:
  - Click a Config slot with an item or fluid container (or drag from JEI) to set a stock target; click empty-handed to clear.
  - Click the **Cog** above a filled Config slot (or middle-click the slot) to type an exact amount with `K/M/G/T/P/E` suffixes, or scroll over the slot (`Shift` ±64, `Ctrl` ±1,000).
- **Left Sidebar Wing**:
  - **?** — Open this guide page
  - **GUI Length** — Switch between Short (1 row / 4 pages), Medium (2 rows / 2 pages), Tall (3 rows / 2 pages), and Full (all 4 rows on 1 page)
  - **CPU Priority Return** — Toggle CPU-first return routing
  - **Auto-Return Excess** — Toggle automatic excess return to ME
  - **Priority** — Open the Priority panel (`±1 / ±10 / ±100 / ±1000` or direct input)

## Crafting
<RecipeFor id="sakuramemorial:sakura_memorial_interface" />
