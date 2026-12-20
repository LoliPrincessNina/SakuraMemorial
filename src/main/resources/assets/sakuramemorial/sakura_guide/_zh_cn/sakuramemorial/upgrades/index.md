---
navigation:
  title: 升级卡与模块
  icon: sakuramemorial:infinite_acceleration_card
  max_depth: 2
  position: 40
item_ids:
  - sakuramemorial:blank_sakura_card
  - sakuramemorial:blank_sakura_memorial_card
---
# 升级卡与模块

想让机器做更多事、做得更快？这一章就是你要的！

## 升级槽怎么放？
每台机器界面右侧都有 **5 个升级槽**：

| 槽位 | 能放什么 |
| :--- | :--- |
| 最上面 1 格（和下面隔一小段） | 只能放 <ItemLink id="sakuramemorial:ae_output_card" /> |
| 下面 4 格 | 加速卡、并行卡、能量卡、容量卡（任意组合） |

每格只能放 1 张卡。**Shift + 左键** 点击卡片会自动放进正确的槽位。

## 四大系列
| 系列 | 效果 | 详细 |
| :--- | :--- | :--- |
| ⏩ **加速卡** | 加工更快（但每次加工更耗电） | [加速卡](acceleration.md) |
| 🔀 **并行卡** | 一次加工多份 | [并行卡](parallel.md) |
| 🔋 **能量卡** | 机器内部电池更大、充电更快 | [能量卡](energy.md) |
| 📦 **容量卡** | 每格能放更多物品、流体槽更大 | [容量卡](capacity.md) |
| 📤 **AE 输出卡** | 产物自动送进 ME 网络 | [AE 输出卡](ae_output.md) |

## 8 个等级
每个系列都有 8 阶：**基础 → 高级 → 精英 → 终极 → 绝对 → 至尊 → 寰宇支配 → 悖论无限**。

## 叠加规则（重要）
同系列的卡片可以放好几张，效果会 **相加**，但有上限：
> **再多张低阶卡，也不会超过“下一阶的一张卡”。**

例如：4 张基础加速卡（各 2 倍）= 最多 4 倍，刚好等于 1 张高级加速卡。所以 **升级到更高阶** 永远比堆低阶卡划算。

## 哪些机器有限制？
| 机器 | 可用的升级卡 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_galvanizer" /> | 只能用 **加速卡、能量卡、AE 输出卡** |
| <ItemLink id="sakuramemorial:sakura_generator" /> | 加速／并行／能量／容量，**不能** 用 AE 输出卡 |
| 其他所有机器 | 全部都能用 |

## 升级卡的基础材料
| 物品 | 合成 | 用途 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:blank_sakura_card" /> | AE2 基础卡 + 4 繁樱锭 | 制作基础加速卡、基础能量卡 |
| <ItemLink id="sakuramemorial:blank_sakura_memorial_card" /> | AE2 高级卡 + 4 繁樱幻忆处理器 | 制作其他所有卡片 |

**升阶公式**：8 张低一阶的卡 围绕 1 张空白繁樱幻忆卡 → 1 张高一阶的卡。

<RecipeFor id="sakuramemorial:blank_sakura_card" />

<RecipeFor id="sakuramemorial:blank_sakura_memorial_card" />

## 模块与模具
决定机器“做什么”的物品，请看 [模块与模具](modules_and_molds.md)。
