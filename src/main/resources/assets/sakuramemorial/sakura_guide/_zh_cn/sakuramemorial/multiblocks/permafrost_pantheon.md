---
navigation:
  title: 永冻圣殿
  icon: sakuramemorial:permafrost_pantheon_core
  parent: sakuramemorial/multiblocks/index.md
  position: 3
item_ids:
  - sakuramemorial:permafrost_pantheon_casing
  - sakuramemorial:permafrost_pantheon_blank_unit
  - sakuramemorial:permafrost_pantheon_iridescent_glass
  - sakuramemorial:permafrost_pantheon_core
  - sakuramemorial:permafrost_pantheon_item_input_unit
  - sakuramemorial:permafrost_pantheon_item_output_unit
  - sakuramemorial:permafrost_pantheon_fluid_input_unit
  - sakuramemorial:permafrost_pantheon_fluid_output_unit
  - sakuramemorial:permafrost_pantheon_pattern_unit
  - sakuramemorial:permafrost_pantheon_module_unit
  - sakuramemorial:permafrost_pantheon_catalyst_unit
  - sakuramemorial:permafrost_pantheon_upload_unit
  - sakuramemorial:permafrost_pantheon_link_unit
  - sakuramemorial:permafrost_pantheon_anchor_unit
  - sakuramemorial:permafrost_pantheon_speed_unit_sakura
  - sakuramemorial:permafrost_pantheon_speed_unit_glacial
  - sakuramemorial:permafrost_pantheon_speed_unit_astral
  - sakuramemorial:permafrost_pantheon_speed_unit_memorial
  - sakuramemorial:permafrost_pantheon_speed_unit_miracle
  - sakuramemorial:permafrost_pantheon_speed_unit_fathomless
  - sakuramemorial:permafrost_pantheon_speed_unit_genesis
  - sakuramemorial:permafrost_pantheon_parallel_unit_sakura
  - sakuramemorial:permafrost_pantheon_parallel_unit_glacial
  - sakuramemorial:permafrost_pantheon_parallel_unit_astral
  - sakuramemorial:permafrost_pantheon_parallel_unit_memorial
  - sakuramemorial:permafrost_pantheon_parallel_unit_miracle
  - sakuramemorial:permafrost_pantheon_parallel_unit_fathomless
  - sakuramemorial:permafrost_pantheon_parallel_unit_genesis
  - sakuramemorial:permafrost_pantheon_thread_unit_sakura
  - sakuramemorial:permafrost_pantheon_thread_unit_glacial
  - sakuramemorial:permafrost_pantheon_thread_unit_astral
  - sakuramemorial:permafrost_pantheon_thread_unit_memorial
  - sakuramemorial:permafrost_pantheon_thread_unit_miracle
  - sakuramemorial:permafrost_pantheon_thread_unit_fathomless
  - sakuramemorial:permafrost_pantheon_thread_unit_genesis
  - sakuramemorial:permafrost_pantheon_lightning_collapse_matrix_unit
  - sakuramemorial:permafrost_pantheon_multiplication_unit
---
# 永冻圣殿

<Row gap="6">
  <ItemImage id="sakuramemorial:permafrost_pantheon_core" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_iridescent_glass" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_pattern_unit" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_module_unit" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_speed_unit_genesis" scale="2" />
</Row>

**永冻圣殿** 是一座 `47 × 46 × 47` 的冰晶巨碑大圣堂造型终局全能加工神殿，搭配 [幻梦法杖](dreamwand.md) 投影并自动搭建，就能一路从手动起步升级到 **创世级瞬间直出**！

---

## 第一步：起步顺序

即使还没做好样板单元，也能先启动永冻圣殿：

1. 先准备好圣殿外壳、空白单元、虹彩琉璃、**永冻圣殿核心**与物品／流体输入输出单元。
2. 搭建完成并连入 ME 网络，确认中央祭坛与光柱预留空间保持空气。
3. 把原料直接放进输入单元手动合成第一颗 <ItemLink id="sakuramemorial:permafrost_pantheon_pattern_unit" />，再装到神龛墙上开启 AE 自动合成。

| 方块 | 合成地点 | 作用说明 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:permafrost_pantheon_casing" /> | [繁樱匠作站](../machines/sakura_forger.md) | 圣殿主体外壳 |
| <ItemLink id="sakuramemorial:permafrost_pantheon_blank_unit" /> | [繁樱匠作站](../machines/sakura_forger.md) | 用来填满暂时空着的功能墙或槽位 |
| <ItemLink id="sakuramemorial:permafrost_pantheon_iridescent_glass" /> | [繁樱回流仪](../machines/sakura_refluentor.md) | 圣殿高窗与穹顶玻璃 |
| <ItemLink id="sakuramemorial:permafrost_pantheon_core" /> | [繁樱构筑仪](../machines/sakura_fabricator.md) | 主控核心，联网时整座圣殿只占 **1 个 AE 频道** |
| 物品／流体输入输出单元 | [繁樱织梦仪](../machines/sakura_dreamweaver.md) | 27 格物品与 `1,024,000 mB` 流体缓冲（各需 1 个繁樱幻忆接口） |
| <ItemLink id="sakuramemorial:permafrost_pantheon_link_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_anchor_unit" /> | **永冻圣殿（基础）** | 量子联网（`22 AE/t`）与区块强制加载（`80 + n(n+1)/2 AE/t`） |
| **繁樱阶** 速度・并行・线程单元 | **永冻圣殿（基础）** | 入门效能单元（需 **`侍祭·繁樱誓章`**） |
| <ItemLink id="sakuramemorial:permafrost_pantheon_pattern_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_module_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_catalyst_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_upload_unit" /> | **永冻圣殿（基础）** | 各提供 **54 格**样板、模块、催化剂槽位，以及自动上传样板功能（样板单元需 1 个繁樱幻忆样板供应器） |
| **霜华阶～奇迹阶** 效能单元 | **永冻圣殿（前一阶）** | 每一阶须先在前一阶圣殿祝圣对应 **信仰圣物**（司祭·霜华圣徽 → 星使·星宇圣印 → 圣徒·幻忆圣匣 → 神谕·奇迹圣冕） |
| **溟瀚阶～创世级** 效能单元 | **永冻圣殿（奇迹阶／满配溟瀚）** | 溟瀚阶需 `溟瀚铭印`；创世级需满配溟瀚圣殿与 `1` 本 <ItemLink id="sakuramemorial:genesis_codex" /> + 对应溟瀚阶单元 |

> ✨ **专属副产源质 — 众生愿力**：永冻圣殿每完成 **`32` 次** 加工批次，会自动向 ME 网络注入 **`1,000` 众生愿力**（可在服务器配置调整）。此外，奇迹物质增殖、奇迹晶圆与奇迹处理器皆在 **幻忆阶圣殿** 中合成；**奇迹硬币** 需放入 `硬币模具` 并以 **`1` 顶神谕·奇迹圣冕 + `16` 奇迹物质** 锻造 `16` 枚。

---

## 第二步：6 格核心功能槽、联网与区块加载

- **核心正上方（6 格可互换核心功能槽）**：专用于放置**速度、并行、线程、上传、链结、锚点单元**（同一类别上限 **1 颗**），空位可填**空白单元**。
- **前排 I/O 最外侧左右（2 格可互换联动扩展槽）**：未使用时保持**永冻圣殿外壳**即可（不影响满配判定），安装对应联动模组时可换上：
  - <ItemLink id="sakuramemorial:permafrost_pantheon_lightning_collapse_matrix_unit" /> *（安装 AE2 闪电科技时可用，幻忆阶圣殿合成；允许以 `8 高压 → 1 极高压` 闪电替代）*
  - <ItemLink id="sakuramemorial:permafrost_pantheon_multiplication_unit" /> *（安装数据能源时可用，满配溟瀚圣殿合成；对应配方 `2×` 产出／`1.5×` 耗电）*

- **联网方式（成型非必填，联网必填）**：右键 <ItemLink id="sakuramemorial:permafrost_pantheon_link_unit" /> 放入配对好的**量子纠缠奇点**（可与 AE2 量子桥或其他多方块的链结单元配对；占 **1 个 AE 频道**、`22 AE/t`）。
- **区块加载（选填）**：安装 <ItemLink id="sakuramemorial:permafrost_pantheon_anchor_unit" />，成型且在线时仅强制加载圣殿所占区块（`80 + n(n+1)/2 AE/t`，短暂断电保有 10 秒缓冲）。
- **样板自动上传**：装上 <ItemLink id="sakuramemorial:permafrost_pantheon_upload_unit" /> 后可自动拉取 ME 网络中的合法处理样板，并解锁样板编码终端（含无线终端）的**上传至圣殿**按钮。

---

## 第三步：单元摆放与支持加工范围

### 1. 北侧“凛冬王座”主祭坛（面对核心由左到右）
- **前排**：`[ 联动槽 ] [ 流体输入 ] [ 物品输入 ] [ 永冻圣殿核心 ] [ 物品输出 ] [ 流体输出 ] [ 联动槽 ]`
- **上排**：`[ 核心槽 ] [ 核心槽 ] [ 核心槽 ] [ 冰晶棱光块 ] [ 核心槽 ] [ 核心槽 ] [ 核心槽 ]`
- 4 个输入／输出接口位置可用**空白单元**或**永冻圣殿外壳**代替。
- **严格满配终局配方**：
  - 合成 <ItemLink id="sakuramemorial:genesis_codex" /> 时，须满足速度／并行／线程**全为溟瀚阶以上**、整座圣殿 **0 空白单元**、**288 格神龛全数填满**样板／模块／催化剂单元，且 **4 个接口位全部换成永冻圣殿外壳**。
  - 合成 <ItemLink id="sakuramemorial:creative_sakura_memorial_cell" /> 或 <ItemLink id="ae2:creative_energy_cell" /> 须满足相同满配规则，且速度／并行／线程**全为创世级**（创造元件需 `1` 本创世原典、全部 `12` 种专属源质各 `65,536`、`幻忆秘阁环境精华无限单元` 与 `幻忆秘阁圣构无限单元` 各 `1` 座；详见 **[创世原典](../materials/genesis.md)**）。

### 2. 四象限双层冰晶神龛回廊（4 区 × 72 格 = 共 288 格）
- 圣殿四个象限各设一座 `1F + 2F` 双层神龛回廊（每区包含两面正交的 `6×3` 墙面，每层仅 3 格高免跳跃即可轻松点击，并附四座对称冰梯直通二楼；四区合计 **288 格共享槽位**）。
- 可自由混装**样板单元**（每颗 54 格，上限可达 `15,552` 张样板）、**模块单元**（54 格）、**催化剂单元**（54 格，可放入配方中不消耗的催熟水晶、种子、树苗、模具等催化物，写样板时就不用塞入或回收）或**空白单元**，所有格子必须填满。
- **样板异常诊断**：打开样板单元时，异常样板会以彩色边框标示（**红框**＝不支持、**黄框**＝缺少对应模块、**橘框**＝缺少对应催化剂）；按住 **Shift** 可查看原始样板。
- **全能加工范围**：支持所有永冻圣殿专属配方（含物品、流体、特殊材料与通用机械化学品）、各模块型繁樱机器（繁樱聚能仪、繁樱凝能仪、繁樱汐影仪、繁樱碎星仪除外）、内置繁樱混合仪／繁樱灌装站／繁樱真空站配方、繁樱百汇仪交易、繁樱共鸣仪转换与跨模组模块配方。一般不需要模块的配方可直接执行，不需额外放入空白模块。
- **配方阶级门槛**：部分高阶专属配方要求速度、并行与线程三项单元皆达到指定阶级以上，可在 JEI 中查看对应需求。
- 内置 5 种后期基础材料**批量量产配方**（繁樱水晶块 ×32、繁樱珍珠块 ×32、繁樱块 ×32、霜华灵髓块 ×32、星宇块 ×16）。

| 阶级 | 速度（单次耗时） | 并行上限 | 同时任务数（线程） |
| :--- | :---: | :---: | :---: |
| 无单元（基础） | `12.5 秒` | `64` | `1` |
| **繁樱阶** | `10 秒` | `256` | `4` |
| **霜华阶** | `8 秒` | `2,048` | `16` |
| **星宇阶** | `5 秒` | `16,384` | `64` |
| **幻忆阶** | `2.5 秒` | `262,144` | `256` |
| **奇迹阶** | `0.25 秒` | `1,048,576` | `1,024` |
| **溟瀚阶** | `0.05 秒`（`1t`） | 近乎无限 | 极高 |
| **创世级** | **瞬间完成（一般产物 ×4）** | 无限级 | 无限级 |

---

## 第四步：创世速度 ×4 与豁免清单

安装**创世速度单元**后，一般合法样板会跳过等待并产出 **4 倍**结果。以下产物固定维持 **1 倍**：
1. <ItemLink id="sakuramemorial:genesis_codex" />
2. 任意多方块的创世级单元、<ItemLink id="sakuramemorial:energy_cell_genesis" /> 以及四种创世级升级卡（加速／并行／能量／容量）
3. <ItemLink id="sakuramemorial:creative_sakura_memorial_cell" />
4. 物品 ID 中含有 `creative` 的创造级产物

---

## 第五步：供电、防护与特效开关

- **ME 网络供电与保留电量**：永冻圣殿直接使用相连 ME 网络的电量，核心界面左侧栏（`[?] → [界面高度] → [特效] → [ME 保留电量]`）可设定**至少保留的 AE 电量**，只有超过保留线的部分才会用于合成，避免基地断电。
- **合成核心优先**：样板加工完成后会优先直接交付给等待中的 AE2 合成核心（含织梦星盘子核心），多余产物才会存入 ME 存储。
- **原地替换与生怪防护**：手持任意兼容的圣殿单元右键空白单元或外壳占位格即可直接原地替换；成型后的圣殿也会自动阻止敌对与可反击中立生物在范围内及顶部生成。
- **特效开关**：可在核心界面开关光柱与粒子特效；但成型时中央祭坛预留空间仍必须保持净空。
- **排查方式**：右键核心或用 Jade 查看，会显示精确的缺漏坐标或单元冲突提示。
