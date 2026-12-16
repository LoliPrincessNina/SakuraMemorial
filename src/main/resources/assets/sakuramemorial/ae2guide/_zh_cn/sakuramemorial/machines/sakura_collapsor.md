---
navigation:
  title: 繁樱坍缩仪
  icon: sakuramemorial:sakura_collapsor
  parent: sakuramemorial/index.md
  position: 43
---
# 繁樱坍缩仪

高吞吐物质坍缩压缩机器，配备 **24 格输入槽（6×4）** 与 3 格输出槽。

## 可用模块与解锁配方

| 可用模块 | 解锁配方类型 | 需求联动模组 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:matter_ball_module" /> | 256 圆石 → 1 物质球 | - |
| <ItemLink id="sakuramemorial:singularity_module" /> | 64 物质球 → 1 奇点 | - |
| <ItemLink id="sakuramemorial:singularity_block_module" /> | 32 奇点 → 1 奇点立方 | Data Energistics |
| <ItemLink id="sakuramemorial:ec_compressor_module" /> | 量子压缩机奇点（支持 >64 累积进度缓存，催化剂不消耗） | Extended Crafting |
| <ItemLink id="sakuramemorial:avaritia_compressor_module" /> | 中子态素压缩机奇点（支持 >64 累积进度缓存） | Re-Avaritia |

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

<RecipeFor id="sakuramemorial:sakura_collapsor" />

## 基础模块合成配方

<RecipeFor id="sakuramemorial:matter_ball_module" />

<RecipeFor id="sakuramemorial:singularity_module" />
