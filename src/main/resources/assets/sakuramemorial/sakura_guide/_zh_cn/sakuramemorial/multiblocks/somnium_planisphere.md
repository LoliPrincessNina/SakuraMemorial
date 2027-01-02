---
navigation:
  title: 织梦星盘
  icon: sakuramemorial:somnium_planisphere_core
  parent: sakuramemorial/multiblocks/index.md
  position: 4
item_ids:
  - sakuramemorial:somnium_planisphere_casing
  - sakuramemorial:somnium_planisphere_core
  - sakuramemorial:somnium_planisphere_blank_unit
  - sakuramemorial:somnium_planisphere_storage_unit_sakura
  - sakuramemorial:somnium_planisphere_storage_unit_glacial
  - sakuramemorial:somnium_planisphere_storage_unit_astral
  - sakuramemorial:somnium_planisphere_storage_unit_memorial
  - sakuramemorial:somnium_planisphere_storage_unit_miracle
  - sakuramemorial:somnium_planisphere_storage_unit_fathomless
  - sakuramemorial:somnium_planisphere_storage_unit_genesis
  - sakuramemorial:somnium_planisphere_parallel_unit_sakura
  - sakuramemorial:somnium_planisphere_parallel_unit_glacial
  - sakuramemorial:somnium_planisphere_parallel_unit_astral
  - sakuramemorial:somnium_planisphere_parallel_unit_memorial
  - sakuramemorial:somnium_planisphere_parallel_unit_miracle
  - sakuramemorial:somnium_planisphere_parallel_unit_fathomless
  - sakuramemorial:somnium_planisphere_parallel_unit_genesis
  - sakuramemorial:somnium_planisphere_thread_unit
  - sakuramemorial:somnium_planisphere_link_unit
  - sakuramemorial:somnium_planisphere_anchor_unit
  - sakuramemorial:somnium_planisphere_ignore_component_unit
---
# 织梦星盘

<Row gap="6">
  <ItemImage id="sakuramemorial:somnium_planisphere_core" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_casing" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_storage_unit_genesis" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_parallel_unit_genesis" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_thread_unit" scale="2" />
</Row>

**织梦星盘** 是一座 `47 × 44 × 47` 的开放式银河紫星晷造型 **AE2 动态分裂合成核心**，并支持**循环自动合成**。只需要这一座结构，就能依照下单需求自动分裂出独立子核心，而且纯电驱动、不需冷却液。

---

## 第一步：结构、联网与区块加载

1. **中央悬浮星盘主控与桥口核心槽（8 格可互换核心槽）**：<ItemLink id="sakuramemorial:somnium_planisphere_core" /> 搭乘精致的悬浮小星舟镇守在中央星云水池正上方（站在二楼中空圆环四方的水晶护栏边即可直接右键打开界面，免搭桥也免飞行）。二楼四座主星桥桥口两侧共有 **8 格可自由互换的核心槽**（对称分布，走路即可轻松替换），按需放入**并行单元、线程单元、链结单元**（上限 1 个）与**锚点单元**（上限 1 个），空位以**空白单元**或**织梦星盘外壳**补齐：
   - **联网方式（成型非必填，联网必填）**：右键 <ItemLink id="sakuramemorial:somnium_planisphere_link_unit" /> 放入配对好的**量子纠缠奇点**即可接入 ME 网络（唯一联网方式，占 **1 个 AE 频道**、`22 AE/t`）。
   - **区块加载（选填）**：安装 <ItemLink id="sakuramemorial:somnium_planisphere_anchor_unit" />，成型且在线时仅强制加载星盘所占区块（`80 + n(n+1)/2 AE/t`，短暂断电保有 10 秒缓冲）。
2. **双区槽位配置（共 64 格）**：
   - **上层中空圆环观星台（16 座星晶基座）**：环绕中央银河星池的 `16` 座对称莲萼基座。
   - **外圈低矮弧形护墙（48 格双联拱龛）**：四个象限各 `6` 组双格拱龛，提供充足空间放置大量 <ItemLink id="sakuramemorial:somnium_planisphere_ignore_component_unit" />。
   - 两区槽位皆可自由混放**算力单元**、<ItemLink id="sakuramemorial:somnium_planisphere_ignore_component_unit" /> 或 <ItemLink id="sakuramemorial:somnium_planisphere_blank_unit" />；全结构算力总和须严格低于当前最高阶的下一阶上限。
3. **界面操作与中央星核**：
   - **左侧栏按钮**：`[?]（GuideME）` → `[界面高度]` → `[特效]` → `[下单模式]` → `[+ 新建订单]` → `[全部取消]`（3.5 秒内连点两次取消全部子核心）。
   - **快捷与循环合成**：右键任意成型功能单元（链结单元除外）皆可打开状态界面，可单独暂停／继续或取消子核心；AE2 合成终端也会在星盘为唯一可用核心时自动跳转至星盘下单界面，支持循环合成计划、无限与创造存储元件识别，以及过载样板开启忽略耐久度、附魔等附加数据（NBT）时的输入输出比对。
   - **混搭护栏与动线**：四座主星桥两侧配有连续的**星宇墙**护栏，二楼中空圆环内圈配有连续的**繁樱水晶墙**护栏，四个对角角落设有阶梯可安全往返一楼星盘广场与外圈步道。
   - 中央预留的特效空间在成型时需保持净空。

---

## 第二步：功能单元数值与规则

所有织梦星盘组件皆在 [永冻圣殿](permafrost_pantheon.md) 合成：外壳、空白单元、链结单元、锚点单元与无视组件单元只需**基础圣殿**；**核心**需**幻忆阶**圣殿与 `圣徒·幻忆圣匣`；**线程单元**需**奇迹阶**圣殿与 `神谕·奇迹圣冕`；**繁樱阶～奇迹阶**算力与并行单元须对应**同阶圣殿与对应信仰圣物**；**溟瀚阶**需 `溟瀚铭印`；**创世级**升级则需**创世级满配圣殿**（`1` 本 <ItemLink id="sakuramemorial:genesis_codex" /> + 对应溟瀚阶单元）。

> 🌌 **专属副产源质 — 星河残梦**：织梦星盘每向机器发配 **`64` 组** 样板材料（对应 64 次样板产出），会自动向 ME 网络注入 **`1,000` 星河残梦**（可在服务器配置调整）。

### 1. 算力单元
| 等级 | 单颗算力 | 执行时扣减 | 叠加规则（全结构算力总和） |
| :--- | :---: | :---: | :--- |
| 繁樱阶 | `256 MB` | 是 | 严格小于 `< 64 GB` |
| 霜华阶 | `64 GB` | 是 | 严格小于 `< 256 TB` |
| 星宇阶 | `256 TB` | 是 | 严格小于 `< 64 PB` |
| 幻忆阶 | `64 PB` | 是 | 严格小于 `< 约 9.22 EB` |
| 奇迹阶 | `8 EB` | 是 | 严格小于 `< 约 9.22 EB`（最多 1 颗奇迹阶单元） |
| 溟瀚阶 | **无限算力池** | **否** | **互斥：全结构限放 1 颗** |
| 创世级 | **无限算力池** | **否** | **互斥：全结构限放 1 颗** |

### 2. 并行单元（只取最高阶，不叠加）
| 无单元 | 繁樱阶 | 霜华阶 | 星宇阶 | 幻忆阶 | 奇迹阶 | 溟瀚阶 | 创世级 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| `64` | `1,024` | `16,384` | `262,144` | `4,194,304` | `67,108,864` | 近乎无限 | 无限级 |

### 3. 线程单元
- **未安装**：最多同时执行 **4** 个独立合成任务。
- **安装 <ItemLink id="sakuramemorial:somnium_planisphere_thread_unit" />**：可同时执行几乎无上限的合成任务（线程单元只有单一阶级）。

### 4. 无视组件单元与特殊配方处理
- **安装 <ItemLink id="sakuramemorial:somnium_planisphere_ignore_component_unit" />**：右键打开 **54 格白名单**（支持手持点击、Shift+点击背包物品或直接从 JEI 拖入；本模组所有模块无法加入）。星盘在合成白名单内的物品时，会忽略耐久度、附魔等组件（NBT），只要物品种类正确就会自动发配与回收——非常适合需要**消耗工具耐久**（例如工程师锤敲金属板）的自动合成。
- **剩余容器与不消耗催化剂**：像水桶、水瓶等合成后留下的容器会自动归还至 ME 网络；若配方使用**完全不消耗耐久的催化剂**（例如大师灌注水晶）并交由 [繁樱幻梦仙境](sakura_wonderland.md) 执行，只要备好 1 颗催化剂，星盘就会依仙境的并行上限一次同时完成多笔合成。

---

## 第三步：耗电与防护说明

- **核心待机**：固定 **`100 AE/t`**（`2,000 AE／秒`）。
- **核心运作中**：同时有 `N` 个任务时，消耗 **`6,400 × N AE/t`**（`128,000 × N AE／秒`，取代待机耗电）。
- **额外单元维持费**：安装链结单元额外 `+22 AE/t`，安装锚点单元额外 `+80 + n(n+1)/2 AE/t`。
- **生怪防护与排查**：成型后的星盘会自动阻止敌对与中立生物在范围内及顶部生成；若显示未成型，右键控制器或用 Jade 查看即可看到缺漏方块、阻挡位置或算力互斥提示。
