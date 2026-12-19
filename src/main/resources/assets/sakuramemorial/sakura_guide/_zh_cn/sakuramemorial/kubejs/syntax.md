---
navigation:
  title: 配方语法完整说明
  icon: minecraft:paper
  parent: sakuramemorial/kubejs/index.md
  position: 2
---
# 配方语法完整说明

## 基本结构
```js
event.recipes.sakuramemorial.<机器ID>(产物数组, 原料数组)
  .recipeGroup('功能槽ID')   // 可省略
  .catalyst('催化剂')        // 可省略
  .fluidInput('流体原料')    // 可省略
  .fluidOutput('流体产物')   // 可省略
  .energy(总耗能)            // 可省略
  .time(加工时间)            // 可省略
```
后面的 `.xxx()` 叫做“**链式方法**”，可以任意排列顺序、想加几个就加几个。

## 可用的机器 ID
`sakura_forger`、`sakura_vacuum_station`、`sakura_bottling_station`、`sakura_mixer`、`sakura_tideveil`、`sakura_harmonizer`、`sakura_emporium`、`sakura_polymerizer`、`sakura_refluentor`、`sakura_calciner`、`sakura_germinator`、`sakura_disintegrator`、`sakura_phasor`、`sakura_synthesizer`、`sakura_collapsor`、`sakura_dreamweaver`、`sakura_fabricator`

> ⚠️ 繁樱聚能仪与繁樱凝能仪 **没有** 配方。哪些机器适合写配方，请看 [各机器支持表](machines.md)。

## 参数一览
| 参数 | 写法 | 类型 | 默认值 | 说明 |
| :--- | :--- | :--- | :--- | :--- |
| 产物 | 第 1 个参数 | 物品数组 | `[]` | 完成后产出的物品 |
| 原料 | 第 2 个参数 | 物品原料数组 | `[]` | 每次加工消耗的物品 |
| 功能槽 | `.recipeGroup('id')` | 字符串 ID | `sakuramemorial:blank_module` | 功能槽必须放什么才会做这个配方 |
| 催化剂 | `.catalyst('物品')` | 物品原料 | 无 | **不会被消耗** 的物品，只对有催化剂格的机器有效 |
| 流体原料 | `.fluidInput('…')` | 流体（含数量） | 无 | 从流体输入槽消耗 |
| 流体产物 | `.fluidOutput('…')` | 流体（含数量） | 无 | 产出到流体输出槽 |
| 耗能 | `.energy(数字)` | 小数 | `16000` | 完成 **一次** 配方的总 AE |
| 时间 | `.time(数字)` | 整数 | `200` | 完成一次的 tick 数（20 tick = 1 秒） |

## 物品写法
| 写法 | 意思 |
| :--- | :--- |
| `'minecraft:diamond'` | 1 个钻石 |
| `'3x minecraft:diamond'` | 3 个钻石（注意是小写 `x`，后面有空格） |
| `'#c:ingots/iron'` | 任何一种铁锭（标签） |
| `'4x #c:ingots/iron'` | 任意 4 个铁锭 |
| `Item.of('minecraft:diamond', 3)` | 另一种写 3 个钻石的方法 |

> 💡 **原料数量可以超过 64**！例如 `'128x minecraft:cobblestone'`。机器会从所有输入格加总计算。但若总数超过“格数 × 每格上限”，玩家就需要容量卡才放得下。

## 流体写法
| 写法 | 意思 |
| :--- | :--- |
| `'1000x minecraft:water'` | 1000 mB 水 |
| `'250x minecraft:lava'` | 250 mB 熔岩 |
| `'1000x #c:water'` | 1000 mB 任何“水”标签的流体（只能用在 `.fluidInput`） |
| `Fluid.of('minecraft:water', 1000)` | 另一种写法 |

> ⚠️ 不写数量（例如只写 `'minecraft:water'`）时，默认是 **1000 mB**。

## 耗能与时间的小知识
- 加速卡、并行卡会再乘上倍率。例如 `.energy(2000).time(100)` 装基础加速卡后 → 50 tick、3000 AE。
- 时间最少 1 tick。

## 另一种写法：通用函数（进阶）
也可以用 `event.recipes.sakuramemorial.machine_processing(机器, 产物, 原料)` 指定机器，但在目前版本中 **不建议使用**：KubeJS 会把机器名称自动补成 `minecraft:sakura_calciner` 这种格式，导致配方读取失败。**请一律使用上面的“机器 ID 函数”写法**，或使用 [`event.custom()`](json_datapack.md)。

## 完整示例：每个参数都用上
```js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_polymerizer(
    ['2x minecraft:netherite_ingot'],                    // 产物
    ['4x minecraft:netherite_scrap', '4x #c:ingots/gold'] // 原料
  )
    .recipeGroup('sakuramemorial:blank_module') // 功能槽：空白模块（也可以省略这行）
    .fluidInput('1000x minecraft:lava')         // 消耗 1000 mB 熔岩
    .fluidOutput('500x minecraft:water')        // 产出 500 mB 水
    .energy(8000)
    .time(100)
})
```
