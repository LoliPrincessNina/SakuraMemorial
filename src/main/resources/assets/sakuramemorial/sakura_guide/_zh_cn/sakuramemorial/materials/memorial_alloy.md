---
navigation:
  title: 繁樱幻忆合金
  icon: sakuramemorial:sakura_memorial_alloy
  parent: sakuramemorial/materials/index.md
  position: 5
item_ids:
  - sakuramemorial:sakura_memorial_alloy
  - sakuramemorial:sakura_memorial_nugget
  - sakuramemorial:sakura_memorial_dust
  - sakuramemorial:sakura_memorial_block
  - sakuramemorial:sakura_memorial_riuri
  - sakuramemorial:sakura_memorial_machine_core
  - sakuramemorial:memorial_folio
  - sakuramemorial:liquid_memory_bucket
---
# 繁樱幻忆合金

<ItemImage id="sakuramemorial:sakura_memorial_alloy" scale="2" />

模组的 **招牌终极合金**，由三种凝能材料融合而成。

## 怎么做？
在 [繁樱汇铸仪](../machines/sakura_polymerizer.md) 的功能槽放 **空白模块**，投入：
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_ingot" />
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_crystal" />
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_pearl" />

→ 得到 1 个繁樱幻忆合金。

### ⚡ 萌新省电技巧：整块批量合成（8 倍能耗折扣！）
当你需要大量制造繁樱幻忆合金时，先把三种凝能材料在工作台压成方块，再放进 [繁樱汇铸仪](../machines/sakura_polymerizer.md)（功能槽同样放 **空白模块**）：
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_block" />
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_crystal_block" />
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_pearl_block" />

→ 一次直接产出 1 个 <ItemLink id="sakuramemorial:sakura_memorial_block" />（等于 **9 个合金**），但总耗电量只有单锭配方的 **8 倍**（32,000 AE，直接白赚 1 份电费、还省下 8 次加工时间）！

其他取得方式：
- 繁樱嬗变仪（<ModuleLink group="sakuramemorial:solidification" />）：250 mB 熔岩 + 1 繁樱幻忆粉。
- 繁樱织梦仪（空白模块）：1 繁樱锭 + 1,000 单位“繁樱幻忆”[特殊材料](special_materials.md)。
- 繁樱幻忆粉放熔炉烧。

> 💡 **反悔了？** 繁樱解络仪装 <ModuleLink group="sakuramemorial:decomposition" />，可以把 1 个合金拆回 4+4+4 个凝能材料。

## 相关物品
| 物品 | 说明 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_memorial_nugget" /> | 9 粒 ⇄ 1 合金 |
| <ItemLink id="sakuramemorial:sakura_memorial_dust" /> | 粉碎合金取得 |
| <ItemLink id="sakuramemorial:sakura_memorial_block" /> | 9 合金 ⇄ 1 块；也用于合成繁樱构筑仪 |
| <ItemLink id="sakuramemorial:sakura_memorial_riuri" /> | 繁樱回流仪（染色）：繁樱染料 + 繁樱琉璃 + 4 合金 |
| <ItemLink id="sakuramemorial:sakura_memorial_machine_core" /> | 4 合金 + 4 幻忆琉璃 + 1 繁樱幻忆处理器 |

<RecipeFor id="sakuramemorial:sakura_memorial_block" />

<RecipeFor id="sakuramemorial:sakura_memorial_machine_core" />

## 幻忆典页
<ItemImage id="sakuramemorial:memorial_folio" scale="2" />

<ItemLink id="sakuramemorial:memorial_folio" /> 是铭刻岁月记忆的典籍残页，在 [繁樱织梦仪](../machines/sakura_dreamweaver.md)（空白模块）中合成：
- **500 mB 霜华灵液** + **500 岁月残响** + 4× 书 + 4× <ItemLink id="sakuramemorial:sakura_pearl_dust" /> + 2× <ItemLink id="sakuramemorial:sakura_memorial_alloy" /> → **4× 幻忆典页**
- **用途**：用于合成 1M～16M 繁樱幻忆存储组件，以及 [幻忆秘阁](../multiblocks/mnemosyne_athenaeum.md) 的书架、阅览台、无线终端、功能单元与分阶存储单元。

## 幻忆灵泉
<ItemImage id="sakuramemorial:liquid_memory_bucket" scale="2" />

<ItemLink id="sakuramemorial:liquid_memory_bucket" /> 是流淌着浅紫金辉的高阶灵液，在 [繁樱织梦仪](../machines/sakura_dreamweaver.md)（空白模块）中酿造：
- **4,000 mB 霜华灵液** + **1,000 繁樱幻忆（AE 键）** + 2× <ItemLink id="sakuramemorial:sakura_memorial_alloy" /> + 4× <ItemLink id="sakuramemorial:sakura_pearl_dust" /> → **1,000 mB 幻忆灵泉**
- **用途**：用于锻造高阶多方块功能与存储单元、组装 <ItemLink id="sakuramemorial:miracle_processor" />，也可作为 [星界聚能塔](../multiblocks/astral_convergence_spire.md) 的二阶 **`×32`** 冷却液与高阶流体燃料。
