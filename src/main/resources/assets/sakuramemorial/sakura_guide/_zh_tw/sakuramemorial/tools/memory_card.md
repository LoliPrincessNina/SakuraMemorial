---
navigation:
  title: 繁櫻幻憶卡（記憶卡）
  icon: sakuramemorial:sakura_memory_card
  parent: sakuramemorial/tools/index.md
  position: 1
item_ids:
  - sakuramemorial:sakura_memory_card
---
# 繁櫻幻憶卡（記憶卡）

<ItemImage id="sakuramemorial:sakura_memory_card" scale="2" />

一張專門給繁櫻機器用的「設定複製卡」。設定好一台機器，就能把同樣的設定 **貼到其他機器上**，甚至一次貼一整排！

> 💡 不要和升級卡用的 <ItemLink id="sakuramemorial:sakura_memorial_card" /> 搞混喔，它們中文名稱相同但用途完全不同。

## 可以複製哪些設定？
- **六面 IO**（含自動輸入／輸出、AE 輸出優先順序）
- **配方白名單**
- **紅石模式**
- **自動平均分配**

每一項都可以單獨開關。**不會** 複製物品、升級卡或模塊。

## 操作方式
| 操作 | 效果 |
| :--- | :--- |
| **Shift + 右鍵空氣** | 打開設定畫面：選擇要同步哪些項目、是否預設連鎖貼上、連鎖上限（1～1024 台，預設 64） |
| **Shift + 右鍵機器** | 把這台機器的設定 **存進卡片** |
| **右鍵機器** | 把卡片的設定 **貼到這台機器**（如果開啟了預設連鎖，會連鎖貼上） |
| **Ctrl + 右鍵機器** | 強制 **連鎖貼上**：從這台機器開始，貼到所有相鄰、相連的 **同種機器** |

> 💡 連鎖貼上只會作用在 **已載入的區塊** 內，不會強制載入區塊。

## 合成
8 個繁櫻水晶圍繞 1 張 AE2 **記憶卡**。

<RecipeFor id="sakuramemorial:sakura_memory_card" />
