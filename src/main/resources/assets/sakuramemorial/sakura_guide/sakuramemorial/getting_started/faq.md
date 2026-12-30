---
navigation:
  title: FAQ & Troubleshooting
  icon: minecraft:book
  parent: sakuramemorial/getting_started/index.md
  position: 5
---
# FAQ & Troubleshooting

## 🛑 My Machine Isn't Doing Anything!
Check these in order:

| What to Check | How to Verify / Fix |
| :--- | :--- |
| **Does it have power?** | Hover over the energy bar. If it shows 0 and "ME Network: Offline", make sure your cable connects to a **powered** ME Network, or hook up FE power / insert a battery. |
| **Is the Function Slot filled?** | Machines with a Function Slot won't work if it's empty. |
| **Is it the right module?** | Each module only fits its own machine. Hover over a module to see which machine it belongs to. |
| **Is the required mod installed?** | For example, <ModuleLink group="mekanism:crushing" /> requires Mekanism — without it, the module won't go in. |
| **Do you have enough ingredients?** | Click the progress arrow in JEI to check how many inputs the recipe needs. |
| **Are the outputs full?** | Machines pause when outputs can't fit. Empty them, set up auto-export, or add an [AE Output Card](../upgrades/ae_output.md). |
| **Is redstone mode right?** | If the redstone button is set to "Active with Signal" or "Active without Signal", you need a matching redstone signal. When in doubt, switch back to "Ignore" (gray). |
| **Is the Whitelist turned on?** | A **green dot** on the bottom-right of the Whitelist button means it's active: the machine will **only** craft outputs listed in it. Clear the Whitelist to return to normal. |
| **Enough fluid?** | Some recipes need fluids (for example, Sakura Refluentor infusion uses lava). |

## ⚡ My Machine Uses Too Much Power!
- Acceleration Cards speed up processing with **no extra energy penalty**, though faster crafting still draws power at a higher rate per second.
- Add more AE2 Energy Cells or [Sakura Memorial Energy Cells](../machines/sakura_energy_cells.md) as a buffer.
- Burn fuel in a [Sakura Generator](../machines/sakura_generator.md) for extra power.

## 🔌 Do Machines Use ME Channels?
**No.** Standard single-block Sakura processing machines use **0 channels**, and they consume zero power when idle. Only the [Sakura Memorial Drive](../machines/sakura_memorial_drive.md), [Sakura Memorial Pattern Provider](../machines/sakura_memorial_pattern_provider.md), and [Sakura Memorial Interface](../machines/sakura_memorial_interface.md) use **1 ME channel** each.

## 📦 Why Won't Hoppers / Pipes Connect?
All six sides of a machine start out "**Disabled** (gray)", so pipes won't connect at all. Open the **Side IO** panel on the left and switch the side you want to Input (blue) or Output (orange). See [Side IO & Automation](../automation/io_configuration.md).

## 🧩 My Module Says "Unset"!
That's a Filled Module with no recipe group written to it — no machine will accept it. Craft the proper module in a Sakura Forger instead.

## 🗑️ I Accidentally Cleared My Tank!
The `×` button under a tank requires **two clicks within 3 seconds** (or Shift + Left-Click) to empty it, and **it cannot be undone**. Be careful next time!

## 🔍 How Do I Find Which Machine Makes an Item?
- In JEI, press **`R`** on an item to see its recipes, or **`U`** to see its uses.
- Press **`U`** on a module to see every recipe that module unlocks.
- Hover over an item and press **`G`** to jump to its page in this guide (if it has one).
