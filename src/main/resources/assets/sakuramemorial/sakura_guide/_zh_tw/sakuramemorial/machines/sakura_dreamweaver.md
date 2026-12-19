---
navigation:
  title: 繁櫻織夢儀
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/machines/index.md
  position: 19
item_ids:
  - sakuramemorial:sakura_dreamweaver
---
# 繁櫻織夢儀

<ItemImage id="sakuramemorial:sakura_dreamweaver" scale="3" />

本模組的 **旗艦機器**。能同時處理物品、流體、Mekanism 化學品，以及各種其他模組的特殊資源（AE 鍵），專門用來取代那些「需要好幾種流體或氣體」的複雜機器。

## 一眼看懂
| 項目 | 內容 |
| :--- | :--- |
| 物品 | 16 格輸入 ／ 16 格輸出 |
| AE 鍵格 | 4×4 輸入 ／ 4×4 輸出（每格存放一種流體、化學品或其他 AE 鍵，同一種不能重複放） |
| 特殊格 | 2 格（見下方） |
| 功能槽 | ✅ |

AE 鍵格可以用流體容器、Mekanism 儲罐直接點擊倒入／裝出，也能透過六面 IO 與 AE 輸出卡自動化。

## 特殊格
| 位置 | 放入 | 效果 |
| :--- | :--- | :--- |
| 進度箭頭上方 | Data Energistics **倍增卡** | Data Energistics 配方產出 **2 倍**，耗能 1.5 倍 |
| 進度箭頭下方 | AE2LT **閃電坍縮矩陣** | AE2LT 配方中，8 份高壓電可以代替 1 份超高壓電 |

## 空白模塊預設配方
- 1 繁櫻錠 + 1,000 [繁櫻幻憶](../materials/special_materials.md) → 1 繁櫻幻憶合金
- 1 繁櫻塊 + 8,000 繁櫻幻憶 → 1 繁櫻幻憶塊
- **Forbidden & Arcanus** 精華物品／容器 → **聖輝流光**（輝光 1:1）、**冥淵夢魘**（靈魂 1:10）、**歲月殘響**（經驗 1:1）、**生機原質**（鮮血 1:1）
- **應用新生魔藝（Ars Énergistique）** 魔源 AE 鍵 → **創世靈萃**（1:1，安裝 `arseng` 時啟用）

## 可用模塊
| 分類 | 模塊 |
| :--- | :--- |
| **Create** | <ModuleLink group="create:compacting" />、<ModuleLink group="create:compacting_heated" />、<ModuleLink group="create:compacting_superheated" />、<ModuleLink group="create:mixing" />、<ModuleLink group="create:mixing_heated" />、<ModuleLink group="create:mixing_superheated" />、<ModuleLink group="create:milling" />、<ModuleLink group="create:crushing" />、<ModuleLink group="create:splashing" />、<ModuleLink group="create:haunting" />、<ModuleLink group="create:sandpaper_polishing" />、<ModuleLink group="create:mechanical_crafting" />、<ModuleLink group="create:sequenced_assembly" /> |
| **Mekanism** | <ModuleLink group="mekanism:chemical_infusing" />、<ModuleLink group="mekanism:separating" />、<ModuleLink group="mekanism:pigment_mixing" />、<ModuleLink group="mekanism:evaporating" />、<ModuleLink group="mekanism:sps" />、<ModuleLink group="mekanism_extras:naquadah_reactor" /> |
| **AE2 附屬** | <ModuleLink group="extendedae:crystal_assembler" />、<ModuleLink group="extendedae_plus:crystal_assembler_plus" />、<ModuleLink group="advanced_ae:reaction" />、<ModuleLink group="neoecoae:integrated_working_station" />、<ModuleLink group="neoecoae:large_integrated_working_station" />、<ModuleLink group="ae2lt:lightning_simulation" />、<ModuleLink group="ae2lt:lightning_assembly" />、<ModuleLink group="ae2lt:overload_processing" />、<ModuleLink group="appgen:synthesizing" />、<ModuleLink group="data_energistics:data_reassembler" />、<ModuleLink group="data_energistics:data_integrated_charger" />、<ModuleLink group="ae2_gvt:gravity_factory" /> |
| **Ender IO** | <ModuleLink group="enderio:slicing" />（不需要斧頭／剪刀）、<ModuleLink group="enderio:soul_binding" />（經驗以 AE 能量代替） |
| **Immersive Engineering** | <ModuleLink group="immersiveengineering:arc_furnace" />、<ModuleLink group="immersiveengineering:mixer" />、<ModuleLink group="immersiveengineering:refinery" />、<ModuleLink group="immersiveengineering:blueprint" /> |
| **Industrial Foregoing** | <ModuleLink group="industrialforegoing:dissolution_chamber" />、<ModuleLink group="industrialforegoingextra:arcane_dragon_egg_forging" /> |
| **Mystical Agriculture** | <ModuleLink group="mysticalagriculture:enchanter" /> |
| **多流體機器** | <ModuleLink group="oritech:refinery" />、<ModuleLink group="pneumaticcraft:refinery" />、<ModuleLink group="pneumaticcraft:fluid_mixer" />、<ModuleLink group="bigreactors:fluidizerfluidmixing" /> |
| **NuclearCraft** | <ModuleLink group="nuclearcraft:chemical_reactor" />、<ModuleLink group="nuclearcraft:centrifuge" />、<ModuleLink group="nuclearcraft:electrolyzer" />、<ModuleLink group="nuclearcraft:leacher" />、<ModuleLink group="nuclearcraft:fusion_reactor" />、<ModuleLink group="nuclearcraft:heat_exchanger" /> |
| **Forbidden & Arcanus** | <ModuleLink group="forbidden_arcanus:hephaestus_forge_tier_1" /> ～ <ModuleLink group="forbidden_arcanus:hephaestus_forge_tier_5" />（消耗聖輝流光／冥淵夢魘／歲月殘響／生機原質） |
| **Ars Nouveau** | <ModuleLink group="ars_nouveau:imbuement" />、<ModuleLink group="ars_nouveau:enchanting_apparatus" />（以創世靈萃 1:1 消耗魔源） |
| **Apotheosis** | <ModuleLink group="apotheosis:infusion" />（附魔灌注；消耗 `#c:experience` 經驗流體或歲月殘響） |

> 💡 Create 的加熱等級 **不能降級**：加熱模塊只做加熱配方、超級加熱模塊只做超級加熱配方。
> 💡 ECO 大型綜合工作站模塊 **向下相容** 一般綜合工作站的配方。
> 💡 MEKE **矽岩反應爐模塊** 消耗水與矽岩鈾燃料（或富集矽岩燃料＋富集鈾燃料）；安裝 `mekanismgenerators` 時產出含釙蒸汽，未安裝時改為直接產出蒸汽與釙。

## 合成
<RecipeFor id="sakuramemorial:sakura_dreamweaver" />
