---
navigation:
  title: 繁櫻幻憶接口
  icon: sakuramemorial:sakura_memorial_interface
  parent: sakuramemorial/machines/index.md
  position: 24
item_ids:
  - sakuramemorial:sakura_memorial_interface
---
# 繁櫻幻憶接口

<ItemImage id="sakuramemorial:sakura_memorial_interface" scale="3" />

擁有 **36 個設定過濾槽 + 36 個內部緩存槽（9×4）** 的超大容量 ME 接口，單槽可安心設定極高的庫存上限。

## 規格一覽
| 項目 | 說明 |
| :--- | :--- |
| 設定 / 緩存槽 | 各 36 格（9×4，支援透過介面長度分頁或全展開） |
| 頻道需求 | **1 頻道** |
| 待機耗電 | 2 AE/t |
| 支援類型 | 物品、流體、繁櫻幻憶特殊材料，以及 Mekanism 化學品（需安裝 Applied Mekanistics） |
| 扳手操作 | 潛行 + 扳手右鍵拆除 |

## 核心功能
- **CPU 優先回流**：外部機器或管道推入產物時，會優先送往等待中的 AE2 合成 CPU 與夢境星盤子 CPU，剩餘數量再存入 ME 網路或本地緩存。
- **多餘物品自動回存**：定期將緩存槽與設定目標對齊，自動把超出設定量的物品／流體送回 CPU 或 ME 儲存。
- **槽位操作**：
  - 手持物品或流體容器點擊設定槽（或直接從 JEI 拖入）即可設定目標；空手點擊清空。
  - 點擊已填充設定槽上方的 **齒輪按鈕**（或中鍵點擊槽位）可開啟精確數量彈窗（支援 `K/M/G/T/P/E` 後綴），也可用滑鼠滾輪微調（`Shift` ±64、`Ctrl` ±1000）。
- **左側翼頁按鈕**：
  - **?** — 開啟本說明頁面
  - **介面長度** — 切換短（1 列 / 4 頁）、中（2 列 / 2 頁）、長（3 列 / 2 頁）或全展開（4 列同屏）
  - **CPU 優先回流** — 開關產物優先返還至合成 CPU
  - **多餘自動回存** — 開關超出設定量的自動回存
  - **優先級** — 開啟優先級面板（`±1 / ±10 / ±100 / ±1000` 或直接輸入）

## 合成
<RecipeFor id="sakuramemorial:sakura_memorial_interface" />
