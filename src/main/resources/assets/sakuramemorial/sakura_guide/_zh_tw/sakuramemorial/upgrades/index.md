---
navigation:
  title: 升級卡與模塊
  icon: sakuramemorial:infinite_acceleration_card
  max_depth: 2
  position: 40
item_ids:
  - sakuramemorial:blank_sakura_card
  - sakuramemorial:blank_sakura_memorial_card
---
# 升級卡與模塊

想讓機器做更多事、做得更快？這一章就是你要的！

## 升級槽怎麼放？
每台機器介面右側都有 **5 個升級槽**：

| 槽位 | 能放什麼 |
| :--- | :--- |
| 最上面 1 格（和下面隔一小段） | 只能放 <ItemLink id="sakuramemorial:ae_output_card" /> |
| 下面 4 格 | 加速卡、並行卡、能量卡、容量卡（任意組合） |

每格只能放 1 張卡。**Shift + 左鍵** 點擊卡片會自動放進正確的槽位。

## 四大系列
| 系列 | 效果 | 詳細 |
| :--- | :--- | :--- |
| ⏩ **加速卡** | 加工更快（但每次加工更耗電） | [加速卡](acceleration.md) |
| 🔀 **並行卡** | 一次加工多份 | [並行卡](parallel.md) |
| 🔋 **能量卡** | 機器內部電池更大、充電更快 | [能量卡](energy.md) |
| 📦 **容量卡** | 每格能放更多物品、流體槽更大 | [容量卡](capacity.md) |
| 📤 **AE 輸出卡** | 產物自動送進 ME 網路 | [AE 輸出卡](ae_output.md) |

## 8 個等級
每個系列都有 8 階：**基礎 → 高級 → 精英 → 終極 → 絕對 → 至尊 → 寰宇支配 → 悖論無限**。

## 疊加規則（重要）
同系列的卡片可以放好幾張，效果會 **相加**，但有上限：
> **再多張低階卡，也不會超過「下一階的一張卡」。**

例如：4 張基礎加速卡（各 2 倍）= 最多 4 倍，剛好等於 1 張高級加速卡。所以 **升級到更高階** 永遠比堆低階卡划算。

## 哪些機器有限制？
| 機器 | 可用的升級卡 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_galvanizer" /> | 只能用 **加速卡、能量卡、AE 輸出卡** |
| <ItemLink id="sakuramemorial:sakura_generator" /> | 加速／並行／能量／容量，**不能** 用 AE 輸出卡 |
| 其他所有機器 | 全部都能用 |

## 升級卡的基礎材料
| 物品 | 合成 | 用途 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:blank_sakura_card" /> | AE2 基礎卡 + 4 繁櫻錠 | 製作基礎加速卡、基礎能量卡 |
| <ItemLink id="sakuramemorial:blank_sakura_memorial_card" /> | AE2 高級卡 + 4 繁櫻幻憶處理器 | 製作其他所有卡片 |

**升階公式**：8 張低一階的卡 圍繞 1 張空白繁櫻幻憶卡 → 1 張高一階的卡。

<RecipeFor id="sakuramemorial:blank_sakura_card" />

<RecipeFor id="sakuramemorial:blank_sakura_memorial_card" />

## 模塊與模具
決定機器「做什麼」的物品，請看 [模塊與模具](modules_and_molds.md)。
