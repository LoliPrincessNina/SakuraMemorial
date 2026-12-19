---
navigation:
  title: 疑难排解
  icon: minecraft:spyglass
  parent: sakuramemorial/kubejs/index.md
  position: 9
---
# 疑难排解

## 配方在 JEI 里看不到
| 可能原因 | 解决方法 |
| :--- | :--- |
| 脚本放错文件夹 | 配方脚本必须在 `kubejs/server_scripts/` |
| 没有重新加载 | 输入 `/reload` 或重新进入世界 |
| 语法错误 | 查看聊天栏红字，或 `logs/kubejs/server.log` |
| 物品 ID 打错 | 在游戏中按 **F3 + H** 打开进阶提示，鼠标移到物品上就能看到正确 ID |
| 使用了 `machine_processing(...)` | 请改用 `event.recipes.sakuramemorial.<机器ID>(...)`，见 [语法说明](syntax.md) |

## JEI 看得到，但机器不做
| 可能原因 | 解决方法 |
| :--- | :--- |
| 功能槽放错东西 | 检查 `.recipeGroup()` 是否和功能槽里的模块一致 |
| 配方组不属于这台机器 | 例如在回流仪用 `minecraft:smelting`。见 [功能槽与 recipeGroup](function_slot.md) |
| 需要的模组没安装 | 例如 `mekanism:crushing` 需要 Mekanism |
| 在没有催化剂格的机器写了 `.catalyst()` | 删掉 `.catalyst()`（只有培育仪、汐影仪能用） |
| 在没有流体槽的机器写了流体 | 参考 [各机器支持表](machines.md) |
| 原料太多放不下 | 总数超过“格数 × 每格上限”时，玩家需要容量卡 |
| 被其他配方抢先 | 同样原料有多个配方时，可请玩家用 **白名单** 指定产物 |
| 白名单开著 | 白名单启用时，只会做白名单中的产物 |

## 常见语法错误
```js
// ❌ 忘记用数组包住
sm.sakura_calciner('minecraft:iron_ingot', 'minecraft:raw_iron')
// ✅
sm.sakura_calciner(['minecraft:iron_ingot'], ['minecraft:raw_iron'])

// ❌ 数量写法错误
'2 minecraft:iron_ingot'
'minecraft:iron_ingot x2'
// ✅
'2x minecraft:iron_ingot'

// ❌ 流体忘了写数量单位 x
.fluidInput('1000 minecraft:water')
// ✅
.fluidInput('1000x minecraft:water')

// ❌ 产物使用标签
sm.sakura_disintegrator(['#c:dusts/iron'], ['minecraft:raw_iron'])
// ✅ 产物必须是具体物品
sm.sakura_disintegrator(['2x mekanism:dust_iron'], ['minecraft:raw_iron'])

// ❌ 方法名称用了底线
.recipe_group('minecraft:smelting')
// ✅ 使用驼峰式（第二个单字开头大写）
.recipeGroup('minecraft:smelting')
```

## 还是不行？
1. 先写一个 **最简单** 的配方（例如 [第一个配方](first_recipe.md) 的例子）确认环境正常。
2. 一次只加一点点，每加一个配方就 `/reload` 测试一次。
3. 用 [JSON 写法](json_datapack.md) 的 `event.custom()` 交叉测试，排除语法问题。
