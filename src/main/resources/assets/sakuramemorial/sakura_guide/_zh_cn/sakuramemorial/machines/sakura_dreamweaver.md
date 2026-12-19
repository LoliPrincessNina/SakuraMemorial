---
navigation:
  title: 繁樱织梦仪
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/machines/index.md
  position: 19
item_ids:
  - sakuramemorial:sakura_dreamweaver
---
# 繁樱织梦仪

<ItemImage id="sakuramemorial:sakura_dreamweaver" scale="3" />

本模组的 **旗舰机器**。能同时处理物品、流体、Mekanism 化学品，以及各种其他模组的特殊资源（AE 键），专门用来取代那些“需要好几种流体或气体”的复杂机器。

## 一眼看懂
| 项目 | 内容 |
| :--- | :--- |
| 物品 | 16 格输入 ／ 16 格输出 |
| AE 键格 | 4×4 输入 ／ 4×4 输出（每格存放一种流体、化学品或其他 AE 键，同一种不能重复放） |
| 特殊格 | 2 格（见下方） |
| 功能槽 | ✅ |

AE 键格可以用流体容器、Mekanism 储罐直接点击倒入／装出，也能透过六面 IO 与 AE 输出卡自动化。

## 特殊格
| 位置 | 放入 | 效果 |
| :--- | :--- | :--- |
| 进度箭头上方 | Data Energistics **倍增卡** | Data Energistics 配方产出 **2 倍**，耗能 1.5 倍 |
| 进度箭头下方 | AE2LT **闪电坍缩矩阵** | AE2LT 配方中，8 份高压电可以代替 1 份超高压电 |

## 空白模块默认配方
- 1 繁樱锭 + 1,000 [繁樱幻忆](../materials/special_materials.md) → 1 繁樱幻忆合金
- 1 繁樱块 + 8,000 繁樱幻忆 → 1 繁樱幻忆块
- **Forbidden & Arcanus** 精华物品／容器 → **圣辉流光**（辉光 1:1）、**冥渊梦魇**（灵魂 1:10）、**岁月残响**（经验 1:1）、**生机原质**（鲜血 1:1）
- **应用新生魔艺（Ars Énergistique）** 魔源 AE 键 → **创世灵萃**（1:1，安装 `arseng` 时启用）

## 可用模块
| 分类 | 模块 |
| :--- | :--- |
| **Create** | <ModuleLink group="create:compacting" />、<ModuleLink group="create:compacting_heated" />、<ModuleLink group="create:compacting_superheated" />、<ModuleLink group="create:mixing" />、<ModuleLink group="create:mixing_heated" />、<ModuleLink group="create:mixing_superheated" />、<ModuleLink group="create:milling" />、<ModuleLink group="create:crushing" />、<ModuleLink group="create:splashing" />、<ModuleLink group="create:haunting" />、<ModuleLink group="create:sandpaper_polishing" />、<ModuleLink group="create:mechanical_crafting" />、<ModuleLink group="create:sequenced_assembly" /> |
| **Mekanism** | <ModuleLink group="mekanism:chemical_infusing" />、<ModuleLink group="mekanism:separating" />、<ModuleLink group="mekanism:pigment_mixing" />、<ModuleLink group="mekanism:evaporating" />、<ModuleLink group="mekanism:sps" />、<ModuleLink group="mekanism_extras:naquadah_reactor" /> |
| **AE2 附属** | <ModuleLink group="extendedae:crystal_assembler" />、<ModuleLink group="extendedae_plus:crystal_assembler_plus" />、<ModuleLink group="advanced_ae:reaction" />、<ModuleLink group="neoecoae:integrated_working_station" />、<ModuleLink group="neoecoae:large_integrated_working_station" />、<ModuleLink group="ae2lt:lightning_simulation" />、<ModuleLink group="ae2lt:lightning_assembly" />、<ModuleLink group="ae2lt:overload_processing" />、<ModuleLink group="appgen:synthesizing" />、<ModuleLink group="data_energistics:data_reassembler" />、<ModuleLink group="data_energistics:data_integrated_charger" />、<ModuleLink group="ae2_gvt:gravity_factory" /> |
| **Ender IO** | <ModuleLink group="enderio:slicing" />（不需要斧头／剪刀）、<ModuleLink group="enderio:soul_binding" />（经验以 AE 能量代替） |
| **Immersive Engineering** | <ModuleLink group="immersiveengineering:arc_furnace" />、<ModuleLink group="immersiveengineering:mixer" />、<ModuleLink group="immersiveengineering:refinery" />、<ModuleLink group="immersiveengineering:blueprint" /> |
| **Industrial Foregoing** | <ModuleLink group="industrialforegoing:dissolution_chamber" />、<ModuleLink group="industrialforegoingextra:arcane_dragon_egg_forging" /> |
| **Mystical Agriculture** | <ModuleLink group="mysticalagriculture:enchanter" /> |
| **多流体机器** | <ModuleLink group="oritech:refinery" />、<ModuleLink group="pneumaticcraft:refinery" />、<ModuleLink group="pneumaticcraft:fluid_mixer" />、<ModuleLink group="bigreactors:fluidizerfluidmixing" /> |
| **NuclearCraft** | <ModuleLink group="nuclearcraft:chemical_reactor" />、<ModuleLink group="nuclearcraft:centrifuge" />、<ModuleLink group="nuclearcraft:electrolyzer" />、<ModuleLink group="nuclearcraft:leacher" />、<ModuleLink group="nuclearcraft:fusion_reactor" />、<ModuleLink group="nuclearcraft:heat_exchanger" /> |
| **Forbidden & Arcanus** | <ModuleLink group="forbidden_arcanus:hephaestus_forge_tier_1" /> ～ <ModuleLink group="forbidden_arcanus:hephaestus_forge_tier_5" />（消耗圣辉流光／冥渊梦魇／岁月残响／生机原质） |
| **Ars Nouveau** | <ModuleLink group="ars_nouveau:imbuement" />、<ModuleLink group="ars_nouveau:enchanting_apparatus" />（以创世灵萃 1:1 消耗魔源） |
| **Apotheosis** | <ModuleLink group="apotheosis:infusion" />（附魔灌注；消耗 `#c:experience` 经验流体或岁月残响） |

> 💡 Create 的加热等级 **不能降级**：加热模块只做加热配方、超级加热模块只做超级加热配方。
> 💡 ECO 大型综合工作站模块 **向下相容** 一般综合工作站的配方。
> 💡 MEKE **硅岩反应堆模块** 消耗水与硅岩铀燃料（或富集硅岩燃料＋富集铀燃料）；安装 `mekanismgenerators` 时产出含钋蒸汽，未安装时改为直接产出蒸汽与钋。

## 合成
<RecipeFor id="sakuramemorial:sakura_dreamweaver" />
