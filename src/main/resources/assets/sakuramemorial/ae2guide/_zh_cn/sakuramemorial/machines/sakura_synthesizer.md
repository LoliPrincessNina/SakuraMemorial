---
navigation:
  title: 繁樱模造仪
  icon: sakuramemorial:sakura_synthesizer
  parent: sakuramemorial/index.md
  position: 44
---
# 繁樱模造仪

精密压印、塑形与打包/拆解机器，配备 3×3 输入与 3×3 输出槽。

## 可用模块与解锁配方

| 可用模块 | 解锁配方类型 | 需求联动模组 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:enlightened_astral_press" /> | 压印印刷辉光星宇电路 | - |
| <ItemLink id="sakuramemorial:sakura_memorial_press" /> | 压印印刷繁樱幻忆电路 | - |
| <ItemLink id="sakuramemorial:cosmilite_press" /> | 通用压印（可替代任意 AE2 / 本模组压印模板） | - |
| <ItemLink id="sakuramemorial:circuit_cutter_module" /> | 电路切片机配方 | ExtendedAE |
| <ItemLink id="sakuramemorial:circuit_cutter_plus_module" /> | 超级电路切片机配方 | ExtendedAE Plus |
| <ItemLink id="sakuramemorial:packing_mold_2x2" /> / <ItemLink id="sakuramemorial:packing_mold_3x3" /> | 通用单材料 2×2（4 个）/ 3×3（9 个）工作台合成适配 | - |
| <ItemLink id="sakuramemorial:unpacking_mold" /> | 通用单材料 2×2 / 3×3 合成反向解压配方 | - |
| <ItemLink id="sakuramemorial:plate_mold" /> / <ItemLink id="sakuramemorial:rod_mold" /> / <ItemLink id="sakuramemorial:gear_mold" /> | 板（1→1）、棒（1→2；另含 4 烈焰粉→烈焰棒、6 风弹→旋风棒）、齿轮（4→1） | - / AllTheOres |
| <ItemLink id="sakuramemorial:coin_mold" /> | 硬币压印：3 粒 → 1 币，或 1 锭/宝石 → 3 币（铜/铁/金/钻石/下界合金/繁樱幻忆） | - |
| <ItemLink id="sakuramemorial:nugget_mold" /> / <ItemLink id="sakuramemorial:ingot_mold" /> / <ItemLink id="sakuramemorial:gem_mold" /> / <ItemLink id="sakuramemorial:block_mold" /> / <ItemLink id="sakuramemorial:wire_mold" /> / <ItemLink id="sakuramemorial:ball_mold" /> | 对应成型模具压制配方 | - |

## 适用升级卡效果

本机器配备 **1 个专用 AE 输出卡槽** 与 **4 个通用升级槽**（同类升级卡取已安装的最高等级生效）：

| 升级类别 | 基础（无升级） | 基础级 | 高级 | 精英 | 终极 |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **加速卡** | 1× 速度（1× 耗电） | 2× 速度（1.5× 耗电） | 8× 速度（4× 耗电） | 32× 速度（12× 耗电） | **固定 1 tick**（32× 耗电） |
| **并行卡** | 1× 并行 | 4× 并行 | 16× 并行 | 64× 并行 | 256× 并行 |
| **能量卡** | 16K AE（500 AE/t） | 400K AE（4K AE/t） | 4M AE（40K AE/t） | 32M AE（320K AE/t） | 256M AE（2.56M AE/t） |
| **容量卡** | 64 物品 / 64B 储罐 | 128 物品 / 128B 储罐 | 512 物品 / 512B 储罐 | 2,048 物品 / 2,048B 储罐 | 8,192 物品 / 8,192B 储罐 |

**AE 输出卡**（专用槽位）：配方完成后自动将输出物品、流体与化学品（需安装 `appmek`）送入 ME 网络，并解锁界面手动 manual input/output export icon buttons (Blue = Inputs, Orange = Outputs) 导出按钮。

## 合成配方

<RecipeFor id="sakuramemorial:sakura_synthesizer" />
