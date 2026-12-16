---
navigation:
  title: KubeJS 魔改指南
  icon: sakuramemorial:blank_module
  parent: sakuramemorial/index.md
  position: 90
---
# KubeJS 配方魔改指南

繁樱幻忆原生支持 **KubeJS 7.2** 专属 `RecipeSchema`，可在 `ServerEvents.recipes` 中以链式写法为任意机器新增或移除自定义配方。

## 基本语法

```js
ServerEvents.recipes(event => {
  // 基本写法：event.recipes.sakuramemorial.<机器ID>(物品输出数组, 物品输入数组)
  event.recipes.sakuramemorial.sakura_calciner(
    ['2x minecraft:iron_ingot'],
    ['minecraft:raw_iron']
  ).module('sakuramemorial:furnace_module')
   .energy(2000)
   .time(80)

  // 流体转换示例（繁樱嬗变仪）
  event.recipes.sakuramemorial.sakura_phasor([], [])
    .fluidInput('1000x minecraft:water')
    .fluidOutput(Fluid.of('mekanism:heavy_water', 1000))
    .module('sakuramemorial:heavy_water_module')
    .energy(4000)
    .time(40)
})
```

## 支持的机器 ID
- `sakura_phasor`、`sakura_calciner`、`sakura_germinator`、`sakura_collapsor`
- `sakura_synthesizer`、`sakura_disintegrator`、`sakura_polymerizer`、`sakura_refluentor`
- `sakura_mixer`、`sakura_bottling_station`、`sakura_vacuum_station`、`sakura_fusion_core`、`sakura_dreamweaver`

## 可选链式方法
| 方法 | 说明 | 默认值 |
| :--- | :--- | :--- |
| `.module('mod:item_id')` | 功能槽需求模块/模具 | `sakuramemorial:blank_module` |
| `.catalyst('mod:item_id')` | 可选催化剂 | 无 |
| `.fluidInput('1000x mod:fluid')` | 流体输入 | 无 |
| `.fluidOutput(Fluid.of(...))` | 流体输出 | 无 |
| `.energy(数值)` | 消耗总 AE 能量 | `1000` |
| `.time(tick数)` | 处理耗时（ticks） | `100` |
