---
navigation:
  title: JSON 数据包写法
  icon: minecraft:map
  parent: sakuramemorial/kubejs/index.md
  position: 8
---
# JSON 数据包写法

不想用 KubeJS？也可以用 **数据包** 的 JSON 文件新增配方。KubeJS 的 `event.custom({...})` 也使用完全相同的格式。

## 文件放哪里？

> `<世界文件夹>/datapacks/my_pack/`  
> `├─ pack.mcmeta`  
> `└─ data/`  
> `   └─ mypack/`  
> `      └─ recipe/`  
> `         └─ raw_iron_double.json   ← 配方文件`  


> ⚠️ Minecraft 1.21 的文件夹名称是 **`recipe`**（单数），不是 `recipes`。

## 支持的 `type` 写法
- **指定单方块机器（推荐）**：`type`：`sakuramemorial:<机器ID>`，例如 `sakuramemorial:sakura_calciner`、 `sakuramemorial:sakura_dreamweaver` ｜ 需要 `machine` 字段？：不需要
- **通用单方块机器**：`type`：`sakuramemorial:machine_processing` ｜ 需要 `machine` 字段？：**需要**，例如 `"machine": "sakura_calciner"`（不要加 `sakuramemorial:`）
- **永冻圣殿多方块**：`type`：`sakuramemorial:permafrost_pantheon` ｜ 需要 `machine` 字段？：不需要


## 共用输入／输出字段
- `item_inputs`：类型：数组 ｜ 默认：`[]` ｜ 说明：每个元素：`{"item": "id", "count": N}` 或 `{"tag": "c:xxx", "count": N}`
- `item_outputs`：类型：数组 ｜ 默认：`[]` ｜ 说明：每个元素：`{"id": "id", "count": N}`，可加 `"components": {...}`
- `fluid_input`：类型：对象 ｜ 默认：无 ｜ 说明：`{"fluid": "minecraft:water", "amount": 1000}` 或 `{"tag": "c:water", "amount": 1000}`
- `fluid_inputs`：类型：数组 ｜ 默认：`[]` ｜ 说明：额外多流体输入（元素格式同 `fluid_input`）
- `fluid_output`：类型：对象 ｜ 默认：无 ｜ 说明：`{"id": "minecraft:lava", "amount": 1000}`
- `generic_key_inputs`：类型：数组 ｜ 默认：`[]` ｜ 说明：AE2 `GenericStack` 数组（格式见下方）
- `generic_key_outputs`：类型：数组 ｜ 默认：`[]` ｜ 说明：AE2 `GenericStack` 数组（格式见下方）
- `chemical_input`：类型：对象 ｜ 默认：无 ｜ 说明：`{"id": "mekanism:hydrogen", "amount": 1000}`（亦支持 `"chemical"` 字段）
- `chemical_inputs`：类型：数组 ｜ 默认：`[]` ｜ 说明：额外多化学品输入（格式同 `chemical_input`）
- `chemical_output`：类型：对象 ｜ 默认：无 ｜ 说明：`{"id": "mekanism:oxygen", "amount": 1000}`
- `chemical_outputs`：类型：数组 ｜ 默认：`[]` ｜ 说明：额外多化学品输出


### 单方块机器专属字段
- `recipe_group`：类型：字符串 ｜ 默认：`sakuramemorial:blank_module` ｜ 说明：功能槽 ID（亦兼容旧别名 `module`、 `mold`）
- `catalyst`：类型：原料 ｜ 默认：无 ｜ 说明：例如 `{"item": "minecraft:glowstone"}`
- `energy`：类型：数字 ｜ 默认：`16000` ｜ 说明：总耗能（AE）
- `time`：类型：整数 ｜ 默认：`200` ｜ 说明：加工时间（tick）


### 永冻圣殿专属字段
- `energy`：类型：数字 ｜ 默认：`1000000` ｜ 说明：总耗能（AE）
- `order`：类型：整数 ｜ 默认：`100` ｜ 说明：JEI 排序权重（越小越靠前）
- `min_tier`：类型：字符串 ｜ 默认：`"none"` ｜ 说明：`"none"`、 `"sakura"`、 `"glacial"`、 `"astral"`、 `"memorial"`、 `"miracle"`、 `"fathomless"`、 `"genesis"`
- `requirement`：类型：字符串 ｜ 默认：`"none"` ｜ 说明：`"none"`、 `"fathomless_strict"`、 `"genesis_strict"`


## AE2 `GenericStack` JSON 格式
`generic_key_inputs` 与 `generic_key_outputs` 直接使用 AE2 原生 `GenericStack.CODEC` 格式：

> `{ "#t": "sakuramemorial:memorial_key", "aspect": "sakura_memorial", "#": 1000 }`  
> `{ "#t": "ae2:f", "id": "minecraft:water", "#": 1000 }`  
> `{ "#t": "ae2:i", "id": "minecraft:diamond", "#": 4 }`  


任何已安装的 AE2 附属键类型（例如 `appmek:chemical`、`arseng:source`）皆可直接以原生 `"#t"` 对象撰写。

## 完整示例 1：单方块机器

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


## 完整示例 2：通用写法 + 流体 + 条件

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


## 完整示例 3：繁樱织梦仪（AE 键 + 多流体）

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


## 完整示例 4：永冻圣殿（含化学品与阶级要求）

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
