---
navigation:
  title: Troubleshooting
  icon: minecraft:spyglass
  parent: sakuramemorial/kubejs/index.md
  position: 9
---
# Troubleshooting

## Recipe Doesn't Show Up in JEI
| Possible Cause | Fix |
| :--- | :--- |
| Script is in the wrong folder | Recipe scripts must be inside `kubejs/server_scripts/` |
| Didn't reload | Run `/reload` or rejoin your world |
| Syntax error | Check red error messages in chat or `logs/kubejs/server.log` |
| Typo in an item ID | Press **F3 + H** in-game to turn on advanced tooltips, then hover the item to see its exact ID |
| Used `machine_processing(...)` | Switch to `event.recipes.sakuramemorial.<machine_id>(...)` — see [Full Recipe Syntax](syntax.md) |

## Shows Up in JEI, but the Machine Won't Run It
| Possible Cause | Fix |
| :--- | :--- |
| Wrong item in Function Slot | Double-check that `.recipeGroup()` matches the Module in the slot |
| Recipe group belongs to another machine | e.g., using `minecraft:smelting` on the Refluentor. See [Function Slot & recipeGroup](function_slot.md) |
| Required mod isn't installed | e.g., `mekanism:crushing` needs Mekanism |
| Added `.catalyst()` on a machine without a Catalyst Slot | Remove `.catalyst()` (only Germinator and Tideveil support it) |
| Added fluids on a machine without fluid tanks | Check the [Machine Support Table](machines.md) |
| Too many inputs to fit | If total exceeds "slot count × slot limit", players need Capacity Cards |
| Another recipe took priority | When multiple recipes share inputs, players can pick an output with the **Whitelist** |
| Whitelist is turned on | When the Whitelist is active, the machine only runs recipes matching it |

## Common Syntax Mistakes
```js
// ❌ Forgot to wrap items in arrays
sm.sakura_calciner('minecraft:iron_ingot', 'minecraft:raw_iron')
// ✅
sm.sakura_calciner(['minecraft:iron_ingot'], ['minecraft:raw_iron'])

// ❌ Wrong count format
'2 minecraft:iron_ingot'
'minecraft:iron_ingot x2'
// ✅
'2x minecraft:iron_ingot'

// ❌ Forgot the x unit on a fluid amount
.fluidInput('1000 minecraft:water')
// ✅
.fluidInput('1000x minecraft:water')

// ❌ Using a tag as an output
sm.sakura_disintegrator(['#c:dusts/iron'], ['minecraft:raw_iron'])
// ✅ Outputs must be a specific item
sm.sakura_disintegrator(['2x mekanism:dust_iron'], ['minecraft:raw_iron'])

// ❌ Used underscore instead of camelCase
.recipe_group('minecraft:smelting')
// ✅ Use camelCase (capitalize the second word)
.recipeGroup('minecraft:smelting')
```

## Still Stuck?
1. Start with the **simplest possible** recipe (like the example in [Write Your First Recipe](first_recipe.md)) to verify your setup works.
2. Add a little bit at a time and run `/reload` after each change.
3. Cross-check with `event.custom()` from [JSON Datapack Format](json_datapack.md) to rule out syntax issues.
