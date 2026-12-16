---
navigation:
  title: 繁櫻聚合核心
  icon: sakuramemorial:sakura_fusion_core
  parent: sakuramemorial/index.md
  position: 51
---
# 繁櫻聚合核心

高速 AE2 單方塊超大型合成機器，配備 **9×9（81 格）加總輸入槽** 與 **1×9 直排輸出槽**。核心本體**不再強依賴龍之研究**，可直接製作並透過替換功能槽模塊適配各大模組的高階合成台與多方塊合成。

## 可用模塊與適配體系
- **輸入加總檢索引擎**：自動將 81 格輸入槽內的同類物品按數量加總匹配，無需按形狀擺放。
- **龍之研究（Draconic Evolution）**（4 階逐級向下相容）：
  - <ItemLink id="sakuramemorial:basic_fusion_module" />（合成內含聚合合成核心）、<ItemLink id="sakuramemorial:wyvern_fusion_module" />、<ItemLink id="sakuramemorial:draconic_fusion_module" />、<ItemLink id="sakuramemorial:chaotic_fusion_module" />
- **機械動力（Create）**：<ItemLink id="sakuramemorial:create_mechanical_crafting_module" />（動力合成器）
- **擴展合成（Extended Crafting）**：
  - 4 階合成台模塊（向下相容）：基礎、高級、精英、終極合成台模塊
  - 特殊合成模塊：組合合成模塊、末影合成模塊、通量合成模塊
- **重製無盡貪婪（Re-Avaritia）**：
  - 4 階工作台模塊（向下相容）：幽匿、下界、末地、終極工作台模塊
  - 終極鍛造模塊（`avaritia_smithing_module`）
- **農夫樂事與無盡樂事**：
  - 廚鍋烹飪模塊（`fd_cooking_module`）、終極廚鍋模塊（`avaritia_cooking_module`）

## 適用升級卡效果
支援全系列 4 階加速、並行、能量、容量卡及專用 AE 輸出卡槽。

### 龍研模塊 + 終極能量卡動態電量擴展
當功能槽裝入龍之研究 4 階模塊之一，且升級槽至少裝有 **1 張終極能量卡** 時，內部電量上限與每 tick 吞吐上限（上限 / 100）會依模塊階級動態擴展：
- **基礎模塊**：`2 G AE`（`2,000,000,000 AE`）
- **飛龍模塊**：`200 G AE`（`200,000,000,000 AE`）
- **神龍模塊**：`20 T AE`（`20,000,000,000,000 AE`）
- **混沌模塊**：`2 E AE`（`2,000,000,000,000,000,000 AE`）

移除模塊或終極能量卡時，多餘電量會優先回充至相連的 ME 網絡，剩餘部分安全截斷。

## 合成配方

<RecipeFor id="sakuramemorial:sakura_fusion_core" />
