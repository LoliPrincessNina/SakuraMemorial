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

> `<世界資料夾>/datapacks/my_pack/`  
> `├─ pack.mcmeta`  
> `└─ data/`  
> `   └─ mypack/`  
> `      └─ recipe/`  
> `         └─ raw_iron_double.json   ← 配方檔案`  


> ⚠️ Minecraft 1.21 的資料夾名稱是 **`recipe`**（單數），不是 `recipes`。

## 支援的 `type` 寫法
- **指定單方塊機器（推薦）**：`type`：`sakuramemorial:<機器ID>`，例如 `sakuramemorial:sakura_calciner`、 `sakuramemorial:sakura_dreamweaver` ｜ 需要 `machine` 欄位？：不需要
- **通用單方塊機器**：`type`：`sakuramemorial:machine_processing` ｜ 需要 `machine` 欄位？：**需要**，例如 `"machine": "sakura_calciner"`（不要加 `sakuramemorial:`）
- **永凍聖殿多方塊**：`type`：`sakuramemorial:permafrost_pantheon` ｜ 需要 `machine` 欄位？：不需要


## 共用輸入／輸出欄位
- `item_inputs`：類型：陣列 ｜ 預設：`[]` ｜ 說明：每個元素：`{"item": "id", "count": N}` 或 `{"tag": "c:xxx", "count": N}`
- `item_outputs`：類型：陣列 ｜ 預設：`[]` ｜ 說明：每個元素：`{"id": "id", "count": N}`，可加 `"components": {...}`
- `fluid_input`：類型：物件 ｜ 預設：無 ｜ 說明：`{"fluid": "minecraft:water", "amount": 1000}` 或 `{"tag": "c:water", "amount": 1000}`
- `fluid_inputs`：類型：陣列 ｜ 預設：`[]` ｜ 說明：額外多流體輸入（元素格式同 `fluid_input`）
- `fluid_output`：類型：物件 ｜ 預設：無 ｜ 說明：`{"id": "minecraft:lava", "amount": 1000}`
- `generic_key_inputs`：類型：陣列 ｜ 預設：`[]` ｜ 說明：AE2 `GenericStack` 陣列（格式見下方）
- `generic_key_outputs`：類型：陣列 ｜ 預設：`[]` ｜ 說明：AE2 `GenericStack` 陣列（格式見下方）
- `chemical_input`：類型：物件 ｜ 預設：無 ｜ 說明：`{"id": "mekanism:hydrogen", "amount": 1000}`（亦支援 `"chemical"` 欄位）
- `chemical_inputs`：類型：陣列 ｜ 預設：`[]` ｜ 說明：額外多化學品輸入（格式同 `chemical_input`）
- `chemical_output`：類型：物件 ｜ 預設：無 ｜ 說明：`{"id": "mekanism:oxygen", "amount": 1000}`
- `chemical_outputs`：類型：陣列 ｜ 預設：`[]` ｜ 說明：額外多化學品輸出


### 單方塊機器專屬欄位
- `recipe_group`：類型：字串 ｜ 預設：`sakuramemorial:blank_module` ｜ 說明：功能槽 ID（亦相容舊別名 `module`、 `mold`）
- `catalyst`：類型：原料 ｜ 預設：無 ｜ 說明：例如 `{"item": "minecraft:glowstone"}`
- `energy`：類型：數字 ｜ 預設：`16000` ｜ 說明：總耗能（AE）
- `time`：類型：整數 ｜ 預設：`200` ｜ 說明：加工時間（tick）


### 永凍聖殿專屬欄位
- `energy`：類型：數字 ｜ 預設：`1000000` ｜ 說明：總耗能（AE）
- `order`：類型：整數 ｜ 預設：`100` ｜ 說明：JEI 排序權重（越小越靠前）
- `min_tier`：類型：字串 ｜ 預設：`"none"` ｜ 說明：`"none"`、 `"sakura"`、 `"glacial"`、 `"astral"`、 `"memorial"`、 `"miracle"`、 `"fathomless"`、 `"genesis"`
- `requirement`：類型：字串 ｜ 預設：`"none"` ｜ 說明：`"none"`、 `"fathomless_strict"`、 `"genesis_strict"`


## AE2 `GenericStack` JSON 格式
`generic_key_inputs` 與 `generic_key_outputs` 直接使用 AE2 原生 `GenericStack.CODEC` 格式：

> `{ "#t": "sakuramemorial:memorial_key", "aspect": "sakura_memorial", "#": 1000 }`  
> `{ "#t": "ae2:f", "id": "minecraft:water", "#": 1000 }`  
> `{ "#t": "ae2:i", "id": "minecraft:diamond", "#": 4 }`  


任何已安裝的 AE2 附屬鍵類型（例如 `appmek:chemical`、`arseng:source`）皆可直接以原生 `"#t"` 物件撰寫。

## 完整範例 1：單方塊機器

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


## 完整範例 2：通用寫法 + 流體 + 條件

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


## 完整範例 3：繁櫻織夢儀（AE 鍵 + 多流體）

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


## 完整範例 4：永凍聖殿（含化學品與階級要求）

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
