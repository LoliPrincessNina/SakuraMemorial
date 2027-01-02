---
navigation:
  title: KubeJS 教学
  icon: sakuramemorial:filled_module
  max_depth: 2
  position: 95
---
# KubeJS 教学

这一章写给 **想修改或新增本模组配方的整合包作者**，就算你从没写过程序也没关系！

本模组内建 **KubeJS 7.2（Minecraft 1.21.1 NeoForge）** 的配方支持，并采用严格可选依赖隔离（未安装 KubeJS 或 Mekanism 时模组皆可正常启动）。你可以：
- 为任何繁樱单方块机器（包含 **繁樱织梦仪**）与终局多方块 **永冻圣殿** 新增配方；
- 使用 **AE2 Generic Keys**（`generic_key_inputs`／`generic_key_outputs`，支持本模组 12 种概念键、物品、流体与其他附属模组 AEKey）及内建的 `SakuraKey` 工具；
- 安全地指定 **Mekanism 化学品**（`chemical_input(s)`／`chemical_output(s)`），即使未安装 Mekanism 也不会崩溃；
- **删除** 模组自带的机器或永冻圣殿配方；
- 发明 **全新的模块**，让玩家在繁樱匠作站制作；
- 使用 `SakuraInfinite.cell`／`SakuraInfinite.unit` 自由混写 **自定义无限磁盘与幻忆秘阁自定义无限单元**（支持物品、流体、化学品、繁樱概念键与 FE）。

## 建议阅读顺序
- **1**：页面：[写出你的第一个配方](first_recipe.md) ｜ 内容：从建立文件到在游戏中看到成果
- **2**：页面：[配方语法完整说明](syntax.md) ｜ 内容：所有参数、AE2 Generic Key、化学品、`SakuraKey` 与永冻圣殿语法
- **3**：页面：[功能槽与 recipeGroup](function_slot.md) ｜ 内容：最重要也最容易出错的观念
- **4**：页面：[各机器支持表](machines.md) ｜ 内容：每台机器的格数、流体、AE 键、化学品与永冻圣殿支持
- **5**：页面：[示例大全](examples.md) ｜ 内容：可直接复制修改的完整示例（含织梦仪、化学品、永冻圣殿）
- **6**：页面：[自定义模块](custom_modules.md) ｜ 内容：发明自己的配方组与模块
- **7**：页面：[删除与修改配方](removing.md) ｜ 内容：移除或替换既有机器与永冻圣殿配方
- **8**：页面：[JSON 数据包写法](json_datapack.md) ｜ 内容：不用 KubeJS 也能写机器、织梦仪与永冻圣殿配方
- **9**：页面：[自定义无限磁盘与单元](custom_infinite.md) ｜ 内容：使用 `SakuraInfinite` 混写自定义无限磁盘与秘阁自定义无限单元
- **10**：页面：[疑难排解](troubleshooting.md) ｜ 内容：配方没出现或机器不动？看这里


## 30 秒快速预览

> `// 文件位置：kubejs/server_scripts/sakura.js`  
> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 单方块机器配方`  
> `  sm.sakura_calciner(`  
> `    ['2x minecraft:iron_ingot'],   // 产物`  
> `    ['minecraft:raw_iron']         // 原料`  
> `  )`  
> `    .recipeGroup('minecraft:smelting') // 功能槽要放“熔炉烧炼”模块`  
> `    .energy(2000)                      // 总共消耗 2000 AE`  
> `    .time(80)                          // 80 tick = 4 秒`  
> `  // 繁樱织梦仪：使用 AE2 Generic Key`  
> `  sm.sakura_dreamweaver(`  
> `    ['sakuramemorial:sakura_memorial_alloy'],`  
> `    ['sakuramemorial:sakura_ingot']`  
> `  )`  
> `    .genericKeyInputs(['1000x sakuramemorial:sakura_memorial'])`  
> `    .energy(16000)`  
> `    .time(100)`  
> `})`  


这段脚本让 **繁樱锻冶仪** 把 1 个粗铁烧成 2 个铁锭，并为 **繁樱织梦仪** 新增一个消耗 1,000 **繁樱幻忆** AE 键的配方。
