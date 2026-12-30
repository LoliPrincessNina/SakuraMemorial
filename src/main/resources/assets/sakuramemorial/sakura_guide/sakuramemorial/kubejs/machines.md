---
navigation:
  title: Machine Support Table
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/kubejs/index.md
  position: 4
---
# Machine Support Table

Before writing a recipe, check what slots the machine actually has. **Your recipe cannot use more inputs/outputs than the machine has slots, and fluids, AE Keys, or chemicals only work on machines that have matching tanks or AE Key grids.**

## Singleblock Machines
| Machine ID | Item Slots (In/Out) | Fluids (In/Out) | AE Keys (`generic_key_*`) | Chemicals (`chemical_*`) | Catalyst | Function Slot | KubeJS Support |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| `sakura_dreamweaver` | 16 / 16 | Multi-In / Out (via AE Keys) | ✅ 16 / 16 | ✅ (via `appmek`) | ❌ | ✅ | ✅ **Full Support** |
| `sakura_forger` | 16 / 16 | ❌ / ❌ | ❌ | ❌ | ❌ | ❌ | ✅ Recommended |
| `sakura_polymerizer` | 4 / 4 | ✅ / ✅ | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_refluentor` | 16 / 16 | ✅ / ❌ | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_calciner` | 16 / 16 | ❌ / ❌ | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_disintegrator` | 16 / 16 | ✅ / ✅ | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_phasor` | 16 / 16 | ✅ / ✅ | ❌ | ✅ 1 / 1 (`mekanism`) | ❌ | ✅ | ✅ Recommended |
| `sakura_synthesizer` | 16 / 16 | ❌ / ❌ | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_collapsor` | 16 / 8 | ✅ / ❌ | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_fabricator` | 81 / 9 | ❌ / ❌ | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_germinator` | 0 / 16 | ✅ / ✅ | ❌ | ❌ | ✅ 4 slots | ✅ | ✅ (use `.catalyst()`) |
| `sakura_vacuum_station` | 4 / 4 | ❌ / ✅ | ❌ | ✅ Out (`mekanism`) | ❌ | ❌ | ⚠️ Advanced |
| `sakura_bottling_station` | 4 / 4 | ✅ / ❌ | ❌ | ✅ In (`mekanism`) | ❌ | ❌ | ⚠️ Advanced |
| `sakura_tideveil` | 0 / 32 | ✅ / ❌ | ❌ | ❌ | ✅ 1 slot | ❌ | ⚠️ Advanced |
| `sakura_emporium` | 16 / 16 | ❌ / ❌ | ❌ | ❌ | ❌ | ✅ | ⚠️ Requires Whitelist |
| `sakura_mixer` | 4 / 3 | ✅ Water only / ❌ | ❌ | ❌ | ❌ | ❌ | ❌ Not recommended |
| `sakura_harmonizer` | 16 / 16 | ❌ / ❌ | ❌ | ❌ | ❌ | ❌ | ❌ Ignores custom recipes |
| `sakura_starbreaker` | 16 / 16 | ❌ / ❌ | ❌ | ❌ | ❌ | 🔧 Tool slot | ❌ Ignores custom recipes |

## Multiblock: Permafrost Pantheon (`permafrost_pantheon`)
| Target ID | Items | Multi-Fluid | AE Keys (`generic_key_*`) | Chemicals (`chemical_*`) | Special Parameters | KubeJS Support |
| :--- | :---: | :---: | :---: | :---: | :--- | :--- |
| `permafrost_pantheon` | ✅ Unlimited | ✅ | ✅ (Pattern mode) | ✅ (Pattern mode + `appmek`) | `.order()`, `.minTier()`, `.requirement()` | ✅ **Full Support** |

## Key Notes
- **Sakura Dreamweaver (`sakura_dreamweaver`)**: Features 16+16 item slots and a 4×4 (16+16) **AE2 Generic Key grid**. It supports `.genericKeyInputs()` / `.genericKeyOutputs()`, multi-fluid inputs (`.fluidInput()` + `.fluidInputs()`), fluid output (`.fluidOutput()`), and Mekanism chemicals (`.chemicalInput(s)` / `.chemicalOutput(s)` or `SakuraKey.chemicalKey(...)` when both `mekanism` and `appmek` are installed). It does **not** have a Catalyst Slot.
- **Permafrost Pantheon (`permafrost_pantheon`)**:
  - Recipes with **only items and fluids** can run in both **ME Pattern Mode** and **Manual I/O Unit Mode** (Item/Fluid Input & Output Units).
  - Recipes using **`generic_key_inputs` / `generic_key_outputs`** or **`chemical_input(s)` / `chemical_output(s)`** run via **ME Pattern Mode** (Pattern Units connected to your ME network), where chemicals are resolved as Applied Mekanistics `MekanismKey`.
- **Chemical Tanks (`sakura_phasor`, `sakura_bottling_station`, `sakura_vacuum_station`)**: When Mekanism is installed, `sakura_phasor` has 1 input and 1 output chemical tank, `sakura_bottling_station` has 1 input tank only, and `sakura_vacuum_station` has 1 output tank only (no `appmek` required for pipe/tank I/O; `appmek` enables ME export via AE Output Card). Keep custom recipes on these machines within their available chemical tanks.
- **Catalysts (`.catalyst()`)**: Only the **Sakura Germinator** and **Sakura Tideveil** have Catalyst Slots. Adding a catalyst to any other machine makes the recipe impossible to run.
- **Sakura Germinator**: Has no normal item input slots—leave the input array empty `[]` and specify the catalyst with `.catalyst()`.
- **Sakura Emporium**: Only runs once the player sets a Whitelist, and its Function Slot needs a Blank Module (or a villager job site block item ID).
- **Sakura Starbreaker & Sakura Harmonizer**: Use specialized tool block-breaking / harmonizing logic and do not execute custom `SakuraMachineRecipe` entries.

## Recipe Priority
When a singleblock machine looks for a matching recipe:
1. If the player enabled the **Whitelist**: only recipes whose output matches the Whitelist are considered.
2. Otherwise, **datapack / KubeJS recipes** are checked first (your recipes win!).
3. Only if none match does it fall back to built-in "dynamic recipes" (such as automatically reading vanilla Furnace or Mekanism recipes).

That means you can **override** built-in behavior with KubeJS—for example, adding a "Raw Iron → 2 Iron Ingots" smelting recipe on the Sakura Calciner overrides vanilla's "Raw Iron → 1 Iron Ingot".
