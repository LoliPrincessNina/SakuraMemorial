---
navigation:
  title: 電路、處理器與壓印模板
  icon: sakuramemorial:sakura_memorial_processor
  parent: sakuramemorial/materials/index.md
  position: 6
item_ids:
  - sakuramemorial:enlightened_astral_press
  - sakuramemorial:sakura_memorial_press
  - sakuramemorial:cosmilite_press
  - sakuramemorial:printed_enlightened_astral_circuit
  - sakuramemorial:printed_sakura_memorial_circuit
  - sakuramemorial:sakura_memorial_processor
  - sakuramemorial:miracle_wafer
  - sakuramemorial:miracle_processor
---
# 電路、處理器與壓印模板

<ItemImage id="sakuramemorial:sakura_memorial_processor" scale="2" />

<ItemLink id="sakuramemorial:sakura_memorial_processor" /> 是高階機器、升級卡與能源元件的核心零件。做法和 AE2 的處理器完全一樣：**壓印模板 → 印刷電路 → 組裝處理器**。

## 1. 取得壓印模板
| 模板 | 取得方式 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_memorial_press" /> | 挖 AE2 隕石裡的 **神秘方塊** 會額外掉落；或用合成（需要繁櫻幻憶合金與 AE2 三種處理器模板） |
| <ItemLink id="sakuramemorial:enlightened_astral_press" /> | 挖神秘方塊額外掉落；或用合成（需要輝光星宇錠、矽壓印模板、繁櫻水晶塊） |
| <ItemLink id="sakuramemorial:cosmilite_press" /> | 合成。**萬用模板**，可以代替任何 AE2 或本模組的壓印模板！ |

> 💡 壓印模板可以在 AE2 壓印器（或繁櫻模造儀）用 **鐵塊** 複製。

<RecipeFor id="sakuramemorial:sakura_memorial_press" />

<RecipeFor id="sakuramemorial:enlightened_astral_press" />

<RecipeFor id="sakuramemorial:cosmilite_press" />

## 2. 壓印電路
在 **AE2 壓印器** 或 [繁櫻模造儀](../machines/sakura_synthesizer.md)（功能槽直接放壓印模板）：
- 繁櫻幻憶壓印模板 + 繁櫻幻憶合金 → <ItemLink id="sakuramemorial:printed_sakura_memorial_circuit" />
- 輝光星宇壓印模板 + 輝光星宇錠 → <ItemLink id="sakuramemorial:printed_enlightened_astral_circuit" />

## 3. 組裝處理器
在 **AE2 壓印器**，或 [繁櫻匯鑄儀](../machines/sakura_polymerizer.md) + <ModuleLink group="ae2:processor" />：
- 印刷繁櫻幻憶電路 + <ItemLink id="sakuramemorial:glacial_prism" /> + 印刷輝光星宇電路 → **繁櫻幻憶處理器**

## 4. 奇蹟晶圓與奇蹟處理器（T5 終局電路）
<Row gap="6">
  <ItemImage id="sakuramemorial:miracle_wafer" scale="2" />
  <ItemImage id="sakuramemorial:miracle_processor" scale="2" />
</Row>

在 [繁櫻織夢儀](../machines/sakura_dreamweaver.md) 中放入 **空白模塊** 合成：
- **<ItemLink id="sakuramemorial:miracle_wafer" /> ×2**：`500 mB` 永凍星霜 + `2×` <ItemLink id="sakuramemorial:miracle_matter" /> + `2×` 印刷繁櫻幻憶電路 + `2×` 印刷輝光星宇電路。
- **<ItemLink id="sakuramemorial:miracle_processor" /> ×2**：`500 mB` <ItemLink id="sakuramemorial:liquid_memory_bucket" /> + `500` 聖輝流光 + `1×` 奇蹟晶圓 + `2×` 繁櫻幻憶處理器 + `2×` <ItemLink id="sakuramemorial:stardust_shard" />。

用於製造奇蹟階升級卡與能量單元、64M／256M 存儲組件，以及各大終局多方塊核心與高階功能單元。
