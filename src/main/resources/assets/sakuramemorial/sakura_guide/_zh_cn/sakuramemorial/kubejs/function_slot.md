---
navigation:
  title: 功能槽与 recipeGroup
  icon: sakuramemorial:blank_module
  parent: sakuramemorial/kubejs/index.md
  position: 3
---
# 功能槽与 recipeGroup

`.recipeGroup()` 决定“**玩家必须在功能槽放什么，这个配方才会被执行**”。这是最重要、也最容易写错的地方，请仔细阅读！

## recipeGroup 可以填四种东西
| 填入 | 功能槽要放 | 例子 |
| :--- | :--- | :--- |
| ① **省略** 或 `sakuramemorial:blank_module` | 空白模块 | 不写 `.recipeGroup()` |
| ② **配方组 ID** | 写着这个配方组的“已填充模块” | `'minecraft:smelting'`、 `'sakuramemorial:dyeing'` |
| ③ **流体 ID** | **任何** 装着这种流体的容器（水桶、储罐……） | `'minecraft:water'` |
| ④ **物品 ID** | 那个物品本身 | `'ae2:silicon_press'`（压印模板） |

（安装 Mekanism 时，也可以填 **化学品 ID**，功能槽放装着该化学品的储罐。）

## ⚠️ 黄金守则：配方组必须“属于”那台机器
每个内建配方组都 **只属于特定机器**。例如 `minecraft:smelting` 只属于 **繁樱锻冶仪**。

```js
// ❌ 错误：熔炉模块放不进繁樱回流仪，这个配方永远不会执行！
event.recipes.sakuramemorial.sakura_refluentor(['minecraft:glass'], ['minecraft:sand'])
  .recipeGroup('minecraft:smelting')
// ✅ 正确：熔炉模块属于繁樱锻冶仪
event.recipes.sakuramemorial.sakura_calciner(['minecraft:glass'], ['minecraft:sand'])
  .recipeGroup('minecraft:smelting')
```

怎么知道某个配方组属于哪台机器？
- 查看本指南各机器页面的“可用模块”表格；
- 游戏中把鼠标移到模块上，提示会显示它属于哪台机器、配方组 ID 是什么（绿色文字）。

另外，需要其他模组的配方组（例如 `mekanism:crushing`）在该模组 **没安装** 时，模块放不进机器。

## 自定义配方组（自己取名字！）
如果你填了一个 **模组没有内建的 ID**（例如 `'kubejs:super_smelting'`），本模组会自动把它登记成“这台机器专属的新配方组”。玩家只要拿到写着这个配方组的模块，就能放进那台机器使用。

详细做法请看 [自定义模块](custom_modules.md)。

## 常用配方组速查
| 机器 | 常用配方组 |
| :--- | :--- |
| 繁樱锻冶仪 | `minecraft:smelting`、 `minecraft:blasting`、 `minecraft:smoking`、 `minecraft:campfire_cooking` |
| 繁樱回流仪 | `sakuramemorial:dyeing`、 `sakuramemorial:enlightening`、 `ae2:charger` |
| 繁樱解络仪 | `ae2:crushing`、 `sakuramemorial:decomposition` |
| 繁樱嬗变仪 | `sakuramemorial:melting`、 `sakuramemorial:solidification`、 `sakuramemorial:ingot_mold` 等模具 |
| 繁樱模造仪 | `sakuramemorial:plate_mold`、 `sakuramemorial:gear_mold`、 `sakuramemorial:coin_mold` 等模具，或压印模板物品 ID |
| 繁樱汇铸仪 | `ae2:processor`、 `enderio:alloying_2x`、 `enderio:alloying_3x` |
| 繁樱培育仪 | `sakuramemorial:crystal`、 `sakuramemorial:planting` |
| 繁樱坍缩仪 | `ae2:matter_ball`、 `ae2:singularity` |
| 繁樱织梦仪 | `create:mixing`、 `create:mixing_heated`、 `create:compacting` … |
| 繁樱构筑仪 | `draconicevolution:fusion_basic` … `extendedcrafting:basic_table` … |

完整列表请参考 [机器图鉴](../machines/index.md) 中各机器页面。

## 没有功能槽的机器
繁樱匠作站、真空站、灌装站、混合仪、汐影仪、共鸣仪 **没有功能槽**，写了 `.recipeGroup()` 也会被忽略。
