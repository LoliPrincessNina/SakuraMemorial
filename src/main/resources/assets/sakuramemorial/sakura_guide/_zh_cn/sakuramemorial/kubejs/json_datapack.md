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
```text
<世界文件夹>/datapacks/my_pack/
├─ pack.mcmeta
└─ data/
   └─ mypack/
      └─ recipe/
         └─ raw_iron_double.json   ← 配方文件
```
> ⚠️ Minecraft 1.21 的文件夹名称是 **`recipe`**（单数），不是 `recipes`。

## 两种 type 写法
| 写法 | type | 需要 `machine` 栏位？ |
| :--- | :--- | :--- |
| 指定机器（推荐） | `sakuramemorial:<机器ID>`，例如 `sakuramemorial:sakura_calciner` | 不需要 |
| 通用 | `sakuramemorial:machine_processing` | **需要**，例如 `"machine": "sakura_calciner"`（不要加 `sakuramemorial:`） |

## 栏位说明
| 栏位 | 类型 | 必填 | 默认 | 说明 |
| :--- | :--- | :--- | :--- | :--- |
| `item_inputs` | 数组 | 否 | `[]` | 每个元素：`{"item": "id", "count": N}` 或 `{"tag": "c:xxx", "count": N}` |
| `item_outputs` | 数组 | 否 | `[]` | 每个元素：`{"id": "id", "count": N}`，可加 `"components": {...}` |
| `recipe_group` | 字符串 | 否 | 空白模块 | 功能槽 ID（也接受旧名称 `module`、`mold`） |
| `catalyst` | 原料 | 否 | 无 | 例如 `{"item": "minecraft:glowstone"}` |
| `fluid_input` | 对象 | 否 | 无 | `{"fluid": "minecraft:water", "amount": 1000}` 或 `{"tag": "c:water", "amount": 1000}` |
| `fluid_output` | 对象 | 否 | 无 | `{"id": "minecraft:lava", "amount": 1000}` |
| `energy` | 数字 | 否 | `16000` | 总耗能（AE） |
| `time` | 整数 | 否 | `200` | 加工时间（tick） |

## 完整示例 1：指定机器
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

## 完整示例 2：通用写法 + 流体 + 条件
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
`neoforge:conditions` 让这个配方只有在安装 Mekanism 时才会加载，避免缺少物品导致错误。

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
