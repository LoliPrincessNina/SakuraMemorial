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

## 支援的 `type` 寫法
| 寫法 | `type` | 需要 `machine` 欄位？ |
| :--- | :--- | :--- |
| 指定單方塊機器（推薦） | `sakuramemorial:<機器ID>`，例如 `sakuramemorial:sakura_calciner`、 `sakuramemorial:sakura_dreamweaver` | 不需要 |
| 通用單方塊機器 | `sakuramemorial:machine_processing` | **需要**，例如 `"machine": "sakura_calciner"`（不要加 `sakuramemorial:`） |
| 永凍聖殿多方塊 | `sakuramemorial:permafrost_pantheon` | 不需要 |

## 共用輸入／輸出欄位
| 欄位 | 類型 | 預設 | 說明 |
| :--- | :--- | :--- | :--- |
| `item_inputs` | 陣列 | `[]` | 每個元素：`{"item": "id", "count": N}` 或 `{"tag": "c:xxx", "count": N}` |
| `item_outputs` | 陣列 | `[]` | 每個元素：`{"id": "id", "count": N}`，可加 `"components": {...}` |
| `fluid_input` | 物件 | 無 | `{"fluid": "minecraft:water", "amount": 1000}` 或 `{"tag": "c:water", "amount": 1000}` |
| `fluid_inputs` | 陣列 | `[]` | 額外多流體輸入（元素格式同 `fluid_input`） |
| `fluid_output` | 物件 | 無 | `{"id": "minecraft:lava", "amount": 1000}` |
| `generic_key_inputs` | 陣列 | `[]` | AE2 `GenericStack` 陣列（格式見下方） |
| `generic_key_outputs` | 陣列 | `[]` | AE2 `GenericStack` 陣列（格式見下方） |
| `chemical_input` | 物件 | 無 | `{"id": "mekanism:hydrogen", "amount": 1000}`（亦支援 `"chemical"` 欄位） |
| `chemical_inputs` | 陣列 | `[]` | 額外多化學品輸入（格式同 `chemical_input`） |
| `chemical_output` | 物件 | 無 | `{"id": "mekanism:oxygen", "amount": 1000}` |
| `chemical_outputs` | 陣列 | `[]` | 額外多化學品輸出 |

### 單方塊機器專屬欄位
| 欄位 | 類型 | 預設 | 說明 |
| :--- | :--- | :--- | :--- |
| `recipe_group` | 字串 | `sakuramemorial:blank_module` | 功能槽 ID（亦相容舊別名 `module`、 `mold`） |
| `catalyst` | 原料 | 無 | 例如 `{"item": "minecraft:glowstone"}` |
| `energy` | 數字 | `16000` | 總耗能（AE） |
| `time` | 整數 | `200` | 加工時間（tick） |

### 永凍聖殿專屬欄位
| 欄位 | 類型 | 預設 | 說明 |
| :--- | :--- | :--- | :--- |
| `energy` | 數字 | `1000000` | 總耗能（AE） |
| `order` | 整數 | `100` | JEI 排序權重（越小越靠前） |
| `min_tier` | 字串 | `"none"` | `"none"`、 `"sakura"`、 `"glacial"`、 `"astral"`、 `"memorial"`、 `"miracle"`、 `"fathomless"`、 `"genesis"` |
| `requirement` | 字串 | `"none"` | `"none"`、 `"fathomless_strict"`、 `"genesis_strict"` |

## AE2 `GenericStack` JSON 格式
`generic_key_inputs` 與 `generic_key_outputs` 直接使用 AE2 原生 `GenericStack.CODEC` 格式：

```json
{ "#t": "sakuramemorial:memorial_key", "aspect": "sakura_memorial", "#": 1000 }
{ "#t": "ae2:f", "id": "minecraft:water", "#": 1000 }
{ "#t": "ae2:i", "id": "minecraft:diamond", "#": 4 }
```

任何已安裝的 AE2 附屬鍵類型（例如 `appmek:chemical`、`arseng:source`）皆可直接以原生 `"#t"` 物件撰寫。

## 完整範例 1：單方塊機器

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

## 完整範例 3：繁櫻織夢儀（AE 鍵 + 多流體）

```json
{
  "type": "sakuramemorial:sakura_dreamweaver",
  "item_inputs": [
    { "item": "sakuramemorial:sakura_ingot", "count": 1 }
  ],
  "fluid_inputs": [
    { "fluid": "minecraft:water", "amount": 500 },
    { "fluid": "minecraft:lava", "amount": 500 }
  ],
  "generic_key_inputs": [
    { "#t": "sakuramemorial:memorial_key", "aspect": "sakura_memorial", "#": 1000 }
  ],
  "item_outputs": [
    { "id": "sakuramemorial:sakura_memorial_alloy", "count": 2 }
  ],
  "generic_key_outputs": [
    { "#t": "sakuramemorial:memorial_key", "aspect": "chrono_echo", "#": 250 }
  ],
  "energy": 32000,
  "time": 100
}
```

## 完整範例 4：永凍聖殿（含化學品與階級要求）

```json
{
  "neoforge:conditions": [
    { "type": "neoforge:mod_loaded", "modid": "mekanism" },
    { "type": "neoforge:mod_loaded", "modid": "appmek" }
  ],
  "type": "sakuramemorial:permafrost_pantheon",
  "item_inputs": [
    { "item": "minecraft:nether_star", "count": 4 }
  ],
  "generic_key_inputs": [
    { "#t": "sakuramemorial:memorial_key", "aspect": "genesis_quintessence", "#": 10000 }
  ],
  "chemical_input": { "id": "mekanism:antimatter", "amount": 1000 },
  "item_outputs": [
    { "id": "sakuramemorial:sakura_memorial_block", "count": 16 }
  ],
  "energy": 50000000,
  "order": 80,
  "min_tier": "miracle",
  "requirement": "none"
}
```
