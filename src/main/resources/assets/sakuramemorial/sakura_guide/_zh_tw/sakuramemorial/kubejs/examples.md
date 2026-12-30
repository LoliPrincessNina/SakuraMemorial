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

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial // 取個短一點的名字，之後比較好寫`  
> `  // 粗鐵 → 2 鐵錠`  
> `  sm.sakura_calciner(['2x minecraft:iron_ingot'], ['minecraft:raw_iron'])`  
> `    .recipeGroup('minecraft:smelting')`  
> `    .energy(2000)`  
> `    .time(100)`  
> `  // 粗金 → 2 金錠`  
> `  sm.sakura_calciner(['2x minecraft:gold_ingot'], ['minecraft:raw_gold'])`  
> `    .recipeGroup('minecraft:smelting')`  
> `    .energy(2000)`  
> `    .time(100)`  
> `})`  


## 範例 2：繁櫻解絡儀（粉碎）—— 一個原料、多個產物

> `ServerEvents.recipes(event => {`  
> `  event.recipes.sakuramemorial.sakura_disintegrator(`  
> `    ['2x minecraft:gravel', 'minecraft:flint'], // 多個產物用逗號分開`  
> `    ['minecraft:cobblestone']`  
> `  )`  
> `    .recipeGroup('ae2:crushing')`  
> `    .energy(1000)`  
> `    .time(40)`  
> `})`  


## 範例 3：繁櫻迴流儀（流體注能）—— 使用流體

> `ServerEvents.recipes(event => {`  
> `  // 功能槽放空白模塊（省略 recipeGroup 即可）`  
> `  event.recipes.sakuramemorial.sakura_refluentor(`  
> `    ['minecraft:clay_ball'],`  
> `    ['minecraft:sand']`  
> `  )`  
> `    .fluidInput('250x minecraft:water') // 消耗 250 mB 水`  
> `    .energy(500)`  
> `    .time(20)`  
> `})`  


## 範例 4：繁櫻迴流儀（世界交互）—— 功能槽放水桶

> `ServerEvents.recipes(event => {`  
> `  // recipeGroup 填「流體 ID」→ 功能槽放任何裝水的容器都可以`  
> `  event.recipes.sakuramemorial.sakura_refluentor(`  
> `    ['minecraft:mud'],`  
> `    ['minecraft:dirt']`  
> `  )`  
> `    .recipeGroup('minecraft:water')`  
> `    .energy(200)`  
> `    .time(20)`  
> `})`  


## 範例 5：繁櫻嬗變儀 —— 熔化與倒模

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 熔化：1 銅錠 → 90 mB 熔岩（示範用）`  
> `  sm.sakura_phasor([], ['minecraft:copper_ingot'])`  
> `    .recipeGroup('sakuramemorial:melting')`  
> `    .fluidOutput('90x minecraft:lava')`  
> `    .energy(1000)`  
> `    .time(60)`  
> `  // 倒模：1000 mB 熔岩 + 錠模具 → 1 獄髓碎片（示範用）`  
> `  sm.sakura_phasor(['minecraft:netherite_scrap'], [])`  
> `    .recipeGroup('sakuramemorial:ingot_mold')`  
> `    .fluidInput('1000x minecraft:lava')`  
> `    .energy(50000)`  
> `    .time(200)`  
> `})`  


## 範例 6：繁櫻模造儀 —— 用壓印模板當功能槽

> `ServerEvents.recipes(event => {`  
> `  // recipeGroup 填「物品 ID」→ 功能槽要放這個物品`  
> `  event.recipes.sakuramemorial.sakura_synthesizer(`  
> `    ['ae2:printed_silicon'],`  
> `    ['#c:silicon']`  
> `  )`  
> `    .recipeGroup('ae2:silicon_press')`  
> `    .energy(1000)`  
> `    .time(40)`  
> `})`  


> 💡 寰宇壓印模板可以代替任何壓印模板，所以玩家放寰宇壓印模板也能執行這個配方。

## 範例 7：繁櫻培育儀 —— 用催化劑「種」東西

> `ServerEvents.recipes(event => {`  
> `  // 原料陣列留空，催化劑放在催化劑格且不會被消耗`  
> `  event.recipes.sakuramemorial.sakura_germinator(`  
> `    ['minecraft:glowstone_dust'],`  
> `    []`  
> `  )`  
> `    .recipeGroup('sakuramemorial:crystal')`  
> `    .catalyst('minecraft:glowstone')`  
> `    .fluidInput('100x minecraft:water')`  
> `    .energy(1500)`  
> `    .time(100)`  
> `})`  


> ⚠️ 培育儀的配方 **一定要寫 `.catalyst()`**，否則任何催化劑都會觸發這個配方。

## 範例 8：繁櫻構築儀 —— 大型合成

> `ServerEvents.recipes(event => {`  
> `  event.recipes.sakuramemorial.sakura_fabricator(`  
> `    ['minecraft:dragon_egg'],`  
> `    [`  
> `      '64x minecraft:end_stone',`  
> `      '16x minecraft:obsidian',`  
> `      '4x minecraft:nether_star',`  
> `      'minecraft:elytra'`  
> `    ]`  
> `  )`  
> `    .recipeGroup('draconicevolution:fusion_chaotic') // 需要安裝 Draconic Evolution`  
> `    .energy(100000000)`  
> `    .time(400)`  
> `})`  


> 💡 構築儀會自動加總 81 格的原料，玩家不需要照形狀擺放。

## 範例 9：繁櫻匠作站 —— 製作普通物品

> `ServerEvents.recipes(event => {`  
> `  // 匠作站沒有功能槽，不用寫 recipeGroup`  
> `  event.recipes.sakuramemorial.sakura_forger(`  
> `    ['minecraft:totem_of_undying'],`  
> `    ['8x minecraft:emerald_block', 'minecraft:golden_apple']`  
> `  )`  
> `    .energy(50000)`  
> `    .time(400)`  
> `})`  


## 範例 10：用迴圈一次加很多配方

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 「原料標籤: 產物物品」對照表（產物請換成你整合包裡實際存在的物品）`  
> `  const plates = {`  
> `    '#c:ingots/iron':   'create:iron_sheet',`  
> `    '#c:ingots/gold':   'create:golden_sheet',`  
> `    '#c:ingots/copper': 'create:copper_sheet'`  
> `  }`  
> `  Object.entries(plates).forEach(([ingot, plate]) => {`  
> `    sm.sakura_synthesizer([plate], [ingot])`  
> `      .recipeGroup('sakuramemorial:plate_mold')`  
> `      .energy(800)`  
> `      .time(40)`  
> `  })`  
> `})`  


> ⚠️ **原料可以用標籤，產物不行！** 產物必須是確定的物品 ID。

## 範例 11：繁櫻織夢儀 —— AE2 Generic Key 與多流體

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 1. 物品 + 多流體 + AE2 Generic Key（空白模塊）`  
> `  sm.sakura_dreamweaver(`  
> `    ['2x sakuramemorial:astral_ingot'],`  
> `    ['2x minecraft:netherite_ingot', '4x sakuramemorial:sakura_crystal']`  
> `  )`  
> `    .fluidInputs(['500x minecraft:water', '500x minecraft:lava'])`  
> `    .genericKeyInputs([`  
> `      '1000x sakuramemorial:sakura_memorial',`  
> `      SakuraKey.aspect('weeping_rime', 500)`  
> `    ])`  
> `    .genericKeyOutputs([`  
> `      '250x memorial:chrono_echo'`  
> `    ])`  
> `    .energy(64000)`  
> `    .time(120)`  
> `  // 2. 純 AE2 Generic Key 轉換（0 參數建構子，不需物品輸入輸出）`  
> `  sm.sakura_dreamweaver()`  
> `    .keyInputs([`  
> `      '2000x memorial:radiant_gleam',`  
> `      '1000x fluid:minecraft:water'`  
> `    ])`  
> `    .keyOutputs([`  
> `      SakuraKey.aspect('genesis_quintessence', 500)`  
> `    ])`  
> `    .energy(32000)`  
> `    .time(80)`  
> `})`  


## 範例 12：化學品配方（未安裝 Mekanism 也安全）

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 1. 繁櫻嬗變儀：只要有安裝 Mekanism 即可執行（使用內建化學品儲罐）`  
> `  if (SakuraKey.isMekanismLoaded()) {`  
> `    sm.sakura_phasor(`  
> `      ['minecraft:glowstone_dust'],`  
> `      ['minecraft:redstone']`  
> `    )`  
> `      .recipeGroup('sakuramemorial:blank_module')`  
> `      .chemicalInput('500x mekanism:hydrogen')`  
> `      .chemicalOutput('250x mekanism:oxygen')`  
> `      .energy(8000)`  
> `      .time(60)`  
> `  }`  
> `  // 2. 繁櫻織夢儀：多化學品 + 概念鍵（需同時安裝 Mekanism 與 Applied Mekanistics）`  
> `  if (SakuraKey.isAppMekLoaded()) {`  
> `    sm.sakura_dreamweaver()`  
> `      .chemicalInputs([`  
> `        '1000x mekanism:hydrogen',`  
> `        SakuraKey.chemical('mekanism:chlorine', 1000)`  
> `      ])`  
> `      .chemicalOutputs([`  
> `        '1000x mekanism:hydrogen_chloride'`  
> `      ])`  
> `      .genericKeyInputs(['200x memorial:sakura_memorial'])`  
> `      .energy(24000)`  
> `      .time(80)`  
> `  }`  
> `})`  


## 範例 13：永凍聖殿 —— 終局多方塊配方

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 物品 + 多流體 + AE2 Generic Key + 最低階級限制`  
> `  sm.permafrost_pantheon(`  
> `    ['4x minecraft:nether_star'],`  
> `    ['64x minecraft:diamond_block', '16x sakuramemorial:sakura_memorial_alloy']`  
> `  )`  
> `    .fluidInputs(['4000x minecraft:lava', '4000x minecraft:water'])`  
> `    .genericKeyInputs([`  
> `      '10000x sakuramemorial:sakura_memorial',`  
> `      '5000x memorial:weeping_rime'`  
> `    ])`  
> `    .genericKeyOutputs([`  
> `      '2000x memorial:genesis_quintessence'`  
> `    ])`  
> `    .energy(50000000)`  
> `    .order(50)`  
> `    .minTier('memorial')          // 要求幻憶階級以上`  
> `    .requirement('none')          // 或 'fathomless_strict' / 'genesis_strict'`  
> `  // 可選化學品永凍聖殿配方（需安裝 Mekanism + Applied Mekanistics）`  
> `  if (SakuraKey.isAppMekLoaded()) {`  
> `    sm.permafrost_pantheon(`  
> `      ['sakuramemorial:genesis_codex'],`  
> `      ['64x sakuramemorial:sakura_memorial_block']`  
> `    )`  
> `      .chemicalInput('10000x mekanism:antimatter')`  
> `      .genericKeyInputs(['100000x memorial:genesis_quintessence'])`  
> `      .energy(1000000000)`  
> `      .order(200)`  
> `      .minTier('fathomless')`  
> `      .requirement('fathomless_strict')`  
> `  }`  
> `})`
