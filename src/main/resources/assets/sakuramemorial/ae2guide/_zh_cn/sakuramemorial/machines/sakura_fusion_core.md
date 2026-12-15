---
navigation:
  title: 繁樱聚合核心
  icon: sakuramemorial:sakura_fusion_core
  parent: sakuramemorial/index.md
  position: 50
---
# 繁樱聚合核心

*（需安装 **龙之研究 Draconic Evolution** —— 未安装时自动隐藏）*

高速 AE2 单方块聚合合成机器，配备 **9×4（36 格）加总输入槽** 与 **2×4（8 格）输出槽**，以 AE 能量替代龙之研究的多方块聚合合成装置。

## 可用模具与解锁配方

在 **繁樱回流仪** 的功能槽放入 <ItemLink id="sakuramemorial:blank_module" /> 后逐级递进制作。高阶模具**向下兼容**所有低阶聚合配方：

| 可用模具 | 解锁聚合等级 | 回流仪合成材料 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:basic_fusion_mold" /> | 基础（Draconium） | 空白模具 × 1 + 基础注入器 × 36 |
| <ItemLink id="sakuramemorial:wyvern_fusion_mold" /> | 飞龙（及以下） | 模具: 基础聚合 × 1 + 飞龙注入器 × 36 |
| <ItemLink id="sakuramemorial:draconic_fusion_mold" /> | 神龙（及以下） | 模具: 飞龙聚合 × 1 + 神龙注入器 × 36 |
| <ItemLink id="sakuramemorial:chaotic_fusion_mold" /> | 混沌（全等级） | 模具: 神龙聚合 × 1 + 混沌注入器 × 36 |

- **输入加总检索引擎**：自动将 36 格输入槽内的同类物品按数量加总后统一匹配配方（支持堆叠或分散摆放）。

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

<RecipeFor id="sakuramemorial:sakura_fusion_core" />
