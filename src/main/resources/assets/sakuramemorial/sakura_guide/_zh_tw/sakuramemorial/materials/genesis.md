---
navigation:
  title: 創世原典
  icon: sakuramemorial:genesis_codex
  parent: sakuramemorial/materials/index.md
  position: 12
item_ids:
  - sakuramemorial:genesis_codex
---
# 創世原典

<ItemImage id="sakuramemorial:genesis_codex" scale="2" />

**創世原典** 是繁櫻幻憶終局階段最核心的遺物材料，用於鍛造所有多方塊的 **創世級單元**（含 **萬象存儲單元**）、**創世能量單元與創世升級卡**、**[創造繁櫻幻憶磁盤](../tools/creative_cell.md)** 以及 AE2 的 **ME 創造能量單元**。

所有需要創世原典（含創世原典本身）的配方都屬於特例產物，**不會觸發創世速度 ×4 倍率**，單次產出固定為 `1`。

---

## 如何合成創世原典

於 **[永凍聖殿](../multiblocks/permafrost_pantheon.md)** 合成，並需滿足 **溟瀚階滿配條件**：
1. 控制器正上方的**速度、並行、線程單元**全部為**溟瀚階或創世級**。
2. 整座永凍聖殿**不可存在任何空白單元**。
3. 兩側雙層神龕牆 **288 個槽位必須塞滿樣板、模塊或催化劑單元**。
4. **不可安裝任何物品／流體輸入輸出單元**（前排 4 格請改放永凍聖殿外殼）。

| 類別 | 所需材料 | 數量 |
| :--- | :--- | :---: |
| AE 鍵 | 創世靈萃 | `9,223,372,036,854,775,807` |
| 物品 | <ItemLink id="sakuramemorial:sakura_crystal" /> | `1,073,741,824` |
| 物品 | <ItemLink id="sakuramemorial:glacial_prism" /> | `16,777,216` |
| 物品 | <ItemLink id="sakuramemorial:enlightened_astral_ingot" /> | `262,144` |
| 物品 | <ItemLink id="sakuramemorial:miracle_matter" /> | `65,536` |
| 物品 | <ItemLink id="sakuramemorial:fathomless_sigil" /> | `8,192` |
| 物品 | <ItemLink id="sakuramemorial:heart_sovereign_core" /> | `1` |

- **耗能**：`1,048,576,000 AE`

---

## 所有需要創世原典的配方

### 1. 創世級多方塊單元（共 14 種）
全部於 **永凍聖殿** 合成（無額外滿配限制），消耗 `1,048,576,000 AE`，且固定為 **`1 × 創世原典 + 對應溟瀚階單元`**。
- **星界聚能塔** 與 **永凍聖殿** 的創世級單元需要 **溟瀚階**（或創世級）永凍聖殿。
- **織夢星盤**、**繁櫻幻夢仙境** 與 **幻憶秘閣** 的創世級單元需要 **創世級** 永凍聖殿。

| 所屬多方塊 | 產出 | 額外輸入（溟瀚階） | 創世原典 | 聖殿等級 |
| :--- | :--- | :--- | :---: | :---: |
| [星界聚能塔](../multiblocks/astral_convergence_spire.md) | <ItemLink id="sakuramemorial:astral_convergence_spire_ae_cell_genesis" /> | <ItemLink id="sakuramemorial:astral_convergence_spire_ae_cell_fathomless" /> ×1 | ×1 | 溟瀚階 |
| [星界聚能塔](../multiblocks/astral_convergence_spire.md) | <ItemLink id="sakuramemorial:astral_convergence_spire_fe_cell_genesis" /> | <ItemLink id="sakuramemorial:astral_convergence_spire_fe_cell_fathomless" /> ×1 | ×1 | 溟瀚階 |
| [永凍聖殿](../multiblocks/permafrost_pantheon.md) | <ItemLink id="sakuramemorial:permafrost_pantheon_speed_unit_genesis" /> | <ItemLink id="sakuramemorial:permafrost_pantheon_speed_unit_fathomless" /> ×1 | ×1 | 溟瀚階 |
| [永凍聖殿](../multiblocks/permafrost_pantheon.md) | <ItemLink id="sakuramemorial:permafrost_pantheon_parallel_unit_genesis" /> | <ItemLink id="sakuramemorial:permafrost_pantheon_parallel_unit_fathomless" /> ×1 | ×1 | 溟瀚階 |
| [永凍聖殿](../multiblocks/permafrost_pantheon.md) | <ItemLink id="sakuramemorial:permafrost_pantheon_thread_unit_genesis" /> | <ItemLink id="sakuramemorial:permafrost_pantheon_thread_unit_fathomless" /> ×1 | ×1 | 溟瀚階 |
| [織夢星盤](../multiblocks/somnium_planisphere.md) | <ItemLink id="sakuramemorial:somnium_planisphere_storage_unit_genesis" /> | <ItemLink id="sakuramemorial:somnium_planisphere_storage_unit_fathomless" /> ×1 | ×1 | 創世級 |
| [織夢星盤](../multiblocks/somnium_planisphere.md) | <ItemLink id="sakuramemorial:somnium_planisphere_parallel_unit_genesis" /> | <ItemLink id="sakuramemorial:somnium_planisphere_parallel_unit_fathomless" /> ×1 | ×1 | 創世級 |
| [繁櫻幻夢仙境](../multiblocks/sakura_wonderland.md) | <ItemLink id="sakuramemorial:sakura_wonderland_speed_unit_genesis" /> | <ItemLink id="sakuramemorial:sakura_wonderland_speed_unit_fathomless" /> ×1 | ×1 | 創世級 |
| [繁櫻幻夢仙境](../multiblocks/sakura_wonderland.md) | <ItemLink id="sakuramemorial:sakura_wonderland_parallel_unit_genesis" /> | <ItemLink id="sakuramemorial:sakura_wonderland_parallel_unit_fathomless" /> ×1 | ×1 | 創世級 |
| [繁櫻幻夢仙境](../multiblocks/sakura_wonderland.md) | <ItemLink id="sakuramemorial:sakura_wonderland_thread_unit_genesis" /> | <ItemLink id="sakuramemorial:sakura_wonderland_thread_unit_fathomless" /> ×1 | ×1 | 創世級 |
| [幻憶秘閣](../multiblocks/mnemosyne_athenaeum.md) | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_storage_item_genesis" /> | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_storage_item_fathomless" /> ×1 | ×1 | 創世級 |
| [幻憶秘閣](../multiblocks/mnemosyne_athenaeum.md) | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_storage_fluid_genesis" /> | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_storage_fluid_fathomless" /> ×1 | ×1 | 創世級 |
| [幻憶秘閣](../multiblocks/mnemosyne_athenaeum.md) | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_storage_special_genesis" /> | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_storage_special_fathomless" /> ×1 | ×1 | 創世級 |
| [幻憶秘閣](../multiblocks/mnemosyne_athenaeum.md) *（安裝通用機械＋應用機械學時）* | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_storage_chemical_genesis" /> | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_storage_chemical_fathomless" /> ×1 | ×1 | 創世級 |

### 2. 創世級滿配聖殿配方（共 8 種）
以下配方皆需於 **創世級滿配永凍聖殿** 合成（速度／並行／線程全數為創世級、無空白單元、288 格塞滿樣板、模塊或催化劑單元、前排無輸入輸出單元）：

| 產出 | 所需材料 | 耗能 |
| :--- | :--- | :---: |
| <ItemLink id="sakuramemorial:mnemosyne_athenaeum_storage_omniverse" /> | **創世原典** + 幻憶秘閣創世存儲單元 *（精確配方請見 JEI）* | `1,048,576,000 AE` |
| <ItemLink id="sakuramemorial:energy_cell_genesis" /> | **創世原典 ×1**、**創世靈萃 ×1,000**、<ItemLink id="sakuramemorial:energy_cell_fathomless" /> **×1** | `1,000,000,000 AE` |
| <ItemLink id="sakuramemorial:genesis_acceleration_card" /> | **創世原典 ×1**、**創世靈萃 ×1,000**、<ItemLink id="sakuramemorial:fathomless_acceleration_card" /> **×1** | `1,000,000,000 AE` |
| <ItemLink id="sakuramemorial:genesis_parallel_card" /> | **創世原典 ×1**、**創世靈萃 ×1,000**、<ItemLink id="sakuramemorial:fathomless_parallel_card" /> **×1** | `1,000,000,000 AE` |
| <ItemLink id="sakuramemorial:genesis_energy_card" /> | **創世原典 ×1**、**創世靈萃 ×1,000**、<ItemLink id="sakuramemorial:fathomless_energy_card" /> **×1** | `1,000,000,000 AE` |
| <ItemLink id="sakuramemorial:genesis_capacity_card" /> | **創世原典 ×1**、**創世靈萃 ×1,000**、<ItemLink id="sakuramemorial:fathomless_capacity_card" /> **×1** | `1,000,000,000 AE` |
| <ItemLink id="sakuramemorial:creative_sakura_memorial_cell" />（[詳情](../tools/creative_cell.md)） | **創世原典 ×1**、全部 12 種 [特殊材料（AE 鍵）](special_materials.md) 各 **×65,536**、<ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_essence" />、<ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_monument" />、<ItemLink id="sakuramemorial:sakura_memorial_cell_housing" /> **×16**、<ItemLink id="sakuramemorial:sakura_memorial_storage_component_256m" /> **×16** | `4,194,304,000 AE` |
| <ItemLink id="ae2:creative_energy_cell" /> | **創世原典 ×1**、**創世靈萃 ×1,000**、<ItemLink id="sakuramemorial:energy_cell_genesis" /> **×1** | `9,223,372,036,854,775,807 AE`（約 `9.22E AE`） |

> 提示：合成 ME 創造能量單元所需的約 `9.22E AE`（`9,223,372,036,854,775,807 AE`）可透過裝有創世級 AE 能量單元的 [星界聚能塔](../multiblocks/astral_convergence_spire.md) 直接供應。
