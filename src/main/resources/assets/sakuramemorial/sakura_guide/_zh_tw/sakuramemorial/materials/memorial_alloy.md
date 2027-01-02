---
navigation:
  title: 繁櫻幻憶合金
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
# 繁櫻幻憶合金

<ItemImage id="sakuramemorial:sakura_memorial_alloy" scale="2" />

模組的 **招牌終極合金**，由三種凝能材料融合而成。

## 怎麼做？
在 [繁櫻匯鑄儀](../machines/sakura_polymerizer.md) 的功能槽放 **空白模塊**，投入：
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_ingot" />
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_crystal" />
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_pearl" />

→ 得到 1 個繁櫻幻憶合金。

### ⚡ 萌新省電技巧：整塊批次合成（8 倍能耗折扣！）
當你需要大量製造繁櫻幻憶合金時，先把三種凝能材料在工作台壓成方塊，再放進 [繁櫻匯鑄儀](../machines/sakura_polymerizer.md)（功能槽同樣放 **空白模塊**）：
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_block" />
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_crystal_block" />
- 4 × <ItemLink id="sakuramemorial:galvanized_sakura_pearl_block" />

→ 一次直接產出 1 個 <ItemLink id="sakuramemorial:sakura_memorial_block" />（等於 **9 個合金**），但總耗電量只有單錠配方的 **8 倍**（32,000 AE，直接省下 1 份電費與 8 次加工時間）！

其他取得方式：
- 繁櫻嬗變儀（<ModuleLink group="sakuramemorial:solidification" />）：250 mB 熔岩 + 1 繁櫻幻憶粉。
- 繁櫻織夢儀（空白模塊）：1 繁櫻錠 + 1,000 單位「繁櫻幻憶」[特殊材料](special_materials.md)。
- 繁櫻幻憶粉放熔爐燒。

> 💡 **反悔了？** 繁櫻解絡儀裝 <ModuleLink group="sakuramemorial:decomposition" />，可以把 1 個合金拆回 4+4+4 個凝能材料。

## 相關物品
| 物品 | 說明 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_memorial_nugget" /> | 9 粒 ⇄ 1 合金 |
| <ItemLink id="sakuramemorial:sakura_memorial_dust" /> | 粉碎合金取得 |
| <ItemLink id="sakuramemorial:sakura_memorial_block" /> | 9 合金 ⇄ 1 塊；也用於合成繁櫻構築儀 |
| <ItemLink id="sakuramemorial:sakura_memorial_riuri" /> | 繁櫻迴流儀（染色）：繁櫻染料 + 繁櫻琉璃 + 4 合金 |
| <ItemLink id="sakuramemorial:sakura_memorial_machine_core" /> | 4 合金 + 4 幻憶琉璃 + 1 繁櫻幻憶處理器 |

<RecipeFor id="sakuramemorial:sakura_memorial_block" />

<RecipeFor id="sakuramemorial:sakura_memorial_machine_core" />

## 幻憶典頁
<ItemImage id="sakuramemorial:memorial_folio" scale="2" />

<ItemLink id="sakuramemorial:memorial_folio" /> 是銘刻歲月記憶的典籍書頁，在 [繁櫻織夢儀](../machines/sakura_dreamweaver.md)（空白模塊）中合成：
- **500 mB 霜華靈液** + **500 歲月殘響** + 4× 書 + 4× <ItemLink id="sakuramemorial:sakura_pearl_dust" /> + 2× <ItemLink id="sakuramemorial:sakura_memorial_alloy" /> → **4× 幻憶典頁**
- **用途**：用於合成 1M～16M 繁櫻幻憶存儲組件，以及 [幻憶秘閣](../multiblocks/mnemosyne_athenaeum.md) 的書架、閱覽台、無線終端、功能單元與分階存儲單元。

## 幻憶靈泉
<ItemImage id="sakuramemorial:liquid_memory_bucket" scale="2" />

<ItemLink id="sakuramemorial:liquid_memory_bucket" /> 是流淌著淺紫金輝的高階靈液，在 [繁櫻織夢儀](../machines/sakura_dreamweaver.md)（空白模塊）中釀造：
- **4,000 mB 霜華靈液** + **1,000 繁櫻幻憶（AE 鍵）** + 2× <ItemLink id="sakuramemorial:sakura_memorial_alloy" /> + 4× <ItemLink id="sakuramemorial:sakura_pearl_dust" /> → **1,000 mB 幻憶靈泉**
- **用途**：用於鍛造高階多方塊功能與存儲單元、組裝 <ItemLink id="sakuramemorial:miracle_processor" />，也可作為 [星界聚能塔](../multiblocks/astral_convergence_spire.md) 的二階 **`×32`** 冷卻液與高階流體燃料。
