---
navigation:
  title: 能量卡
  icon: sakuramemorial:basic_energy_card
  parent: sakuramemorial/upgrades/index.md
  position: 3
item_ids:
  - sakuramemorial:basic_energy_card
  - sakuramemorial:advanced_energy_card
  - sakuramemorial:elite_energy_card
  - sakuramemorial:ultimate_energy_card
  - sakuramemorial:absolute_energy_card
  - sakuramemorial:supreme_energy_card
  - sakuramemorial:cosmic_energy_card
  - sakuramemorial:infinite_energy_card
---
# 能量卡

擴大機器 **內部電池容量**，並提高每 tick 的充放電速度。

| 卡片 | 內部容量 | 每 tick 最大傳輸 |
| :--- | :--- | :--- |
| （沒有卡） | 32,000 AE | 容量的 25%（8,000 AE/t） |
| <ItemLink id="sakuramemorial:basic_energy_card" /> | 256K AE | 容量的 25% |
| <ItemLink id="sakuramemorial:advanced_energy_card" /> | 2.05M AE | 容量的 25% |
| <ItemLink id="sakuramemorial:elite_energy_card" /> | 16.4M AE | 容量的 25% |
| <ItemLink id="sakuramemorial:ultimate_energy_card" /> | 131M AE | 容量的 25% |
| <ItemLink id="sakuramemorial:absolute_energy_card" /> | 1.05G AE | **容量的 50%** |
| <ItemLink id="sakuramemorial:supreme_energy_card" /> | 8.39G AE | 容量的 50% |
| <ItemLink id="sakuramemorial:cosmic_energy_card" /> | 67.1G AE | 容量的 50% |
| <ItemLink id="sakuramemorial:infinite_energy_card" /> | 537G AE | **容量的 100%** |

## 我需要能量卡嗎？
- **抵消加速能耗懲罰**：每安裝 1 張能量卡，可 **抵消 1 張相同等級 [加速卡](acceleration.md) 帶來的額外能量懲罰**，保留完整加速效果的同時回歸原本耗能！
- **接著有電的 ME 網路時**：機器電不夠會直接從網路拿，能量卡也能作為緩衝。
- **只用 FE 或電池供電時**：能量卡能讓機器存更多電、充電更快，非常有用。
- **繁櫻聚能儀**：能量卡會提高它的儲存量與最大輸出速度。

> 💡 一個配方所需的總能量比內部容量還大也沒關係，機器會自動暫時放大電池來容納它，不會卡住。

> ⚠️ 拿掉能量卡導致容量變小時，多出來的電會先送回 ME 網路，送不回去的部分會消失。

## 龍之進化特別加成
在 [繁櫻構築儀](../machines/sakura_fabricator.md) 放 **龍之進化聚合模塊**，並裝上至少 1 張 **悖論無限能量卡**，內部容量會依模塊等級暴增：
基礎 **2G** → 飛龍 **200G** → 神龍 **20T** → 混沌 **2E** AE！

## 合成
- 基礎：<ItemLink id="sakuramemorial:blank_sakura_card" /> + AE2 **能源卡**（無序）。
- 高級以上：8 張前一階能量卡 圍繞 1 張 <ItemLink id="sakuramemorial:blank_sakura_memorial_card" />。

<RecipeFor id="sakuramemorial:basic_energy_card" />
