---
navigation:
  title: Side IO & Auto-Import/Export
  icon: minecraft:hopper
  parent: sakuramemorial/automation/index.md
  position: 1
---
# Side IO & Auto-Import/Export

## Opening the Panel
Click the **Side IO button** (3×3 grid icon) on the left side of the machine UI. Small blue / orange dots at the bottom of the button show when "Auto-Import" / "Auto-Export" are turned on.

## Mode for Each Side
The center of the panel shows a cross layout representing **Top, Bottom, Front, Back, Left, and Right** (relative to the machine's front face). Each square displays the neighboring block, and hovering shows which side it is.

**Left-click** cycles to the next mode; **right-click** cycles to the previous one:

| Border Color | Mode | Effect |
| :--- | :--- | :--- |
| ⬜ Gray | **Disabled** (default) | Side is closed; pipes and hoppers cannot connect |
| 🟦 Blue | **Input** | Can only **insert** ingredients from this side (into input slots / tank) |
| 🟧 Orange | **Output** | Can only **extract** outputs from this side (from output slots / tank) |
| 🟪 Purple | **Input & Output** | Allows both |

> 💡 **FE power exception**: no matter what a side is set to, FE energy cables can connect to **any side**.

## Auto-Import / Auto-Export
Two toggles sit at the top of the panel:
- **Auto-Import** (blue): actively **pulls** ingredients from inventories next to "Input" or "Input & Output" sides.
- **Auto-Export** (orange): actively **pushes** outputs into inventories next to "Output" or "Input & Output" sides.

Runs every 5 ticks (0.25 seconds), moving up to 64 items per side (more with Capacity Cards) and 16,000 mB of fluid per cycle. **No pipes needed** — just place chests right next to the machine!

## Reset
The **↺ button** in the bottom-right corner resets all six sides to "Disabled" and turns off Auto-Import / Auto-Export.

## Tips
- Want an AE2 Pattern Provider to feed the machine? Set the touching side to "Input".
- The Sakura Galvanizer is a bit special: its "Output" side only extracts **fully charged** items.
- Want to stop pipes from filling certain slots? Lock them with a [Sakura Placeholder](../tools/placeholder.md).
