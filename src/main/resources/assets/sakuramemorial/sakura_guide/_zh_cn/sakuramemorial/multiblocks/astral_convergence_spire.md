---
navigation:
  title: 星界聚能塔
  icon: sakuramemorial:astral_convergence_spire_core
  parent: sakuramemorial/multiblocks/index.md
  position: 2
item_ids:
  - sakuramemorial:astral_convergence_spire_casing
  - sakuramemorial:astral_convergence_spire_core
  - sakuramemorial:astral_convergence_spire_blank_unit
  - sakuramemorial:astral_convergence_spire_coolant_unit
  - sakuramemorial:astral_convergence_spire_solid_fuel_unit
  - sakuramemorial:astral_convergence_spire_fluid_fuel_unit
  - sakuramemorial:astral_convergence_spire_chemical_fuel_unit
  - sakuramemorial:astral_convergence_spire_download_unit
  - sakuramemorial:astral_convergence_spire_upload_unit
  - sakuramemorial:astral_convergence_spire_link_unit
  - sakuramemorial:astral_convergence_spire_anchor_unit
  - sakuramemorial:astral_convergence_spire_ae_cell_sakura
  - sakuramemorial:astral_convergence_spire_ae_cell_glacial
  - sakuramemorial:astral_convergence_spire_ae_cell_astral
  - sakuramemorial:astral_convergence_spire_ae_cell_memorial
  - sakuramemorial:astral_convergence_spire_ae_cell_miracle
  - sakuramemorial:astral_convergence_spire_ae_cell_fathomless
  - sakuramemorial:astral_convergence_spire_ae_cell_genesis
  - sakuramemorial:astral_convergence_spire_fe_cell_sakura
  - sakuramemorial:astral_convergence_spire_fe_cell_glacial
  - sakuramemorial:astral_convergence_spire_fe_cell_astral
  - sakuramemorial:astral_convergence_spire_fe_cell_memorial
  - sakuramemorial:astral_convergence_spire_fe_cell_miracle
  - sakuramemorial:astral_convergence_spire_fe_cell_fathomless
  - sakuramemorial:astral_convergence_spire_fe_cell_genesis
---
# 星界聚能塔

<Row gap="6">
  <ItemImage id="sakuramemorial:astral_convergence_spire_core" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_casing" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_download_unit" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_upload_unit" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_ae_cell_genesis" scale="2" />
</Row>

**星界聚能塔** 是一座 `47 × 80 × 47` 的戴森星环与黑日蚀高塔造型终局发电与储能巨构。建议搭配 [幻梦法杖](dreamwand.md) 投影预览，再从底层一步步自动盖起来。

---

## 第一步：认识所有方块与合成地点

聚能塔的控制器与功能单元相邻放置时，外观会无缝拼合成一整面控制墙。

| 方块 | 合成地点 | 作用说明 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:astral_convergence_spire_casing" /> | **[永冻圣殿](permafrost_pantheon.md)（基础）** | 塔身外壳，也是各类功能单元的基础材料 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_blank_unit" /> | **永冻圣殿（基础）** | 功能单元基底材料，也用来填补主控台与四象限回廊上暂时空着的格子 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_core" /> | **永冻圣殿（幻忆阶）** | 整座塔的主控方块（位于一楼中央 `3×3` 主控台正中央），联网时整座塔仅占用 **1 个 AE 频道** |
| <ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" /> | **永冻圣殿（基础）** | 放在控制器周围 8 格核心槽，通过管道或桶右键输入冷却液 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_solid_fuel_unit" /> | **永冻圣殿（基础）** | 放在外圈四象限电池与燃料回廊（共 `240` 格），补充固体燃料 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_fluid_fuel_unit" /> | **永冻圣殿（基础）** | 放在外圈四象限电池与燃料回廊（共 `240` 格），补充液体燃料 |
| **星界聚能塔化学品燃料单元** *（需安装通用机械）* | **永冻圣殿（基础）** | 放在外圈四象限电池与燃料回廊（共 `240` 格），通过加压管道输入化学品燃料 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_download_unit" /> | **永冻圣殿（基础）** | 放在控制器周围 8 格核心槽，启用控制器左侧的“下载单元设置”按钮，从 ME 网络自动拉取冷却液与燃料 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_upload_unit" /> | **永冻圣殿（基础）** | 放在控制器周围 8 格核心槽，自动将冷却液产生的副产物回传至 ME 网络 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_link_unit" /> | **永冻圣殿（基础）** | 放在控制器周围 8 格核心槽（上限 1 个）；放入配对量子纠缠奇点以连入 ME 网络（`22 AE/t`） |
| <ItemLink id="sakuramemorial:astral_convergence_spire_anchor_unit" /> | **永冻圣殿（基础）** | **选填**，放在控制器周围 8 格核心槽（上限 1 个）；强制加载聚能塔所在区块（`80 + n(n+1)/2 AE/t`） |
| <ItemLink id="sakuramemorial:astral_convergence_spire_ae_cell_sakura" /> ~ `genesis` | **永冻圣殿（同阶；创世级需创世满配）** | 储存 AE 电力，挖掉时会保留已存电量（T1 繁樱电池使用 4 颗繁樱能量单元与 `侍祭·繁樱誓章`） |
| <ItemLink id="sakuramemorial:astral_convergence_spire_fe_cell_sakura" /> ~ `genesis` | **永冻圣殿（同阶；创世级需创世满配）** | 储存 FE 电力，可直接接外部 FE 线缆取电；安装 **Applied Flux** 时塔内 FE 会直接并入 ME 网络 |

> 💡 **小提醒**：控制器本体不负责储电，所有电力都储存在功能墙上的 AE／FE 能量单元之中。  
> ⚡ **专属副产源质 — 天霆电弧**：聚能塔每累计发电 **`16,000,000 AE`**，会自动向 ME 网络注入 **`1,000` 天霆电弧**（在安装 AE2LT 时，可在繁樱织梦仪用 `8,000` 天霆电弧转换 `1` HV 闪电，再用 `8` HV + `64,000` 天霆电弧转换 `1` EHV 闪电）。

---

## 第二步：结构分层

聚能塔支持四个水平朝向，由上而下分成四段（所有操作区都在一楼，地面步行即可进入，无需飞行！）：

1. **黑日蚀与双金环日冕王冠**：高空顶端悬浮的黑日蚀球体与香槟金日冕光环，发电时射出贯穿天地的星界光柱。
2. **四根引力战戟巨柱与中庭戴森星笼**：内弯收束的白金星宇巨柱与繁樱青渐变琉璃导管，环抱中庭悬浮的三环黄金戴森星笼与迷你恒星核心。
3. **一楼中央星渊与 `3×3` 主控台**：四个方位皆有宽敞的台阶拱门入口，中央凹坑星渊旁矗立着高 3 格的主控台，前后皆可步行操作与接线。
4. **外圈四象限有顶电池与燃料回廊**：四座对称的拱廊内墙整齐排开 `240` 格电池与燃料槽位，方便步行点击或从墙外直连 FE 线缆与管道。

---

## 第三步：主控台与四象限回廊怎么摆？

### 1. 一楼中央 `3×3` 主控台（共 `1 + 8` 格）
- **正中央（1 格）**：**控制器**位于主控台正中央。
- **核心周围 8 格核心槽（围绕控制器的 `3×3` 外圈）**：
  - 这 8 格完全可以自由互换，按需放入**链结单元**（上限 1 个）、**锚点单元**（上限 1 个）、**下载单元**、**上传单元**、**冷却液单元**或**空白单元**：
  - **联网方式**：右键 <ItemLink id="sakuramemorial:astral_convergence_spire_link_unit" /> 放入配对好的**量子纠缠奇点**即可接入 ME 网络（占 **1 个 AE 频道**、`22 AE/t`）。不装链结单元也能离线成型并通过线缆输出 FE，但若要连入 ME 网络（供电、下载／上传单元、锚点加载）则必须安装。
  - **区块加载（选填）**：放置 <ItemLink id="sakuramemorial:astral_convergence_spire_anchor_unit" />，成型且在线时会强制加载聚能塔所占区块（`80 + n(n+1)/2 AE/t`，短暂断电时保有 10 秒缓冲时间）。
  - **冷却液单元**：建议放置 1～3 个 <ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" />（每个冷却单元分别装载不同阶级的冷却液：T1／T2／T3）。

### 2. 四象限电池与燃料回廊（`4` 区 × `2` 面 × `10×3` ＝ 共 `240` 格共享槽位）
每一格都可以自由放置：
- **任意阶级的 AE／FE 能量单元**
- **固体／液体／化学品燃料单元**
- **空白单元**

成型后，直接右键主控台或回廊上的任意单元与能量单元（链结单元会打开奇点槽）即可快捷打开控制器界面；手持液体桶或储罐右键冷却／液体燃料单元还可直接倒液或取液。

---

## 第四步：成型检查清单

若显示“未成型”，打开控制器界面或用 Jade 查看，就能看到问题方块的坐标。常见原因如下：

1. 一楼主控台与四象限回廊所有槽位不能留空洞，用不到的格子请补上空白单元。
2. 控制器放在 `3×3` 主控台**正中央**，下载、上传、冷却、链结与锚点单元务必放在控制器周围 **8 格核心槽**（放外圈回廊会无法成型）。
3. 至少安装 **1 颗任意阶级的 AE 能量单元**。
4. 至少安装 **1 个冷却液单元**（若已安装合法的**创世级**能量单元，可免装）。
5. 中央星渊光柱与高空戴森恒星预留空间内必须完全净空，不能留有垫脚方块或火把。

> 🛡️ 当聚能塔边缘的区块暂时卸载时，控制器会暂缓检查，不会误判解体；成型后的聚能塔也会自动阻止范围内与顶部生成敌对及中立生物。

---

## 第五步：控制器操作、下载单元与上传单元

### 控制器内置功能
- **内置 `4×4` 固体燃料槽**：控制器本身自带 16 格固体燃料栏，就算不额外装固体燃料单元，也能直接手动投入或接收自动拉取的固体燃料。
- **红石控制模式**：点击左侧翼按钮可循环切换**忽略／高电平／低电平／脉冲**（脉冲收到信号后运行 10 秒）。

### 下载单元（ME 自动补料）
在控制器周围 **8 格核心槽** 放上 <ItemLink id="sakuramemorial:astral_convergence_spire_download_unit" />，控制器界面左侧翼就会解锁“**下载单元设置**”按钮（向下箭头）：
- **冷却液自动拉取**：可分别开关 T3／T2／T1 冷却液、设定目标存量（默认 `256,000 mB`，每 `50 ticks` 拉取 `1,000 mB`），并可左键打开下拉菜单（或右键快捷切换）选择“自动”或指定单一冷却液／化学品。化学品冷却剂自动拉取同样需要通用机械与 Applied Mekanistics。
- **固体／流体／化学品燃料自动拉取**：
  - 可分别开关、设定目标存量（默认 `64` 个物品／`16,000 mB` 流体／`16,000 mB` 化学品）、拉取间隔与单次拉取量（默认每 `50 ticks` 拉取 `64` 个物品／`1,000 mB` 流体／`1,000 mB` 化学品）。
  - 燃料区提供**白名单过滤槽**（固体 6 格、流体 3 格、化学品 3 格），手持目标燃料物品或容器点击即可加入（右键或空手点击清除），避免误烧珍贵材料。
  - 化学品燃料自动拉取需要同时安装通用机械与 Applied Mekanistics。

### 上传单元（回传冷却副产物）
在控制器周围 **8 格核心槽** 放上 <ItemLink id="sakuramemorial:astral_convergence_spire_upload_unit" /> 后，就会自动把冷却单元产生的**副产物**（例如蒸汽、过热钠、过热氦等，化学品需搭配 Applied Mekanistics）直接送回 ME 网络，方便搭建循环利用产线。

---

## 第六步：发电公式、高阶燃料与冷却液

`每秒最终 AE 发电量 = (被动发电 + 燃料发电) × 冷却液倍率`  
*（发电时也会同步以 **`1 AE = 2 FE`** 的比例产出 FE，注入塔内的 FE 能量单元与 ME 通量存储！）*

### 1. 被动发电（基础 `320,000 AE／秒` × 维度倍率）
| 维度与环境 | 倍率 | 被动发电量（每秒） |
| :--- | :---: | :---: |
| 主世界（白天） | `×1` | `320,000 AE` |
| 主世界（夜晚） | `×2` | `640,000 AE` |
| 下界基岩层上方（高度 ≥ 128） | **`×4`** | **`1,280,000 AE`** |
| 下界基岩层下方（高度 < 128） | `×0.0625` | `20,000 AE` |
| 末地 | `×2.5` | `800,000 AE` |
| 其他维度（露天） | `×2` | `640,000 AE` |
| 其他维度（室内） | `×0.5` | `160,000 AE` |

### 2. 专属高阶燃料
除支持 [繁樱聚能仪](../machines/sakura_generator.md) 的全部燃料外，聚能塔也可直接燃烧：

| 专属高阶燃料 | 基础加成（每秒／未乘冷却） | 燃烧时间 |
| :--- | :---: | :---: |
| <ItemLink id="ae2:charged_certus_quartz_crystal" /> | `+80,000 AE` | `5 秒` |
| <ItemLink id="ae2:matter_ball" /> | `+160,000 AE` | `5 秒` |
| <ItemLink id="minecraft:dragon_breath" /> | `+320,000 AE` | `10 秒` |
| <ItemLink id="sakuramemorial:astral_dust" /> / <ItemLink id="sakuramemorial:astral_ingot" /> | `+640,000 AE` | `10 秒` |
| <ItemLink id="sakuramemorial:enlightened_astral_ingot" /> | `+720,000 AE` | `10 秒` |
| <ItemLink id="sakuramemorial:galvanized_sakura_crystal" /> / <ItemLink id="sakuramemorial:galvanized_sakura_pearl" /> / <ItemLink id="sakuramemorial:galvanized_sakura_ingot" /> | `+1,280,000 AE` | `20 秒` |
| <ItemLink id="minecraft:nether_star" /> | `+1,600,000 AE` | `20 秒` |
| <ItemLink id="ae2:singularity" /> | `+1,920,000 AE` | `30 秒` |
| <ItemLink id="sakuramemorial:sakura_memorial_dust" /> / <ItemLink id="sakuramemorial:sakura_memorial_alloy" /> | `+3,200,000 AE` | `30 秒` |
| <ItemLink id="sakuramemorial:enlightened_astral_block" /> | `+7,200,000 AE` | `10 秒` |
| <ItemLink id="sakuramemorial:miracle_matter" /> | `+10,000,000 AE` | `5 分钟` |
| <ItemLink id="sakuramemorial:sakura_memorial_block" /> | `+32,000,000 AE` | `30 秒` |
| <ItemLink id="sakuramemorial:fathomless_sigil" /> | `+80,000,000 AE` | `10 分钟` |
| <ItemLink id="sakuramemorial:genesis_codex" /> | **`+1,280,000,000 AE`** | **`60 分钟`** |

> 💡 **高阶流体／化学品与跨模组燃料**：聚能塔同时支持本模组高阶流体（<ItemLink id="sakuramemorial:magma_bucket" />、<ItemLink id="sakuramemorial:molten_sakura_bucket" />、<ItemLink id="sakuramemorial:molten_astral_bucket" />、<ItemLink id="sakuramemorial:molten_sakura_memorial_bucket" />、<ItemLink id="sakuramemorial:liquid_memory_bucket" />），以及 **AE2GVT**、**通用机械**（靶丸与化学品）、**Powah**、**龙之研究**、**极限反应堆**、**工业先锋**、**沉浸工程**、**Ad Astra**、**Oritech**、**气动工艺** 等跨模组高阶燃料（完整数值请于 JEI 查看）。

### 3. 三阶冷却液（各阶不可重复）
每个放在核心 8 格槽位的冷却液单元分别装入不同阶级的冷却液（最多同时运作 3 个阶级）。系统会优先消耗最高阶，用完自动降级：

| 优先级 | 冷却液 | 倍率 | 消耗速率 |
| :---: | :--- | :---: | :--- |
| 1 | 三阶：[永冻星霜](../materials/stellar_permafrost.md) ／ UU 物质 *（MekMM）* ／ 氦气 *（Mekanism Elements）* ／ 凛冰溶液 *（ECO）* | **`×64`** ～ `×32` | `50` ～ `125 mB/秒` |
| 2 | 二阶：[幻忆灵泉](../materials/memorial_alloy.md) ／ 不稳定维度气体 *（MekMM）* ／ [霜华灵液](../materials/glacial_prism.md) ／ 极寒凛冰冰淇淋 *（ECOP）* ／ 钠 ／ 氨 | **`×24`** ～ `×8` | `20` ～ `100 mB/秒` |
| 3 | 一阶：[细雪流体](../materials/coins_and_fluids.md) *（含 ECOP 液态细雪）* ／ 氮 ／ 锂 ／ 气态盐水 ／ 氯 ／ 氧 ／ 水 | **`×4`** ～ `×1.5` | `20` ～ `40 mB/秒` |
| — | 无冷却液 | `×1` | 无消耗 |

> 💡 **固体／化学品冷却剂与副产物**：冷却液单元除了液体外，也支持直接输入**固体冷却剂**（如雪球、雪片、雪块、冰、浮冰、蓝冰、干冰、霜华棱晶块等，完整清单与倍率请查看 JEI），以及在安装**通用机械**（及可选的 **Mekanism Elements**）时通过加压管道输入化学品冷却剂，并产出受热副产物（例如**水 → 蒸汽**、**钠 → 过热钠**、**氦 → 过热氦**）。你可以用管道从冷却液单元抽出副产物，或安装**上传单元**直接送回 ME 网络；默认情况下副产物满槽时多余部分不会产出，不会卡住发电冷却。

---

## 第七步：7 阶储能梯度

| 阶级 | 繁樱阶 | 霜华阶 | 星宇阶 | 幻忆阶 | 奇迹阶 | 溟瀚阶 | 创世级 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **单颗容量** | `16P` | `64P` | `256P` | `1E` | `4E` | 约 `9.22E`（上限） | **无限 AE／FE** |

- **可自由叠加（繁樱～溟瀚）**：繁樱阶到溟瀚阶的能量单元都能自由堆叠与混装，总容量直接累加。
- **创世级互斥规则**：只有**创世级**能量单元互斥——同一类型（AE 或 FE）**只能放 1 颗**，也不可与其他同类型单元混装（否则结构无法成型）；装好后会提供无限 AE／FE 并**停用冷却液消耗**。
- **ME 网络直连 FE（Applied Flux）**：只要安装了 **Applied Flux** 且聚能塔已连入 ME 网络，塔内所有 FE 能量单元中的电量都会直接显示并可供 ME 网络存取（无需额外安装上传单元）；安装**创世级 FE 能量单元**时，更会在网络中直接提供无限（`∞`）FE 电源。
- **核心特效**：控制器左侧翼可开关中央核心特效（成型时中央星渊光柱与高空戴森恒星预留区仍需保持净空）；核心会随离线、待机、发电、满电呈现四种视觉状态。
