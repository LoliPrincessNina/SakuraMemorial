---
navigation:
  title: Machine Support Table
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/kubejs/index.md
  position: 4
---
# Machine Support Table

Before writing a recipe, check what slots the machine actually has. **Your recipe cannot use more inputs/outputs than the machine has slots, and fluids only work on machines with fluid tanks.**

| Machine ID | Input Slots | Output Slots | Fluid Input | Fluid Output | Catalyst | Function Slot | KubeJS Recipes |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `sakura_forger` | 16 | 16 | ❌ | ❌ | ❌ | ❌ | ✅ Recommended |
| `sakura_polymerizer` | 4 | 4 | ✅ | ✅ | ❌ | ✅ | ✅ Recommended |
| `sakura_refluentor` | 16 | 16 | ✅ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_calciner` | 16 | 16 | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_disintegrator` | 16 | 16 | ✅ | ✅ | ❌ | ✅ | ✅ Recommended |
| `sakura_phasor` | 16 | 16 | ✅ | ✅ | ❌ | ✅ | ✅ Recommended |
| `sakura_synthesizer` | 16 | 16 | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_collapsor` | 16 | 8 | ✅ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_fabricator` | 81 | 9 | ❌ | ❌ | ❌ | ✅ | ✅ Recommended |
| `sakura_germinator` | 0 | 16 | ✅ | ✅ | ✅ 4 slots | ✅ | ✅ (use catalyst) |
| `sakura_dreamweaver` | 16 | 16 | — | — | ❌ | ✅ | ✅ (items recommended) |
| `sakura_vacuum_station` | 4 | 4 | ❌ | ✅ | ❌ | ❌ | ⚠️ Advanced |
| `sakura_bottling_station` | 4 | 4 | ✅ | ❌ | ❌ | ❌ | ⚠️ Advanced |
| `sakura_tideveil` | 0 | 32 | ✅ | ❌ | ✅ 1 slot | ❌ | ⚠️ Advanced |
| `sakura_emporium` | 16 | 16 | ❌ | ❌ | ❌ | ✅ | ⚠️ Player must set Whitelist |
| `sakura_mixer` | 4 | 3 | ✅ Water only | ❌ | ❌ | ❌ | ❌ Not recommended |
| `sakura_harmonizer` | 16 | 16 | ❌ | ❌ | ❌ | ❌ | ❌ Ignores custom recipes |

## Key Notes
- **Catalysts** (`.catalyst()`): only the **Sakura Germinator** and **Sakura Tideveil** have Catalyst Slots. Adding a catalyst to any other machine makes the recipe impossible to run.
- **Sakura Germinator** has no normal input slots: leave the input array empty `[]`, and use `.catalyst()` to specify the item that goes in the Catalyst Slot (never consumed).
- **Sakura Dreamweaver** stores fluids in special AE Key slots, so KubeJS recipes should stick to item inputs and outputs.
- **Sakura Emporium** only runs once the player sets a Whitelist, and its Function Slot needs a Blank Module (or a villager job site block item ID).
- **Chemicals** and other AE Keys cannot currently be specified in KubeJS recipes.

## Recipe Priority
When a machine looks for a matching recipe:
1. If the player enabled the **Whitelist**: only recipes whose output matches the Whitelist are considered.
2. Otherwise, **datapack / KubeJS recipes** are checked first (your recipes win!).
3. Only if none match does it fall back to built-in "dynamic recipes" (such as automatically reading vanilla Furnace or Mekanism recipes).

That means you can **override** built-in behavior with KubeJS—for example, adding a "Raw Iron → 2 Iron Ingots" smelting recipe on the Sakura Calciner overrides vanilla's "Raw Iron → 1 Iron Ingot".
