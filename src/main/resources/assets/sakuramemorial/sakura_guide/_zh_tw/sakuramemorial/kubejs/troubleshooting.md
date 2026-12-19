---
navigation:
  title: 疑難排解
  icon: minecraft:spyglass
  parent: sakuramemorial/kubejs/index.md
  position: 9
---
# 疑難排解

## 配方在 JEI 裡看不到
| 可能原因 | 解決方法 |
| :--- | :--- |
| 腳本放錯資料夾 | 配方腳本必須在 `kubejs/server_scripts/` |
| 沒有重新載入 | 輸入 `/reload` 或重新進入世界 |
| 語法錯誤 | 查看聊天欄紅字，或 `logs/kubejs/server.log` |
| 物品 ID 打錯 | 在遊戲中按 **F3 + H** 打開進階提示，滑鼠移到物品上就能看到正確 ID |
| 使用了 `machine_processing(...)` | 請改用 `event.recipes.sakuramemorial.<機器ID>(...)`，見 [語法說明](syntax.md) |

## JEI 看得到，但機器不做
| 可能原因 | 解決方法 |
| :--- | :--- |
| 功能槽放錯東西 | 檢查 `.recipeGroup()` 是否和功能槽裡的模塊一致 |
| 配方組不屬於這台機器 | 例如在迴流儀用 `minecraft:smelting`。見 [功能槽與 recipeGroup](function_slot.md) |
| 需要的模組沒安裝 | 例如 `mekanism:crushing` 需要 Mekanism |
| 在沒有催化劑格的機器寫了 `.catalyst()` | 刪掉 `.catalyst()`（只有培育儀、汐影儀能用） |
| 在沒有流體槽的機器寫了流體 | 參考 [各機器支援表](machines.md) |
| 原料太多放不下 | 總數超過「格數 × 每格上限」時，玩家需要容量卡 |
| 被其他配方搶先 | 同樣原料有多個配方時，可請玩家用 **白名單** 指定產物 |
| 白名單開著 | 白名單啟用時，只會做白名單中的產物 |

## 常見語法錯誤
```js
// ❌ 忘記用陣列包住
sm.sakura_calciner('minecraft:iron_ingot', 'minecraft:raw_iron')
// ✅
sm.sakura_calciner(['minecraft:iron_ingot'], ['minecraft:raw_iron'])

// ❌ 數量寫法錯誤
'2 minecraft:iron_ingot'
'minecraft:iron_ingot x2'
// ✅
'2x minecraft:iron_ingot'

// ❌ 流體忘了寫數量單位 x
.fluidInput('1000 minecraft:water')
// ✅
.fluidInput('1000x minecraft:water')

// ❌ 產物使用標籤
sm.sakura_disintegrator(['#c:dusts/iron'], ['minecraft:raw_iron'])
// ✅ 產物必須是具體物品
sm.sakura_disintegrator(['2x mekanism:dust_iron'], ['minecraft:raw_iron'])

// ❌ 方法名稱用了底線
.recipe_group('minecraft:smelting')
// ✅ 使用駝峰式（第二個單字開頭大寫）
.recipeGroup('minecraft:smelting')
```

## 還是不行？
1. 先寫一個 **最簡單** 的配方（例如 [第一個配方](first_recipe.md) 的例子）確認環境正常。
2. 一次只加一點點，每加一個配方就 `/reload` 測試一次。
3. 用 [JSON 寫法](json_datapack.md) 的 `event.custom()` 交叉測試，排除語法問題。
