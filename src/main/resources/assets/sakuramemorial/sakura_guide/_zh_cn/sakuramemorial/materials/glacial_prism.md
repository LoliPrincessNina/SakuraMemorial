---
navigation:
  title: 霜华灵髓与霜华灵液
  icon: sakuramemorial:glacial_prism
  parent: sakuramemorial/materials/index.md
  position: 3
item_ids:
  - sakuramemorial:glacial_prism
  - sakuramemorial:glacial_dust
  - sakuramemorial:glacial_prism_block
  - sakuramemorial:glacial_aether_bucket
---
# 霜华灵髓与霜华灵液

<ItemImage id="sakuramemorial:glacial_prism" scale="2" />
<ItemImage id="sakuramemorial:glacial_dust" scale="2" />
<ItemImage id="sakuramemorial:glacial_prism_block" scale="2" />
<ItemImage id="sakuramemorial:glacial_aether_bucket" scale="2" />

## 霜华灵髓
<ItemLink id="sakuramemorial:glacial_prism" /> 是凝聚极寒霜华的冰晶核心，既是合成 <ItemLink id="sakuramemorial:sakura_memorial_processor" /> 的核心中枢材料，也能熔化为高效发电机冷却液。

**获取方式**：在 [繁樱汇铸仪](../machines/sakura_polymerizer.md) 中装入 <ItemLink id="sakuramemorial:blank_module" />：
- 1× 蓝冰 + 8× 雪块 + 2× 海晶灯 + 8× 红石粉（`#c:dusts/redstone`）→ **1× 霜华灵髓**

## 霜华灵髓粉
<ItemLink id="sakuramemorial:glacial_dust" /> 是 <ItemLink id="sakuramemorial:glacial_prism" /> 经粉碎后得到的细碎冰晶粉末（带有 `#c:dusts`、`#c:dusts/glacial` 与 `#c:dusts/glacial_prism` 标签）。

- **粉碎获取**：在 [繁樱解络仪](../machines/sakura_disintegrator.md) 中装入 <ModuleLink group="ae2:crushing" />（或使用通用机械粉碎机）粉碎 1× 霜华灵髓 → **1× 霜华灵髓粉**。
- **重凝还原**：在 [繁樱嬗变仪](../machines/sakura_phasor.md) 中装入 <ModuleLink group="sakuramemorial:solidification" />，消耗 1× 霜华灵髓粉 + **250 mB 水**（或使用通用机械富集仓）→ **1× 霜华灵髓**。
- **熔化冷却液**：与霜华灵髓相同，1× 霜华灵髓粉同样可不可逆地熔化为 **1,000 mB** 霜华灵液。

## 霜华灵髓块
<ItemLink id="sakuramemorial:glacial_prism_block" /> 为 9 合一压缩与照明方块（9× 霜华灵髓 ↔ 1× 霜华灵髓块），拥有 **15 级发光亮度**。

<RecipeFor id="sakuramemorial:glacial_prism_block" />

## 霜华灵液
在 [繁樱嬗变仪](../machines/sakura_phasor.md) 装入 <ModuleLink group="sakuramemorial:melting" /> 可将霜华灵髓熔化为 **霜华灵液**（<ItemLink id="sakuramemorial:glacial_aether_bucket" />）：
- 1× 霜华灵髓 或 1× 霜华灵髓粉 → **1,000 mB** 霜华灵液
- 1× 霜华灵髓块 → **9,000 mB** 霜华灵液

> ⚠️ **不可逆转化**：熔化为霜华灵液后**无法**再凝固回霜华灵髓或霜华灵髓块！

### 特殊效果与用途
- **细雪级冷冻特性**：实体站在霜华灵液中时，会像陷入**原版细雪（Powder Snow）**一样持续累积冰冻值，并受到减速、冰霜视野与冻伤效果。
- **发电机 16 倍增效冷却液**：将霜华灵液导入 [繁樱聚能仪](../machines/sakura_generator.md) 的**冷却液槽**中，可使发电机的工作效率提升至 **16 倍**（使用水作为冷却液时为 **1.5 倍**）。
