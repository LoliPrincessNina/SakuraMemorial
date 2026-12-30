---
navigation:
  title: 繁樱幻梦仙境
  icon: sakuramemorial:sakura_wonderland_core
  parent: sakuramemorial/multiblocks/index.md
  position: 5
item_ids:
  - sakuramemorial:sakura_wonderland_border_block
  - sakuramemorial:sakura_wonderland_border_barrier
  - sakuramemorial:sakura_wonderland_core
  - sakuramemorial:sakura_wonderland_blank_unit
  - sakuramemorial:sakura_wonderland_pattern_unit
  - sakuramemorial:sakura_wonderland_upload_unit
  - sakuramemorial:sakura_wonderland_link_unit
  - sakuramemorial:sakura_wonderland_anchor_unit
  - sakuramemorial:sakura_wonderland_speed_unit_sakura
  - sakuramemorial:sakura_wonderland_speed_unit_glacial
  - sakuramemorial:sakura_wonderland_speed_unit_astral
  - sakuramemorial:sakura_wonderland_speed_unit_memorial
  - sakuramemorial:sakura_wonderland_speed_unit_miracle
  - sakuramemorial:sakura_wonderland_speed_unit_fathomless
  - sakuramemorial:sakura_wonderland_speed_unit_genesis
  - sakuramemorial:sakura_wonderland_parallel_unit_sakura
  - sakuramemorial:sakura_wonderland_parallel_unit_glacial
  - sakuramemorial:sakura_wonderland_parallel_unit_astral
  - sakuramemorial:sakura_wonderland_parallel_unit_memorial
  - sakuramemorial:sakura_wonderland_parallel_unit_miracle
  - sakuramemorial:sakura_wonderland_parallel_unit_fathomless
  - sakuramemorial:sakura_wonderland_parallel_unit_genesis
  - sakuramemorial:sakura_wonderland_thread_unit_sakura
  - sakuramemorial:sakura_wonderland_thread_unit_glacial
  - sakuramemorial:sakura_wonderland_thread_unit_astral
  - sakuramemorial:sakura_wonderland_thread_unit_memorial
  - sakuramemorial:sakura_wonderland_thread_unit_miracle
  - sakuramemorial:sakura_wonderland_thread_unit_fathomless
  - sakuramemorial:sakura_wonderland_thread_unit_genesis
---
# 繁樱幻梦仙境

<Row gap="6">
  <ItemImage id="sakuramemorial:sakura_wonderland_core" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_pattern_unit" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_upload_unit" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_speed_unit_genesis" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_border_block" scale="2" />
</Row>

**繁樱幻梦仙境** 是一座 `47 × 48 × 47` 的终局分子装配矩阵（疯帽匠的繁樱午茶亭），最多可放入 **`15,552` 张分子装配样板**（四座 L 形扑克花色花廊，共 **`288` 格**样板单元槽），并支持自动上传样板、泣雪催化与副产繁樱幻忆。

---

## 第一步：边界方块、联网与区块加载

- **边界方块与透明结界**：免疫爆炸与凋零，生存模式下需使用已充能的 <ItemLink id="sakuramemorial:cosmilite_omni_tool" /> 才能破坏；手持工具或边界结界时可看见结界轮廓。
- **单一入口与封闭穹顶**：穹顶由边界结界完整封闭，仅正面留有入口；结构木柱使用去皮樱花原木以防止误去皮。
- **中央祭坛（核心周围 8 格可互换槽）**：围绕 <ItemLink id="sakuramemorial:sakura_wonderland_core" /> 的 **8 个槽位**完全可以自由互换，按需放入**速度、并行、线程、上传、链结、锚点单元**（每类至多 **1 颗**），空位请填入**空白单元**或**边界方块**：
  - **联网方式（成型非必填，联网必填）**：右键 <ItemLink id="sakuramemorial:sakura_wonderland_link_unit" /> 放入配对好的**量子纠缠奇点**即可接入 ME 网络（唯一联网方式，占 **1 个 AE 频道**、`22 AE/t`）。
  - **区块加载（选填）**：安装 <ItemLink id="sakuramemorial:sakura_wonderland_anchor_unit" />，成型且在线时仅强制加载仙境所占区块（`80 + n(n+1)/2 AE/t`，短暂断电保有 10 秒缓冲）。
- **左侧栏按钮**：`[?]（GuideME）` → `[界面高度]` → `[特效]` → `[ME 保留电量]` → `[泣雪催化]` → `[清除非法样板]`；预留的中央特效空间在成型时需保持净空。

---

## 第二步：花廊槽位与快捷操作

- **花廊墙（共 288 格）**：四象限八面 `9×4` 花廊共可放置 `288` 颗 <ItemLink id="sakuramemorial:sakura_wonderland_pattern_unit" />（每颗 **54 张**分子装配样板，支持工作台、切石、锻造等分子装配样板，合计 **`15,552` 张**），会自动显示在 AE 样板访问终端。
- **快速投样与终端上传**：可将编码好的样板直接点入核心界面的快速投入槽自动分配到空位（自动跳过去重）；装有上传单元时，也可在样板编码终端（含无线终端）点击**上传至仙境**按钮一键上传。
- **原地替换与快捷打开**：手持兼容单元右键空白单元或边界方块即可原地替换；右键任意成型功能单元（样板与链结单元除外）皆可直接打开核心界面。

---

## 第三步：单元数值表

所有仙境方块皆在 [永冻圣殿](permafrost_pantheon.md) 合成：边界方块、透明结界、空白单元、样板单元（需 1 个繁樱幻忆样板供应器）、上传单元、链结单元与锚点单元只需**基础圣殿**；**核心**需**幻忆阶**圣殿；**繁樱～溟瀚阶**效能单元须对应**同阶圣殿**，**创世级**则需**创世级满配圣殿**。

| 阶级 | 单次耗时 | 并行上限 | 同时任务数（线程） | 合成地点 |
| :--- | :---: | :---: | :---: | :---: |
| 空白单元 | `10 秒` | `1` | `1` | 永冻圣殿（基础） |
| **繁樱阶** | `5 秒` | `64` | `4` | 永冻圣殿（繁樱阶） |
| **霜华阶** | `2.5 秒` | `512` | `16` | 永冻圣殿（霜华阶） |
| **星宇阶** | `1.25 秒` | `4,096` | `64` | 永冻圣殿（星宇阶） |
| **幻忆阶** | `0.5 秒` | `32,768` | `256` | 永冻圣殿（幻忆阶） |
| **奇迹阶** | `0.25 秒` | `262,144` | `1,024` | 永冻圣殿（奇迹阶） |
| **溟瀚阶** | `0.05 秒`（`1t` 直出） | 近乎无限 | 极高 | 永冻圣殿（溟瀚阶） |
| **创世级** | **瞬间完成（一般产物 ×4）** | 无限级 | 无限级 | 永冻圣殿（创世满配；`1` 本创世原典 + 对应溟瀚阶单元） |

> ⚠️ 安装**创世速度单元**时，<ItemLink id="sakuramemorial:genesis_codex" />、任意创世级多方块单元、<ItemLink id="sakuramemorial:energy_cell_genesis" />、四种创世级升级卡、<ItemLink id="sakuramemorial:creative_sakura_memorial_cell" /> 以及 ID 含 `creative` 的创造级产物固定维持 **1 倍**产量。

---

## 第四步：泣雪催化、耗电、防护与自动上传

- **泣雪催化**：开启后，对空白～奇迹阶单元每启动一个新线程／批次消耗 **`100` 泣霜结晶**，将速度、并行与线程效果提升一阶（泣霜结晶不足时会自动恢复原阶；溟瀚阶与创世级不消耗）。
- **耗电与 ME 保留电量**：核心待机消耗 `100 AE/t`（另加链结 `+22 AE/t` 与锚点 `+80 + n(n+1)/2 AE/t`），每次合成消耗 `10 AE`；核心界面可设定**至少保留的 AE 电量**，只有高于保留线的电量会被用于合成。
- **副产物**：每完成 `64` 次合成，会自动向 ME 网络注入 `1,000` 繁樱幻忆。
- **自动上传、白名单样板转移、清理与生怪防护**：装上 <ItemLink id="sakuramemorial:sakura_wonderland_upload_unit" /> 后会在 ME 库存变化时自动把可用的分子装配样板拉入空槽并跳过重复样板。若你原本已把样板放在其他供应器中，可以在核心界面左侧点选**“白名单样板转移”**按钮，填写允许拉取的模组 ID（以逗号分隔，例如 `ae2,extendedae,ae2cs`）并可设定每 tick 转移速度（默认 `16`，上限 `1,024`），即可将这些模组供应器内可用的分子装配样板安全移入仙境（转移期间会在界面与 Jade 显示实时进度，转完后自动消失），同时避免误动其他多方块机器。若数据包变动导致样板失效，可在核心或样板单元界面点选**“清除非法样板”**一键取出。成型后的仙境也会自动阻止敌对与中立生物在范围内及顶部生成。

---

## 第五步：前往“爱丽丝梦游仙境”
当已成型的繁樱幻梦仙境，其**速度、并行与线程单元**均实体达到**幻忆阶**以上时，把一只**仙境白兔**（使用 <ItemLink id="sakuramemorial:white_rabbit_egg" /> 召唤）带进凉亭，并在核心周围摆放一张**粉红色床**。无论白天或黑夜，右键躺上粉红色床即可随着白兔入梦进入全新维度 **爱丽丝梦游仙境**！详情请见 [爱丽丝梦游仙境](../alice_in_wonderland/index.md)。
