---
navigation:
  title: KubeJS Integration
  icon: sakuramemorial:blank_module
  parent: sakuramemorial/index.md
  position: 90
---
# KubeJS Recipe Integration

Sakura Memorial provides native **KubeJS 7.2** `RecipeSchema` support! You can add or remove custom recipes for any Sakura Memorial machine directly inside `ServerEvents.recipes`.

## Syntax

```js
ServerEvents.recipes(event => {
  // Basic syntax: event.recipes.sakuramemorial.<machine_id>(item_outputs, item_inputs)
  event.recipes.sakuramemorial.sakura_calciner(
    ['2x minecraft:iron_ingot'],
    ['minecraft:raw_iron']
  ).module('sakuramemorial:furnace_module')
   .energy(2000)
   .time(80)

  // Fluid + Module example (Sakura Phasor)
  event.recipes.sakuramemorial.sakura_phasor([], [])
    .fluidInput('1000x minecraft:water')
    .fluidOutput(Fluid.of('mekanism:heavy_water', 1000))
    .module('sakuramemorial:heavy_water_module')
    .energy(4000)
    .time(40)
})
```

## Available Machine IDs
- `sakura_phasor`, `sakura_calciner`, `sakura_germinator`, `sakura_collapsor`
- `sakura_synthesizer`, `sakura_disintegrator`, `sakura_polymerizer`, `sakura_refluentor`
- `sakura_mixer`, `sakura_bottling_station`, `sakura_vacuum_station`, `sakura_fusion_core`, `sakura_dreamweaver`

## Chainable Optional Methods
| Method | Description | Default |
| :--- | :--- | :--- |
| `.module('mod:item_id')` | Required item in the Function Slot | `sakuramemorial:blank_module` |
| `.catalyst('mod:item_id')` | Optional catalyst ingredient | None |
| `.fluidInput('1000x mod:fluid')` | Input fluid ingredient | None |
| `.fluidOutput(Fluid.of(...))` | Output fluid stack | None |
| `.energy(number)` | Total AE energy cost | `1000` |
| `.time(ticks)` | Processing time in ticks | `100` |
