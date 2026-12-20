---
navigation:
  title: 繁樱模造仪
  icon: sakuramemorial:sakura_synthesizer
  parent: sakuramemorial/machines/index.md
  position: 17
item_ids:
  - sakuramemorial:sakura_synthesizer
---
# 繁樱模造仪

<ItemImage id="sakuramemorial:sakura_synthesizer" scale="3" />

**压印、压缩、拆解、塑形** 一手包办。可以当作 16 台 AE2 压印器，也能当万用压缩机。

## 一眼看懂
| 项目 | 内容 |
| :--- | :--- |
| 输入／输出 | 16 格 ／ 16 格 |
| 功能槽 | ✅（也接受压印模板） |
| 自动平均分配 | ✅ 支持 |

## 压印模式：功能槽直接放压印模板
- 任何 AE2 压印模板（硅、逻辑、运算、工程……）→ 对应的 AE2 压印配方。
- <ItemLink id="sakuramemorial:enlightened_astral_press" /> → 印刷辉光星宇电路。
- <ItemLink id="sakuramemorial:sakura_memorial_press" /> → 印刷繁樱幻忆电路。
- <ItemLink id="sakuramemorial:cosmilite_press" /> → **代替任何压印模板**！

## 模具模式
| 模块 | 用途 |
| :--- | :--- |
| <ModuleLink group="sakuramemorial:packing_mold_2x2" /> | 万用 2×2 压缩（4 个 → 1 个，例如 4 石英 → 石英块） |
| <ModuleLink group="sakuramemorial:packing_mold_3x3" /> | 万用 3×3 压缩（9 个 → 1 个，例如 9 铁锭 → 铁块） |
| <ModuleLink group="sakuramemorial:unpacking_mold" /> | 万用拆解（方块 → 9 个） |
| <ModuleLink group="sakuramemorial:plate_mold" /> | 板（1 → 1）；也用于 Create 压片配方 |
| <ModuleLink group="sakuramemorial:rod_mold" /> | 棒（1 → 2）；4 烈焰粉 → 烈焰棒、6 风弹 → 旋风棒 |
| <ModuleLink group="sakuramemorial:gear_mold" /> | 齿轮（4 → 1） |
| <ModuleLink group="sakuramemorial:coin_mold" /> | 硬币：1 锭 → 3 枚、3 粒 → 1 枚 |
| 粒／锭／宝石／方块／线／球模具 | 对应的塑形配方 |

> 💡 安装 AllTheOres 时，板、棒、齿轮等模具支持更多金属。

## 跨模组模块
| 模块 | 需要模组 |
| :--- | :--- |
| <ModuleLink group="extendedae:circuit_cutter" /> | ExtendedAE |
| <ModuleLink group="extendedae_plus:circuit_cutter_plus" /> | ExtendedAE Plus |
| <ModuleLink group="immersiveengineering:metal_press" /> | Immersive Engineering |
| <ModuleLink group="pneumaticcraft:assembly_drill" />、<ModuleLink group="pneumaticcraft:assembly_laser" /> | PneumaticCraft |
| <ModuleLink group="ad_astra:compressing" /> | Ad Astra |

## 小技巧
点击进度箭头下方的 **自动平均分配** 按钮开启均分后，投入或由管道／AE 输入的原料会自动平均分散到 16 个输入槽中（放入 [繁樱占位符](../tools/placeholder.md) 的槽位会被跳过）。

## 合成
<RecipeFor id="sakuramemorial:sakura_synthesizer" />
