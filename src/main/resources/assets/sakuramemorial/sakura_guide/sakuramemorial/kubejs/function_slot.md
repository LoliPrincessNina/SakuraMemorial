---
navigation:
  title: Function Slot & recipeGroup
  icon: sakuramemorial:blank_module
  parent: sakuramemorial/kubejs/index.md
  position: 3
---
# Function Slot & recipeGroup

`.recipeGroup()` decides "**what players must put in the Function Slot for this recipe to run**." It's the most important—and easiest to mix up—part of writing recipes, so read carefully!

## Four Things You Can Put in recipeGroup
- **① **Omitted** or `sakuramemorial:blank_module`**：Required in Function Slot：Blank Module ｜ Example：Skip `.recipeGroup()`
- **② **Recipe group ID****：Required in Function Slot：A Filled Module with that recipe group ｜ Example：`'minecraft:smelting'`, `'sakuramemorial:dyeing'`
- **③ **Fluid ID****：Required in Function Slot：**Any** container filled with that fluid (bucket, tank, etc.) ｜ Example：`'minecraft:water'`
- **④ **Item ID****：Required in Function Slot：That exact item ｜ Example：`'ae2:silicon_press'` (Inscriber Press)


(With Mekanism installed, you can also enter a **chemical ID**, and players put a tank containing that chemical in the Function Slot.)

## ⚠️ Golden Rule: A Recipe Group Must "Belong" to That Machine
Every built-in recipe group **only belongs to specific machines**. For example, `minecraft:smelting` only belongs to the **Sakura Calciner**.

> `// ❌ Wrong: the Smelting Module won't fit in a Sakura Refluentor, so this recipe never runs!`  
> `event.recipes.sakuramemorial.sakura_refluentor(['minecraft:glass'], ['minecraft:sand'])`  
> `  .recipeGroup('minecraft:smelting')`  
> `// ✅ Right: the Smelting Module belongs to the Sakura Calciner`  
> `event.recipes.sakuramemorial.sakura_calciner(['minecraft:glass'], ['minecraft:sand'])`  
> `  .recipeGroup('minecraft:smelting')`  


How do you check which machine owns a recipe group?
- Look at the "Supported Modules" table on each machine's page in this guide;
- Hover over a Module in-game—its tooltip lists the machine it belongs to and its recipe group ID (in green text).

Also, recipe groups that require another mod (such as `mekanism:crushing`) won't fit into machines if that mod **isn't installed**.

## Custom Recipe Groups (Name Your Own!)
If you enter an **ID that isn't built into the mod** (such as `'kubejs:super_smelting'`), Sakura Memorial automatically registers it as a new recipe group for that machine. Once players obtain a Module carrying that recipe group, it can go straight into the machine.

See [Custom Modules](custom_modules.md) for the full walkthrough.

## Common Recipe Groups Cheat Sheet
- **Sakura Calciner**：`minecraft:smelting`, `minecraft:blasting`, `minecraft:smoking`, `minecraft:campfire_cooking`
- **Sakura Refluentor**：`sakuramemorial:dyeing`, `sakuramemorial:enlightening`, `ae2:charger`
- **Sakura Disintegrator**：`ae2:crushing`, `sakuramemorial:decomposition`
- **Sakura Phasor**：`sakuramemorial:melting`, `sakuramemorial:solidification`, `sakuramemorial:ingot_mold`, and other molds
- **Sakura Synthesizer**：`sakuramemorial:plate_mold`, `sakuramemorial:gear_mold`, `sakuramemorial:coin_mold`, other molds, or Press item IDs
- **Sakura Polymerizer**：`ae2:processor`, `enderio:alloying_2x`, `enderio:alloying_3x`
- **Sakura Germinator**：`sakuramemorial:crystal`, `sakuramemorial:planting`
- **Sakura Collapsor**：`ae2:matter_ball`, `ae2:singularity`
- **Sakura Dreamweaver**：`create:mixing`, `create:mixing_heated`, `create:compacting` …
- **Sakura Fabricator**：`draconicevolution:fusion_basic` … `extendedcrafting:basic_table` …


For the complete list, browse each machine's page in the [Machine Guide](../machines/index.md).

## Machines Without a Function Slot
The Sakura Forger, Vacuum Station, Bottling Station, Mixer, Tideveil, and Harmonizer **have no Function Slot**, so `.recipeGroup()` is ignored on them.
