---
navigation:
  title: 繁樱共鸣仪
  icon: sakuramemorial:sakura_harmonizer
  parent: sakuramemorial/machines/index.md
  position: 8
item_ids:
  - sakuramemorial:sakura_harmonizer
---
# 繁樱共鸣仪

<ItemImage id="sakuramemorial:sakura_harmonizer" scale="3" />

装了很多模组后，你可能会有 5 种不同的“铜锭”……繁樱共鸣仪可以把它们 **统一成你喜欢的那一种**（俗称“矿物词典转换”）。

## 一眼看懂
| 项目 | 内容 |
| :--- | :--- |
| 输入／输出 | 16 格 ／ 16 格 |
| 功能槽 | 无 |
| 耗能 | 每个物品 100 AE、20 tick |
| 自动平均分配 | ✅ 支持 |

## 怎么用？
1. 打开左侧的 **白名单**，放入你想要的“目标物品”（例如 Mekanism 的铜锭）。
2. 把其他模组的同种物品放进输入格。
3. 机器会把它们 **1 换 1** 变成白名单中的目标物品。

## 判断规则
两个物品必须拥有 **相同的“材料标签”** 才会转换，例如 `#c:ingots/copper`、`#c:dusts/iron`、`#c:raw_materials/tin`、`#c:plates/steel`。

- 支持的类别：锭、粒、粉（含小撮／细粉／脏粉）、矿石、粗矿、粗矿块、存储方块、宝石、板、齿轮、棒、线、片、水晶、碎片、矿簇、碾碎矿、颗粒、螺栓、螺丝、环、弹簧等。
- 为了防止作弊，像 `#c:ingots`（所有锭）这种 **太广泛的标签不算数**。
- **受损** 或 **有附魔** 的物品不会被转换。
- 已经是目标物品的东西会被跳过。

## 合成
<RecipeFor id="sakuramemorial:sakura_harmonizer" />
