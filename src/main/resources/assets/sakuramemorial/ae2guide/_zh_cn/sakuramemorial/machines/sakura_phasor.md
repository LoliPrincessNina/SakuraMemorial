---
navigation:
  title: 繁樱嬗变仪
  icon: sakuramemorial:sakura_phasor
  parent: sakuramemorial/index.md
  position: 40
---
# 繁樱嬗变仪

相态转换机器，采用左右镜像布局：**输入流体槽 → 输入化学品槽 → 输入 3×3 物品槽 → 进度箭头 → 输出 3×3 物品槽 → 输出化学品槽 → 输出流体槽**。

## 可用模块与解锁配方

| 可用模块 | 解锁配方类型 | 需求联动模组 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:melting_module" /> | 固体 → 流体（熔融岩浆/黏液、本模组熔融流体及全 7 形态固体的等量熔融：粒 10 / 币 30 / 棒 45 / 粉·锭·宝石·板 90 / 齿轮 360 / 块 810 mB 与 2× 粗矿） | - / AllTheOres |
| <ItemLink id="sakuramemorial:solidification_module" /> | 流体 → 固体（凝固） | - |
| <ItemLink id="sakuramemorial:ball_mold" /> / <ItemLink id="sakuramemorial:nugget_mold" /> / <ItemLink id="sakuramemorial:coin_mold" /> / <ItemLink id="sakuramemorial:ingot_mold" /> / <ItemLink id="sakuramemorial:gem_mold" /> / <ItemLink id="sakuramemorial:block_mold" /> | 熔融流体铸造 → 岩浆/黏液球（250 mB）与块（1000/2250 mB）、粒（10 mB）、硬币（30 mB）、锭/宝石（90 mB）、方块（810 mB） | - / AllTheOres |
| <ItemLink id="sakuramemorial:vaporization_module" /> | 流体 → 气体（旋转凝缩机蒸发） | Mekanism |
| <ItemLink id="sakuramemorial:condensation_module" /> | 气体 → 流体（旋转凝缩机冷凝） | Mekanism |
| <ItemLink id="sakuramemorial:sublimation_module" /> | 固体 → 气体（化学氧化） | Mekanism |
| <ItemLink id="sakuramemorial:deposition_module" /> | 气体 → 固体（化学结晶） | Mekanism |
| <ItemLink id="sakuramemorial:reaction_chamber_module" /> | 反应室配方 | AdvancedAE |
| <ItemLink id="sakuramemorial:eco_working_station_module" /> | ECO 小工作站配方 | ECO |
| <ItemLink id="sakuramemorial:eco_large_working_station_module" /> | ECO 大工作站纯净配方（不含第三方联动条件） | ECO |
| <ItemLink id="sakuramemorial:entropy_reaction_chamber_module" /> | 熵变反应室配方 | AE2 Crystal Science |
| <ItemLink id="sakuramemorial:metallurgic_infuser_module" /> | 冶金灌注配方 | Mekanism |
| <ItemLink id="sakuramemorial:osmium_compressor_module" /> | 锇压缩配方 | Mekanism |
| <ItemLink id="sakuramemorial:purification_chamber_module" /> | 净化配方 | Mekanism |
| <ItemLink id="sakuramemorial:chemical_injection_chamber_module" /> | 化学压射配方 | Mekanism |
| <ItemLink id="sakuramemorial:chemical_dissolution_chamber_module" /> | 化学溶解配方 | Mekanism |
| <ItemLink id="sakuramemorial:chemical_washer_module" /> | 化学清洗配方 | Mekanism |
| <ItemLink id="sakuramemorial:pressurized_reaction_chamber_module" /> | 加压反应配方 | Mekanism |
| <ItemLink id="sakuramemorial:isotopic_centrifuge_module" /> | 同位素离心（支持辐射化学品） | Mekanism |
| <ItemLink id="sakuramemorial:nutritional_liquifier_module" /> | 营养液化配方 | Mekanism |
| <ItemLink id="sakuramemorial:pigment_extractor_module" /> | 颜料提取配方 | Mekanism |
| <ItemLink id="sakuramemorial:painting_machine_module" /> | 上色配方 | Mekanism |
| <ItemLink id="sakuramemorial:solar_neutron_activator_module" /> | 太阳能中子活化（支持辐射化学品） | Mekanism |
| <ItemLink id="sakuramemorial:antiprotonic_nucleosynthesizer_module" /> | 反质子核合成配方 | Mekanism |
| <ItemLink id="sakuramemorial:chemical_infuser_module" /> | 双槽化学灌注配方 | Mekanism |
| <ItemLink id="sakuramemorial:electrolytic_separator_module" /> | 电解分离配方（双化学品输出） | Mekanism |
| <ItemLink id="sakuramemorial:pigment_mixer_module" /> | 双槽颜料混合配方 | Mekanism |
| <ItemLink id="sakuramemorial:thermal_evaporation_module" /> | 热力蒸发塔流体配方 | Mekanism |
| <ItemLink id="sakuramemorial:sps_module" /> | SPS 超临界移相器（1,000 mB 钋 → 1 mB 反物质） | Mekanism |
| <ItemLink id="sakuramemorial:canola_press_module" /> | 油菜压榨机榨油配方 | Actually Additions |
| <ItemLink id="sakuramemorial:fermenting_barrel_module" /> | 发酵桶流体配方 | Actually Additions |
| <ItemLink id="sakuramemorial:genesis_synthesizer_module" /> | 创世合成仪配方 | Applied Generators |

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

<RecipeFor id="sakuramemorial:sakura_phasor" />

## 基础模块合成配方

<RecipeFor id="sakuramemorial:melting_module" />

<RecipeFor id="sakuramemorial:solidification_module" />

<RecipeFor id="sakuramemorial:decomposition_module" />
