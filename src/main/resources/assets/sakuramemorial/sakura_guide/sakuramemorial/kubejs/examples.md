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
```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial // Short alias so it's easier to type

  // Raw Iron → 2 Iron Ingots
  sm.sakura_calciner(['2x minecraft:iron_ingot'], ['minecraft:raw_iron'])
    .recipeGroup('minecraft:smelting')
    .energy(2000)
    .time(100)

  // Raw Gold → 2 Gold Ingots
  sm.sakura_calciner(['2x minecraft:gold_ingot'], ['minecraft:raw_gold'])
    .recipeGroup('minecraft:smelting')
    .energy(2000)
    .time(100)
})
```

## Example 2: Sakura Disintegrator (Crushing) — One Input, Multiple Outputs
```js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_disintegrator(
    ['2x minecraft:gravel', 'minecraft:flint'], // Separate multiple outputs with commas
    ['minecraft:cobblestone']
  )
    .recipeGroup('ae2:crushing')
    .energy(1000)
    .time(40)
})
```

## Example 3: Sakura Refluentor (Fluid Infusion) — Using Fluids
```js
ServerEvents.recipes(event => {
  // Blank Module in Function Slot (just omit recipeGroup)
  event.recipes.sakuramemorial.sakura_refluentor(
    ['minecraft:clay_ball'],
    ['minecraft:sand']
  )
    .fluidInput('250x minecraft:water') // Consumes 250 mB water
    .energy(500)
    .time(20)
})
```

## Example 4: Sakura Refluentor (In-World Transform) — Water Bucket in Function Slot
```js
ServerEvents.recipes(event => {
  // Put a fluid ID in recipeGroup → any water-filled container works in the Function Slot
  event.recipes.sakuramemorial.sakura_refluentor(
    ['minecraft:mud'],
    ['minecraft:dirt']
  )
    .recipeGroup('minecraft:water')
    .energy(200)
    .time(20)
})
```

## Example 5: Sakura Phasor — Melting & Casting
```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial

  // Melting: 1 Copper Ingot → 90 mB lava (demo)
  sm.sakura_phasor([], ['minecraft:copper_ingot'])
    .recipeGroup('sakuramemorial:melting')
    .fluidOutput('90x minecraft:lava')
    .energy(1000)
    .time(60)

  // Casting: 1000 mB lava + Ingot Mold → 1 Netherite Scrap (demo)
  sm.sakura_phasor(['minecraft:netherite_scrap'], [])
    .recipeGroup('sakuramemorial:ingot_mold')
    .fluidInput('1000x minecraft:lava')
    .energy(50000)
    .time(200)
})
```

## Example 6: Sakura Synthesizer — Using a Press as the Function Slot Item
```js
ServerEvents.recipes(event => {
  // Put an item ID in recipeGroup → that exact item goes in the Function Slot
  event.recipes.sakuramemorial.sakura_synthesizer(
    ['ae2:printed_silicon'],
    ['#c:silicon']
  )
    .recipeGroup('ae2:silicon_press')
    .energy(1000)
    .time(40)
})
```
> 💡 The Cosmilite Press substitutes for any Inscriber Press, so players can also run this recipe with a Cosmilite Press.

## Example 7: Sakura Germinator — "Growing" Things with a Catalyst
```js
ServerEvents.recipes(event => {
  // Leave the input array empty; the catalyst sits in the Catalyst Slot and isn't consumed
  event.recipes.sakuramemorial.sakura_germinator(
    ['minecraft:glowstone_dust'],
    []
  )
    .recipeGroup('sakuramemorial:crystal')
    .catalyst('minecraft:glowstone')
    .fluidInput('100x minecraft:water')
    .energy(1500)
    .time(100)
})
```
> ⚠️ Always include **`.catalyst()`** on Germinator recipes, or any catalyst will trigger the recipe.

## Example 8: Sakura Fabricator — Giant Crafting
```js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_fabricator(
    ['minecraft:dragon_egg'],
    [
      '64x minecraft:end_stone',
      '16x minecraft:obsidian',
      '4x minecraft:nether_star',
      'minecraft:elytra'
    ]
  )
    .recipeGroup('draconicevolution:fusion_chaotic') // Requires Draconic Evolution
    .energy(100000000)
    .time(400)
})
```
> 💡 The Fabricator automatically sums ingredients across all 81 slots, so players don't need to follow a shape.

## Example 9: Sakura Forger — Crafting Regular Items
```js
ServerEvents.recipes(event => {
  // The Forger has no Function Slot, so skip recipeGroup
  event.recipes.sakuramemorial.sakura_forger(
    ['minecraft:totem_of_undying'],
    ['8x minecraft:emerald_block', 'minecraft:golden_apple']
  )
    .energy(50000)
    .time(400)
})
```

## Example 10: Adding Lots of Recipes with a Loop
```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial

  // "Input tag: output item" lookup table (swap outputs for items that exist in your pack)
  const plates = {
    '#c:ingots/iron':   'create:iron_sheet',
    '#c:ingots/gold':   'create:golden_sheet',
    '#c:ingots/copper': 'create:copper_sheet'
  }

  // Object.entries turns the table into [input, output] pairs so we can process them one by one
  Object.entries(plates).forEach(([ingot, plate]) => {
    sm.sakura_synthesizer([plate], [ingot])
      .recipeGroup('sakuramemorial:plate_mold')
      .energy(800)
      .time(40)
  })
})
```
> ⚠️ **Inputs can use tags, outputs cannot!** Outputs must always be a specific item ID.
