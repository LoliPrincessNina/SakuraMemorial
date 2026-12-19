---
navigation:
  title: 模塊與模具
  icon: sakuramemorial:blank_module
  parent: sakuramemorial/upgrades/index.md
  position: 6
item_ids:
  - sakuramemorial:blank_module
  - sakuramemorial:filled_module
---
# 模塊與模具

**模塊** 是本模組最核心的設計：放進機器左上角的 **功能槽**，決定這台機器「現在要做什麼」。

## 兩種模塊
| 模塊 | 說明 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:blank_module" /> | 空白模塊。放進機器時啟用機器的「預設模式」（例如繁櫻迴流儀的流體注能、繁櫻匯鑄儀的合金配方）。也是製作所有已填充模塊的原料。 |
| <ItemLink id="sakuramemorial:filled_module" /> | 已填充模塊。裡面寫著一個「**配方組**」（例如 `minecraft:smelting`），名稱會顯示成「模塊：熔爐燒煉」。 |

已填充模塊的提示中會顯示：
- **來源模組**（例如 Minecraft、Mekanism……）
- **配方組 ID**（綠色文字，例如 `minecraft:smelting`）

## 怎麼取得已填充模塊？
在 [繁櫻匠作站](../machines/sakura_forger.md) 裡加工：**空白模塊 + 特定材料 → 已填充模塊**。
大部分跨模組模塊的材料是「**16 台原本那個模組的機器**」，例如：
- <ModuleLink group="ae2:charger" />：空白模塊 + 16 個 AE2 充能器
- <ModuleLink group="mekanism:crushing" />：空白模塊 + Mekanism 粉碎工廠等

在 JEI 中對模塊按 **`R`** 看做法、按 **`U`** 看它能解鎖哪些配方。

### 本模組自帶的模塊
| 模塊 | 匠作站材料（加上 1 空白模塊） |
| :--- | :--- |
| <ModuleLink group="sakuramemorial:dyeing" /> | 16 繁櫻染料 + 64 粉紅色染料 |
| <ModuleLink group="sakuramemorial:enlightening" /> | 64 星宇粉 + 64 螢石 |
| <ModuleLink group="sakuramemorial:melting" /> | 64 火焰彈 + 64 岩漿塊 |
| <ModuleLink group="sakuramemorial:solidification" /> | 64 藍冰 + 64 雪塊 |
| <ModuleLink group="sakuramemorial:decomposition" /> | 16 砂輪 + 64 繁櫻水晶粉 |
| <ModuleLink group="sakuramemorial:planting" /> | 64 種子 + 64 花 + 64 樹苗（任意種類） |
| <ModuleLink group="sakuramemorial:crystal" /> | 64 繁櫻水晶 |
| <ModuleLink group="sakuramemorial:crystal_dust" /> | 64 繁櫻水晶粉 |
| <ModuleLink group="sakuramemorial:crystal_cluster" /> | 1 繁櫻水晶簇 |
| <ModuleLink group="sakuramemorial:large_crystal_bud" /> | 1 大型繁櫻水晶芽 |
| <ModuleLink group="sakuramemorial:medium_crystal_bud" /> | 1 中型繁櫻水晶芽 |
| <ModuleLink group="sakuramemorial:small_crystal_bud" /> | 1 小型繁櫻水晶芽 |
| <ModuleLink group="minecraft:smelting" /> 等原版烹飪 | 見 JEI |

## 13 種模具
模具也是已填充模塊的一種。把 <ModuleLink group="sakuramemorial:solidification" /> 放進 **切石機**，就能切成以下任一種模具：

| 模具 | 可用機器 |
| :--- | :--- |
| <ModuleLink group="sakuramemorial:nugget_mold" />、<ModuleLink group="sakuramemorial:ingot_mold" />、<ModuleLink group="sakuramemorial:gem_mold" />、<ModuleLink group="sakuramemorial:block_mold" />、<ModuleLink group="sakuramemorial:ball_mold" />、<ModuleLink group="sakuramemorial:coin_mold" /> | 繁櫻模造儀 **與** 繁櫻嬗變儀（倒模） |
| <ModuleLink group="sakuramemorial:rod_mold" />、<ModuleLink group="sakuramemorial:plate_mold" />、<ModuleLink group="sakuramemorial:gear_mold" />、<ModuleLink group="sakuramemorial:wire_mold" /> | 繁櫻模造儀（線模具自動通配所有模組的 `c:wires/*` 與對應 `c:ingots/*` 標籤） |
| <ModuleLink group="sakuramemorial:packing_mold_2x2" />、<ModuleLink group="sakuramemorial:packing_mold_3x3" />、<ModuleLink group="sakuramemorial:unpacking_mold" /> | 繁櫻模造儀（萬用壓縮／拆解） |

## 回收模塊
繁櫻解絡儀裝上 <ModuleLink group="sakuramemorial:decomposition" />，可以把 **已填充模塊** 拆回匠作站的原料（模具除外）。

## 其他可以放進功能槽的東西
| 物品 | 機器 | 效果 |
| :--- | :--- | :--- |
| 任何壓印模板 | 繁櫻模造儀 | AE2 壓印配方 |
| <ItemLink id="sakuramemorial:cosmilite_press" /> | 繁櫻模造儀 | 代替 **任何** 壓印模板 |
| 裝有流體的容器（水桶等） | 繁櫻迴流儀 | AE2 世界交互配方（例如把東西丟進水裡） |
| AE2 小型 TNT | 繁櫻迴流儀 | AE2 爆炸交互配方 |
| 村民工作站方塊 | 繁櫻百匯儀 | 和該職業的村民交易 |

## 小知識
- **模塊只能放進它所屬的機器**，放錯是放不進去的。
- 如果模塊需要的模組沒安裝，它也放不進去（但提示仍會顯示它屬於哪台機器）。
- 沒寫入配方組的已填充模塊會顯示「未設定」，任何機器都不收。
- 創造模式下，**Shift + 右鍵** 手持模塊可以打開設定畫面，直接選擇任意配方組。
- 所有模塊都在 `#c:modules` 標籤中。
