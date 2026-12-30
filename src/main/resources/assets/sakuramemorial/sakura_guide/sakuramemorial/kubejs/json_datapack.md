---
navigation:
  title: JSON Datapack Format
  icon: minecraft:map
  parent: sakuramemorial/kubejs/index.md
  position: 8
---
# JSON Datapack Format

Don't want to use KubeJS? You can also add recipes with **datapack** JSON files. KubeJS's `event.custom({...})` uses the exact same format.

## Where Do Files Go?

> `<world_folder>/datapacks/my_pack/`  
> `├─ pack.mcmeta`  
> `└─ data/`  
> `   └─ mypack/`  
> `      └─ recipe/`  
> `         └─ raw_iron_double.json   ← Recipe file`  


> ⚠️ In Minecraft 1.21, the folder is named **`recipe`** (singular), not `recipes`.

## Supported `type` Values
- **Machine-specific (recommended)**：`type`：`sakuramemorial:<machine_id>`, e.g., `sakuramemorial:sakura_calciner`, `sakuramemorial:sakura_dreamweaver` ｜ Needs `machine` field?：No
- **Generic singleblock**：`type`：`sakuramemorial:machine_processing` ｜ Needs `machine` field?：**Yes**, e.g., `"machine": "sakura_calciner"` (no `sakuramemorial:` prefix)
- **Permafrost Pantheon**：`type`：`sakuramemorial:permafrost_pantheon` ｜ Needs `machine` field?：No


## Common Input / Output Fields
- `item_inputs`：Type：Array ｜ Default：`[]` ｜ Description：Each entry: `{"item": "id", "count": N}` or `{"tag": "c:xxx", "count": N}`
- `item_outputs`：Type：Array ｜ Default：`[]` ｜ Description：Each entry: `{"id": "id", "count": N}`, with optional `"components": {...}`
- `fluid_input`：Type：Object ｜ Default：None ｜ Description：`{"fluid": "minecraft:water", "amount": 1000}` or `{"tag": "c:water", "amount": 1000}`
- `fluid_inputs`：Type：Array ｜ Default：`[]` ｜ Description：Additional fluid inputs (same entry format as `fluid_input`)
- `fluid_output`：Type：Object ｜ Default：None ｜ Description：`{"id": "minecraft:lava", "amount": 1000}`
- `generic_key_inputs`：Type：Array ｜ Default：`[]` ｜ Description：AE2 `GenericStack` entries (see format below)
- `generic_key_outputs`：Type：Array ｜ Default：`[]` ｜ Description：AE2 `GenericStack` entries (see format below)
- `chemical_input`：Type：Object ｜ Default：None ｜ Description：`{"id": "mekanism:hydrogen", "amount": 1000}` (alias `"chemical"` also accepted)
- `chemical_inputs`：Type：Array ｜ Default：`[]` ｜ Description：Additional chemical inputs (same entry format as `chemical_input`)
- `chemical_output`：Type：Object ｜ Default：None ｜ Description：`{"id": "mekanism:oxygen", "amount": 1000}`
- `chemical_outputs`：Type：Array ｜ Default：`[]` ｜ Description：Additional chemical outputs


### Singleblock-Only Fields
- `recipe_group`：Type：String ｜ Default：`sakuramemorial:blank_module` ｜ Description：Function Slot ID (legacy aliases `module` and `mold` are also accepted)
- `catalyst`：Type：Ingredient ｜ Default：None ｜ Description：e.g., `{"item": "minecraft:glowstone"}`
- `energy`：Type：Number ｜ Default：`16000` ｜ Description：Total energy cost (AE)
- `time`：Type：Integer ｜ Default：`200` ｜ Description：Processing time (ticks)


### Permafrost Pantheon-Only Fields
- `energy`：Type：Number ｜ Default：`1000000` ｜ Description：Total energy cost (AE)
- `order`：Type：Integer ｜ Default：`100` ｜ Description：JEI sort order (lower = earlier)
- `min_tier`：Type：String ｜ Default：`"none"` ｜ Description：`"none"`, `"sakura"`, `"glacial"`, `"astral"`, `"memorial"`, `"miracle"`, `"fathomless"`, `"genesis"`
- `requirement`：Type：String ｜ Default：`"none"` ｜ Description：`"none"`, `"fathomless_strict"`, `"genesis_strict"`


## AE2 `GenericStack` JSON Format
`generic_key_inputs` and `generic_key_outputs` use AE2's native `GenericStack.CODEC` format:

> `{ "#t": "sakuramemorial:memorial_key", "aspect": "sakura_memorial", "#": 1000 }`  
> `{ "#t": "ae2:f", "id": "minecraft:water", "#": 1000 }`  
> `{ "#t": "ae2:i", "id": "minecraft:diamond", "#": 4 }`  


Any installed AE2 addon key type (such as `appmek:chemical` or `arseng:source`) works with its native `"#t"` object.

## Full Example 1: Singleblock Machine

> `{`  
> `  "type": "sakuramemorial:sakura_calciner",`  
> `  "recipe_group": "minecraft:smelting",`  
> `  "item_inputs": [`  
> `    { "item": "minecraft:raw_iron", "count": 1 }`  
> `  ],`  
> `  "item_outputs": [`  
> `    { "id": "minecraft:iron_ingot", "count": 2 }`  
> `  ],`  
> `  "energy": 2000,`  
> `  "time": 100`  
> `}`  


## Full Example 2: Generic + Fluid + Mod Condition

> `{`  
> `  "neoforge:conditions": [`  
> `    { "type": "neoforge:mod_loaded", "modid": "mekanism" }`  
> `  ],`  
> `  "type": "sakuramemorial:machine_processing",`  
> `  "machine": "sakura_refluentor",`  
> `  "item_inputs": [`  
> `    { "tag": "c:dusts/osmium", "count": 2 }`  
> `  ],`  
> `  "fluid_input": { "fluid": "minecraft:lava", "amount": 500 },`  
> `  "item_outputs": [`  
> `    { "id": "mekanism:ingot_osmium", "count": 1 }`  
> `  ],`  
> `  "energy": 4000,`  
> `  "time": 80`  
> `}`  


## Full Example 3: Sakura Dreamweaver (AE Keys + Multi-Fluid)

> `{`  
> `  "type": "sakuramemorial:sakura_dreamweaver",`  
> `  "item_inputs": [`  
> `    { "item": "sakuramemorial:sakura_ingot", "count": 1 }`  
> `  ],`  
> `  "fluid_inputs": [`  
> `    { "fluid": "minecraft:water", "amount": 500 },`  
> `    { "fluid": "minecraft:lava", "amount": 500 }`  
> `  ],`  
> `  "generic_key_inputs": [`  
> `    { "#t": "sakuramemorial:memorial_key", "aspect": "sakura_memorial", "#": 1000 }`  
> `  ],`  
> `  "item_outputs": [`  
> `    { "id": "sakuramemorial:sakura_memorial_alloy", "count": 2 }`  
> `  ],`  
> `  "generic_key_outputs": [`  
> `    { "#t": "sakuramemorial:memorial_key", "aspect": "chrono_echo", "#": 250 }`  
> `  ],`  
> `  "energy": 32000,`  
> `  "time": 100`  
> `}`  


## Full Example 4: Permafrost Pantheon (with Chemicals & Tier)

> `{`  
> `  "neoforge:conditions": [`  
> `    { "type": "neoforge:mod_loaded", "modid": "mekanism" },`  
> `    { "type": "neoforge:mod_loaded", "modid": "appmek" }`  
> `  ],`  
> `  "type": "sakuramemorial:permafrost_pantheon",`  
> `  "item_inputs": [`  
> `    { "item": "minecraft:nether_star", "count": 4 }`  
> `  ],`  
> `  "generic_key_inputs": [`  
> `    { "#t": "sakuramemorial:memorial_key", "aspect": "genesis_quintessence", "#": 10000 }`  
> `  ],`  
> `  "chemical_input": { "id": "mekanism:antimatter", "amount": 1000 },`  
> `  "item_outputs": [`  
> `    { "id": "sakuramemorial:sakura_memorial_block", "count": 16 }`  
> `  ],`  
> `  "energy": 50000000,`  
> `  "order": 80,`  
> `  "min_tier": "miracle",`  
> `  "requirement": "none"`  
> `}`
