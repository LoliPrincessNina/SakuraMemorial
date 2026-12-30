---
navigation:
  title: 刪除與修改配方
  icon: minecraft:barrier
  parent: sakuramemorial/kubejs/index.md
  position: 7
---
# 刪除與修改配方

## 模組自帶配方的 ID
單方塊機器配方 ID 格式為 `sakuramemorial:machine/<機器>/<名稱>`，永凍聖殿配方 ID 格式為 `sakuramemorial:pantheon/<名稱>`。例如：

- **迴流儀用熔岩製作星宇錠**：`sakuramemorial:machine/refluentor/astral_ingot_infusion`
- **匯鑄儀製作繁櫻幻憶合金**：`sakuramemorial:machine/polymerizer/sakura_memorial_alloy`
- **匠作站製作 AE2 充能器模塊**：`sakuramemorial:machine/forger/ae2_charger`
- **永凍聖殿製作創世典籍**：`sakuramemorial:pantheon/genesis_codex`
- **工作台合成繁櫻染料**：`sakuramemorial:crafting/sakura_dye`


> 💡 想知道某個配方的 ID？在 JEI 中滑鼠移到配方上（需要開啟 JEI 的「顯示配方 ID」選項，或安裝相關輔助模組），或在遊戲中使用 KubeJS 的 `/kubejs hand` 等指令查詢。

## 刪除配方

> `ServerEvents.recipes(event => {`  
> `  // 用 ID 刪除單一配方（最精準，推薦）`  
> `  event.remove({ id: 'sakuramemorial:machine/refluentor/astral_ingot_infusion' })`  
> `  // 刪除所有「產出星宇錠」的配方（包含工作台！小心使用）`  
> `  event.remove({ output: 'sakuramemorial:astral_ingot' })`  
> `  // 只刪除本模組單方塊機器中產出星宇錠的配方`  
> `  event.remove({ output: 'sakuramemorial:astral_ingot', type: 'sakuramemorial:machine_processing' })`  
> `  // 刪除指定產物的永凍聖殿配方`  
> `  event.remove({ type: 'sakuramemorial:permafrost_pantheon', output: 'sakuramemorial:genesis_codex' })`  
> `  // 刪除整個 ID 開頭符合的配方（例如所有匠作站配方）`  
> `  event.remove({ id: /^sakuramemorial:machine\/forger\// })`  
> `})`  


> 💡 `input` 與 `output` 條件亦會自動比對 `generic_key_inputs` 與 `generic_key_outputs` 中的 `AEItemKey` 與 `AEFluidKey`。

## 修改配方 = 刪除 + 重新新增
KubeJS 沒有「直接修改」的功能，做法是先刪掉、再寫一個新的：

> `ServerEvents.recipes(event => {`  
> `  // 1. 刪掉原本的 AE2 充能器模塊配方`  
> `  event.remove({ id: 'sakuramemorial:machine/forger/ae2_charger' })`  
> `  // 2. 寫一個更便宜的版本`  
> `  event.custom({`  
> `    type: 'sakuramemorial:sakura_forger',`  
> `    item_inputs: [`  
> `      { item: 'sakuramemorial:blank_module', count: 1 },`  
> `      { item: 'ae2:charger', count: 4 }`  
> `    ],`  
> `    item_outputs: [`  
> `      { id: 'sakuramemorial:filled_module', count: 1,`  
> `        components: { 'sakuramemorial:recipe_group': 'ae2:charger' } }`  
> `    ],`  
> `    energy: 8000,`  
> `    time: 100`  
> `  })`  
> `})`  


## 無法用 KubeJS 刪除的「動態配方」
有些配方是模組在遊戲中 **即時讀取其他模組配方** 產生的，例如：
- 繁櫻鍛冶儀的原版熔爐配方
- 各種 Mekanism、Create、Ender IO……的跨模組配方
- 繁櫻模造儀的萬用壓縮／拆解

這些配方不是 JSON 檔案，所以 `event.remove` 刪不掉。想停用它們，可以：
- 刪除 **原始模組** 的對應配方（例如刪掉原版熔爐配方，繁櫻鍛冶儀也會跟著不做）；
- 或刪除對應 **模塊的匠作站配方**，讓玩家做不出那個模塊。
