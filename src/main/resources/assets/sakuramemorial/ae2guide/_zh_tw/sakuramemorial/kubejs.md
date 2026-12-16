---
navigation:
  title: KubeJS 魔改指南
  icon: sakuramemorial:blank_module
  parent: sakuramemorial/index.md
  position: 90
---
# KubeJS 配方魔改指南

繁櫻幻憶原生支援 **KubeJS 7.2** 專屬 `RecipeSchema`，可在 `ServerEvents.recipes` 中以鏈式寫法為任意機器新增或移除自訂配方。

## 基本語法

```js
ServerEvents.recipes(event => {
  // 基本寫法：event.recipes.sakuramemorial.<機器ID>(物品輸出陣列, 物品輸入陣列)
  event.recipes.sakuramemorial.sakura_calciner(
    ['2x minecraft:iron_ingot'],
    ['minecraft:raw_iron']
  ).module('sakuramemorial:furnace_module')
   .energy(2000)
   .time(80)

  // 流體轉換範例（繁櫻嬗變儀）
  event.recipes.sakuramemorial.sakura_phasor([], [])
    .fluidInput('1000x minecraft:water')
    .fluidOutput(Fluid.of('mekanism:heavy_water', 1000))
    .module('sakuramemorial:heavy_water_module')
    .energy(4000)
    .time(40)
})
```

## 支援的機器 ID
- `sakura_phasor`、`sakura_calciner`、`sakura_germinator`、`sakura_collapsor`
- `sakura_synthesizer`、`sakura_disintegrator`、`sakura_polymerizer`、`sakura_refluentor`
- `sakura_mixer`、`sakura_bottling_station`、`sakura_vacuum_station`、`sakura_fusion_core`、`sakura_dreamweaver`

## 可選鏈式方法
| 方法 | 說明 | 預設值 |
| :--- | :--- | :--- |
| `.module('mod:item_id')` | 功能槽需求模塊/模具 | `sakuramemorial:blank_module` |
| `.catalyst('mod:item_id')` | 可選催化劑 | 無 |
| `.fluidInput('1000x mod:fluid')` | 流體輸入 | 無 |
| `.fluidOutput(Fluid.of(...))` | 流體輸出 | 無 |
| `.energy(數值)` | 消耗總 AE 能量 | `1000` |
| `.time(tick數)` | 處理耗時（ticks） | `100` |
