---
navigation:
  title: 自定义模块
  icon: sakuramemorial:sakura_forger
  parent: sakuramemorial/kubejs/index.md
  position: 6
---
# 自定义模块

想给玩家一个 **全新的模块**，例如“超级熔炼模块”？只要三步骤！

## 原理
1. 你为某台机器写配方时，填了一个 **模组没有内建的配方组 ID**（例如 `kubejs:super_smelting`）。
2. 服务器启动或 `/reload` 时，本模组会扫描所有配方，自动把 `kubejs:super_smelting` 登记为 **那台机器的新配方组**。
3. 你再写一个 **繁樱匠作站配方**，让玩家能做出写着 `kubejs:super_smelting` 的模块。

## 步骤 1：写使用这个配方组的机器配方

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // “超级熔炼”：圆石直接烧成石砖`  
> `  sm.sakura_calciner(`  
> `    ['minecraft:stone_bricks'],`  
> `    ['minecraft:cobblestone']`  
> `  )`  
> `    .recipeGroup('kubejs:super_smelting')`  
> `    .energy(3000)`  
> `    .time(60)`  
> `  // 同一个配方组可以有很多配方`  
> `  sm.sakura_calciner(`  
> `    ['minecraft:deepslate_tiles'],`  
> `    ['minecraft:cobbled_deepslate']`  
> `  )`  
> `    .recipeGroup('kubejs:super_smelting')`  
> `    .energy(3000)`  
> `    .time(60)`  
> `})`  


## 步骤 2：让玩家能做出这个模块
模块是 `sakuramemorial:filled_module`，配方组写在它的数据组件 `sakuramemorial:recipe_group` 里：

> `ServerEvents.recipes(event => {`  
> `  event.recipes.sakuramemorial.sakura_forger(`  
> `    // 产物：写着 kubejs:super_smelting 的已填充模块`  
> `    [Item.of(`  
> `      'sakuramemorial:filled_module'`  
> `      + '[sakuramemorial:recipe_group=' + '"kubejs:super_smelting"]'`  
> `    )],`  
> `    // 原料：1 空白模块 + 你想要的材料`  
> `    [`  
> `      'sakuramemorial:blank_module',`  
> `      '16x minecraft:blast_furnace',`  
> `      '64x minecraft:coal_block'`  
> `    ]`  
> `  )`  
> `    .energy(16000)`  
> `    .time(200)`  
> `})`  


如果上面的 `Item.of(...)` 写法在你的环境出错，可以改用一定能运行的 `event.custom()`：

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


## 步骤 3（建议）：帮模块取个好听的名字
没有设置名称时，模块会显示成“模块：KubeJS - super_smelting”。在 **`kubejs/client_scripts/`** 建立一个文件：

> `// kubejs/client_scripts/sakura_lang.js`  
> `ClientEvents.lang('zh_cn', event => {`  
> `  event.add('recipe_group.sakuramemorial.kubejs.super_smelting', '超级熔炼')`  
> `})`  
> `ClientEvents.lang('en_us', event => {`  
> `  event.add('recipe_group.sakuramemorial.kubejs.super_smelting', 'Super Smelting')`  
> `})`  


翻译键的格式是：`recipe_group.sakuramemorial.<命名空间>.<路径>`。
修改 client_scripts 后，按 **F3 + T** 重新加载资源即可看到。

## 小提醒
- 自定义配方组 **只属于你写配方的那台机器**。如果你在两台不同机器都用了同一个 ID，那两台机器都会接受这个模块。
- 配方组 ID 建议用 `kubejs:` 开头，避免和其他模组撞名。
- **不要** 使用其他机器的内建配方组（例如在繁樱回流仪用 `minecraft:smelting`），那样模块会放不进去。
- 已填充模块能被繁樱解络仪的 **分解模块** 拆回匠作站的原料，你的自定义模块也一样。
