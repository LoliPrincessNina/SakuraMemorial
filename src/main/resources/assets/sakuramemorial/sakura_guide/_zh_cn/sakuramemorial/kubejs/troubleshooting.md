---
navigation:
  title: 疑难排解
  icon: minecraft:spyglass
  parent: sakuramemorial/kubejs/index.md
  position: 10
---
# 疑难排解

## 配方在 JEI 里看不到
- **脚本放错文件夹**：配方脚本必须在 `kubejs/server_scripts/`
- **没有重新加载**：输入 `/reload` 或重新进入世界
- **语法错误**：查看聊天栏红字，或 `logs/kubejs/server.log`
- **物品、流体、化学品或概念键 ID 打错**：在游戏中按 **F3 + H** 开启进阶提示确认 ID；12 种概念键名称见 [配方语法完整说明](syntax.md)
- **未安装 `appmek` 却调用 `SakuraKey.chemicalKey(...)`**：用 `if (SakuraKey.isAppMekLoaded())` 包裹，或改用 `.chemicalInput(...)` / `.chemicalOutput(...)`


## JEI 看得到，但机器／永冻圣殿不做
- **功能槽放错东西**：检查 `.recipeGroup()` 是否和功能槽里的模块一致
- **配方组不属于这台机器**：例如在回流仪用 `minecraft:smelting`。见 [功能槽与 recipeGroup](function_slot.md)
- **需要的模组没安装**：例如 `mekanism:crushing` 需 Mekanism；织梦仪与永冻圣殿的化学品配方需同时安装 `mekanism` 与 `appmek`
- **在没有催化剂格的机器写了 `.catalyst()`**：删掉 `.catalyst()`（只有培育仪、汐影仪能用；织梦仪没有催化剂槽）
- **在不支持流体、AE 键或化学品的机器写了对应字段**：参考 [各机器支持表](machines.md)
- **永冻圣殿的 AE 键／化学品配方用管道输入**：手动 I/O 单元仅处理物品与流体；含 `generic_key_*` 或 `chemical_*` 的配方必须通过 **ME 样板单元** 执行
- **未满足永冻圣殿阶级或严格结构条件**：检查 `.minTier()` 与 `.requirement()`（`fathomless_strict` / `genesis_strict` 禁用空白单元与 I/O 单元）
- **原料太多放不下**：总数超过“格数 × 每格上限”时，玩家需要容量卡
- **被其他配方抢先／白名单开着**：同样原料有多个配方时，请玩家用 **白名单** 指定产物


## 常见语法错误

> `// ❌ 忘记用数组包住`  
> `sm.sakura_calciner('minecraft:iron_ingot', 'minecraft:raw_iron')`  
> `// ✅`  
> `sm.sakura_calciner(['minecraft:iron_ingot'], ['minecraft:raw_iron'])`  
> `// ❌ 数量写法错误`  
> `'2 minecraft:iron_ingot'`  
> `'minecraft:iron_ingot x2'`  
> `// ✅`  
> `'2x minecraft:iron_ingot'`  
> `// ❌ 流体、化学品或 AE 键忘了写数量单位 x`  
> `.fluidInput('1000 minecraft:water')`  
> `.chemicalInput('500 mekanism:hydrogen')`  
> `// ✅`  
> `.fluidInput('1000x minecraft:water')`  
> `.chemicalInput('500x mekanism:hydrogen')`  
> `// ❌ 产物使用标签`  
> `sm.sakura_disintegrator(['#c:dusts/iron'], ['minecraft:raw_iron'])`  
> `// ✅ 产物必须是具体物品`  
> `sm.sakura_disintegrator(['2x mekanism:dust_iron'], ['minecraft:raw_iron'])`  
> `// ❌ 方法名称用了底线`  
> `.recipe_group('minecraft:smelting')`  
> `.generic_key_inputs(['1000x sakuramemorial:sakura_memorial'])`  
> `.min_tier('memorial')`  
> `// ✅ 使用驼峰式`  
> `.recipeGroup('minecraft:smelting')`  
> `.genericKeyInputs(['1000x sakuramemorial:sakura_memorial'])`  
> `.minTier('memorial')`  


## 还是不行？
1. 先写一个 **最简单** 的配方（例如 [第一个配方](first_recipe.md) 的例子）确认环境正常。
2. 一次只加一点点，每加一个配方就 `/reload` 测试一次。
3. 用 [JSON 写法](json_datapack.md) 的 `event.custom()` 交叉测试，排除语法问题。
