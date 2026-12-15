---
navigation:
  title: 繁樱锻冶仪
  icon: sakuramemorial:sakura_calciner
  parent: sakuramemorial/index.md
  position: 41
---
# 繁樱锻冶仪

高速 AE2 烧炼机器，配备 **4×4 输入** 与 **4×4 输出** 槽。每次处理周期会**同时对所有 16 个输入槽独立执行烧炼**，以 **10 AE/tick** 处理原版烹饪与冶炼配方，并支持通用机械（Mekanism）电力熔炉与末影接口（EnderIO）单物品烧炼配方。

## 可用模块与解锁配方

| 可用模块 | 解锁配方类型 | 需求联动模组 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:furnace_module" /> | 熔炉烧炼配方 | - |
| <ItemLink id="sakuramemorial:blast_furnace_module" /> | 高炉冶炼配方 | - |
| <ItemLink id="sakuramemorial:smoker_module" /> | 烟熏炉烹调配方 | - |
| <ItemLink id="sakuramemorial:campfire_module" /> | 营火烹饪配方 | - |
| <ItemLink id="sakuramemorial:mekanism_smelting_module" /> | 电力熔炉烧炼配方 | `mekanism` |
| <ItemLink id="sakuramemorial:enderio_smelting_module" /> | 合金炉单物品烧炼配方 | `enderio` |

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

<RecipeFor id="sakuramemorial:sakura_calciner" />

## 基础模块合成配方

<RecipeFor id="sakuramemorial:furnace_module" />

<RecipeFor id="sakuramemorial:blast_furnace_module" />

<RecipeFor id="sakuramemorial:smoker_module" />

<RecipeFor id="sakuramemorial:campfire_module" />
