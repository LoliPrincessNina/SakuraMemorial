---
navigation:
  title: 示例大全
  icon: minecraft:knowledge_book
  parent: sakuramemorial/kubejs/index.md
  position: 5
---
# 示例大全

以下每个示例都是 **完整、可以直接复制** 的脚本。把它贴进 `kubejs/server_scripts/` 下的任意 `.js` 文件，然后 `/reload` 即可。

> 💡 你可以把很多个配方写在 **同一个** `ServerEvents.recipes` 里面，不需要每个配方都写一次。

## 示例 1：繁樱锻冶仪（熔炉模块）—— 矿石双倍
```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial // 取个短一点的名字，之后比较好写

  // 粗铁 → 2 铁锭
  sm.sakura_calciner(['2x minecraft:iron_ingot'], ['minecraft:raw_iron'])
    .recipeGroup('minecraft:smelting')
    .energy(2000)
    .time(100)

  // 粗金 → 2 金锭
  sm.sakura_calciner(['2x minecraft:gold_ingot'], ['minecraft:raw_gold'])
    .recipeGroup('minecraft:smelting')
    .energy(2000)
    .time(100)
})
```

## 示例 2：繁樱解络仪（粉碎）—— 一个原料、多个产物
```js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_disintegrator(
    ['2x minecraft:gravel', 'minecraft:flint'], // 多个产物用逗号分开
    ['minecraft:cobblestone']
  )
    .recipeGroup('ae2:crushing')
    .energy(1000)
    .time(40)
})
```

## 示例 3：繁樱回流仪（流体注能）—— 使用流体
```js
ServerEvents.recipes(event => {
  // 功能槽放空白模块（省略 recipeGroup 即可）
  event.recipes.sakuramemorial.sakura_refluentor(
    ['minecraft:clay_ball'],
    ['minecraft:sand']
  )
    .fluidInput('250x minecraft:water') // 消耗 250 mB 水
    .energy(500)
    .time(20)
})
```

## 示例 4：繁樱回流仪（世界交互）—— 功能槽放水桶
```js
ServerEvents.recipes(event => {
  // recipeGroup 填“流体 ID”→ 功能槽放任何装水的容器都可以
  event.recipes.sakuramemorial.sakura_refluentor(
    ['minecraft:mud'],
    ['minecraft:dirt']
  )
    .recipeGroup('minecraft:water')
    .energy(200)
    .time(20)
})
```

## 示例 5：繁樱嬗变仪 —— 熔化与倒模
```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial

  // 熔化：1 铜锭 → 90 mB 熔岩（示范用）
  sm.sakura_phasor([], ['minecraft:copper_ingot'])
    .recipeGroup('sakuramemorial:melting')
    .fluidOutput('90x minecraft:lava')
    .energy(1000)
    .time(60)

  // 倒模：1000 mB 熔岩 + 锭模具 → 1 下界合金碎片（示范用）
  sm.sakura_phasor(['minecraft:netherite_scrap'], [])
    .recipeGroup('sakuramemorial:ingot_mold')
    .fluidInput('1000x minecraft:lava')
    .energy(50000)
    .time(200)
})
```

## 示例 6：繁樱模造仪 —— 用压印模板当功能槽
```js
ServerEvents.recipes(event => {
  // recipeGroup 填“物品 ID”→ 功能槽要放这个物品
  event.recipes.sakuramemorial.sakura_synthesizer(
    ['ae2:printed_silicon'],
    ['#c:silicon']
  )
    .recipeGroup('ae2:silicon_press')
    .energy(1000)
    .time(40)
})
```
> 💡 寰宇压印模板可以代替任何压印模板，所以玩家放寰宇压印模板也能执行这个配方。

## 示例 7：繁樱培育仪 —— 用催化剂“种”东西
```js
ServerEvents.recipes(event => {
  // 原料数组留空，催化剂放在催化剂格且不会被消耗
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
> ⚠️ 培育仪的配方 **一定要写 `.catalyst()`**，否则任何催化剂都会触发这个配方。

## 示例 8：繁樱构筑仪 —— 大型合成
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
    .recipeGroup('draconicevolution:fusion_chaotic') // 需要安装 Draconic Evolution
    .energy(100000000)
    .time(400)
})
```
> 💡 构筑仪会自动加总 81 格的原料，玩家不需要照形状摆放。

## 示例 9：繁樱匠作站 —— 匠作站做普通物品
```js
ServerEvents.recipes(event => {
  // 匠作站没有功能槽，不用写 recipeGroup
  event.recipes.sakuramemorial.sakura_forger(
    ['minecraft:totem_of_undying'],
    ['8x minecraft:emerald_block', 'minecraft:golden_apple']
  )
    .energy(50000)
    .time(400)
})
```

## 示例 10：用循环一次加很多配方
```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial

  // “原料标签: 产物物品”对照表（产物请换成你整合包里实际存在的物品）
  const plates = {
    '#c:ingots/iron':   'create:iron_sheet',
    '#c:ingots/gold':   'create:golden_sheet',
    '#c:ingots/copper': 'create:copper_sheet'
  }

  // Object.entries 会把对照表变成 [原料, 产物] 的清单，一笔一笔处理
  Object.entries(plates).forEach(([ingot, plate]) => {
    sm.sakura_synthesizer([plate], [ingot])
      .recipeGroup('sakuramemorial:plate_mold')
      .energy(800)
      .time(40)
  })
})
```
> ⚠️ **原料可以用标签，产物不行！** 产物必须是确定的物品 ID。
