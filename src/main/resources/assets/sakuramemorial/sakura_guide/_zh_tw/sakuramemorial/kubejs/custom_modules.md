---
navigation:
  title: 自訂模塊
  icon: sakuramemorial:sakura_forger
  parent: sakuramemorial/kubejs/index.md
  position: 6
---
# 自訂模塊

想給玩家一個 **全新的模塊**，例如「超級熔煉模塊」？只要三步驟！

## 原理
1. 你為某台機器寫配方時，填了一個 **模組沒有內建的配方組 ID**（例如 `kubejs:super_smelting`）。
2. 伺服器啟動或 `/reload` 時，本模組會掃描所有配方，自動把 `kubejs:super_smelting` 登記為 **那台機器的新配方組**。
3. 你再寫一個 **繁櫻匠作站配方**，讓玩家能做出寫著 `kubejs:super_smelting` 的模塊。

## 步驟 1：寫使用這個配方組的機器配方

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 「超級熔煉」：圓石直接燒成石磚`  
> `  sm.sakura_calciner(`  
> `    ['minecraft:stone_bricks'],`  
> `    ['minecraft:cobblestone']`  
> `  )`  
> `    .recipeGroup('kubejs:super_smelting')`  
> `    .energy(3000)`  
> `    .time(60)`  
> `  // 同一個配方組可以有很多配方`  
> `  sm.sakura_calciner(`  
> `    ['minecraft:deepslate_tiles'],`  
> `    ['minecraft:cobbled_deepslate']`  
> `  )`  
> `    .recipeGroup('kubejs:super_smelting')`  
> `    .energy(3000)`  
> `    .time(60)`  
> `})`  


## 步驟 2：讓玩家能做出這個模塊
模塊是 `sakuramemorial:filled_module`，配方組寫在它的資料元件 `sakuramemorial:recipe_group` 裡：

> `ServerEvents.recipes(event => {`  
> `  event.recipes.sakuramemorial.sakura_forger(`  
> `    // 產物：寫著 kubejs:super_smelting 的已填充模塊`  
> `    [Item.of(`  
> `      'sakuramemorial:filled_module'`  
> `      + '[sakuramemorial:recipe_group=' + '"kubejs:super_smelting"]'`  
> `    )],`  
> `    // 原料：1 空白模塊 + 你想要的材料`  
> `    [`  
> `      'sakuramemorial:blank_module',`  
> `      '16x minecraft:blast_furnace',`  
> `      '64x minecraft:coal_block'`  
> `    ]`  
> `  )`  
> `    .energy(16000)`  
> `    .time(200)`  
> `})`  


如果上面的 `Item.of(...)` 寫法在你的環境出錯，可以改用一定能運作的 `event.custom()`：

> `ServerEvents.recipes(event => {`  
> `  event.custom({`  
> `    type: 'sakuramemorial:sakura_forger',`  
> `    item_inputs: [`  
> `      { item: 'sakuramemorial:blank_module', count: 1 },`  
> `      { item: 'minecraft:blast_furnace', count: 16 },`  
> `      { item: 'minecraft:coal_block', count: 64 }`  
> `    ],`  
> `    item_outputs: [`  
> `      {`  
> `        id: 'sakuramemorial:filled_module',`  
> `        count: 1,`  
> `        components: { 'sakuramemorial:recipe_group': 'kubejs:super_smelting' }`  
> `      }`  
> `    ],`  
> `    energy: 16000,`  
> `    time: 200`  
> `  })`  
> `})`  


## 步驟 3（建議）：幫模塊取個好聽的名字
沒有設定名稱時，模塊會顯示成「模塊：KubeJS - super_smelting」。在 **`kubejs/client_scripts/`** 建立一個檔案：

> `// kubejs/client_scripts/sakura_lang.js`  
> `ClientEvents.lang('zh_tw', event => {`  
> `  event.add('recipe_group.sakuramemorial.kubejs.super_smelting', '超級熔煉')`  
> `})`  
> `ClientEvents.lang('en_us', event => {`  
> `  event.add('recipe_group.sakuramemorial.kubejs.super_smelting', 'Super Smelting')`  
> `})`  


翻譯鍵的格式是：`recipe_group.sakuramemorial.<命名空間>.<路徑>`。
修改 client_scripts 後，按 **F3 + T** 重新載入資源即可看到。

## 小提醒
- 自訂配方組 **只屬於你寫配方的那台機器**。如果你在兩台不同機器都用了同一個 ID，那兩台機器都會接受這個模塊。
- 配方組 ID 建議用 `kubejs:` 開頭，避免和其他模組撞名。
- **不要** 使用其他機器的內建配方組（例如在繁櫻迴流儀用 `minecraft:smelting`），那樣模塊會放不進去。
- 已填充模塊能被繁櫻解絡儀的 **分解模塊** 拆回匠作站的原料，你的自訂模塊也一樣。
