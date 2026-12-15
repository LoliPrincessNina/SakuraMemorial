---
navigation:
  title: 幻忆手杖
  icon: sakuramemorial:memorial_staff
  parent: sakuramemorial/index.md
  position: 10
item_ids:
  - sakuramemorial:memorial_staff
---

# 幻忆手杖（Memorial Staff）

<ItemImage id="sakuramemorial:memorial_staff" scale="3" />

**幻忆手杖**是一款消耗 AE 能量的无损采集工具，可直接将世界中的珍稀母岩、不可破坏方块或特殊核心方块原样收入背包，不会降级或破坏目标方块。

## 合成配方

<RecipeFor id="sakuramemorial:memorial_staff" />

- **右上角**：<ItemLink id="sakuramemorial:sakura_memorial_processor" />
- **正中央与左下角**：<ItemLink id="sakuramemorial:enlightened_astral_ingot" />

## 能量与使用规则

| 属性 | 说明 |
| :--- | :--- |
| **最大电量** | `640,000 AE`（满电可连续使用 64 次） |
| **单次消耗** | `10,000 AE`（创造模式下不耗电） |
| **初始电量** | `0 AE`（刚合成时为空电，需先充能后方可使用） |
| **耐久机制** | 无原版耐久损耗，耗尽电量不会消失（仅暂停触发采集） |
| **充能方式** | 可放入 <ItemLink id="sakuramemorial:omni_galvanizer" /> 或 AE2 充能台充电 |

## 可无损采集的目标方块（右键点击）

手持已充能的幻忆手杖右键点击以下方块，即可直接将其完整收入背包（背包满时掉落至地面）：

- **各类母岩方块**：
  - 原版 **紫水晶母岩**（`minecraft:budding_amethyst`）
  - AE2 **赛特斯石英母岩**（破损 / 开裂 / 有瑕 / 无瑕）
  - 本模组 **繁樱水晶母岩**（破损 / 开裂 / 有瑕 / 无瑕）
  - 各联动模组母岩（如 Molecular Manipulator 星髓母岩及其他模组的母岩类方块）
- **基岩**（`minecraft:bedrock`）
- **AE2 闪电科技（AE2LT）**：**苍穹转换核心**（`ae2lt:firmament_conversion_core`）
