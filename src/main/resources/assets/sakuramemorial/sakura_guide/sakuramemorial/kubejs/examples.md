---
navigation:
  title: Recipe Examples
  icon: minecraft:knowledge_book
  parent: sakuramemorial/kubejs/index.md
  position: 5
---
# Recipe Examples

Every example below is a **complete, copy-paste-ready** script. Drop it into any `.js` file inside `kubejs/server_scripts/` and run `/reload`.

> 💡 You can put many recipes inside a **single** `ServerEvents.recipes` block—no need to repeat it for every recipe.

## Example 1: Sakura Calciner (Smelting Module) — Ore Doubling

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial // Short alias so it's easier to type`  
> `  // Raw Iron → 2 Iron Ingots`  
> `  sm.sakura_calciner(['2x minecraft:iron_ingot'], ['minecraft:raw_iron'])`  
> `    .recipeGroup('minecraft:smelting')`  
> `    .energy(2000)`  
> `    .time(100)`  
> `  // Raw Gold → 2 Gold Ingots`  
> `  sm.sakura_calciner(['2x minecraft:gold_ingot'], ['minecraft:raw_gold'])`  
> `    .recipeGroup('minecraft:smelting')`  
> `    .energy(2000)`  
> `    .time(100)`  
> `})`  


## Example 2: Sakura Disintegrator (Crushing) — One Input, Multiple Outputs

> `ServerEvents.recipes(event => {`  
> `  event.recipes.sakuramemorial.sakura_disintegrator(`  
> `    ['2x minecraft:gravel', 'minecraft:flint'], // Separate multiple outputs with commas`  
> `    ['minecraft:cobblestone']`  
> `  )`  
> `    .recipeGroup('ae2:crushing')`  
> `    .energy(1000)`  
> `    .time(40)`  
> `})`  


## Example 3: Sakura Refluentor (Fluid Infusion) — Using Fluids

> `ServerEvents.recipes(event => {`  
> `  // Blank Module in Function Slot (just omit recipeGroup)`  
> `  event.recipes.sakuramemorial.sakura_refluentor(`  
> `    ['minecraft:clay_ball'],`  
> `    ['minecraft:sand']`  
> `  )`  
> `    .fluidInput('250x minecraft:water') // Consumes 250 mB water`  
> `    .energy(500)`  
> `    .time(20)`  
> `})`  


## Example 4: Sakura Refluentor (In-World Transform) — Water Bucket in Function Slot

> `ServerEvents.recipes(event => {`  
> `  // Put a fluid ID in recipeGroup → any water-filled container works in the Function Slot`  
> `  event.recipes.sakuramemorial.sakura_refluentor(`  
> `    ['minecraft:mud'],`  
> `    ['minecraft:dirt']`  
> `  )`  
> `    .recipeGroup('minecraft:water')`  
> `    .energy(200)`  
> `    .time(20)`  
> `})`  


## Example 5: Sakura Phasor — Melting & Casting

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // Melting: 1 Copper Ingot → 90 mB lava (demo)`  
> `  sm.sakura_phasor([], ['minecraft:copper_ingot'])`  
> `    .recipeGroup('sakuramemorial:melting')`  
> `    .fluidOutput('90x minecraft:lava')`  
> `    .energy(1000)`  
> `    .time(60)`  
> `  // Casting: 1000 mB lava + Ingot Mold → 1 Netherite Scrap (demo)`  
> `  sm.sakura_phasor(['minecraft:netherite_scrap'], [])`  
> `    .recipeGroup('sakuramemorial:ingot_mold')`  
> `    .fluidInput('1000x minecraft:lava')`  
> `    .energy(50000)`  
> `    .time(200)`  
> `})`  


## Example 6: Sakura Synthesizer — Using a Press as the Function Slot Item

> `ServerEvents.recipes(event => {`  
> `  // Put an item ID in recipeGroup → that exact item goes in the Function Slot`  
> `  event.recipes.sakuramemorial.sakura_synthesizer(`  
> `    ['ae2:printed_silicon'],`  
> `    ['#c:silicon']`  
> `  )`  
> `    .recipeGroup('ae2:silicon_press')`  
> `    .energy(1000)`  
> `    .time(40)`  
> `})`  


> 💡 The Cosmilite Press substitutes for any Inscriber Press, so players can also run this recipe with a Cosmilite Press.

## Example 7: Sakura Germinator — "Growing" Things with a Catalyst

> `ServerEvents.recipes(event => {`  
> `  // Leave the input array empty; the catalyst sits in the Catalyst Slot and isn't consumed`  
> `  event.recipes.sakuramemorial.sakura_germinator(`  
> `    ['minecraft:glowstone_dust'],`  
> `    []`  
> `  )`  
> `    .recipeGroup('sakuramemorial:crystal')`  
> `    .catalyst('minecraft:glowstone')`  
> `    .fluidInput('100x minecraft:water')`  
> `    .energy(1500)`  
> `    .time(100)`  
> `})`  


> ⚠️ Always include **`.catalyst()`** on Germinator recipes, or any catalyst will trigger the recipe.

## Example 8: Sakura Fabricator — Giant Crafting

> `ServerEvents.recipes(event => {`  
> `  event.recipes.sakuramemorial.sakura_fabricator(`  
> `    ['minecraft:dragon_egg'],`  
> `    [`  
> `      '64x minecraft:end_stone',`  
> `      '16x minecraft:obsidian',`  
> `      '4x minecraft:nether_star',`  
> `      'minecraft:elytra'`  
> `    ]`  
> `  )`  
> `    .recipeGroup('draconicevolution:fusion_chaotic') // Requires Draconic Evolution`  
> `    .energy(100000000)`  
> `    .time(400)`  
> `})`  


> 💡 The Fabricator automatically sums ingredients across all 81 slots, so players don't need to follow a shape.

## Example 9: Sakura Forger — Crafting Regular Items

> `ServerEvents.recipes(event => {`  
> `  // The Forger has no Function Slot, so skip recipeGroup`  
> `  event.recipes.sakuramemorial.sakura_forger(`  
> `    ['minecraft:totem_of_undying'],`  
> `    ['8x minecraft:emerald_block', 'minecraft:golden_apple']`  
> `  )`  
> `    .energy(50000)`  
> `    .time(400)`  
> `})`  


## Example 10: Adding Lots of Recipes with a Loop

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // "Input tag: output item" lookup table (swap outputs for items that exist in your pack)`  
> `  const plates = {`  
> `    '#c:ingots/iron':   'create:iron_sheet',`  
> `    '#c:ingots/gold':   'create:golden_sheet',`  
> `    '#c:ingots/copper': 'create:copper_sheet'`  
> `  }`  
> `  Object.entries(plates).forEach(([ingot, plate]) => {`  
> `    sm.sakura_synthesizer([plate], [ingot])`  
> `      .recipeGroup('sakuramemorial:plate_mold')`  
> `      .energy(800)`  
> `      .time(40)`  
> `  })`  
> `})`  


> ⚠️ **Inputs can use tags, outputs cannot!** Outputs must always be a specific item ID.

## Example 11: Sakura Dreamweaver — AE2 Generic Keys & Multi-Fluid

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 1. Items + AE2 Generic Keys + Multi-Fluid (Blank Module)`  
> `  sm.sakura_dreamweaver(`  
> `    ['2x sakuramemorial:astral_ingot'],`  
> `    ['2x minecraft:netherite_ingot', '4x sakuramemorial:sakura_crystal']`  
> `  )`  
> `    .fluidInputs(['500x minecraft:water', '500x minecraft:lava'])`  
> `    .genericKeyInputs([`  
> `      '1000x sakuramemorial:sakura_memorial',`  
> `      SakuraKey.aspect('weeping_rime', 500)`  
> `    ])`  
> `    .genericKeyOutputs([`  
> `      '250x memorial:chrono_echo'`  
> `    ])`  
> `    .energy(64000)`  
> `    .time(120)`  
> `  // 2. Pure AE2 Generic Key conversion (0-arg constructor, no items needed!)`  
> `  sm.sakura_dreamweaver()`  
> `    .keyInputs([`  
> `      '2000x memorial:radiant_gleam',`  
> `      '1000x fluid:minecraft:water'`  
> `    ])`  
> `    .keyOutputs([`  
> `      SakuraKey.aspect('genesis_quintessence', 500)`  
> `    ])`  
> `    .energy(32000)`  
> `    .time(80)`  
> `})`  


## Example 12: Chemical Recipes (Safe Without Mekanism)

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 1. Sakura Phasor: works whenever Mekanism is installed (uses built-in chemical tanks)`  
> `  if (SakuraKey.isMekanismLoaded()) {`  
> `    sm.sakura_phasor(`  
> `      ['minecraft:glowstone_dust'],`  
> `      ['minecraft:redstone']`  
> `    )`  
> `      .recipeGroup('sakuramemorial:blank_module')`  
> `      .chemicalInput('500x mekanism:hydrogen')`  
> `      .chemicalOutput('250x mekanism:oxygen')`  
> `      .energy(8000)`  
> `      .time(60)`  
> `  }`  
> `  // 2. Sakura Dreamweaver: multi-chemical + AEKey recipe (requires Mekanism + Applied Mekanistics)`  
> `  if (SakuraKey.isAppMekLoaded()) {`  
> `    sm.sakura_dreamweaver()`  
> `      .chemicalInputs([`  
> `        '1000x mekanism:hydrogen',`  
> `        SakuraKey.chemical('mekanism:chlorine', 1000)`  
> `      ])`  
> `      .chemicalOutputs([`  
> `        '1000x mekanism:hydrogen_chloride'`  
> `      ])`  
> `      .genericKeyInputs(['200x memorial:sakura_memorial'])`  
> `      .energy(24000)`  
> `      .time(80)`  
> `  }`  
> `})`  


## Example 13: Permafrost Pantheon — Endgame Multiblock Recipe

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // Items + Multi-Fluid + AE2 Generic Keys + Tier Requirement`  
> `  sm.permafrost_pantheon(`  
> `    ['4x minecraft:nether_star'],`  
> `    ['64x minecraft:diamond_block', '16x sakuramemorial:sakura_memorial_alloy']`  
> `  )`  
> `    .fluidInputs(['4000x minecraft:lava', '4000x minecraft:water'])`  
> `    .genericKeyInputs([`  
> `      '10000x sakuramemorial:sakura_memorial',`  
> `      '5000x memorial:weeping_rime'`  
> `    ])`  
> `    .genericKeyOutputs([`  
> `      '2000x memorial:genesis_quintessence'`  
> `    ])`  
> `    .energy(50000000)`  
> `    .order(50)`  
> `    .minTier('memorial')          // Requires Memorial tier or higher`  
> `    .requirement('none')          // Or 'fathomless_strict' / 'genesis_strict'`  
> `  // Optional chemical Pantheon recipe (requires Mekanism + Applied Mekanistics)`  
> `  if (SakuraKey.isAppMekLoaded()) {`  
> `    sm.permafrost_pantheon(`  
> `      ['sakuramemorial:genesis_codex'],`  
> `      ['64x sakuramemorial:sakura_memorial_block']`  
> `    )`  
> `      .chemicalInput('10000x mekanism:antimatter')`  
> `      .genericKeyInputs(['100000x memorial:genesis_quintessence'])`  
> `      .energy(1000000000)`  
> `      .order(200)`  
> `      .minTier('fathomless')`  
> `      .requirement('fathomless_strict')`  
> `  }`  
> `})`
