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
- `sakura_dreamweaver`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：Multi-In / Out (via AE Keys) ｜ AE Keys (`generic_key_*`)：✅ 16 / 16 ｜ Chemicals (`chemical_*`)：✅ (via `appmek`) ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：✅ **Full Support**
- `sakura_forger`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：❌ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：❌ ｜ KubeJS Support：✅ Recommended
- `sakura_polymerizer`：Item Slots (In/Out)：4 / 4 ｜ Fluids (In/Out)：✅ / ✅ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：✅ Recommended
- `sakura_refluentor`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：✅ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：✅ Recommended
- `sakura_calciner`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：❌ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：✅ Recommended
- `sakura_disintegrator`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：✅ / ✅ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：✅ Recommended
- `sakura_phasor`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：✅ / ✅ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：✅ 1 / 1 (`mekanism`) ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：✅ Recommended
- `sakura_synthesizer`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：❌ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：✅ Recommended
- `sakura_collapsor`：Item Slots (In/Out)：16 / 8 ｜ Fluids (In/Out)：✅ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：✅ Recommended
- `sakura_fabricator`：Item Slots (In/Out)：81 / 9 ｜ Fluids (In/Out)：❌ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：✅ Recommended
- `sakura_germinator`：Item Slots (In/Out)：0 / 16 ｜ Fluids (In/Out)：✅ / ✅ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：✅ 4 slots ｜ Function Slot：✅ ｜ KubeJS Support：✅ (use `.catalyst()`)
- `sakura_vacuum_station`：Item Slots (In/Out)：4 / 4 ｜ Fluids (In/Out)：❌ / ✅ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：✅ Out (`mekanism`) ｜ Catalyst：❌ ｜ Function Slot：❌ ｜ KubeJS Support：⚠️ Advanced
- `sakura_bottling_station`：Item Slots (In/Out)：4 / 4 ｜ Fluids (In/Out)：✅ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：✅ In (`mekanism`) ｜ Catalyst：❌ ｜ Function Slot：❌ ｜ KubeJS Support：⚠️ Advanced
- `sakura_tideveil`：Item Slots (In/Out)：0 / 32 ｜ Fluids (In/Out)：✅ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：✅ 1 slot ｜ Function Slot：❌ ｜ KubeJS Support：⚠️ Advanced
- `sakura_emporium`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：❌ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：✅ ｜ KubeJS Support：⚠️ Requires Whitelist
- `sakura_mixer`：Item Slots (In/Out)：4 / 3 ｜ Fluids (In/Out)：✅ Water only / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：❌ ｜ KubeJS Support：❌ Not recommended
- `sakura_harmonizer`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：❌ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：❌ ｜ KubeJS Support：❌ Ignores custom recipes
- `sakura_starbreaker`：Item Slots (In/Out)：16 / 16 ｜ Fluids (In/Out)：❌ / ❌ ｜ AE Keys (`generic_key_*`)：❌ ｜ Chemicals (`chemical_*`)：❌ ｜ Catalyst：❌ ｜ Function Slot：🔧 Tool slot ｜ KubeJS Support：❌ Ignores custom recipes


## Multiblock: Permafrost Pantheon (`permafrost_pantheon`)
- `permafrost_pantheon`：Items：✅ Unlimited ｜ Multi-Fluid：✅ ｜ AE Keys (`generic_key_*`)：✅ (Pattern mode) ｜ Chemicals (`chemical_*`)：✅ (Pattern mode + `appmek`) ｜ Special Parameters：`.order()`, `.minTier()`, `.requirement()` ｜ KubeJS Support：✅ **Full Support**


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
