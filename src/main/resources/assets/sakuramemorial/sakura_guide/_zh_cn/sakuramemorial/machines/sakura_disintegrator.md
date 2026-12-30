---
navigation:
  title: 繁樱解络仪
  icon: sakuramemorial:sakura_disintegrator
  parent: sakuramemorial/machines/index.md
  position: 15
item_ids:
  - sakuramemorial:sakura_disintegrator
---
# 繁樱解络仪

<ItemImage id="sakuramemorial:sakura_disintegrator" scale="3" />

**粉碎与分解** 的万用机器，支持超多模组的粉碎机配方。

## 一眼看懂
| 项目 | 内容 |
| :--- | :--- |
| 输入／输出 | 16 格 ／ 16 格（每格独立加工） |
| 流体槽 | 1 输入 + 1 输出 |
| 功能槽 | ✅ |
| 自动平均分配 | ✅ 支持 |

## 本模组模块
| 模块 | 用途 |
| :--- | :--- |
| <ModuleLink group="ae2:crushing" /> | AE2 压印器粉碎配方，以及本模组的粉碎配方（锭→粉、粉红色花簇→繁樱染料、烈焰棒→4 烈焰粉、旋风棒→6 风弹、**圆石→沙砾→泥土→沙子**、**花岗岩→红沙**、**沙子→硅**、**燧石→火药**） |
| <ModuleLink group="sakuramemorial:decomposition" /> | 把繁樱幻忆合金拆回凝能材料；把已填充模块拆回匠作站原料（模具除外） |

## 跨模组模块
| 模块 | 需要模组 |
| :--- | :--- |
| <ModuleLink group="mekanism:crushing" />、<ModuleLink group="mekanism:sawing" /> | Mekanism |
| <ModuleLink group="mekmm:recycling" /> | Mekanism: More Machine |
| <ModuleLink group="enderio:sag_milling" /> | Ender IO |
| <ModuleLink group="actuallyadditions:crushing" /> | Actually Additions |
| <ModuleLink group="neoecoprototype:dissociation" /> | ECO Prototype |
| <ModuleLink group="ae2cs:crystal_pulverizer" />、<ModuleLink group="ae2cs:pulse_centrifuge" />、<ModuleLink group="ae2cs:crystal_infuser" /> | AE2 Crystal Science |
| <ModuleLink group="farmersdelight:cutting" /> | Farmer's Delight（砧板，不需要工具） |
| <ModuleLink group="immersiveengineering:crusher" />、<ModuleLink group="immersiveengineering:sawmill" /> | Immersive Engineering |
| <ModuleLink group="industrialforegoing:crusher" /> | Industrial Foregoing |
| <ModuleLink group="mysticalagriculture:reprocessor" /> | Mystical Agriculture |
| <ModuleLink group="oritech:pulverizer" />、<ModuleLink group="oritech:grinder" />、<ModuleLink group="oritech:centrifuge" /> | Oritech |
| <ModuleLink group="nuclearcraft:manufactory" />、<ModuleLink group="nuclearcraft:isotope_separator" />、<ModuleLink group="nuclearcraft:decay_hastener" />、<ModuleLink group="nuclearcraft:rock_crusher" />、<ModuleLink group="nuclearcraft:fuel_reprocessor" />、<ModuleLink group="nuclearcraft:extractor" /> | NuclearCraft |
| <ModuleLink group="occultism:crushing" />、<ModuleLink group="occultism:crystallize" />、<ModuleLink group="occultism:miner" /> | Occultism |
| <ModuleLink group="apotheosis:salvaging" /> | Apotheosis |
| <ModuleLink group="productivebees:gene_extraction" /> | Productive Bees（动态基因拆解，详见下方说明） |

## 蜜蜂基因拆解（<ModuleLink group="productivebees:gene_extraction" />）
由于蜜蜂带有动态基因属性，为避免污染 JEI 配方列表，本模块的拆解配方**不会显示在 JEI 中**。

- **支持输入**：
  - **装有蜜蜂的普通蜜蜂笼**（Bee Cage）
  - **装有蜜蜂的坚固蜜蜂笼**（Sturdy Bee Cage）
  - **任意蜜蜂刷怪蛋**（原版与资源蜜蜂均可）
- **产出规则**：执行时会动态检索该蜜蜂的所有基因属性（种类、生产力、耐力、脾气、作息、天气耐受等），并将**每一条基因全部拆解产出为 100% 纯度**的对应基因物品。
- **容器返还规则**：
  - **坚固蜜蜂笼（Sturdy Bee Cage）**：因坚固蜜蜂笼不会损坏，拆解完成后会**返还一个空的坚固蜜蜂笼**。
  - **普通蜜蜂笼与蜜蜂刷怪蛋**：拆解时正常消耗，不返还容器。

## 合成
<RecipeFor id="sakuramemorial:sakura_disintegrator" />
