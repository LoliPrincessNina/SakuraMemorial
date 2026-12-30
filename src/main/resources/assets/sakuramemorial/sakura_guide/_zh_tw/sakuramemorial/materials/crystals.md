---
navigation:
  title: 水晶與珍珠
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
# 水晶與珍珠

## 繁櫻水晶
<ItemImage id="sakuramemorial:sakura_crystal" scale="2" />

| 取得方式 | 說明 |
| :--- | :--- |
| 繁櫻迴流儀（<ModuleLink group="sakuramemorial:dyeing" />） | 繁櫻染料 + 地獄石英 **或** AE2 賽特斯石英水晶 |
| 繁櫻嬗變儀（<ModuleLink group="sakuramemorial:solidification" />） | 250 mB 水 + 1 繁櫻水晶粉 |
| 採集 **繁櫻水晶簇** | 和紫水晶一樣，可吃幸運 |
| 繁櫻培育儀 | 用繁櫻水晶塊或母岩「種」出來（見下方） |

充能後變成 <ItemLink id="sakuramemorial:galvanized_sakura_crystal" />（合金原料）。
粉碎可得 <ItemLink id="sakuramemorial:sakura_crystal_dust" />；9 個普通水晶可壓成 <ItemLink id="sakuramemorial:sakura_crystal_block" />。
**凝能批次收納**：9 個凝能繁櫻水晶可在工作台 **9 合 1** 壓成 <ItemLink id="sakuramemorial:galvanized_sakura_crystal_block" />，隨時也能 **1 拆 9** 拆回 9 個凝能繁櫻水晶，不僅省背包空間，還能用來整塊批次合成 [繁櫻幻憶塊](memorial_alloy.md)！

## 繁櫻珍珠
| 取得方式 | 說明 |
| :--- | :--- |
| 繁櫻迴流儀（染色） | 繁櫻染料 + 終界珍珠 |
| 繁櫻嬗變儀（凝固） | 250 mB 水 + 1 繁櫻珍珠粉 |
| [繁櫻匯鑄儀](../machines/sakura_polymerizer.md)（空白模塊） | **1 → 4 複製**：1 繁櫻珍珠 + 1 繁櫻染料 + 1 繁櫻水晶粉 → **4 繁櫻珍珠** |

充能後變成 <ItemLink id="sakuramemorial:galvanized_sakura_pearl" />（合金原料）。
也有 <ItemLink id="sakuramemorial:sakura_pearl_dust" /> 與 <ItemLink id="sakuramemorial:sakura_pearl_block" />。
**凝能批次收納**：同樣支援在工作台把 9 個凝能繁櫻珍珠 **9 合 1** 合成 <ItemLink id="sakuramemorial:galvanized_sakura_pearl_block" />，或 **1 拆 9** 拆回單顆凝能珍珠。

## 繁櫻水晶母岩（4 個等級）
和 AE2 的賽特斯石英母岩一模一樣的機制：

| 等級 | 方塊 |
| :--- | :--- |
| 破損 | <ItemLink id="sakuramemorial:damaged_budding_sakura_crystal" /> |
| 開裂 | <ItemLink id="sakuramemorial:chipped_budding_sakura_crystal" /> |
| 有瑕 | <ItemLink id="sakuramemorial:flawed_budding_sakura_crystal" /> |
| 無瑕 | <ItemLink id="sakuramemorial:flawless_budding_sakura_crystal" /> |

- 母岩會在旁邊長出 **小型 → 中型 → 大型水晶芽 → 水晶簇**。
- 每次生長，非無瑕的母岩有 **1/12** 的機率退化一級（最後變成普通的繁櫻水晶塊）。
- **無瑕母岩永遠不會退化！**
- 採集水晶芽會掉 **繁櫻水晶粉**；採集水晶簇會掉 **繁櫻水晶**。

### 怎麼取得母岩？
1. **最簡單**：拿 **繁櫻染料右鍵** 世界中的 AE2 賽特斯石英母岩，直接原地轉換！
2. 繁櫻迴流儀（染色）：繁櫻染料 + 同等級 AE2 母岩。
3. 有安裝 ExtendedAE 時，可用 <ModuleLink group="extendedae:crystal_fixer" /> 一步步修復成更高等級。
4. 想把母岩搬家？用 [幻憶手杖](../tools/memorial_staff.md) 就能完整採下（一般挖掘會退化）。

### 用繁櫻培育儀自動化
把繁櫻水晶塊或母岩放進 [繁櫻培育儀](../machines/sakura_germinator.md) 的催化劑槽，**不會被消耗**，就能無限產出：
- 普通水晶塊：每次 1 個水晶／水晶粉。
- **母岩：每次 4 個**，還能解鎖水晶芽、水晶簇的培育模塊。
