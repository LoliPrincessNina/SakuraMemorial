---
navigation:
  title: 幻憶手杖
  icon: sakuramemorial:memorial_staff
  parent: sakuramemorial/index.md
  position: 10
item_ids:
  - sakuramemorial:memorial_staff
---

# 幻憶手杖（Memorial Staff）

<ItemImage id="sakuramemorial:memorial_staff" scale="3" />

**幻憶手杖**是一款消耗 AE 能量的無損採集工具，可直接將世界中的珍稀母岩、不可破壞方塊或特殊核心方塊原樣收入背包，不會降級或破壞目標方塊。

## 合成配方

<RecipeFor id="sakuramemorial:memorial_staff" />

- **右上角**：<ItemLink id="sakuramemorial:sakura_memorial_processor" />
- **正中央與左下角**：<ItemLink id="sakuramemorial:enlightened_astral_ingot" />

## 能量與使用規則

| 屬性 | 說明 |
| :--- | :--- |
| **最大電量** | `640,000 AE`（滿電可連續使用 64 次） |
| **單次消耗** | `10,000 AE`（創造模式下不耗電） |
| **初始電量** | `0 AE`（剛合成時為空電，需先充能後方可使用） |
| **耐久機制** | 無原版耐久損耗，耗盡電量不會消失（僅暫停觸發採集） |
| **充能方式** | 可放入 <ItemLink id="sakuramemorial:omni_galvanizer" /> 或 AE2 充能台充電 |

## 可無損採集的目標方塊（右鍵點擊）

手持已充能的幻憶手杖右鍵點擊以下方塊，即可直接將其完整收入背包（背包滿時掉落至地面）：

- **各類母岩方塊**：
  - 原版 **紫水晶母岩**（`minecraft:budding_amethyst`）
  - AE2 **賽特斯石英母岩**（破損 / 開裂 / 有瑕 / 無瑕）
  - 本模組 **繁櫻水晶母岩**（破損 / 開裂 / 有瑕 / 無瑕）
  - 各聯動模組母岩（如 Molecular Manipulator 星髓母岩及其他模組的母岩類方塊）
- **基岩**（`minecraft:bedrock`）
- **AE2 閃電科技（AE2LT）**：**蒼穹轉換核心**（`ae2lt:firmament_conversion_core`）
