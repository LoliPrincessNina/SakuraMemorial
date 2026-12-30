---
navigation:
  title: 配方语法完整说明
  icon: minecraft:paper
  parent: sakuramemorial/kubejs/index.md
  position: 2
---
# 配方语法完整说明

## 单方块机器基本结构

> `event.recipes.sakuramemorial.<机器ID>(产物数组, 原料数组)`  
> `  .recipeGroup('功能槽ID')                 // 可省略（默认空白模块）`  
> `  .catalyst('催化剂')                      // 可省略（织梦仪无催化剂槽）`  
> `  .fluidInput('流体原料')                  // 可省略（单流体输入）`  
> `  .fluidInputs(['流体1', '流体2'])         // 可省略（额外／多流体输入）`  
> `  .fluidOutput('流体产物')                 // 可省略（单流体输出）`  
> `  .genericKeyInputs(['1000x ...'])         // 可省略（别名：.keyInputs([...])）`  
> `  .genericKeyOutputs(['500x ...'])         // 可省略（别名：.keyOutputs([...])）`  
> `  .chemicalInput('1000x mekanism:...')     // 可省略（单化学品输入）`  
> `  .chemicalInputs(['500x mekanism:...'])   // 可省略（额外／多化学品输入）`  
> `  .chemicalOutput('1000x mekanism:...')    // 可省略（单化学品输出）`  
> `  .chemicalOutputs(['500x mekanism:...'])  // 可省略（额外／多化学品输出）`  
> `  .energy(总耗能)                          // 可省略（默认 16000）`  
> `  .time(加工时间)                          // 可省略（默认 200）`  


后面的 `.xxx()` 叫做“**链式方法**”，可以任意排列顺序、想加几个就加几个。

> 💡 **纯非物品配方构造子**：每个机器函数同时支持 1 参数（`sm.sakura_dreamweaver(产物数组)`）与 0 参数（`sm.sakura_dreamweaver()`）调用，方便撰写纯 AE 键、纯流体或纯化学品配方。

## 可用的目标 ID
- **单方块加工机器（18 种）**：
  `sakura_forger`、`sakura_vacuum_station`、`sakura_bottling_station`、`sakura_mixer`、`sakura_tideveil`、`sakura_harmonizer`、`sakura_emporium`、`sakura_starbreaker`、`sakura_polymerizer`、`sakura_refluentor`、`sakura_calciner`、`sakura_germinator`、`sakura_disintegrator`、`sakura_phasor`、`sakura_synthesizer`、`sakura_collapsor`、`sakura_dreamweaver`、`sakura_fabricator`
- **通用单方块序列化器**：`machine_processing(机器ID, 产物数组, 原料数组)`
- **终局多方块**：`permafrost_pantheon(产物数组, 原料数组)`

> ⚠️ 繁樱聚能仪与繁樱凝能仪 **没有** 配方 Schema。各机器是否支持流体、AE 键与化学品，请参阅 [各机器支持表](machines.md)。

## 单方块参数一览
- **产物**：写法：第 1 个参数 ｜ 类型：物品数组 ｜ 默认值：`[]` ｜ 说明：完成后产出的物品
- **原料**：写法：第 2 个参数 ｜ 类型：物品原料数组 ｜ 默认值：`[]` ｜ 说明：每次加工消耗的物品
- **功能槽**：写法：`.recipeGroup('id')` ｜ 类型：字符串 ID ｜ 默认值：`sakuramemorial:blank_module` ｜ 说明：功能槽必须放什么才会执行这个配方
- **催化剂**：写法：`.catalyst('物品')` ｜ 类型：物品原料 ｜ 默认值：无 ｜ 说明：**不会被消耗** 的物品，仅对有催化剂格的机器有效
- **流体原料**：写法：`.fluidInput('…')` ｜ 类型：流体（含数量） ｜ 默认值：无 ｜ 说明：单流体输入
- **多流体原料**：写法：`.fluidInputs([...])` ｜ 类型：流体数组 ｜ 默认值：`[]` ｜ 说明：额外多流体输入（用于 **繁樱织梦仪**）
- **流体产物**：写法：`.fluidOutput('…')` ｜ 类型：流体（含数量） ｜ 默认值：无 ｜ 说明：输出至流体输出槽（或织梦仪 AE 键输出格）
- **AE2 Generic Key 输入**：写法：`.genericKeyInputs([...])` / `.keyInputs([...])` ｜ 类型：`GenericStack` 数组 ｜ 默认值：`[]` ｜ 说明：消耗的 AE2 通用键（织梦仪 4×4 AE 键输入格）
- **AE2 Generic Key 输出**：写法：`.genericKeyOutputs([...])` / `.keyOutputs([...])` ｜ 类型：`GenericStack` 数组 ｜ 默认值：`[]` ｜ 说明：产出的 AE2 通用键（织梦仪 4×4 AE 键输出格）
- **化学品输入**：写法：`.chemicalInput('…')` / `.chemicalInputs([...])` ｜ 类型：化学品规格 ｜ 默认值：无／`[]` ｜ 说明：Mekanism 化学品输入（嬗变仪／灌装站／真空站／织梦仪）
- **化学品输出**：写法：`.chemicalOutput('…')` / `.chemicalOutputs([...])` ｜ 类型：化学品规格 ｜ 默认值：无／`[]` ｜ 说明：Mekanism 化学品输出（嬗变仪／灌装站／真空站／织梦仪）
- **耗能**：写法：`.energy(数字)` ｜ 类型：小数 ｜ 默认值：`16000` ｜ 说明：完成 **一次** 配方的总 AE
- **时间**：写法：`.time(数字)` ｜ 类型：整数 ｜ 默认值：`200` ｜ 说明：完成一次的 tick 数（20 tick = 1 秒）


## 物品写法
- `'minecraft:diamond'`：1 个钻石
- `'3x minecraft:diamond'`：3 个钻石（注意是小写 `x`，后面有空格）
- `'#c:ingots/iron'`：任何一种铁锭（标签）
- `'4x #c:ingots/iron'`：任意 4 个铁锭
- `Item.of('minecraft:diamond', 3)`：另一种写 3 个钻石的方法


> 💡 **原料数量可以超过 64**！例如 `'128x minecraft:cobblestone'`。机器会从所有输入格加总计算；若总数超过“格数 × 每格上限”，玩家需要容量卡才放得下。

## 流体写法
- `'1000x minecraft:water'`：1000 mB 水
- `'250x minecraft:lava'`：250 mB 熔岩
- `'1000x #c:water'`：1000 mB 任何“水”标签的流体（仅用于 `.fluidInput` / `.fluidInputs`）
- `Fluid.of('minecraft:water', 1000)`：另一种写法


> ⚠️ 不写数量（例如只写 `'minecraft:water'`）时，默认是 **1000 mB**。

## AE2 Generic Key 写法（`generic_key_inputs`／`generic_key_outputs`）
支持 **繁樱织梦仪** 与 **永冻圣殿**，每个元素可使用以下四种格式：

- **字符串简写**：`'1000x sakuramemorial:sakura_memorial'`、 `'500x memorial:chrono_echo'`、 `'1000x fluid:minecraft:water'`、 `'4x item:minecraft:diamond'`、 `'1000x chemical:mekanism:hydrogen'`
- **对象简写**：`{ aspect: 'sakura_memorial', amount: 1000 }`、 `{ fluid: 'minecraft:water', amount: 1000 }`、 `{ item: 'minecraft:diamond', amount: 4 }`、 `{ chemical: 'mekanism:hydrogen', amount: 1000 }`
- **`SakuraKey` 工具**：`SakuraKey.aspect('sakura_memorial', 1000)`、 `SakuraKey.fluid('minecraft:water', 1000)`、 `SakuraKey.item('minecraft:diamond', 4)`、 `SakuraKey.chemicalKey('mekanism:hydrogen', 1000)`
- **原生 AE2 JSON**（支持任意附属 AEKey）：`{ '#t': 'sakuramemorial:memorial_key', aspect: 'sakura_memorial', '#': 1000 }`、 `{ '#t': 'arseng:source', '#': 500 }`


### 本模组 12 种概念键（SakuraAspect）
可搭配 `memorial:<名称>`、`sakuramemorial:<名称>` 或 `SakuraKey.aspect('<名称>', 数量)` 使用：
- `sakura_memorial`（繁樱幻忆）、`voltaic_surge`（天霆电弧）、`cosmic_reverie`（星河残梦）、`mortal_devotion`（众生愿力）、`chrono_echo`（岁月残响）、`ethereal_haze`（缥缈薄霭）、`weeping_rime`（泣霜结晶）、`abyssal_dread`（冥渊梦魇）、`vitality_prima`（生机原质）、`blight_ichor`（腐蚀瘴髓）、`radiant_gleam`（圣辉流光）、`genesis_quintessence`（创世灵萃）

### `SakuraKey` 全局辅助对象
- `SakuraKey.aspect(名称, 数量)` / `SakuraKey.memorial(名称, 数量)`：返回类型：`GenericStack` ｜ 说明：建立 12 种繁樱概念键之一
- `SakuraKey.item(id, 数量)`：返回类型：`GenericStack` ｜ 说明：建立 `AEItemKey` 堆叠
- `SakuraKey.fluid(id, 数量)`：返回类型：`GenericStack` ｜ 说明：建立 `AEFluidKey` 堆叠
- `SakuraKey.chemical(id, 数量)`：返回类型：`ChemicalStackSpec` ｜ 说明：无需 Mekanism 即可安全调用；用于 `.chemicalInput(s)` / `.chemicalOutput(s)`
- `SakuraKey.chemicalKey(id, 数量)`：返回类型：`GenericStack` ｜ 说明：建立 `MekanismKey`；需同时安装 `mekanism` 与 `appmek`
- `SakuraKey.of(简写字符串)`：返回类型：`GenericStack` ｜ 说明：解析任意字符串简写（如 `'500x memorial:chrono_echo'`）
- `SakuraKey.isMekanismLoaded()`：返回类型：`boolean` ｜ 说明：是否已安装 Mekanism
- `SakuraKey.isAppMekLoaded()`：返回类型：`boolean` ｜ 说明：是否同时已安装 Mekanism 与 Applied Mekanistics（`appmek`）


## 化学品写法（Mekanism 可选依赖）
`.chemicalInput(...)`、`.chemicalInputs([...])`、`.chemicalOutput(...)`、`.chemicalOutputs([...])` 使用不依赖 Mekanism 类的描述对象（`sakuramemorial:chemical_stack`），未安装 Mekanism 时不会触发 `ClassNotFoundException`：

- `'1000x mekanism:hydrogen'`：1000 mB 氢气
- `'mekanism:oxygen'`：1000 mB 氧气（省略数量时默认 1000 mB）
- `{ id: 'mekanism:chlorine', amount: 500 }`：500 mB 氯气（亦支持 `{ chemical: '...', amount: 500 }`）
- `SakuraKey.chemical('mekanism:sulfur_dioxide', 250)`：250 mB 二氧化硫


> 💡 建议用 `if (SakuraKey.isMekanismLoaded()) { ... }`（针对 **繁樱织梦仪** 与 **永冻圣殿** 的化学品配方请用 `if (SakuraKey.isAppMekLoaded())`）包起来，让整合包在移除 Mekanism 时也能保持干净无误。

## 永冻圣殿语法（终局多方块）

> `event.recipes.sakuramemorial.permafrost_pantheon(产物数组, 原料数组)`  
> `  .fluidInput('1000x minecraft:water')      // 可省略`  
> `  .fluidInputs(['500x minecraft:lava'])     // 可省略`  
> `  .fluidOutput('1000x ...')                 // 可省略`  
> `  .genericKeyInputs(['10000x ...'])         // 可省略（别名：.keyInputs([...])）`  
> `  .genericKeyOutputs(['5000x ...'])         // 可省略（别名：.keyOutputs([...])）`  
> `  .chemicalInput('1000x mekanism:...')      // 可省略（需安装 mekanism + appmek）`  
> `  .chemicalInputs(['...'])                  // 可省略`  
> `  .chemicalOutput('1000x mekanism:...')     // 可省略`  
> `  .chemicalOutputs(['...'])                 // 可省略`  
> `  .energy(1000000)                          // 可省略（默认 1,000,000 AE）`  
> `  .order(100)                               // 可省略（JEI 排序，默认 100）`  
> `  .minTier('sakura')                        // 可省略（默认 'none'）`  
> `  .requirement('none')                      // 可省略（默认 'none'）`  


同样支持 1 参数（`permafrost_pantheon(产物数组)`）与 0 参数（`permafrost_pantheon()`）构造子。

- `.energy(数字)`：有效值：正小数 ｜ 默认值：`1000000` ｜ 说明：每次合成消耗的总 AE
- `.order(整数)`：有效值：整数 ｜ 默认值：`100` ｜ 说明：JEI 显示排序权重（越小越靠前）
- `.minTier(阶级)`：有效值：`'none'`、 `'sakura'`、 `'glacial'`、 `'astral'`、 `'memorial'`、 `'miracle'`、 `'fathomless'`、 `'genesis'` ｜ 默认值：`'none'` ｜ 说明：速度／并行／线程单元的最低阶级要求
- `.requirement(条件)`：有效值：`'none'`、 `'fathomless_strict'`、 `'genesis_strict'` ｜ 默认值：`'none'` ｜ 说明：严格结构条件（禁用空白单元与 I/O 单元、288 侧槽皆为样板／模块单元、效能槽皆为对应阶级）


## 通用机器函数（`machine_processing`）
你也可以使用 `event.recipes.sakuramemorial.machine_processing(机器ID, 产物数组, 原料数组)` 动态指定任意单方块机器：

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


第 1 个参数使用强类型枚举组件，直接填入不含 `sakuramemorial:` 前缀的机器 ID（如 `'sakura_calciner'`）即可。

## 耗能与时间小知识
- 加速卡、并行卡会再乘上倍率。例如 `.energy(2000).time(100)` 装基础加速卡后 → 50 tick、3000 AE。
- 单方块机器最短加工时间为 1 tick。
- 永冻圣殿的加工时间取决于安装的 **速度单元** 阶级（从 `12.5s` 到创世阶级 `0t` 瞬发）。
