---
navigation:
  title: "Redstone, Whitelist & Auto-Balance"
  icon: minecraft:redstone
  parent: sakuramemorial/automation/index.md
  position: 2
---
# Redstone, Whitelist & Auto-Balance

## Redstone Mode
Click the **Redstone button** on the left side of the UI (left-click for next, right-click for previous):

| Color | Mode | Effect |
| :--- | :--- | :--- |
| Gray | **Ignore** (default) | Always runs regardless of redstone |
| Red | **Active with Signal** | Runs only with a redstone signal |
| Gold | **Active without Signal** | Runs only without a redstone signal |
| Purple | **Active on Pulse** | Runs the recipe **once** each time a signal turns on |

> 💡 The Sakura Generator also obeys redstone control (including its base generation).

## Recipe Whitelist (16 Slots)
Click the **Whitelist button** on the left to open a 4×4 panel.

### How to Configure It
- **Left-click** a slot while holding an item: sets a filter (does not consume the item — it's just a template).
- **Right-click** a slot: clears it.
- You can also **drag items or fluids straight from JEI** into the panel.
- The button at the bottom of the panel switches between **Match Components** (default) and **Ignore Components**:
  - **Match Components**: Checks both the item type and its extra data (such as enchantments, energy, or potion type).
  - **Ignore Components**: Matches normal items by type only, ignoring durability, stored energy, or custom names. Items whose type depends on their data (such as modules, potions, singularities, and spawners) still match accurately.

### Effect
As soon as **any slot** in the Whitelist is filled, the machine will:
- **Only craft recipes whose output matches the Whitelist**;
- Check slots 1 through 16 in order;
- **Completely ignore** all other recipes.

A **green dot** on the bottom-right of the Whitelist button shows it's active. Clear all slots to go back to normal mode.

### When Is It Useful?
- One ingredient has multiple possible outputs, and you only want one of them.
- The [Sakura Harmonizer](../machines/sakura_harmonizer.md) uses the Whitelist to pick which mod's variant to unify into.
- The [Sakura Emporium](../machines/sakura_emporium.md) **requires** a Whitelist to choose which trade to perform.

## Auto-Balance
**Only these machines have this feature**: Sakura Calciner, Sakura Disintegrator, Sakura Germinator, Sakura Mixer, Sakura Harmonizer, Sakura Starbreaker, and Sakura Synthesizer.

There's a small button under the progress arrow:
- **Three equal bars** = On
- **One tall bar** = Off

When turned on, ingredients placed into the machine are **spread evenly** across all input slots. Because these machines process each slot independently, spreading one big stack across 16 slots means **crafting 16 at once**!

> 💡 Want to keep a few slots out of the split? Drop a [Sakura Placeholder](../tools/placeholder.md) into them.
