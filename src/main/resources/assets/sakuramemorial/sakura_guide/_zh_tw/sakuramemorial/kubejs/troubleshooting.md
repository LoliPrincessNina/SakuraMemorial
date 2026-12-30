---
navigation:
  title: 疑難排解
  icon: minecraft:spyglass
  parent: sakuramemorial/kubejs/index.md
  position: 10
---
# 疑難排解

## 配方在 JEI 裡看不到
- **腳本放錯資料夾**：配方腳本必須在 `kubejs/server_scripts/`
- **沒有重新載入**：輸入 `/reload` 或重新進入世界
- **語法錯誤**：查看聊天欄紅字，或 `logs/kubejs/server.log`
- **物品、流體、化學品或概念鍵 ID 打錯**：在遊戲中按 **F3 + H** 開啟進階提示確認 ID；12 種概念鍵名稱見 [配方語法完整說明](syntax.md)
- **未安裝 `appmek` 卻呼叫 `SakuraKey.chemicalKey(...)`**：用 `if (SakuraKey.isAppMekLoaded())` 包裹，或改用 `.chemicalInput(...)` / `.chemicalOutput(...)`


## JEI 看得到，但機器／永凍聖殿不做
- **功能槽放錯東西**：檢查 `.recipeGroup()` 是否和功能槽裡的模塊一致
- **配方組不屬於這台機器**：例如在迴流儀用 `minecraft:smelting`。見 [功能槽與 recipeGroup](function_slot.md)
- **需要的模組沒安裝**：例如 `mekanism:crushing` 需 Mekanism；織夢儀與永凍聖殿的化學品配方需同時安裝 `mekanism` 與 `appmek`
- **在沒有催化劑格的機器寫了 `.catalyst()`**：刪掉 `.catalyst()`（只有培育儀、汐影儀能用；織夢儀沒有催化劑槽）
- **在不支援流體、AE 鍵或化學品的機器寫了對應欄位**：參考 [各機器支援表](machines.md)
- **永凍聖殿的 AE 鍵／化學品配方用管道輸入**：手動 I/O 單元僅處理物品與流體；含 `generic_key_*` 或 `chemical_*` 的配方必須透過 **ME 樣板單元** 執行
- **未滿足永凍聖殿階級或嚴格結構條件**：檢查 `.minTier()` 與 `.requirement()`（`fathomless_strict` / `genesis_strict` 禁用空白單元與 I/O 單元）
- **原料太多放不下**：總數超過「格數 × 每格上限」時，玩家需要容量卡
- **被其他配方搶先／白名單開著**：同樣原料有多個配方時，請玩家用 **白名單** 指定產物


## 常見語法錯誤

> `// ❌ 忘記用陣列包住`  
> `sm.sakura_calciner('minecraft:iron_ingot', 'minecraft:raw_iron')`  
> `// ✅`  
> `sm.sakura_calciner(['minecraft:iron_ingot'], ['minecraft:raw_iron'])`  
> `// ❌ 數量寫法錯誤`  
> `'2 minecraft:iron_ingot'`  
> `'minecraft:iron_ingot x2'`  
> `// ✅`  
> `'2x minecraft:iron_ingot'`  
> `// ❌ 流體、化學品或 AE 鍵忘了寫數量單位 x`  
> `.fluidInput('1000 minecraft:water')`  
> `.chemicalInput('500 mekanism:hydrogen')`  
> `// ✅`  
> `.fluidInput('1000x minecraft:water')`  
> `.chemicalInput('500x mekanism:hydrogen')`  
> `// ❌ 產物使用標籤`  
> `sm.sakura_disintegrator(['#c:dusts/iron'], ['minecraft:raw_iron'])`  
> `// ✅ 產物必須是具體物品`  
> `sm.sakura_disintegrator(['2x mekanism:dust_iron'], ['minecraft:raw_iron'])`  
> `// ❌ 方法名稱用了底線`  
> `.recipe_group('minecraft:smelting')`  
> `.generic_key_inputs(['1000x sakuramemorial:sakura_memorial'])`  
> `.min_tier('memorial')`  
> `// ✅ 使用駝峰式`  
> `.recipeGroup('minecraft:smelting')`  
> `.genericKeyInputs(['1000x sakuramemorial:sakura_memorial'])`  
> `.minTier('memorial')`  


## 還是不行？
1. 先寫一個 **最簡單** 的配方（例如 [第一個配方](first_recipe.md) 的例子）確認環境正常。
2. 一次只加一點點，每加一個配方就 `/reload` 測試一次。
3. 用 [JSON 寫法](json_datapack.md) 的 `event.custom()` 交叉測試，排除語法問題。
