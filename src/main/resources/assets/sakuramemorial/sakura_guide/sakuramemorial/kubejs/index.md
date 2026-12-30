---
navigation:
  title: KubeJS Guide
  icon: sakuramemorial:filled_module
  max_depth: 2
  position: 90
---
# KubeJS Guide

This chapter is written for **modpack authors who want to add or tweak Sakura Memorial recipes**—even if you've never written code before!

Sakura Memorial includes built-in recipe support for **KubeJS 7.2 (Minecraft 1.21.1 NeoForge)** with strict optional-dependency isolation (the mod runs normally even if KubeJS or Mekanism is not installed). You can:
- **Add recipes** to any Sakura singleblock machine (including the **Sakura Dreamweaver**) and the endgame **Permafrost Pantheon** multiblock;
- Use **AE2 Generic Keys** (`generic_key_inputs` / `generic_key_outputs`, including Sakura Memorial's 12 Aspects, items, fluids, and addon AEKeys) via shorthand syntax or the built-in `SakuraKey` helper;
- Use **Mekanism Chemicals** (`chemical_input(s)` / `chemical_output(s)`) safely without crashing when Mekanism is absent;
- **Remove** built-in mod recipes;
- Invent **brand-new Modules** that players craft in the Sakura Forger;
- Build **Custom Infinite Cells & Mnemosyne Infinite Units** (`SakuraInfinite.cell` / `SakuraInfinite.unit`) mixing items, fluids, chemicals, Sakura Aspects, and FE.

## Recommended Reading Order
- **1**：Page：[Write Your First Recipe](first_recipe.md) ｜ Topic：From creating a file to seeing it work in-game
- **2**：Page：[Full Recipe Syntax](syntax.md) ｜ Topic：All parameters, AE2 Generic Keys, Chemicals, `SakuraKey`, and Permafrost Pantheon
- **3**：Page：[Function Slot & recipeGroup](function_slot.md) ｜ Topic：The most important—and easiest to miss—concept
- **4**：Page：[Machine Support Table](machines.md) ｜ Topic：Slot counts, fluids, AE Keys, chemicals, and Permafrost Pantheon support
- **5**：Page：[Recipe Examples](examples.md) ｜ Topic：Ready-to-copy examples including Dreamweaver, Chemicals, and Permafrost Pantheon
- **6**：Page：[Custom Modules](custom_modules.md) ｜ Topic：Create your own recipe groups and Modules
- **7**：Page：[Removing & Modifying Recipes](removing.md) ｜ Topic：Remove or replace existing machine and Pantheon recipes
- **8**：Page：[JSON Datapack Format](json_datapack.md) ｜ Topic：Add machine, Dreamweaver, and Pantheon recipes even without KubeJS
- **9**：Page：[Custom Infinite Cells & Units](custom_infinite.md) ｜ Topic：Configure mixed-resource `custom_infinite_cell` & Mnemosyne Custom Infinite Units via `SakuraInfinite`
- **10**：Page：[Troubleshooting](troubleshooting.md) ｜ Topic：Recipe not showing up or not running? Start here


## 30-Second Preview

> `// File location: kubejs/server_scripts/sakura.js`  
> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // Singleblock machine recipe`  
> `  sm.sakura_calciner(`  
> `    ['2x minecraft:iron_ingot'],   // Outputs`  
> `    ['minecraft:raw_iron']         // Inputs`  
> `  )`  
> `    .recipeGroup('minecraft:smelting') // Put the Smelting Module in the Function Slot`  
> `    .energy(2000)                      // 2,000 AE total`  
> `    .time(80)                          // 80 ticks = 4 seconds`  
> `  // Sakura Dreamweaver recipe using AE2 Generic Keys`  
> `  sm.sakura_dreamweaver(`  
> `    ['sakuramemorial:sakura_memorial_alloy'],`  
> `    ['sakuramemorial:sakura_ingot']`  
> `  )`  
> `    .genericKeyInputs(['1000x sakuramemorial:sakura_memorial'])`  
> `    .energy(16000)`  
> `    .time(100)`  
> `})`  


This script makes the **Sakura Calciner** smelt 1 Raw Iron into 2 Iron Ingots, and adds a **Sakura Dreamweaver** recipe consuming 1,000 **Sakura Memorial** AEKey.
