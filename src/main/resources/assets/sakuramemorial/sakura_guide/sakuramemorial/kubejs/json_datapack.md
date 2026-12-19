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
```text
<world_folder>/datapacks/my_pack/
├─ pack.mcmeta
└─ data/
   └─ mypack/
      └─ recipe/
         └─ raw_iron_double.json   ← Recipe file
```
> ⚠️ In Minecraft 1.21, the folder is named **`recipe`** (singular), not `recipes`.

## Two Ways to Write `type`
| Style | `type` | Needs `machine` field? |
| :--- | :--- | :--- |
| Machine-specific (recommended) | `sakuramemorial:<machine_id>`, e.g., `sakuramemorial:sakura_calciner` | No |
| Generic | `sakuramemorial:machine_processing` | **Yes**, e.g., `"machine": "sakura_calciner"` (no `sakuramemorial:` prefix) |

## Field Reference
| Field | Type | Required | Default | Description |
| :--- | :--- | :--- | :--- | :--- |
| `item_inputs` | Array | No | `[]` | Each entry: `{"item": "id", "count": N}` or `{"tag": "c:xxx", "count": N}` |
| `item_outputs` | Array | No | `[]` | Each entry: `{"id": "id", "count": N}`, with optional `"components": {...}` |
| `recipe_group` | String | No | Blank Module | Function Slot ID (legacy aliases `module` and `mold` are also accepted) |
| `catalyst` | Ingredient | No | None | e.g., `{"item": "minecraft:glowstone"}` |
| `fluid_input` | Object | No | None | `{"fluid": "minecraft:water", "amount": 1000}` or `{"tag": "c:water", "amount": 1000}` |
| `fluid_output` | Object | No | None | `{"id": "minecraft:lava", "amount": 1000}` |
| `energy` | Number | No | `16000` | Total energy cost (AE) |
| `time` | Integer | No | `200` | Processing time (ticks) |

## Full Example 1: Machine-Specific
```json
{
  "type": "sakuramemorial:sakura_calciner",
  "recipe_group": "minecraft:smelting",
  "item_inputs": [
    { "item": "minecraft:raw_iron", "count": 1 }
  ],
  "item_outputs": [
    { "id": "minecraft:iron_ingot", "count": 2 }
  ],
  "energy": 2000,
  "time": 100
}
```

## Full Example 2: Generic + Fluid + Mod Condition
```json
{
  "neoforge:conditions": [
    { "type": "neoforge:mod_loaded", "modid": "mekanism" }
  ],
  "type": "sakuramemorial:machine_processing",
  "machine": "sakura_refluentor",
  "item_inputs": [
    { "tag": "c:dusts/osmium", "count": 2 }
  ],
  "fluid_input": { "fluid": "minecraft:lava", "amount": 500 },
  "item_outputs": [
    { "id": "mekanism:ingot_osmium", "count": 1 }
  ],
  "energy": 4000,
  "time": 80
}
```
`neoforge:conditions` ensures this recipe only loads when Mekanism is installed, preventing missing-item errors.

## Using the Same Format in KubeJS
```js
ServerEvents.recipes(event => {
  event.custom({
    type: 'sakuramemorial:sakura_calciner',
    recipe_group: 'minecraft:smelting',
    item_inputs: [{ item: 'minecraft:raw_iron', count: 1 }],
    item_outputs: [{ id: 'minecraft:iron_ingot', count: 2 }],
    energy: 2000,
    time: 100
  })
})
```
