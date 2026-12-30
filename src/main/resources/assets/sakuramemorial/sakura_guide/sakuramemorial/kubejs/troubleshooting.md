---
navigation:
  title: Troubleshooting
  icon: minecraft:spyglass
  parent: sakuramemorial/kubejs/index.md
  position: 10
---
# Troubleshooting

## Recipe Doesn't Show Up in JEI
- **Script is in the wrong folder**：Recipe scripts must be inside `kubejs/server_scripts/`
- **Didn't reload**：Run `/reload` or rejoin your world
- **Syntax error**：Check red error messages in chat or `logs/kubejs/server.log`
- **Typo in an item, fluid, chemical, or Aspect ID**：Press **F3 + H** in-game to inspect exact IDs; check the 12 Aspect names in [Full Recipe Syntax](syntax.md)
- **Used `SakuraKey.chemicalKey(...)` without `appmek`**：Wrap with `if (SakuraKey.isAppMekLoaded())` or use `.chemicalInput(...)` / `.chemicalOutput(...)`


## Shows Up in JEI, but the Machine / Pantheon Won't Run It
- **Wrong item in Function Slot**：Double-check that `.recipeGroup()` matches the Module in the slot
- **Recipe group belongs to another machine**：e.g., using `minecraft:smelting` on the Refluentor. See [Function Slot & recipeGroup](function_slot.md)
- **Required mod isn't installed**：e.g., `mekanism:crushing` needs Mekanism; chemical recipes on Dreamweaver/Pantheon need both `mekanism` and `appmek`
- **Added `.catalyst()` on a machine without a Catalyst Slot**：Remove `.catalyst()` (only Germinator and Tideveil support it; Dreamweaver has no Catalyst Slot)
- **Added fluids, AE Keys, or chemicals on an unsupported machine**：Check the [Machine Support Table](machines.md)
- **Permafrost Pantheon AEKey / chemical recipe fed by pipes**：Manual I/O units only handle items and fluids; recipes with `generic_key_*` or `chemical_*` must run via **ME Pattern Units**
- **Permafrost Pantheon tier or strict requirement not met**：Check `.minTier()` and `.requirement()` (`fathomless_strict` / `genesis_strict` disallow Blank and I/O units)
- **Too many inputs to fit**：If total exceeds "slot count × slot limit", players need Capacity Cards
- **Another recipe took priority / Whitelist is active**：When multiple recipes share inputs, players can pick an output with the **Whitelist**


## Common Syntax Mistakes

> `// ❌ Forgot to wrap items or AE Keys in arrays`  
> `sm.sakura_calciner('minecraft:iron_ingot', 'minecraft:raw_iron')`  
> `// ✅`  
> `sm.sakura_calciner(['minecraft:iron_ingot'], ['minecraft:raw_iron'])`  
> `// ❌ Wrong count format`  
> `'2 minecraft:iron_ingot'`  
> `'minecraft:iron_ingot x2'`  
> `// ✅`  
> `'2x minecraft:iron_ingot'`  
> `// ❌ Forgot the x unit on a fluid, chemical, or AE Key amount`  
> `.fluidInput('1000 minecraft:water')`  
> `.chemicalInput('500 mekanism:hydrogen')`  
> `// ✅`  
> `.fluidInput('1000x minecraft:water')`  
> `.chemicalInput('500x mekanism:hydrogen')`  
> `// ❌ Using a tag as an output`  
> `sm.sakura_disintegrator(['#c:dusts/iron'], ['minecraft:raw_iron'])`  
> `// ✅ Outputs must be a specific item`  
> `sm.sakura_disintegrator(['2x mekanism:dust_iron'], ['minecraft:raw_iron'])`  
> `// ❌ Used underscore instead of camelCase`  
> `.recipe_group('minecraft:smelting')`  
> `.generic_key_inputs(['1000x sakuramemorial:sakura_memorial'])`  
> `.min_tier('memorial')`  
> `// ✅ Use camelCase`  
> `.recipeGroup('minecraft:smelting')`  
> `.genericKeyInputs(['1000x sakuramemorial:sakura_memorial'])`  
> `.minTier('memorial')`  


## Still Stuck?
1. Start with the **simplest possible** recipe (like the example in [Write Your First Recipe](first_recipe.md)) to verify your setup works.
2. Add a little bit at a time and run `/reload` after each change.
3. Cross-check with `event.custom()` from [JSON Datapack Format](json_datapack.md) to rule out syntax issues.
