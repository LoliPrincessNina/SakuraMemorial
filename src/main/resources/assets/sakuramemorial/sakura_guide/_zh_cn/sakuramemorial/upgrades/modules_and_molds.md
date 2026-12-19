---
navigation:
  title: 模块与模具
  icon: sakuramemorial:blank_module
  parent: sakuramemorial/upgrades/index.md
  position: 6
item_ids:
  - sakuramemorial:blank_module
  - sakuramemorial:filled_module
---
# 模块与模具

**模块** 是本模组最核心的设计：放进机器左上角的 **功能槽**，决定这台机器“现在要做什么”。

## 两种模块
| 模块 | 说明 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:blank_module" /> | 空白模块。放进机器时启用机器的“默认模式”（例如繁樱回流仪的流体注能、繁樱汇铸仪的合金配方）。也是制作所有已填充模块的原料。 |
| <ItemLink id="sakuramemorial:filled_module" /> | 已填充模块。里面写著一个“**配方组**”（例如 `minecraft:smelting`），名称会显示成“模块：熔炉烧炼”。 |

已填充模块的提示中会显示：
- **来源模组**（例如 Minecraft、Mekanism……）
- **配方组 ID**（绿色文字，例如 `minecraft:smelting`）

## 怎么取得已填充模块？
在 [繁樱匠作站](../machines/sakura_forger.md) 里加工：**空白模块 + 特定材料 → 已填充模块**。
大部分跨模组模块的材料是“**16 台原本那个模组的机器**”，例如：
- <ModuleLink group="ae2:charger" />：空白模块 + 16 个 AE2 充能器
- <ModuleLink group="mekanism:crushing" />：空白模块 + Mekanism 粉碎工厂等

在 JEI 中对模块按 **`R`** 看做法、按 **`U`** 看它能解锁哪些配方。

### 本模组自带的模块
| 模块 | 匠作站材料（加上 1 空白模块） |
| :--- | :--- |
| <ModuleLink group="sakuramemorial:dyeing" /> | 16 繁樱染料 + 64 粉红色染料 |
| <ModuleLink group="sakuramemorial:enlightening" /> | 64 星宇粉 + 64 荧石 |
| <ModuleLink group="sakuramemorial:melting" /> | 64 火焰弹 + 64 岩浆块 |
| <ModuleLink group="sakuramemorial:solidification" /> | 64 蓝冰 + 64 雪块 |
| <ModuleLink group="sakuramemorial:decomposition" /> | 16 砂轮 + 64 繁樱水晶粉 |
| <ModuleLink group="sakuramemorial:planting" /> | 64 种子 + 64 花 + 64 树苗（任意种类） |
| <ModuleLink group="sakuramemorial:crystal" /> | 64 繁樱水晶 |
| <ModuleLink group="sakuramemorial:crystal_dust" /> | 64 繁樱水晶粉 |
| <ModuleLink group="sakuramemorial:crystal_cluster" /> | 1 繁樱水晶簇 |
| <ModuleLink group="sakuramemorial:large_crystal_bud" /> | 1 大型繁樱水晶芽 |
| <ModuleLink group="sakuramemorial:medium_crystal_bud" /> | 1 中型繁樱水晶芽 |
| <ModuleLink group="sakuramemorial:small_crystal_bud" /> | 1 小型繁樱水晶芽 |
| <ModuleLink group="minecraft:smelting" /> 等原版烹饪 | 见 JEI |

## 13 种模具
模具也是已填充模块的一种。把 <ModuleLink group="sakuramemorial:solidification" /> 放进 **切石机**，就能切成以下任一种模具：

| 模具 | 可用机器 |
| :--- | :--- |
| <ModuleLink group="sakuramemorial:nugget_mold" />、<ModuleLink group="sakuramemorial:ingot_mold" />、<ModuleLink group="sakuramemorial:gem_mold" />、<ModuleLink group="sakuramemorial:block_mold" />、<ModuleLink group="sakuramemorial:ball_mold" />、<ModuleLink group="sakuramemorial:coin_mold" /> | 繁樱模造仪 **与** 繁樱嬗变仪（倒模） |
| <ModuleLink group="sakuramemorial:rod_mold" />、<ModuleLink group="sakuramemorial:plate_mold" />、<ModuleLink group="sakuramemorial:gear_mold" />、<ModuleLink group="sakuramemorial:wire_mold" /> | 繁樱模造仪（线模具自动通配所有模组的 `c:wires/*` 与对应 `c:ingots/*` 标签） |
| <ModuleLink group="sakuramemorial:packing_mold_2x2" />、<ModuleLink group="sakuramemorial:packing_mold_3x3" />、<ModuleLink group="sakuramemorial:unpacking_mold" /> | 繁樱模造仪（万用压缩／拆解） |

## 回收模块
繁樱解络仪装上 <ModuleLink group="sakuramemorial:decomposition" />，可以把 **已填充模块** 拆回匠作站的原料（模具除外）。

## 其他可以放进功能槽的东西
| 物品 | 机器 | 效果 |
| :--- | :--- | :--- |
| 任何压印模板 | 繁樱模造仪 | AE2 压印配方 |
| <ItemLink id="sakuramemorial:cosmilite_press" /> | 繁樱模造仪 | 代替 **任何** 压印模板 |
| 装有流体的容器（水桶等） | 繁樱回流仪 | AE2 世界交互配方（例如把东西丢进水里） |
| AE2 小型 TNT | 繁樱回流仪 | AE2 爆炸交互配方 |
| 村民工作站方块 | 繁樱百汇仪 | 和该职业的村民交易 |

## 小知识
- **模块只能放进它所属的机器**，放错是放不进去的。
- 如果模块需要的模组没安装，它也放不进去（但提示仍会显示它属于哪台机器）。
- 没写入配方组的已填充模块会显示“未设置”，任何机器都不收。
- 创造模式下，**Shift + 右键** 手持模块可以打开设置画面，直接选择任意配方组。
- 所有模块都在 `#c:modules` 标签中。
