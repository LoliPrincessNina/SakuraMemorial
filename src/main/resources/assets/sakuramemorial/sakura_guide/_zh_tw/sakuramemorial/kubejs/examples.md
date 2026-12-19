---
navigation:
  title: 範例大全
  icon: minecraft:knowledge_book
  parent: sakuramemorial/kubejs/index.md
  position: 5
---
# 範例大全

以下每個範例都是 **完整、可以直接複製** 的腳本。把它貼進 `kubejs/server_scripts/` 下的任意 `.js` 檔案，然後 `/reload` 即可。

> 💡 你可以把很多個配方寫在 **同一個** `ServerEvents.recipes` 裡面，不需要每個配方都寫一次。

## 範例 1：繁櫻鍛冶儀（熔爐模塊）—— 礦石雙倍
```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial // 取個短一點的名字，之後比較好寫

  // 粗鐵 → 2 鐵錠
  sm.sakura_calciner(['2x minecraft:iron_ingot'], ['minecraft:raw_iron'])
    .recipeGroup('minecraft:smelting')
    .energy(2000)
    .time(100)

  // 粗金 → 2 金錠
  sm.sakura_calciner(['2x minecraft:gold_ingot'], ['minecraft:raw_gold'])
    .recipeGroup('minecraft:smelting')
    .energy(2000)
    .time(100)
})
```

## 範例 2：繁櫻解絡儀（粉碎）—— 一個原料、多個產物
```js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_disintegrator(
    ['2x minecraft:gravel', 'minecraft:flint'], // 多個產物用逗號分開
    ['minecraft:cobblestone']
  )
    .recipeGroup('ae2:crushing')
    .energy(1000)
    .time(40)
})
```

## 範例 3：繁櫻迴流儀（流體注能）—— 使用流體
```js
ServerEvents.recipes(event => {
  // 功能槽放空白模塊（省略 recipeGroup 即可）
  event.recipes.sakuramemorial.sakura_refluentor(
    ['minecraft:clay_ball'],
    ['minecraft:sand']
  )
    .fluidInput('250x minecraft:water') // 消耗 250 mB 水
    .energy(500)
    .time(20)
})
```

## 範例 4：繁櫻迴流儀（世界交互）—— 功能槽放水桶
```js
ServerEvents.recipes(event => {
  // recipeGroup 填「流體 ID」→ 功能槽放任何裝水的容器都可以
  event.recipes.sakuramemorial.sakura_refluentor(
    ['minecraft:mud'],
    ['minecraft:dirt']
  )
    .recipeGroup('minecraft:water')
    .energy(200)
    .time(20)
})
```

## 範例 5：繁櫻嬗變儀 —— 熔化與倒模
```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial

  // 熔化：1 銅錠 → 90 mB 熔岩（示範用）
  sm.sakura_phasor([], ['minecraft:copper_ingot'])
    .recipeGroup('sakuramemorial:melting')
    .fluidOutput('90x minecraft:lava')
    .energy(1000)
    .time(60)

  // 倒模：1000 mB 熔岩 + 錠模具 → 1 獄髓碎片（示範用）
  sm.sakura_phasor(['minecraft:netherite_scrap'], [])
    .recipeGroup('sakuramemorial:ingot_mold')
    .fluidInput('1000x minecraft:lava')
    .energy(50000)
    .time(200)
})
```

## 範例 6：繁櫻模造儀 —— 用壓印模板當功能槽
```js
ServerEvents.recipes(event => {
  // recipeGroup 填「物品 ID」→ 功能槽要放這個物品
  event.recipes.sakuramemorial.sakura_synthesizer(
    ['ae2:printed_silicon'],
    ['#c:silicon']
  )
    .recipeGroup('ae2:silicon_press')
    .energy(1000)
    .time(40)
})
```
> 💡 寰宇壓印模板可以代替任何壓印模板，所以玩家放寰宇壓印模板也能執行這個配方。

## 範例 7：繁櫻培育儀 —— 用催化劑「種」東西
```js
ServerEvents.recipes(event => {
  // 原料陣列留空，催化劑放在催化劑格且不會被消耗
  event.recipes.sakuramemorial.sakura_germinator(
    ['minecraft:glowstone_dust'],
    []
  )
    .recipeGroup('sakuramemorial:crystal')
    .catalyst('minecraft:glowstone')
    .fluidInput('100x minecraft:water')
    .energy(1500)
    .time(100)
})
```
> ⚠️ 培育儀的配方 **一定要寫 `.catalyst()`**，否則任何催化劑都會觸發這個配方。

## 範例 8：繁櫻構築儀 —— 大型合成
```js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_fabricator(
    ['minecraft:dragon_egg'],
    [
      '64x minecraft:end_stone',
      '16x minecraft:obsidian',
      '4x minecraft:nether_star',
      'minecraft:elytra'
    ]
  )
    .recipeGroup('draconicevolution:fusion_chaotic') // 需要安裝 Draconic Evolution
    .energy(100000000)
    .time(400)
})
```
> 💡 構築儀會自動加總 81 格的原料，玩家不需要照形狀擺放。

## 範例 9：繁櫻匠作站 —— 匠作站做普通物品
```js
ServerEvents.recipes(event => {
  // 匠作站沒有功能槽，不用寫 recipeGroup
  event.recipes.sakuramemorial.sakura_forger(
    ['minecraft:totem_of_undying'],
    ['8x minecraft:emerald_block', 'minecraft:golden_apple']
  )
    .energy(50000)
    .time(400)
})
```

## 範例 10：用迴圈一次加很多配方
```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial

  // 「原料標籤: 產物物品」對照表（產物請換成你整合包裡實際存在的物品）
  const plates = {
    '#c:ingots/iron':   'create:iron_sheet',
    '#c:ingots/gold':   'create:golden_sheet',
    '#c:ingots/copper': 'create:copper_sheet'
  }

  // Object.entries 會把對照表變成 [原料, 產物] 的清單，一筆一筆處理
  Object.entries(plates).forEach(([ingot, plate]) => {
    sm.sakura_synthesizer([plate], [ingot])
      .recipeGroup('sakuramemorial:plate_mold')
      .energy(800)
      .time(40)
  })
})
```
> ⚠️ **原料可以用標籤，產物不行！** 產物必須是確定的物品 ID。
