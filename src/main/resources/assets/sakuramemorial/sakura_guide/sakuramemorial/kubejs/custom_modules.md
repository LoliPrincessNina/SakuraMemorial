---
navigation:
  title: Custom Modules
  icon: sakuramemorial:sakura_forger
  parent: sakuramemorial/kubejs/index.md
  position: 6
---
# Custom Modules

Want to give players a **brand-new Module**, like a "Super Smelting Module"? It only takes three steps!

## How It Works
1. When writing a recipe for a machine, enter a **recipe group ID that isn't built into the mod** (such as `kubejs:super_smelting`).
2. When the server starts or runs `/reload`, Sakura Memorial scans all recipes and automatically registers `kubejs:super_smelting` as a **new recipe group for that machine**.
3. Then add a **Sakura Forger recipe** so players can craft a Module carrying `kubejs:super_smelting`.

## Step 1: Write Machine Recipes Using That Recipe Group

> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // "Super Smelting": smelt Cobblestone directly into Stone Bricks`  
> `  sm.sakura_calciner(`  
> `    ['minecraft:stone_bricks'],`  
> `    ['minecraft:cobblestone']`  
> `  )`  
> `    .recipeGroup('kubejs:super_smelting')`  
> `    .energy(3000)`  
> `    .time(60)`  
> `  // A single recipe group can hold as many recipes as you like`  
> `  sm.sakura_calciner(`  
> `    ['minecraft:deepslate_tiles'],`  
> `    ['minecraft:cobbled_deepslate']`  
> `  )`  
> `    .recipeGroup('kubejs:super_smelting')`  
> `    .energy(3000)`  
> `    .time(60)`  
> `})`  


## Step 2: Let Players Craft the Module
A Module is `sakuramemorial:filled_module`, with its recipe group stored in the `sakuramemorial:recipe_group` data component:

> `ServerEvents.recipes(event => {`  
> `  event.recipes.sakuramemorial.sakura_forger(`  
> `    // Output: a Filled Module set to kubejs:super_smelting`  
> `    [Item.of(`  
> `      'sakuramemorial:filled_module'`  
> `      + '[sakuramemorial:recipe_group=' + '"kubejs:super_smelting"]'`  
> `    )],`  
> `    // Inputs: 1 Blank Module + whatever materials you want`  
> `    [`  
> `      'sakuramemorial:blank_module',`  
> `      '16x minecraft:blast_furnace',`  
> `      '64x minecraft:coal_block'`  
> `    ]`  
> `  )`  
> `    .energy(16000)`  
> `    .time(200)`  
> `})`  


If the `Item.of(...)` syntax above causes an error in your setup, use `event.custom()` instead, which always works:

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


## Step 3 (Recommended): Give the Module a Nice Name
If you don't set a name, the Module will display as "Module: KubeJS - super_smelting". Create a file inside **`kubejs/client_scripts/`**:

> `// kubejs/client_scripts/sakura_lang.js`  
> `ClientEvents.lang('zh_tw', event => {`  
> `  event.add('recipe_group.sakuramemorial.kubejs.super_smelting', '超級熔煉')`  
> `})`  
> `ClientEvents.lang('en_us', event => {`  
> `  event.add('recipe_group.sakuramemorial.kubejs.super_smelting', 'Super Smelting')`  
> `})`  


The translation key format is `recipe_group.sakuramemorial.<namespace>.<path>`.
After editing `client_scripts`, press **F3 + T** in-game to reload resources and see the new name.

## Tips
- A custom recipe group **only belongs to the machine(s) where you used it**. If you use the same ID on two different machines, both machines will accept that Module.
- Prefix custom recipe group IDs with `kubejs:` to avoid colliding with other mods.
- **Do not** reuse another machine's built-in recipe group (like `minecraft:smelting` on a Sakura Refluentor)—the Module won't fit into the slot.
- Filled Modules can be broken back into their Sakura Forger ingredients with the Sakura Disintegrator's **Decomposition Module**, and your custom Modules work the exact same way.
