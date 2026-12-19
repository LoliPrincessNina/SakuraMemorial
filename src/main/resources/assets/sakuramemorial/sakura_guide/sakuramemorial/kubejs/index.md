---
navigation:
  title: KubeJS Guide
  icon: sakuramemorial:filled_module
  max_depth: 2
  position: 90
---
# KubeJS Guide

This chapter is written for **modpack authors who want to add or tweak Sakura Memorial recipes**—even if you've never written code before!

Sakura Memorial includes built-in recipe support for **KubeJS 7.2 (Minecraft 1.21.1 NeoForge)**. You can:
- **Add recipes** to any Sakura machine;
- **Remove** built-in mod recipes;
- Invent **brand-new Modules** that players craft in the Sakura Forger.

## Recommended Reading Order
| Order | Page | Topic |
| :--- | :--- | :--- |
| 1 | [Write Your First Recipe](first_recipe.md) | From creating a file to seeing it work in-game |
| 2 | [Full Recipe Syntax](syntax.md) | Meaning, format, and defaults for every argument |
| 3 | [Function Slot & recipeGroup](function_slot.md) | The most important—and easiest to miss—concept |
| 4 | [Machine Support Table](machines.md) | Slot counts and fluid support for every machine |
| 5 | [Recipe Examples](examples.md) | Ready-to-copy examples you can tweak right away |
| 6 | [Custom Modules](custom_modules.md) | Create your own recipe groups and Modules |
| 7 | [Removing & Modifying Recipes](removing.md) | Remove or replace existing recipes |
| 8 | [JSON Datapack Format](json_datapack.md) | Add recipes even without KubeJS |
| 9 | [Troubleshooting](troubleshooting.md) | Recipe not showing up? Start here |

## 30-Second Preview
```js
// File location: kubejs/server_scripts/sakura.js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_calciner(
    ['2x minecraft:iron_ingot'],   // Outputs
    ['minecraft:raw_iron']         // Inputs
  )
    .recipeGroup('minecraft:smelting') // Put the Smelting Module in the Function Slot
    .energy(2000)                      // 2,000 AE total
    .time(80)                          // 80 ticks = 4 seconds
})
```
This script makes the **Sakura Calciner** (with a Smelting Module installed) smelt 1 Raw Iron into **2** Iron Ingots.
