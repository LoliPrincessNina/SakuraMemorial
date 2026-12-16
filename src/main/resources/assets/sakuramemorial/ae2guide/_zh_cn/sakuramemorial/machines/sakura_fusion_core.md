---
navigation:
  title: 繁樱聚合核心
  icon: sakuramemorial:sakura_fusion_core
  parent: sakuramemorial/index.md
  position: 51
---
# 繁樱聚合核心

高速 AE2 单方块超大型合成机器，配备 **9×9（81 格）加总输入槽** 与 **1×9 竖排输出槽**。核心本体**不再强依赖龙之研究**，可直接制作并通过替换功能槽模块适配各大模组的高阶合成台与多方块合成。

## 可用模块与适配体系
- **输入加总检索引擎**：自动将 81 格输入槽内的同类物品按数量加总匹配，无需按形状摆放。
- **龙之研究（Draconic Evolution）**（4 阶逐级向下兼容）：
  - <ItemLink id="sakuramemorial:basic_fusion_module" />（合成内含聚合合成核心）、<ItemLink id="sakuramemorial:wyvern_fusion_module" />、<ItemLink id="sakuramemorial:draconic_fusion_module" />、<ItemLink id="sakuramemorial:chaotic_fusion_module" />
- **机械动力（Create）**：<ItemLink id="sakuramemorial:create_mechanical_crafting_module" />（动力合成器）
- **扩展合成（Extended Crafting）**：
  - 4 阶合成台模块（向下兼容）：基础、高级、精英、终极合成台模块
  - 特殊合成模块：组合合成模块、末影合成模块、通量合成模块
- **重制无尽贪婪（Re-Avaritia）**：
  - 4 阶工作台模块（向下兼容）：幽匿、下界、末地、终极工作台模块
  - 终极锻造模块（`avaritia_smithing_module`）
- **农夫乐事与无尽乐事**：
  - 厨锅烹饪模块（`fd_cooking_module`）、终极厨锅模块（`avaritia_cooking_module`）

## 适用升级卡效果
支持全系列 4 阶加速、并行、能量、容量卡及专用 AE 输出卡槽。

### 龙研模块 + 终极能量卡动态电量扩展
当功能槽装入龙之研究 4 阶模块之一，且升级槽至少装有 **1 张终极能量卡** 时，内部电量上限与每 tick 吞吐上限（上限 / 100）会依模块阶级动态扩展：
- **基础模块**：`2 G AE`（`2,000,000,000 AE`）
- **飞龙模块**：`200 G AE`（`200,000,000,000 AE`）
- **神龙模块**：`20 T AE`（`20,000,000,000,000 AE`）
- **混沌模块**：`2 E AE`（`2,000,000,000,000,000,000 AE`）

移除模块或终极能量卡时，多余电量会优先回充至相连的 ME 网络，剩余部分安全截断。

## 合成配方

<RecipeFor id="sakuramemorial:sakura_fusion_core" />
