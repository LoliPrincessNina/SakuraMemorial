---
navigation:
  title: JSON 資料包寫法
  icon: minecraft:map
  parent: sakuramemorial/kubejs/index.md
  position: 8
---
# JSON 資料包寫法

不想用 KubeJS？也可以用 **資料包** 的 JSON 檔案新增配方。KubeJS 的 `event.custom({...})` 也使用完全相同的格式。

## 檔案放哪裡？
```text
<世界資料夾>/datapacks/my_pack/
├─ pack.mcmeta
└─ data/
   └─ mypack/
      └─ recipe/
         └─ raw_iron_double.json   ← 配方檔案
```
> ⚠️ Minecraft 1.21 的資料夾名稱是 **`recipe`**（單數），不是 `recipes`。

## 兩種 type 寫法
| 寫法 | type | 需要 `machine` 欄位？ |
| :--- | :--- | :--- |
| 指定機器（推薦） | `sakuramemorial:<機器ID>`，例如 `sakuramemorial:sakura_calciner` | 不需要 |
| 通用 | `sakuramemorial:machine_processing` | **需要**，例如 `"machine": "sakura_calciner"`（不要加 `sakuramemorial:`） |

## 欄位說明
| 欄位 | 類型 | 必填 | 預設 | 說明 |
| :--- | :--- | :--- | :--- | :--- |
| `item_inputs` | 陣列 | 否 | `[]` | 每個元素：`{"item": "id", "count": N}` 或 `{"tag": "c:xxx", "count": N}` |
| `item_outputs` | 陣列 | 否 | `[]` | 每個元素：`{"id": "id", "count": N}`，可加 `"components": {...}` |
| `recipe_group` | 字串 | 否 | 空白模塊 | 功能槽 ID（也接受舊名稱 `module`、`mold`） |
| `catalyst` | 原料 | 否 | 無 | 例如 `{"item": "minecraft:glowstone"}` |
| `fluid_input` | 物件 | 否 | 無 | `{"fluid": "minecraft:water", "amount": 1000}` 或 `{"tag": "c:water", "amount": 1000}` |
| `fluid_output` | 物件 | 否 | 無 | `{"id": "minecraft:lava", "amount": 1000}` |
| `energy` | 數字 | 否 | `16000` | 總耗能（AE） |
| `time` | 整數 | 否 | `200` | 加工時間（tick） |

## 完整範例 1：指定機器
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

## 完整範例 2：通用寫法 + 流體 + 條件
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
`neoforge:conditions` 讓這個配方只有在安裝 Mekanism 時才會載入，避免缺少物品導致錯誤。

## 在 KubeJS 中使用相同格式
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
