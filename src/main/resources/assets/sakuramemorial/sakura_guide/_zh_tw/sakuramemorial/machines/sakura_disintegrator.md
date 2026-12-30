---
navigation:
  title: 繁櫻解絡儀
  icon: sakuramemorial:sakura_disintegrator
  parent: sakuramemorial/machines/index.md
  position: 15
item_ids:
  - sakuramemorial:sakura_disintegrator
---
# 繁櫻解絡儀

<ItemImage id="sakuramemorial:sakura_disintegrator" scale="3" />

**粉碎與分解** 的萬用機器，支援超多模組的粉碎機配方。

## 一眼看懂
| 項目 | 內容 |
| :--- | :--- |
| 輸入／輸出 | 16 格 ／ 16 格（每格獨立加工） |
| 流體槽 | 1 輸入 + 1 輸出 |
| 功能槽 | ✅ |
| 自動平均分配 | ✅ 支援 |

## 本模組模塊
| 模塊 | 用途 |
| :--- | :--- |
| <ModuleLink group="ae2:crushing" /> | AE2 壓印器粉碎配方，以及本模組的粉碎配方（錠→粉、粉紅色花瓣→繁櫻染料、烈焰棒→4 烈焰粉、旋風棒→6 風彈、**圓石→礫石→泥土→沙子**、**花崗岩→紅沙**、**沙子→矽**、**燧石→火藥**） |
| <ModuleLink group="sakuramemorial:decomposition" /> | 把繁櫻幻憶合金拆回凝能材料；把已填充模塊拆回匠作站原料（模具除外） |

## 跨模組模塊
| 模塊 | 需要模組 |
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
| <ModuleLink group="productivebees:gene_extraction" /> | Productive Bees（動態基因拆解，詳見下方說明） |

## 蜜蜂基因拆解（<ModuleLink group="productivebees:gene_extraction" />）
由於蜜蜂帶有動態基因屬性，為避免污染 JEI 配方列表，本模塊的拆解配方**不會顯示在 JEI 中**。

- **支援輸入**：
  - **裝有蜜蜂的普通蜜蜂籠**（Bee Cage）
  - **裝有蜜蜂的堅固蜜蜂籠**（Sturdy Bee Cage）
  - **任意蜜蜂刷怪蛋**（原版與資源蜜蜂皆可）
- **產出規則**：執行時會動態檢索該蜜蜂的所有基因屬性（種類、生產力、耐力、脾氣、作息、天氣耐受等），並將**每一條基因全部拆解產出為 100% 純度**的對應基因物品。
- **容器返還規則**：
  - **堅固蜜蜂籠（Sturdy Bee Cage）**：因堅固蜜蜂籠不會損壞，拆解完成後會**返還一個空的堅固蜜蜂籠**。
  - **普通蜜蜂籠與蜜蜂刷怪蛋**：拆解時正常消耗，不返還容器。

## 合成
<RecipeFor id="sakuramemorial:sakura_disintegrator" />
