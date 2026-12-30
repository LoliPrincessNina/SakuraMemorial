---
navigation:
  title: Full Recipe Syntax
  icon: minecraft:paper
  parent: sakuramemorial/kubejs/index.md
  position: 2
---
# Full Recipe Syntax

## Singleblock Machine Structure

> `event.recipes.sakuramemorial.<machine_id>(outputs, inputs)`  
> `  .recipeGroup('function_slot_id')         // Optional (default: blank_module)`  
> `  .catalyst('catalyst')                    // Optional (not available on Dreamweaver)`  
> `  .fluidInput('fluid_input')               // Optional (single fluid input)`  
> `  .fluidInputs(['fluid_1', 'fluid_2'])     // Optional (extra/multi-fluid inputs)`  
> `  .fluidOutput('fluid_output')             // Optional (single fluid output)`  
> `  .genericKeyInputs(['1000x ...'])         // Optional (alias: .keyInputs([...]))`  
> `  .genericKeyOutputs(['500x ...'])         // Optional (alias: .keyOutputs([...]))`  
> `  .chemicalInput('1000x mekanism:...')     // Optional (single chemical input)`  
> `  .chemicalInputs(['500x mekanism:...'])   // Optional (extra/multi-chemical inputs)`  
> `  .chemicalOutput('1000x mekanism:...')    // Optional (single chemical output)`  
> `  .chemicalOutputs(['500x mekanism:...'])  // Optional (extra/multi-chemical outputs)`  
> `  .energy(total_energy)                    // Optional (default: 16000)`  
> `  .time(processing_time)                   // Optional (default: 200)`  


The `.xxx()` calls attached to the end are **chained methods**—you can put them in any order and only include the ones you need.

> 💡 **Zero-item & output-only constructors**: Every machine function also accepts 1 argument (`sm.sakura_dreamweaver(outputs)`) or 0 arguments (`sm.sakura_dreamweaver()`) for pure AEKey, fluid, or chemical recipes.

## Valid Recipe Target IDs
- **Singleblock processing machines (18)**:
  `sakura_forger`, `sakura_vacuum_station`, `sakura_bottling_station`, `sakura_mixer`, `sakura_tideveil`, `sakura_harmonizer`, `sakura_emporium`, `sakura_starbreaker`, `sakura_polymerizer`, `sakura_refluentor`, `sakura_calciner`, `sakura_germinator`, `sakura_disintegrator`, `sakura_phasor`, `sakura_synthesizer`, `sakura_collapsor`, `sakura_dreamweaver`, `sakura_fabricator`
- **Generic singleblock serializer**: `machine_processing(machine_id, outputs, inputs)`
- **Endgame multiblock**: `permafrost_pantheon(outputs, inputs)`

> ⚠️ The Sakura Generator and Sakura Galvanizer do **not** have recipe schemas. Check the [Machine Support Table](machines.md) to see which machines support fluids, AE Keys, chemicals, and custom recipes.

## Singleblock Parameter Reference
- **Outputs**：Syntax：1st argument ｜ Type：Item array ｜ Default：`[]` ｜ Description：Items produced when done
- **Inputs**：Syntax：2nd argument ｜ Type：Ingredient array ｜ Default：`[]` ｜ Description：Items consumed per craft
- **Function Slot**：Syntax：`.recipeGroup('id')` ｜ Type：String ID ｜ Default：`sakuramemorial:blank_module` ｜ Description：What must be in the Function Slot to run the recipe
- **Catalyst**：Syntax：`.catalyst('item')` ｜ Type：Ingredient ｜ Default：None ｜ Description：Item that is **not consumed**; only works on machines with a Catalyst Slot
- **Fluid Input**：Syntax：`.fluidInput('…')` ｜ Type：Fluid (with amount) ｜ Default：None ｜ Description：Single fluid input
- **Multi-Fluid Inputs**：Syntax：`.fluidInputs([...])` ｜ Type：Fluid array ｜ Default：`[]` ｜ Description：Additional fluid inputs (used by **Sakura Dreamweaver**)
- **Fluid Output**：Syntax：`.fluidOutput('…')` ｜ Type：Fluid (with amount) ｜ Default：None ｜ Description：Produced into the fluid output tank (or Dreamweaver AE Key output grid)
- **AE2 Generic Key Inputs**：Syntax：`.genericKeyInputs([...])` / `.keyInputs([...])` ｜ Type：`GenericStack` array ｜ Default：`[]` ｜ Description：AE2 Generic Keys consumed (Dreamweaver 4×4 AE Key input grid)
- **AE2 Generic Key Outputs**：Syntax：`.genericKeyOutputs([...])` / `.keyOutputs([...])` ｜ Type：`GenericStack` array ｜ Default：`[]` ｜ Description：AE2 Generic Keys produced (Dreamweaver 4×4 AE Key output grid)
- **Chemical Input(s)**：Syntax：`.chemicalInput('…')` / `.chemicalInputs([...])` ｜ Type：Chemical spec ｜ Default：None / `[]` ｜ Description：Mekanism chemical inputs (Phasor / Bottling / Vacuum / Dreamweaver)
- **Chemical Output(s)**：Syntax：`.chemicalOutput('…')` / `.chemicalOutputs([...])` ｜ Type：Chemical spec ｜ Default：None / `[]` ｜ Description：Mekanism chemical outputs (Phasor / Bottling / Vacuum / Dreamweaver)
- **Energy**：Syntax：`.energy(number)` ｜ Type：Decimal ｜ Default：`16000` ｜ Description：Total AE to complete **one** craft
- **Time**：Syntax：`.time(number)` ｜ Type：Integer ｜ Default：`200` ｜ Description：Ticks per craft (20 ticks = 1 second)


## Item Syntax
- `'minecraft:diamond'`：1 Diamond
- `'3x minecraft:diamond'`：3 Diamonds (lowercase `x`, followed by a space)
- `'#c:ingots/iron'`：Any Iron Ingot (tag)
- `'4x #c:ingots/iron'`：Any 4 Iron Ingots
- `Item.of('minecraft:diamond', 3)`：Another way to write 3 Diamonds


> 💡 **Input counts can go above 64!** For example, `'128x minecraft:cobblestone'`. The machine sums items across all input slots—if the total exceeds "slot count × slot limit", players will need Capacity Cards.

## Fluid Syntax
- `'1000x minecraft:water'`：1,000 mB water
- `'250x minecraft:lava'`：250 mB lava
- `'1000x #c:water'`：1,000 mB of any fluid tagged water (`.fluidInput` / `.fluidInputs` only)
- `Fluid.of('minecraft:water', 1000)`：Alternative syntax


> ⚠️ Leaving out the amount (e.g., `'minecraft:water'`) defaults to **1,000 mB**.

## AE2 Generic Key Syntax (`generic_key_inputs` / `generic_key_outputs`)
Supported by the **Sakura Dreamweaver** and the **Permafrost Pantheon**. Each entry can be written in four ways:

- **String shorthand**：`'1000x sakuramemorial:sakura_memorial'`, `'500x memorial:chrono_echo'`, `'1000x fluid:minecraft:water'`, `'4x item:minecraft:diamond'`, `'1000x chemical:mekanism:hydrogen'`
- **Object shorthand**：`{ aspect: 'sakura_memorial', amount: 1000 }`, `{ fluid: 'minecraft:water', amount: 1000 }`, `{ item: 'minecraft:diamond', amount: 4 }`, `{ chemical: 'mekanism:hydrogen', amount: 1000 }`
- **`SakuraKey` helper**：`SakuraKey.aspect('sakura_memorial', 1000)`, `SakuraKey.fluid('minecraft:water', 1000)`, `SakuraKey.item('minecraft:diamond', 4)`, `SakuraKey.chemicalKey('mekanism:hydrogen', 1000)`
- **Native AE2 JSON** (any addon `AEKey`)：`{ '#t': 'sakuramemorial:memorial_key', aspect: 'sakura_memorial', '#': 1000 }`, `{ '#t': 'arseng:source', '#': 500 }`


### Built-In Sakura Aspects (12)
Use any of these IDs with `memorial:<name>`, `sakuramemorial:<name>`, or `SakuraKey.aspect('<name>', amount)`:
`sakura_memorial`, `voltaic_surge`, `cosmic_reverie`, `mortal_devotion`, `chrono_echo`, `ethereal_haze`, `weeping_rime`, `abyssal_dread`, `vitality_prima`, `blight_ichor`, `radiant_gleam`, `genesis_quintessence`

### `SakuraKey` Global Helper
- `SakuraKey.aspect(name, amount)` / `SakuraKey.memorial(name, amount)`：Returns：`GenericStack` ｜ Notes：Creates one of the 12 Sakura Memorial Aspect keys
- `SakuraKey.item(id, amount)`：Returns：`GenericStack` ｜ Notes：Creates an `AEItemKey` stack
- `SakuraKey.fluid(id, amount)`：Returns：`GenericStack` ｜ Notes：Creates an `AEFluidKey` stack
- `SakuraKey.chemical(id, amount)`：Returns：`ChemicalStackSpec` ｜ Notes：Safe even without Mekanism; for `.chemicalInput(s)` / `.chemicalOutput(s)`
- `SakuraKey.chemicalKey(id, amount)`：Returns：`GenericStack` ｜ Notes：Creates a `MekanismKey`; requires **both** `mekanism` and `appmek`
- `SakuraKey.of(spec)`：Returns：`GenericStack` ｜ Notes：Parses any string shorthand (e.g., `'500x memorial:chrono_echo'`)
- `SakuraKey.isMekanismLoaded()`：Returns：`boolean` ｜ Notes：`true` when Mekanism is installed
- `SakuraKey.isAppMekLoaded()`：Returns：`boolean` ｜ Notes：`true` when both Mekanism and Applied Mekanistics (`appmek`) are installed


## Chemical Syntax (Mekanism Optional)
`.chemicalInput(...)`, `.chemicalInputs([...])`, `.chemicalOutput(...)`, and `.chemicalOutputs([...])` use a Mekanism-free descriptor (`sakuramemorial:chemical_stack`), so scripts never throw `ClassNotFoundException` if Mekanism is absent:

- `'1000x mekanism:hydrogen'`：1,000 mB Hydrogen
- `'mekanism:oxygen'`：1,000 mB Oxygen (default amount when omitted)
- `{ id: 'mekanism:chlorine', amount: 500 }`：500 mB Chlorine (also accepts `{ chemical: '...', amount: 500 }`)
- `SakuraKey.chemical('mekanism:sulfur_dioxide', 250)`：250 mB Sulfur Dioxide


> 💡 Wrap chemical recipes in `if (SakuraKey.isMekanismLoaded()) { ... }` (or `if (SakuraKey.isAppMekLoaded())` for **Sakura Dreamweaver** and **Permafrost Pantheon** chemical recipes, which store chemicals via Applied Mekanistics `MekanismKey`) so your pack stays clean even if players remove Mekanism.

## Permafrost Pantheon Syntax (Endgame Multiblock)

> `event.recipes.sakuramemorial.permafrost_pantheon(outputs, inputs)`  
> `  .fluidInput('1000x minecraft:water')      // Optional`  
> `  .fluidInputs(['500x minecraft:lava'])     // Optional`  
> `  .fluidOutput('1000x ...')                 // Optional`  
> `  .genericKeyInputs(['10000x ...'])         // Optional (alias: .keyInputs([...]))`  
> `  .genericKeyOutputs(['5000x ...'])         // Optional (alias: .keyOutputs([...]))`  
> `  .chemicalInput('1000x mekanism:...')      // Optional (requires mekanism + appmek)`  
> `  .chemicalInputs(['...'])                  // Optional`  
> `  .chemicalOutput('1000x mekanism:...')     // Optional`  
> `  .chemicalOutputs(['...'])                 // Optional`  
> `  .energy(1000000)                          // Optional (default: 1,000,000 AE)`  
> `  .order(100)                               // Optional (JEI sort order, default: 100)`  
> `  .minTier('sakura')                        // Optional (default: 'none')`  
> `  .requirement('none')                      // Optional (default: 'none')`  


Also supports 1-arg (`permafrost_pantheon(outputs)`) and 0-arg (`permafrost_pantheon()`) constructors.

- `.energy(number)`：Valid Values：Any positive decimal ｜ Default：`1000000` ｜ Description：Total AE cost per craft
- `.order(int)`：Valid Values：Integer ｜ Default：`100` ｜ Description：Display sort priority in JEI (lower = earlier)
- `.minTier(tier)`：Valid Values：`'none'`, `'sakura'`, `'glacial'`, `'astral'`, `'memorial'`, `'miracle'`, `'fathomless'`, `'genesis'` ｜ Default：`'none'` ｜ Description：Minimum Speed/Parallel/Thread upgrade tier required
- `.requirement(req)`：Valid Values：`'none'`, `'fathomless_strict'`, `'genesis_strict'` ｜ Default：`'none'` ｜ Description：Strict full-Pantheon structure requirement (zero Blank/I/O units, all 288 side slots filled, all perf slots Fathomless/Genesis)


## Generic Machine Function (`machine_processing`)
You can also target any singleblock machine dynamically via `event.recipes.sakuramemorial.machine_processing(machine, outputs, inputs)`:

> `ServerEvents.recipes(event => {`  
> `  event.recipes.sakuramemorial.machine_processing(`  
> `    'sakura_calciner',`  
> `    ['2x minecraft:iron_ingot'],`  
> `    ['minecraft:raw_iron']`  
> `  )`  
> `    .recipeGroup('minecraft:smelting')`  
> `    .energy(2000)`  
> `    .time(100)`  
> `})`  


The first argument uses a typed enum component (pass the bare machine ID like `'sakura_calciner'`, without `sakuramemorial:`).

## Energy & Time Notes
- Acceleration Cards and Parallel Cards multiply energy and speed further. For example, `.energy(2000).time(100)` with a Basic Acceleration Card becomes 50 ticks and 3,000 AE.
- Minimum singleblock processing time is 1 tick.
- Permafrost Pantheon duration is determined by the installed **Speed Unit** tier (`12.5s` down to `0t` instant Genesis).
