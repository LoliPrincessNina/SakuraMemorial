---
navigation:
  title: 配方語法完整說明
  icon: minecraft:paper
  parent: sakuramemorial/kubejs/index.md
  position: 2
---
# 配方語法完整說明

## 基本結構
```js
event.recipes.sakuramemorial.<機器ID>(產物陣列, 原料陣列)
  .recipeGroup('功能槽ID')   // 可省略
  .catalyst('催化劑')        // 可省略
  .fluidInput('流體原料')    // 可省略
  .fluidOutput('流體產物')   // 可省略
  .energy(總耗能)            // 可省略
  .time(加工時間)            // 可省略
```
後面的 `.xxx()` 叫做「**鏈式方法**」，可以任意排列順序、想加幾個就加幾個。

## 可用的機器 ID
`sakura_forger`、`sakura_vacuum_station`、`sakura_bottling_station`、`sakura_mixer`、`sakura_tideveil`、`sakura_harmonizer`、`sakura_emporium`、`sakura_polymerizer`、`sakura_refluentor`、`sakura_calciner`、`sakura_germinator`、`sakura_disintegrator`、`sakura_phasor`、`sakura_synthesizer`、`sakura_collapsor`、`sakura_dreamweaver`、`sakura_fabricator`

> ⚠️ 繁櫻聚能儀與繁櫻凝能儀 **沒有** 配方。哪些機器適合寫配方，請看 [各機器支援表](machines.md)。

## 參數一覽
| 參數 | 寫法 | 類型 | 預設值 | 說明 |
| :--- | :--- | :--- | :--- | :--- |
| 產物 | 第 1 個參數 | 物品陣列 | `[]` | 完成後產出的物品 |
| 原料 | 第 2 個參數 | 物品原料陣列 | `[]` | 每次加工消耗的物品 |
| 功能槽 | `.recipeGroup('id')` | 字串 ID | `sakuramemorial:blank_module` | 功能槽必須放什麼才會做這個配方 |
| 催化劑 | `.catalyst('物品')` | 物品原料 | 無 | **不會被消耗** 的物品，只對有催化劑格的機器有效 |
| 流體原料 | `.fluidInput('…')` | 流體（含數量） | 無 | 從流體輸入槽消耗 |
| 流體產物 | `.fluidOutput('…')` | 流體（含數量） | 無 | 產出到流體輸出槽 |
| 耗能 | `.energy(數字)` | 小數 | `16000` | 完成 **一次** 配方的總 AE |
| 時間 | `.time(數字)` | 整數 | `200` | 完成一次的 tick 數（20 tick = 1 秒） |

## 物品寫法
| 寫法 | 意思 |
| :--- | :--- |
| `'minecraft:diamond'` | 1 個鑽石 |
| `'3x minecraft:diamond'` | 3 個鑽石（注意是小寫 `x`，後面有空格） |
| `'#c:ingots/iron'` | 任何一種鐵錠（標籤） |
| `'4x #c:ingots/iron'` | 任意 4 個鐵錠 |
| `Item.of('minecraft:diamond', 3)` | 另一種寫 3 個鑽石的方法 |

> 💡 **原料數量可以超過 64**！例如 `'128x minecraft:cobblestone'`。機器會從所有輸入格加總計算。但若總數超過「格數 × 每格上限」，玩家就需要容量卡才放得下。

## 流體寫法
| 寫法 | 意思 |
| :--- | :--- |
| `'1000x minecraft:water'` | 1000 mB 水 |
| `'250x minecraft:lava'` | 250 mB 熔岩 |
| `'1000x #c:water'` | 1000 mB 任何「水」標籤的流體（只能用在 `.fluidInput`） |
| `Fluid.of('minecraft:water', 1000)` | 另一種寫法 |

> ⚠️ 不寫數量（例如只寫 `'minecraft:water'`）時，預設是 **1000 mB**。

## 耗能與時間的小知識
- 加速卡、並行卡會再乘上倍率。例如 `.energy(2000).time(100)` 裝基礎加速卡後 → 50 tick、3000 AE。
- 時間最少 1 tick。

## 另一種寫法：通用函式（進階）
也可以用 `event.recipes.sakuramemorial.machine_processing(機器, 產物, 原料)` 指定機器，但在目前版本中 **不建議使用**：KubeJS 會把機器名稱自動補成 `minecraft:sakura_calciner` 這種格式，導致配方讀取失敗。**請一律使用上面的「機器 ID 函式」寫法**，或使用 [`event.custom()`](json_datapack.md)。

## 完整範例：每個參數都用上
```js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_polymerizer(
    ['2x minecraft:netherite_ingot'],                    // 產物
    ['4x minecraft:netherite_scrap', '4x #c:ingots/gold'] // 原料
  )
    .recipeGroup('sakuramemorial:blank_module') // 功能槽：空白模塊（也可以省略這行）
    .fluidInput('1000x minecraft:lava')         // 消耗 1000 mB 熔岩
    .fluidOutput('500x minecraft:water')        // 產出 500 mB 水
    .energy(8000)
    .time(100)
})
```
