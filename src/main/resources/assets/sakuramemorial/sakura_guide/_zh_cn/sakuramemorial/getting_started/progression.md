---
navigation:
  title: 进度路线图
  icon: sakuramemorial:sakura_memorial_alloy
  parent: sakuramemorial/getting_started/index.md
  position: 4
---
# 进度路线图

不知道下一步做什么？照著这张“路线图”走，就不会迷路。整个模组大致分成 **四个阶段**。

---

## 🌱 第一阶段：樱花起步
**目标：做出繁樱机器核心，以及第一批机器。**

1. 繁樱染料 → 繁樱锭 → 繁樱琉璃 → <ItemLink id="sakuramemorial:sakura_machine_core" />（见 [第一步](first_steps.md)）
2. 取得 <ItemLink id="sakuramemorial:astral_ingot" />。
3. 做出 <ItemLink id="sakuramemorial:blank_module" /> 与 <ItemLink id="sakuramemorial:sakura_forger" />。

**这个阶段能做的机器**（都使用“繁樱机器核心 + 星宇锭”）：

| 机器 | 推荐度 | 用途 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_forger" /> | ⭐⭐⭐ 必做 | 制作所有功能模块 |
| <ItemLink id="sakuramemorial:sakura_refluentor" /> | ⭐⭐⭐ 必做 | 染色、充能、注能，产出后续所有材料 |
| <ItemLink id="sakuramemorial:sakura_polymerizer" /> | ⭐⭐⭐ 必做 | 合成繁樱幻忆合金、AE2 处理器 |
| <ItemLink id="sakuramemorial:sakura_generator" /> | ⭐⭐ | 烧燃料发电 |
| <ItemLink id="sakuramemorial:sakura_mixer" /> | ⭐ | 自动酿造药水 |
| <ItemLink id="sakuramemorial:sakura_bottling_station" /> | ⭐ | 自动装桶／装瓶 |
| <ItemLink id="sakuramemorial:sakura_tideveil" /> | ⭐ | 自动钓鱼 |
| <ItemLink id="sakuramemorial:sakura_harmonizer" /> | ⭐ | 统一不同模组的同种金属 |
| <ItemLink id="sakuramemorial:sakura_emporium" /> | ⭐ | 自动和村民交易 |

---

## 💎 第二阶段：凝能与合金
**目标：做出 <ItemLink id="sakuramemorial:sakura_memorial_alloy" />。**

1. 在繁樱回流仪装上 <ModuleLink group="sakuramemorial:dyeing" />：
   - 繁樱染料 + 下界石英（或赛特斯石英水晶）→ <ItemLink id="sakuramemorial:sakura_crystal" />
   - 繁樱染料 + 末影珍珠 → <ItemLink id="sakuramemorial:sakura_pearl" />
2. 把繁樱锭、繁樱水晶、繁樱珍珠拿去 **充能**（AE2 充能器，或繁樱回流仪装 <ModuleLink group="ae2:charger" />），得到三种 **凝能** 材料。
3. 在繁樱汇铸仪放 **空白模块**，投入 **4 凝能繁樱锭 + 4 凝能繁樱水晶 + 4 凝能繁樱珍珠** → 1 个 **繁樱幻忆合金**！

---

## ✨ 第三阶段：处理器与幻忆核心
**目标：做出 <ItemLink id="sakuramemorial:sakura_memorial_machine_core" />。**

1. **压印模板**：挖掘 AE2 陨石中的 **神秘方块** 时会额外掉落 <ItemLink id="sakuramemorial:sakura_memorial_press" /> 与 <ItemLink id="sakuramemorial:enlightened_astral_press" />（也可以合成）。
2. **辉光星宇锭**：繁樱回流仪装 <ModuleLink group="sakuramemorial:enlightening" />，把星宇锭变成 <ItemLink id="sakuramemorial:enlightened_astral_ingot" />。
3. **印刷电路**：在 AE2 压印器中，用压印模板压印繁樱幻忆合金与辉光星宇锭。
4. **处理器**：在 AE2 压印器（或繁樱汇铸仪 + <ModuleLink group="ae2:processor" />）把两种印刷电路 + <ItemLink id="sakuramemorial:glacial_prism" /> 组成 <ItemLink id="sakuramemorial:sakura_memorial_processor" />。
5. **幻忆琉璃**：繁樱回流仪染色：繁樱染料 + 繁樱琉璃 + 4 繁樱幻忆合金 → <ItemLink id="sakuramemorial:sakura_memorial_riuri" />。
6. 合成 **繁樱幻忆机器核心**。

<RecipeFor id="sakuramemorial:sakura_memorial_machine_core" />

详见 [电路、处理器与压印模板](../materials/circuits.md)。

---

## 🌌 第四阶段：高阶机器与无限扩张
**使用“繁樱幻忆机器核心”的机器：**

| 机器 | 用途 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_calciner" /> | 16 格同时烧炼的超级熔炉 |
| <ItemLink id="sakuramemorial:sakura_disintegrator" /> | 粉碎、分解 |
| <ItemLink id="sakuramemorial:sakura_synthesizer" /> | 压印、压缩、塑形 |
| <ItemLink id="sakuramemorial:sakura_phasor" /> | 熔融、凝固、各种相变 |
| <ItemLink id="sakuramemorial:sakura_germinator" /> | 种水晶、种植物 |
| <ItemLink id="sakuramemorial:sakura_collapsor" /> | 物质球、奇点 |
| <ItemLink id="sakuramemorial:sakura_galvanizer" /> | 32 格平行充电 |
| <ItemLink id="sakuramemorial:sakura_vacuum_station" /> | 自动倒空容器 |
| <ItemLink id="sakuramemorial:sakura_dreamweaver" /> | 旗舰级多功能机器 |
| <ItemLink id="sakuramemorial:sakura_fabricator" /> | 9×9 巨型合成机 |
| <ItemLink id="sakuramemorial:sakura_memorial_drive" /> | 40 格 ME 驱动器 |

之后就是不断升级：[8 阶升级卡](../upgrades/index.md)、[8 阶能源元件](../machines/sakura_energy_cells.md)、[幻忆手杖](../tools/memorial_staff.md)……享受全自动的樱花工厂吧！🌸
