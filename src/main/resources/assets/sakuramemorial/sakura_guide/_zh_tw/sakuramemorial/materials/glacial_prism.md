---
navigation:
  title: 霜華靈髓與霜華靈液
  icon: sakuramemorial:glacial_prism
  parent: sakuramemorial/materials/index.md
  position: 3
item_ids:
  - sakuramemorial:glacial_prism
  - sakuramemorial:glacial_dust
  - sakuramemorial:glacial_prism_block
  - sakuramemorial:glacial_aether_bucket
---
# 霜華靈髓與霜華靈液

<ItemImage id="sakuramemorial:glacial_prism" scale="2" />
<ItemImage id="sakuramemorial:glacial_dust" scale="2" />
<ItemImage id="sakuramemorial:glacial_prism_block" scale="2" />
<ItemImage id="sakuramemorial:glacial_aether_bucket" scale="2" />

## 霜華靈髓
<ItemLink id="sakuramemorial:glacial_prism" /> 是凝聚極寒霜華的冰晶核心，既是組裝 <ItemLink id="sakuramemorial:sakura_memorial_processor" /> 的核心材料，也能熔化為高效發電機冷卻液。

**取得方式**：在 [繁櫻匯鑄儀](../machines/sakura_polymerizer.md) 中裝入 <ItemLink id="sakuramemorial:blank_module" />：
- 1× 藍冰 + 8× 雪塊 + 2× 海晶燈 + 8× 紅石粉（`#c:dusts/redstone`）→ **1× 霜華靈髓**

## 霜華靈髓粉
<ItemLink id="sakuramemorial:glacial_dust" /> 是 <ItemLink id="sakuramemorial:glacial_prism" /> 經粉碎後得到的細碎冰晶粉末（帶有 `#c:dusts`、`#c:dusts/glacial` 與 `#c:dusts/glacial_prism` 標籤）。

- **粉碎取得**：在 [繁櫻解絡儀](../machines/sakura_disintegrator.md) 中裝入 <ModuleLink group="ae2:crushing" />（或使用通用機械粉碎機）粉碎 1× 霜華靈髓 → **1× 霜華靈髓粉**。
- **重凝還原**：在 [繁櫻嬗變儀](../machines/sakura_phasor.md) 中裝入 <ModuleLink group="sakuramemorial:solidification" />，消耗 1× 霜華靈髓粉 + **250 mB 水**（或使用通用機械富集倉）→ **1× 霜華靈髓**。
- **熔化冷卻液**：與霜華靈髓相同，1× 霜華靈髓粉同樣可不可逆地熔化為 **1,000 mB** 霜華靈液。

## 霜華靈髓塊
<ItemLink id="sakuramemorial:glacial_prism_block" /> 為 9 合一壓縮與照明方塊（9× 霜華靈髓 ↔ 1× 霜華靈髓塊），擁有 **15 級發光亮度**。

<RecipeFor id="sakuramemorial:glacial_prism_block" />

## 霜華靈液
在 [繁櫻嬗變儀](../machines/sakura_phasor.md) 裝入 <ModuleLink group="sakuramemorial:melting" /> 可將霜華靈髓熔化為 **霜華靈液**（<ItemLink id="sakuramemorial:glacial_aether_bucket" />）：
- 1× 霜華靈髓 或 1× 霜華靈髓粉 → **1,000 mB** 霜華靈液
- 1× 霜華靈髓塊 → **9,000 mB** 霜華靈液

> ⚠️ **不可逆轉化**：熔化為霜華靈液後**無法**再凝固回霜華靈髓或霜華靈髓塊！

### 特殊效果與用途
- **細雪級冷凍特性**：實體站在霜華靈液中時，會像陷入**原版細雪（Powder Snow）**一樣持續累積冰凍值，並受到減速、冰霜視野與凍傷效果。
- **發電機 16 倍增效冷卻液**：將霜華靈液導入 [繁櫻聚能儀](../machines/sakura_generator.md) 的**冷卻液槽**中，可使發電機的工作效率提升至 **16 倍**（使用水作為冷卻液時為 **1.5 倍**）。
