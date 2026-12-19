---
navigation:
  title: Sakura Memory Card
  icon: sakuramemorial:sakura_memory_card
  parent: sakuramemorial/tools/index.md
  position: 1
item_ids:
  - sakuramemorial:sakura_memory_card
---
# Sakura Memory Card

<ItemImage id="sakuramemorial:sakura_memory_card" scale="2" />

A settings-copy card made just for Sakura machines. Configure one machine, then **paste those exact settings** onto other machines — even an entire row at once!

> 💡 Don't confuse this with the <ItemLink id="sakuramemorial:sakura_memorial_card" /> used for upgrade cards — they serve completely different purposes (and even share the same Chinese name!).

## What Settings Can It Copy?
- **Side IO** (including Auto-Import/Export and AE Output Priority)
- **Recipe Whitelist**
- **Redstone mode**
- **Auto-Balance**

Each option can be toggled individually. It does **not** copy items, upgrade cards, or modules.

## Controls
| Action | Effect |
| :--- | :--- |
| **Shift + Right-click air** | Opens the settings menu: pick what to sync, whether chain-paste is on by default, and the chain limit (1–1,024 machines, default 64) |
| **Shift + Right-click a machine** | **Copies** that machine's settings onto the card |
| **Right-click a machine** | **Pastes** settings onto that machine (or chain-pastes if default chaining is enabled) |
| **Ctrl + Right-click a machine** | Forces **chain-paste**: starting from that machine, pastes onto all connected **machines of the same type** |

> 💡 Chain-paste only affects **loaded chunks** and will never force-load chunks.

## Crafting
Surround 1 AE2 **Memory Card** with 8 Sakura Crystals.

<RecipeFor id="sakuramemorial:sakura_memory_card" />
