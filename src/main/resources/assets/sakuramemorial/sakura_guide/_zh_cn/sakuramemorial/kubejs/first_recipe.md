---
navigation:
  title: 写出你的第一个配方
  icon: minecraft:writable_book
  parent: sakuramemorial/kubejs/index.md
  position: 1
---
# 写出你的第一个配方

我们要做一件很简单的事：**让繁樱回流仪（染色模块）把 1 个圆石染成 1 个粉红色羊毛。**

## 步骤 1：安装 KubeJS
安装对应 Minecraft 1.21.1 NeoForge 的 **KubeJS**（以及它需要的 Rhino）。启动一次游戏后，`.minecraft` 文件夹（或整合包文件夹）会出现一个 `kubejs` 文件夹。

## 步骤 2：建立脚本文件
在下面的位置建立一个新文件（名字可以自己取，扩展名必须是 `.js`）：

> `kubejs/`  
> `└─ server_scripts/`  
> `   └─ sakura_recipes.js   ← 建立这个文件`  


> 💡 配方脚本 **一定要放在 `server_scripts`**，放错文件夹不会生效。

## 步骤 3：粘贴代码
用任何文本编辑器（推荐 VS Code）打开文件，粘贴：

> `// 所有配方都要写在 ServerEvents.recipes 里面`  
> `ServerEvents.recipes(event => {`  
> `  // 繁樱回流仪的配方`  
> `  event.recipes.sakuramemorial.sakura_refluentor(`  
> `    ['minecraft:pink_wool'],     // 第 1 个参数：产物（数组）`  
> `    ['minecraft:cobblestone']    // 第 2 个参数：原料（数组）`  
> `  )`  
> `    .recipeGroup('sakuramemorial:dyeing') // 功能槽要放“染色”模块`  
> `    .energy(1000)                         // 总耗能 1000 AE`  
> `    .time(40)                             // 40 tick = 2 秒`  
> `})`  


## 步骤 4：重新加载
- 在游戏中输入指令 `/reload`，或
- 重新进入世界。

如果有错误，聊天栏会出现红字提示；也可以查看 `logs/kubejs/server.log`。

## 步骤 5：测试
1. 在 JEI 中搜寻“粉红色羊毛”，按 **`R`**，应该会看到繁樱回流仪的新配方。
2. 在繁樱回流仪放入 **染色模块**、圆石、接上电……成功！🎉

## 逐行解说
- `ServerEvents.recipes(event => { ... })`：“当服务器加载配方时，执行大括号里的内容”。`event` 是一个工具箱，里面有新增／删除配方的功能。
- `event.recipes.sakuramemorial`：取得本模组的配方工具
- `.sakura_refluentor(产物, 原料)`：新增一个“繁樱回流仪”配方。把名称换成其他机器 ID 就能做其他机器的配方。
- `['minecraft:pink_wool']`：产物清单。用 `[ ]` 包起来，多个产物用逗号分开。
- `.recipeGroup('...')`：指定功能槽要放什么（[详细说明](function_slot.md)）
- `.energy(1000)`：完成 **一次** 配方总共消耗的 AE（不是每 tick）
- `.time(40)`：完成一次需要的 tick 数（20 tick = 1 秒）


> 💡 `.recipeGroup()`、`.energy()`、`.time()` 都是 **可以省略** 的。省略时：功能槽 = 空白模块、耗能 = 16000 AE、时间 = 200 tick。

下一步：[配方语法完整说明](syntax.md)
