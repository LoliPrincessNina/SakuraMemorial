---
navigation:
  title: 繁樱汇铸仪
  icon: sakuramemorial:sakura_polymerizer
  parent: sakuramemorial/index.md
  position: 46
---
# 繁樱汇铸仪

三输入组装与合金熔铸机器，配备 3 格输入槽与 3×3 输出槽。

## 可用模块与解锁配方

| 可用模块 | 解锁配方类型 | 需求联动模组 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:processor_module" /> | AE2 压印器 3 输入处理器组装配方 | - |
| <ItemLink id="sakuramemorial:alloying_module_2x" /> | 双材料合金冶炼配方 | Ender IO / Mekanism |
| <ItemLink id="sakuramemorial:alloying_module_3x" /> | 三材料合金熔铸（繁樱幻忆合金；安装 Ender IO 时亦适配三料合金） | - / Ender IO / Mekanism: MoreMachine |
| <ItemLink id="sakuramemorial:ecop_processor_assembler_module" /> | ECOP 处理器组装机配方 | ECOP |
| <ItemLink id="sakuramemorial:circuit_etcher_module" /> | 电路蚀刻机配方 | AE2 Crystal Science |
| <ItemLink id="sakuramemorial:crystal_aggregator_module" /> | 水晶聚合器配方 | AE2 Crystal Science |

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

<RecipeFor id="sakuramemorial:sakura_polymerizer" />

## 基础模块合成配方

<RecipeFor id="sakuramemorial:alloying_module_2x" />

<RecipeFor id="sakuramemorial:alloying_module_3x" />

<RecipeFor id="sakuramemorial:processor_module" />
