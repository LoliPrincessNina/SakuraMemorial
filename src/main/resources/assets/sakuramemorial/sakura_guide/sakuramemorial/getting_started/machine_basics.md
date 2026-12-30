---
navigation:
  title: Machine Basics
  icon: sakuramemorial:sakura_calciner
  parent: sakuramemorial/getting_started/index.md
  position: 3
---
# Machine Basics

Every Sakura machine has a very similar UI. Learn one, and you'll know them all!

## What's on the Screen?

| Location | Name | Purpose |
| :--- | :--- | :--- |
| Light-blue slot (top-left) | **Function Slot** | Holds a Module / Inscriber Press, etc. to pick the machine's mode. The machine won't run if this is empty. |
| Vertical bar (far left) | **Energy Bar** | Hover to see stored energy and ME Network status. |
| Under energy bar (green bolt) | **Battery Slot** | Insert a battery for standalone power. |
| Middle-left | **Input Slots** | Put ingredients here. |
| Center arrow | **Progress Bar** | Shows crafting progress; with JEI installed, click it to view all recipes for this machine. |
| Middle-right | **Output Slots** | Finished products appear here. |
| Tall slim box | **Fluid / Chemical Tank** | Stores fluids (or Mekanism chemicals). |
| Right side (5 slots) | **Upgrade Slots** | Top slot holds an AE Output Card; bottom 4 hold other upgrade cards. |
| Left tabs | **Control Buttons** | Help (`?`), redstone mode, Side IO, and recipe Whitelist. |

## 4 Conditions for a Machine to Run
As soon as all four conditions below are met, the machine starts processing automatically:
1. ✅ **Has power** (energy in the bar, or connected to a powered ME Network).
2. ✅ **Right item in the Function Slot** (skip this for machines without a Function Slot).
3. ✅ **Inputs match a valid recipe**.
4. ✅ **Room in the output slots** (or an AE Output Card is installed with space in the ME Network).

> 💡 **Removing a module does NOT reset progress** — the machine simply pauses. Swapping in a *different* module resets progress.

## How Much Fits in Each Slot?
- Normal items fit **64** per slot, and up to **2,000,000,000** (`2G`) with a [Capacity Card](../upgrades/capacity.md)!
- Fluid tanks hold **64,000 mB** (64 buckets) by default.
- Unstackable items (like tools) are always limited to 1 per slot.

## What Happens When I Break a Machine?
**Nothing drops!** A broken machine packs all of the following right inside its item:
- Energy, crafting progress, and all settings (IO, redstone, Whitelist...)
- All items, upgrade cards, modules, fluids, and chemicals

Hold **Shift** while hovering over the machine item to see what's stored inside.
A machine carrying saved data cannot stack (max stack size 1).

> ⚠️ **Want a fresh, empty machine?** Place the machine by itself in a crafting grid to "wipe" it. Be careful: **everything inside will vanish forever!** Take your items out first.

## Other Handy Features
- **Right-click a machine holding a bucket** (or other fluid container) to pour fluids in or scoop them out directly. See [Fluid & Chemical Tank Interaction](../automation/tank_interaction.md).
- Machines glow while running (light level 8), making it easy to spot which ones are busy.
- With **Jade** installed, looking at a machine shows its current recipe, remaining time, power level, and Whitelist status.

## Next Up
- [Side IO & Automation](../automation/io_configuration.md)
- [Upgrade Cards Overview](../upgrades/index.md)
