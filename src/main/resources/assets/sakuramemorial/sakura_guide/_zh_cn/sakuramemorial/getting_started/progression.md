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
**目标：通过繁樱匠作站做出 <ItemLink id="sakuramemorial:sakura_memorial_machine_core" />。**

1. **压印模板**：挖掘 AE2 陨石中的 **神秘方块** 时会额外掉落 <ItemLink id="sakuramemorial:sakura_memorial_press" /> 与 <ItemLink id="sakuramemorial:enlightened_astral_press" />（也可以合成）。
2. **辉光星宇锭**：繁樱回流仪装 <ModuleLink group="sakuramemorial:enlightening" />，把星宇锭变成 <ItemLink id="sakuramemorial:enlightened_astral_ingot" />。
3. **印刷电路**：在 AE2 压印器中，用压印模板压印繁樱幻忆合金与辉光星宇锭。
4. **处理器**：在 AE2 压印器（或繁樱汇铸仪 + <ModuleLink group="ae2:processor" />）把两种印刷电路 + <ItemLink id="sakuramemorial:glacial_prism" /> 组成 <ItemLink id="sakuramemorial:sakura_memorial_processor" />。
5. **幻忆琉璃**：繁樱回流仪染色：繁樱染料 + 繁樱琉璃 + 4 繁樱幻忆合金 → <ItemLink id="sakuramemorial:sakura_memorial_riuri" />。
6. 在 **[繁樱匠作站](../machines/sakura_forger.md)** 用 **霜樱晶核** 等材料锻造 **繁樱幻忆机器核心**。

<RecipeFor id="sakuramemorial:sakura_memorial_machine_core" />

详见 [电路、处理器与压印模板](../materials/circuits.md)。

---

## 🌌 第四阶段：高阶机器与无限扩张
**使用“繁樱幻忆机器核心”在 [繁樱匠作站](../machines/sakura_forger.md) 制作的高阶机器（`1M`～`256M` 存储组件与 `T1～T3` 升级卡也都在这里制作）：**

| 机器 | 用途 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_calciner" /> | 16 格同时烧炼的超级熔炉 |
| <ItemLink id="sakuramemorial:sakura_disintegrator" /> | 粉碎、分解 |
| <ItemLink id="sakuramemorial:sakura_synthesizer" /> | 压印、压缩、塑形 |
| <ItemLink id="sakuramemorial:sakura_phasor" /> | 熔融、凝固、各种相变 |
| <ItemLink id="sakuramemorial:sakura_germinator" /> | 种水晶、种植物 |
| <ItemLink id="sakuramemorial:sakura_collapsor" /> | 物质球、奇点 |
| <ItemLink id="sakuramemorial:sakura_starbreaker" /> | 16 格并行虚拟方块破坏与特殊采集 |
| <ItemLink id="sakuramemorial:sakura_galvanizer" /> | 32 格平行充电 |
| <ItemLink id="sakuramemorial:sakura_vacuum_station" /> | 自动倒空容器 |
| <ItemLink id="sakuramemorial:sakura_dreamweaver" /> | 旗舰级多功能机器 |
| <ItemLink id="sakuramemorial:sakura_fabricator" /> | 9×9 巨型合成机 |
| <ItemLink id="sakuramemorial:sakura_memorial_drive" /> | 40 格 ME 驱动器 |
| <ItemLink id="sakuramemorial:sakura_memorial_pattern_provider" /> | 54 格 ME 样板供应器 |
| <ItemLink id="sakuramemorial:sakura_memorial_interface" /> | 36 格 ME 接口 |

---

## ⛩️ 第五阶段：信仰圣物与四大副产多方块
**完成小型机器时代后，依次解锁多方块进度阶梯：**

1. 在 **[繁樱织梦仪](../machines/sakura_dreamweaver.md)** 凝成 **`初信·虔信圣契`**，并搭配 `幻忆能量单元` 制作 `繁樱构筑仪` 与 **`永冻圣殿核心`**。
2. 建造 `基础` **[永冻圣殿](../multiblocks/permafrost_pantheon.md)**，再依次于前一阶圣殿祝圣下一阶圣物：**`侍祭·繁樱誓章`** → **`司祭·霜华圣徽`** → **`星使·星宇圣印`** → **`圣徒·幻忆圣匣`**。
3. 达到 **`幻忆阶`** 后可建造 **`星界聚能塔`**（副产 **`天霆电弧`**）、**`织梦星盘`**（副产 **`星河残梦`**）与 **`繁樱幻梦仙境`**（副产 **`繁樱幻忆`**），搭配永冻圣殿本身的 **`众生愿力`**，开始在 `幻忆阶` 圣殿酿造 **`幻忆灵泉`**、增殖 **`奇迹物质`** 并制作 **`神谕·奇迹圣冕`**！
4. 之后迈向 **`奇迹阶`**（解锁 `奇迹硬币`、`无线幻忆终端`、`幻忆秘阁核心` 与各类无限磁盘）、**`溟瀚阶`**（`溟瀚铭印`、<ItemLink id="sakuramemorial:infinite_cell_sakura_memorial" />、<ItemLink id="sakuramemorial:infinite_cell_voltaic_surge" />、<ItemLink id="sakuramemorial:infinite_cell_cosmic_reverie" />、<ItemLink id="sakuramemorial:infinite_cell_mortal_devotion" /> 与 <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_monument" />），最终以 **`创世原典`** 登顶 **`创世级`**！

详见：[7 阶升级卡](../upgrades/index.md)、[7 阶能量单元](../machines/sakura_energy_cells.md)、[无限磁盘](../tools/infinite_cells.md) 与 [大型多方块结构](../multiblocks/index.md)。🌸
