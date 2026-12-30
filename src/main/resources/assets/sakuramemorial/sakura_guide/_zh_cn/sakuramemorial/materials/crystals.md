---
navigation:
  title: 水晶与珍珠
  icon: sakuramemorial:sakura_crystal
  parent: sakuramemorial/materials/index.md
  position: 2
item_ids:
  - sakuramemorial:sakura_crystal
  - sakuramemorial:galvanized_sakura_crystal
  - sakuramemorial:sakura_crystal_dust
  - sakuramemorial:sakura_crystal_block
  - sakuramemorial:galvanized_sakura_crystal_block
  - sakuramemorial:sakura_pearl
  - sakuramemorial:galvanized_sakura_pearl
  - sakuramemorial:sakura_pearl_dust
  - sakuramemorial:sakura_pearl_block
  - sakuramemorial:galvanized_sakura_pearl_block
  - sakuramemorial:damaged_budding_sakura_crystal
  - sakuramemorial:chipped_budding_sakura_crystal
  - sakuramemorial:flawed_budding_sakura_crystal
  - sakuramemorial:flawless_budding_sakura_crystal
  - sakuramemorial:small_sakura_crystal_bud
  - sakuramemorial:medium_sakura_crystal_bud
  - sakuramemorial:large_sakura_crystal_bud
  - sakuramemorial:sakura_crystal_cluster
---
# 水晶与珍珠

## 繁樱水晶
<ItemImage id="sakuramemorial:sakura_crystal" scale="2" />

| 取得方式 | 说明 |
| :--- | :--- |
| 繁樱回流仪（<ModuleLink group="sakuramemorial:dyeing" />） | 繁樱染料 + 下界石英 **或** AE2 赛特斯石英水晶 |
| 繁樱嬗变仪（<ModuleLink group="sakuramemorial:solidification" />） | 250 mB 水 + 1 繁樱水晶粉 |
| 采集 **繁樱水晶簇** | 和紫水晶一样，可吃时运 |
| 繁樱培育仪 | 用繁樱水晶块或母岩“种”出来（见下方） |

充能后变成 <ItemLink id="sakuramemorial:galvanized_sakura_crystal" />（合金原料）。
粉碎可得 <ItemLink id="sakuramemorial:sakura_crystal_dust" />；9 个普通水晶可压成 <ItemLink id="sakuramemorial:sakura_crystal_block" />。
**凝能批量收纳**：9 个凝能繁樱水晶可在工作台 **9 合 1** 压成 <ItemLink id="sakuramemorial:galvanized_sakura_crystal_block" />，随时也能 **1 拆 9** 拆回 9 个凝能繁樱水晶，不仅省背包空间，还能用来整块批量合成 [繁樱幻忆块](memorial_alloy.md)！

## 繁樱珍珠
| 取得方式 | 说明 |
| :--- | :--- |
| 繁樱回流仪（染色） | 繁樱染料 + 末影珍珠 |
| 繁樱嬗变仪（凝固） | 250 mB 水 + 1 繁樱珍珠粉 |
| [繁樱汇铸仪](../machines/sakura_polymerizer.md)（空白模块） | **1 → 4 复制**：1 繁樱珍珠 + 1 繁樱染料 + 1 繁樱水晶粉 → **4 繁樱珍珠** |

充能后变成 <ItemLink id="sakuramemorial:galvanized_sakura_pearl" />（合金原料）。
也有 <ItemLink id="sakuramemorial:sakura_pearl_dust" /> 与 <ItemLink id="sakuramemorial:sakura_pearl_block" />。
**凝能批量收纳**：同样支持在工作台把 9 个凝能繁樱珍珠 **9 合 1** 合成 <ItemLink id="sakuramemorial:galvanized_sakura_pearl_block" />，或 **1 拆 9** 拆回单颗凝能珍珠。

## 繁樱水晶母岩（4 个等级）
和 AE2 的赛特斯石英母岩一模一样的机制：

| 等级 | 方块 |
| :--- | :--- |
| 破损 | <ItemLink id="sakuramemorial:damaged_budding_sakura_crystal" /> |
| 开裂 | <ItemLink id="sakuramemorial:chipped_budding_sakura_crystal" /> |
| 有瑕 | <ItemLink id="sakuramemorial:flawed_budding_sakura_crystal" /> |
| 无瑕 | <ItemLink id="sakuramemorial:flawless_budding_sakura_crystal" /> |

- 母岩会在旁边长出 **小型 → 中型 → 大型水晶芽 → 水晶簇**。
- 每次生长，非无瑕的母岩有 **1/12** 的机率退化一级（最后变成普通的繁樱水晶块）。
- **无瑕母岩永远不会退化！**
- 采集水晶芽会掉 **繁樱水晶粉**；采集水晶簇会掉 **繁樱水晶**。

### 怎么取得母岩？
1. **最简单**：拿 **繁樱染料右键** 世界中的 AE2 赛特斯石英母岩，直接原地转换！
2. 繁樱回流仪（染色）：繁樱染料 + 同等级 AE2 母岩。
3. 有安装 ExtendedAE 时，可用 <ModuleLink group="extendedae:crystal_fixer" /> 一步步修复成更高等级。
4. 想把母岩搬家？用 [幻忆手杖](../tools/memorial_staff.md) 就能完整采下（一般挖掘会退化）。

### 用繁樱培育仪自动化
把繁樱水晶块或母岩放进 [繁樱培育仪](../machines/sakura_germinator.md) 的催化剂槽，**不会被消耗**，就能无限产出：
- 普通水晶块：每次 1 个水晶／水晶粉。
- **母岩：每次 4 个**，还能解锁水晶芽、水晶簇的培育模块。
