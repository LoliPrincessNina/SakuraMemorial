---
navigation:
  title: Full Recipe Syntax
  icon: minecraft:paper
  parent: sakuramemorial/kubejs/index.md
  position: 2
---
# Full Recipe Syntax

## Basic Structure
```js
event.recipes.sakuramemorial.<machine_id>(outputs, inputs)
  .recipeGroup('function_slot_id')   // Optional
  .catalyst('catalyst')              // Optional
  .fluidInput('fluid_input')         // Optional
  .fluidOutput('fluid_output')       // Optional
  .energy(total_energy)              // Optional
  .time(processing_time)             // Optional
```
The `.xxx()` calls attached to the end are called **chained methods**—you can put them in any order and only include the ones you need.

## Valid Machine IDs
`sakura_forger`, `sakura_vacuum_station`, `sakura_bottling_station`, `sakura_mixer`, `sakura_tideveil`, `sakura_harmonizer`, `sakura_emporium`, `sakura_polymerizer`, `sakura_refluentor`, `sakura_calciner`, `sakura_germinator`, `sakura_disintegrator`, `sakura_phasor`, `sakura_synthesizer`, `sakura_collapsor`, `sakura_dreamweaver`, `sakura_fabricator`

> ⚠️ The Sakura Generator and Sakura Galvanizer do **not** have recipes. Check the [Machine Support Table](machines.md) to see which machines work best with custom recipes.

## Parameter Reference
| Parameter | Syntax | Type | Default | Description |
| :--- | :--- | :--- | :--- | :--- |
| Outputs | 1st argument | Item array | `[]` | Items produced when done |
| Inputs | 2nd argument | Ingredient array | `[]` | Items consumed per craft |
| Function Slot | `.recipeGroup('id')` | String ID | `sakuramemorial:blank_module` | What must be in the Function Slot to run the recipe |
| Catalyst | `.catalyst('item')` | Ingredient | None | Item that is **not consumed**; only works on machines with a Catalyst Slot |
| Fluid Input | `.fluidInput('…')` | Fluid (with amount) | None | Consumed from the fluid input tank |
| Fluid Output | `.fluidOutput('…')` | Fluid (with amount) | None | Sent to the fluid output tank |
| Energy | `.energy(number)` | Decimal | `16000` | Total AE to complete **one** craft |
| Time | `.time(number)` | Integer | `200` | Ticks per craft (20 ticks = 1 second) |

## Item Syntax
| Format | Meaning |
| :--- | :--- |
| `'minecraft:diamond'` | 1 Diamond |
| `'3x minecraft:diamond'` | 3 Diamonds (lowercase `x`, followed by a space) |
| `'#c:ingots/iron'` | Any Iron Ingot (tag) |
| `'4x #c:ingots/iron'` | Any 4 Iron Ingots |
| `Item.of('minecraft:diamond', 3)` | Another way to write 3 Diamonds |

> 💡 **Input counts can go above 64!** For example, `'128x minecraft:cobblestone'`. The machine sums items across all input slots—just note that if the total exceeds "slot count × slot limit", players will need Capacity Cards to fit it all.

## Fluid Syntax
| Format | Meaning |
| :--- | :--- |
| `'1000x minecraft:water'` | 1,000 mB water |
| `'250x minecraft:lava'` | 250 mB lava |
| `'1000x #c:water'` | 1,000 mB of any fluid tagged water (`.fluidInput` only) |
| `Fluid.of('minecraft:water', 1000)` | Alternative syntax |

> ⚠️ Leaving out the amount (e.g., just `'minecraft:water'`) defaults to **1,000 mB**.

## Energy & Time Notes
- Acceleration Cards and Parallel Cards multiply energy and speed further. For example, `.energy(2000).time(100)` with a Basic Acceleration Card becomes 50 ticks and 3,000 AE.
- Minimum processing time is 1 tick.

## Alternative: Generic Function (Advanced)
There is also `event.recipes.sakuramemorial.machine_processing(machine, outputs, inputs)`, but it is **not recommended** in the current version: KubeJS automatically prepends `minecraft:` to the machine name (like `minecraft:sakura_calciner`), causing the recipe to fail to load. **Always use the machine-ID functions above**, or use [`event.custom()`](json_datapack.md).

## Full Example: Using Every Parameter
```js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_polymerizer(
    ['2x minecraft:netherite_ingot'],                    // Outputs
    ['4x minecraft:netherite_scrap', '4x #c:ingots/gold'] // Inputs
  )
    .recipeGroup('sakuramemorial:blank_module') // Function Slot: Blank Module (can be omitted)
    .fluidInput('1000x minecraft:lava')         // Consumes 1000 mB lava
    .fluidOutput('500x minecraft:water')        // Outputs 500 mB water
    .energy(8000)
    .time(100)
})
```
