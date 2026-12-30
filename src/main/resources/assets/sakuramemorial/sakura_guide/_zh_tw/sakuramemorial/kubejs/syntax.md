---
navigation:
  title: 配方語法完整說明
  icon: minecraft:paper
  parent: sakuramemorial/kubejs/index.md
  position: 2
---
# 配方語法完整說明

## 單方塊機器基本結構

> `event.recipes.sakuramemorial.<機器ID>(產物陣列, 原料陣列)`  
> `  .recipeGroup('功能槽ID')                 // 可省略（預設空白模塊）`  
> `  .catalyst('催化劑')                      // 可省略（織夢儀無催化劑槽）`  
> `  .fluidInput('流體原料')                  // 可省略（單流體輸入）`  
> `  .fluidInputs(['流體1', '流體2'])         // 可省略（額外／多流體輸入）`  
> `  .fluidOutput('流體產物')                 // 可省略（單流體輸出）`  
> `  .genericKeyInputs(['1000x ...'])         // 可省略（別名：.keyInputs([...])）`  
> `  .genericKeyOutputs(['500x ...'])         // 可省略（別名：.keyOutputs([...])）`  
> `  .chemicalInput('1000x mekanism:...')     // 可省略（單化學品輸入）`  
> `  .chemicalInputs(['500x mekanism:...'])   // 可省略（額外／多化學品輸入）`  
> `  .chemicalOutput('1000x mekanism:...')    // 可省略（單化學品輸出）`  
> `  .chemicalOutputs(['500x mekanism:...'])  // 可省略（額外／多化學品輸出）`  
> `  .energy(總耗能)                          // 可省略（預設 16000）`  
> `  .time(加工時間)                          // 可省略（預設 200）`  


後面的 `.xxx()` 叫做「**鏈式方法**」，可以任意排列順序、想加幾個就加幾個。

> 💡 **純非物品配方建構子**：每個機器函式同時支援 1 參數（`sm.sakura_dreamweaver(產物陣列)`）與 0 參數（`sm.sakura_dreamweaver()`）呼叫，方便撰寫純 AE 鍵、純流體或純化學品配方。

## 可用的目標 ID
- **單方塊加工機器（18 種）**：
  `sakura_forger`、`sakura_vacuum_station`、`sakura_bottling_station`、`sakura_mixer`、`sakura_tideveil`、`sakura_harmonizer`、`sakura_emporium`、`sakura_starbreaker`、`sakura_polymerizer`、`sakura_refluentor`、`sakura_calciner`、`sakura_germinator`、`sakura_disintegrator`、`sakura_phasor`、`sakura_synthesizer`、`sakura_collapsor`、`sakura_dreamweaver`、`sakura_fabricator`
- **通用單方塊序列化器**：`machine_processing(機器ID, 產物陣列, 原料陣列)`
- **終局多方塊**：`permafrost_pantheon(產物陣列, 原料陣列)`

> ⚠️ 繁櫻聚能儀與繁櫻凝能儀 **沒有** 配方 Schema。各機器是否支援流體、AE 鍵與化學品，請參閱 [各機器支援表](machines.md)。

## 單方塊參數一覽
- **產物**：寫法：第 1 個參數 ｜ 類型：物品陣列 ｜ 預設值：`[]` ｜ 說明：完成後產出的物品
- **原料**：寫法：第 2 個參數 ｜ 類型：物品原料陣列 ｜ 預設值：`[]` ｜ 說明：每次加工消耗的物品
- **功能槽**：寫法：`.recipeGroup('id')` ｜ 類型：字串 ID ｜ 預設值：`sakuramemorial:blank_module` ｜ 說明：功能槽必須放什麼才會執行這個配方
- **催化劑**：寫法：`.catalyst('物品')` ｜ 類型：物品原料 ｜ 預設值：無 ｜ 說明：**不會被消耗** 的物品，僅對有催化劑格的機器有效
- **流體原料**：寫法：`.fluidInput('…')` ｜ 類型：流體（含數量） ｜ 預設值：無 ｜ 說明：單流體輸入
- **多流體原料**：寫法：`.fluidInputs([...])` ｜ 類型：流體陣列 ｜ 預設值：`[]` ｜ 說明：額外多流體輸入（用於 **繁櫻織夢儀**）
- **流體產物**：寫法：`.fluidOutput('…')` ｜ 類型：流體（含數量） ｜ 預設值：無 ｜ 說明：輸出至流體輸出槽（或織夢儀 AE 鍵輸出格）
- **AE2 Generic Key 輸入**：寫法：`.genericKeyInputs([...])` / `.keyInputs([...])` ｜ 類型：`GenericStack` 陣列 ｜ 預設值：`[]` ｜ 說明：消耗的 AE2 通用鍵（織夢儀 4×4 AE 鍵輸入格）
- **AE2 Generic Key 輸出**：寫法：`.genericKeyOutputs([...])` / `.keyOutputs([...])` ｜ 類型：`GenericStack` 陣列 ｜ 預設值：`[]` ｜ 說明：產出的 AE2 通用鍵（織夢儀 4×4 AE 鍵輸出格）
- **化學品輸入**：寫法：`.chemicalInput('…')` / `.chemicalInputs([...])` ｜ 類型：化學品規格 ｜ 預設值：無／`[]` ｜ 說明：Mekanism 化學品輸入（嬗變儀／灌裝站／真空站／織夢儀）
- **化學品輸出**：寫法：`.chemicalOutput('…')` / `.chemicalOutputs([...])` ｜ 類型：化學品規格 ｜ 預設值：無／`[]` ｜ 說明：Mekanism 化學品輸出（嬗變儀／灌裝站／真空站／織夢儀）
- **耗能**：寫法：`.energy(數字)` ｜ 類型：小數 ｜ 預設值：`16000` ｜ 說明：完成 **一次** 配方的總 AE
- **時間**：寫法：`.time(數字)` ｜ 類型：整數 ｜ 預設值：`200` ｜ 說明：完成一次的 tick 數（20 tick = 1 秒）


## 物品寫法
- `'minecraft:diamond'`：1 個鑽石
- `'3x minecraft:diamond'`：3 個鑽石（注意是小寫 `x`，後面有空格）
- `'#c:ingots/iron'`：任何一種鐵錠（標籤）
- `'4x #c:ingots/iron'`：任意 4 個鐵錠
- `Item.of('minecraft:diamond', 3)`：另一種寫 3 個鑽石的方法


> 💡 **原料數量可以超過 64**！例如 `'128x minecraft:cobblestone'`。機器會從所有輸入格加總計算；若總數超過「格數 × 每格上限」，玩家需要容量卡才放得下。

## 流體寫法
- `'1000x minecraft:water'`：1000 mB 水
- `'250x minecraft:lava'`：250 mB 熔岩
- `'1000x #c:water'`：1000 mB 任何「水」標籤的流體（僅用於 `.fluidInput` / `.fluidInputs`）
- `Fluid.of('minecraft:water', 1000)`：另一種寫法


> ⚠️ 不寫數量（例如只寫 `'minecraft:water'`）時，預設是 **1000 mB**。

## AE2 Generic Key 寫法（`generic_key_inputs`／`generic_key_outputs`）
支援 **繁櫻織夢儀** 與 **永凍聖殿**，每個元素可使用以下四種格式：

- **字串簡寫**：`'1000x sakuramemorial:sakura_memorial'`、 `'500x memorial:chrono_echo'`、 `'1000x fluid:minecraft:water'`、 `'4x item:minecraft:diamond'`、 `'1000x chemical:mekanism:hydrogen'`
- **物件簡寫**：`{ aspect: 'sakura_memorial', amount: 1000 }`、 `{ fluid: 'minecraft:water', amount: 1000 }`、 `{ item: 'minecraft:diamond', amount: 4 }`、 `{ chemical: 'mekanism:hydrogen', amount: 1000 }`
- **`SakuraKey` 工具**：`SakuraKey.aspect('sakura_memorial', 1000)`、 `SakuraKey.fluid('minecraft:water', 1000)`、 `SakuraKey.item('minecraft:diamond', 4)`、 `SakuraKey.chemicalKey('mekanism:hydrogen', 1000)`
- **原生 AE2 JSON**（支援任意附屬 AEKey）：`{ '#t': 'sakuramemorial:memorial_key', aspect: 'sakura_memorial', '#': 1000 }`、 `{ '#t': 'arseng:source', '#': 500 }`


### 本模組 12 種概念鍵（SakuraAspect）
可搭配 `memorial:<名稱>`、`sakuramemorial:<名稱>` 或 `SakuraKey.aspect('<名稱>', 數量)` 使用：
- `sakura_memorial`（繁櫻幻憶）、`voltaic_surge`（天霆電弧）、`cosmic_reverie`（星河殘夢）、`mortal_devotion`（眾生願力）、`chrono_echo`（歲月殘響）、`ethereal_haze`（縹緲薄靄）、`weeping_rime`（泣霜結晶）、`abyssal_dread`（冥淵夢魘）、`vitality_prima`（生機原質）、`blight_ichor`（腐蝕瘴髓）、`radiant_gleam`（聖輝流光）、`genesis_quintessence`（創世靈萃）

### `SakuraKey` 全域輔助物件
- `SakuraKey.aspect(名稱, 數量)` / `SakuraKey.memorial(名稱, 數量)`：回傳類型：`GenericStack` ｜ 說明：建立 12 種繁櫻概念鍵之一
- `SakuraKey.item(id, 數量)`：回傳類型：`GenericStack` ｜ 說明：建立 `AEItemKey` 堆疊
- `SakuraKey.fluid(id, 數量)`：回傳類型：`GenericStack` ｜ 說明：建立 `AEFluidKey` 堆疊
- `SakuraKey.chemical(id, 數量)`：回傳類型：`ChemicalStackSpec` ｜ 說明：無需 Mekanism 即可安全呼叫；用於 `.chemicalInput(s)` / `.chemicalOutput(s)`
- `SakuraKey.chemicalKey(id, 數量)`：回傳類型：`GenericStack` ｜ 說明：建立 `MekanismKey`；需同時安裝 `mekanism` 與 `appmek`
- `SakuraKey.of(簡寫字串)`：回傳類型：`GenericStack` ｜ 說明：解析任意字串簡寫（如 `'500x memorial:chrono_echo'`）
- `SakuraKey.isMekanismLoaded()`：回傳類型：`boolean` ｜ 說明：是否已安裝 Mekanism
- `SakuraKey.isAppMekLoaded()`：回傳類型：`boolean` ｜ 說明：是否同時已安裝 Mekanism 與 Applied Mekanistics（`appmek`）


## 化學品寫法（Mekanism 可選依賴）
`.chemicalInput(...)`、`.chemicalInputs([...])`、`.chemicalOutput(...)`、`.chemicalOutputs([...])` 使用不依賴 Mekanism 類別的描述物件（`sakuramemorial:chemical_stack`），未安裝 Mekanism 時不會觸發 `ClassNotFoundException`：

- `'1000x mekanism:hydrogen'`：1000 mB 氫氣
- `'mekanism:oxygen'`：1000 mB 氧氣（省略數量時預設 1000 mB）
- `{ id: 'mekanism:chlorine', amount: 500 }`：500 mB 氯氣（亦支援 `{ chemical: '...', amount: 500 }`）
- `SakuraKey.chemical('mekanism:sulfur_dioxide', 250)`：250 mB 二氧化硫


> 💡 建議用 `if (SakuraKey.isMekanismLoaded()) { ... }`（針對 **繁櫻織夢儀** 與 **永凍聖殿** 的化學品配方請用 `if (SakuraKey.isAppMekLoaded())`）包起來，讓整合包在移除 Mekanism 時也能保持乾淨無誤。

## 永凍聖殿語法（終局多方塊）

> `event.recipes.sakuramemorial.permafrost_pantheon(產物陣列, 原料陣列)`  
> `  .fluidInput('1000x minecraft:water')      // 可省略`  
> `  .fluidInputs(['500x minecraft:lava'])     // 可省略`  
> `  .fluidOutput('1000x ...')                 // 可省略`  
> `  .genericKeyInputs(['10000x ...'])         // 可省略（別名：.keyInputs([...])）`  
> `  .genericKeyOutputs(['5000x ...'])         // 可省略（別名：.keyOutputs([...])）`  
> `  .chemicalInput('1000x mekanism:...')      // 可省略（需安裝 mekanism + appmek）`  
> `  .chemicalInputs(['...'])                  // 可省略`  
> `  .chemicalOutput('1000x mekanism:...')     // 可省略`  
> `  .chemicalOutputs(['...'])                 // 可省略`  
> `  .energy(1000000)                          // 可省略（預設 1,000,000 AE）`  
> `  .order(100)                               // 可省略（JEI 排序，預設 100）`  
> `  .minTier('sakura')                        // 可省略（預設 'none'）`  
> `  .requirement('none')                      // 可省略（預設 'none'）`  


同樣支援 1 參數（`permafrost_pantheon(產物陣列)`）與 0 參數（`permafrost_pantheon()`）建構子。

- `.energy(數字)`：有效值：正小數 ｜ 預設值：`1000000` ｜ 說明：每次合成消耗的總 AE
- `.order(整數)`：有效值：整數 ｜ 預設值：`100` ｜ 說明：JEI 顯示排序權重（越小越靠前）
- `.minTier(階級)`：有效值：`'none'`、 `'sakura'`、 `'glacial'`、 `'astral'`、 `'memorial'`、 `'miracle'`、 `'fathomless'`、 `'genesis'` ｜ 預設值：`'none'` ｜ 說明：速度／並行／執行緒單元的最低階級要求
- `.requirement(條件)`：有效值：`'none'`、 `'fathomless_strict'`、 `'genesis_strict'` ｜ 預設值：`'none'` ｜ 說明：嚴格結構條件（禁用空白單元與 I/O 單元、288 側槽皆為樣板／模塊單元、效能槽皆為對應階級）


## 通用機器函式（`machine_processing`）
你也可以使用 `event.recipes.sakuramemorial.machine_processing(機器ID, 產物陣列, 原料陣列)` 動態指定任意單方塊機器：

> `ServerEvents.recipes(event => {`  
> `  event.recipes.sakuramemorial.machine_processing(`  
> `    'sakura_calciner',`  
> `    ['2x minecraft:iron_ingot'],`  
> `    ['minecraft:raw_iron']`  
> `  )`  
> `    .recipeGroup('minecraft:smelting')`  
> `    .energy(2000)`  
> `    .time(100)`  
> `})`  


第 1 個參數使用強型別列舉元件，直接填入不含 `sakuramemorial:` 前綴的機器 ID（如 `'sakura_calciner'`）即可。

## 耗能與時間小知識
- 加速卡、並行卡會再乘上倍率。例如 `.energy(2000).time(100)` 裝基礎加速卡後 → 50 tick、3000 AE。
- 單方塊機器最短加工時間為 1 tick。
- 永凍聖殿的加工時間取決於安裝的 **速度單元** 階級（從 `12.5s` 到創世階級 `0t` 瞬發）。
