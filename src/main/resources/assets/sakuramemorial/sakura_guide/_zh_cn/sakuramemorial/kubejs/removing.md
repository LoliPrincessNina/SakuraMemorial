---
navigation:
  title: 删除与修改配方
  icon: minecraft:barrier
  parent: sakuramemorial/kubejs/index.md
  position: 7
---
# 删除与修改配方

## 模组自带配方的 ID
单方块机器配方 ID 格式为 `sakuramemorial:machine/<机器>/<名称>`，永冻圣殿配方 ID 格式为 `sakuramemorial:pantheon/<名称>`。例如：

- **回流仪用熔岩制作星宇锭**：`sakuramemorial:machine/refluentor/astral_ingot_infusion`
- **汇铸仪制作繁樱幻忆合金**：`sakuramemorial:machine/polymerizer/sakura_memorial_alloy`
- **匠作站制作 AE2 充能器模块**：`sakuramemorial:machine/forger/ae2_charger`
- **永冻圣殿制作创世典籍**：`sakuramemorial:pantheon/genesis_codex`
- **工作台合成繁樱染料**：`sakuramemorial:crafting/sakura_dye`


> 💡 想知道某个配方的 ID？在 JEI 中鼠标移到配方上（需要开启 JEI 的“显示配方 ID”选项，或安装相关辅助模组），或在游戏中使用 KubeJS 的 `/kubejs hand` 等指令查询。

## 删除配方

> `ServerEvents.recipes(event => {`  
> `  // 用 ID 删除单一配方（最精准，推荐）`  
> `  event.remove({ id: 'sakuramemorial:machine/refluentor/astral_ingot_infusion' })`  
> `  // 删除所有“产出星宇锭”的配方（包含工作台！小心使用）`  
> `  event.remove({ output: 'sakuramemorial:astral_ingot' })`  
> `  // 只删除本模组单方块机器中产出星宇锭的配方`  
> `  event.remove({ output: 'sakuramemorial:astral_ingot', type: 'sakuramemorial:machine_processing' })`  
> `  // 删除指定产物的永冻圣殿配方`  
> `  event.remove({ type: 'sakuramemorial:permafrost_pantheon', output: 'sakuramemorial:genesis_codex' })`  
> `  // 删除整个 ID 开头符合的配方（例如所有匠作站配方）`  
> `  event.remove({ id: /^sakuramemorial:machine\/forger\// })`  
> `})`  


> 💡 `input` 与 `output` 条件亦会自动比对 `generic_key_inputs` 与 `generic_key_outputs` 中的 `AEItemKey` 与 `AEFluidKey`。

## 修改配方 = 删除 + 重新新增
KubeJS 没有“直接修改”的功能，做法是先删掉、再写一个新的：

> `ServerEvents.recipes(event => {`  
> `  // 1. 删掉原本的 AE2 充能器模块配方`  
> `  event.remove({ id: 'sakuramemorial:machine/forger/ae2_charger' })`  
> `  // 2. 写一个更便宜的版本`  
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


## 无法用 KubeJS 删除的“动态配方”
有些配方是模组在游戏中 **即时读取其他模组配方** 产生的，例如：
- 繁樱锻冶仪的原版熔炉配方
- 各种 Mekanism、Create、Ender IO……的跨模组配方
- 繁樱模造仪的万用压缩／拆解

这些配方不是 JSON 文件，所以 `event.remove` 删不掉。想停用它们，可以：
- 删除 **原始模组** 的对应配方（例如删掉原版熔炉配方，繁樱锻冶仪也会跟着不做）；
- 或删除对应 **模块的匠作站配方**，让玩家做不出那个模块。
