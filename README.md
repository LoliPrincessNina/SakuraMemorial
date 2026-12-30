# 🌸 AE2: Sakura Memorial

> A high-performance, **Sakura Blossom-themed** Applied Energistics 2 (AE2) addon for **Minecraft 1.21.1 (NeoForge)** — bringing single-block processing, five massive endgame multiblocks, and deep modpack integration.

***

## ✨ Key Features

### 🏛️ Five Endgame Multiblock Megastructures & Dreamwand

-   **Dreamwand**: Effortless multiblock builder & safe dismantler with hologram previews, obstruction highlights, ME-linked auto-building, and in-place unit swapping.
-   **Astral Convergence Spire**: Endgame power plant and massive AE/FE energy vault.
-   **Permafrost Pantheon**: All-in-one processing hub unifying exclusive, modular, and cross-mod recipes.
-   **Somnium Planisphere**: Dynamic-splitting AE2 Crafting CPU with **cyclic autocrafting** support.
-   **Sakura Wonderland**: High-speed molecular assembly matrix with auto pattern upload and one-click transfer.
-   **Mnemosyne Athenaeum**: The ultimate AE2 core — featuring a **Super ME Controller**, wireless shared channel pools, virtual Quantum Bridge cabins, dedicated IO Port, tiered & custom infinite storage units, automation brains, and a **dynamic-width Omniterminal & Wireless Terminal** (with Curios & Apothic support).

### ⚙️ Processing & Upgraded AE2 Storage

-   **20 Single-Block Machines**: Powered by ME networks, FE cables, or built-in off-grid battery slots. Driven by a streamlined **Dual-Module system**, 13 Stonecutter Molds, and universal Cosmilite Press support.
-   **7-Tier Upgrade System**: Scaled Acceleration, Parallel, Energy, and Capacity, plus dedicated AE Output Cards, 6-side IO config, Recipe Whitelists, and Auto-Balance.
-   **High-Capacity AE2 Blocks**: 40-slot **Sakura Memorial Drive**, 54-slot **Pattern Provider**, 36-slot **Interface**, 7-tier Energy Cells, and **1k–256M, Portable, & Infinite Storage Cells**.

### ⚔️ Endgame Gear, Tools & Decor

-   **Memorial Riuri Armor**: 100% transparent endgame AE armor that shows off your player skin with ambient sakura petals — granting **Creative Flight**, environmental immunities, an **AE Energy Shield**, and lethal-damage revival (_Phantom of the Past_).
-   **Cryo-Saber**: Dual-tank AE & Glacial Aether blade with 5-block reach, projectile reflection, fall immunity, _Iaido_, _Cryo Burst_, and _Summon Icy_.
-   **Aurora Bow**: Arrowless AE-powered crystalline bow with Crystal, block-safe Explosive, Rebound, and Sky arrows.
-   **Cosmilite Omni-Tool**: All-in-one tool (Allthemodium-tier mining, adjustable speed, built-in Fortune X / Silk Touch / Auto-Smelt, 10-block blink, building wand, angel-block placement, and 8-shape chain mining).
-   **Utility & Decor**: **Sakura Memory Card** (wireless pull & chain paste), **Memorial Staff** (lossless budding/Bedrock harvesting), Astral Pedestals, and decorative Monoliths.

### 📖 Built-in Handbook & Deep Modpack Integration

-   **Trilingual GuideME Handbook**: Full in-game documentation in English, Simplified Chinese, and Traditional Chinese (hover over any item and press `G`).
-   **Massive Cross-Mod Support**: Full JEI & Jade integration, plus soft-dependency support for **Create, Mekanism, Draconic Evolution, Ender IO, Powah, Extended Crafting, Re-Avaritia, Apothic Enchanting, Productive Bees, Mystical Agriculture, Curios**, and major AE2 addons (**ExtendedAE, AdvancedAE, Applied Flux, Applied Mekanistics, AE2WTLib, ME Requester**, and more).
-   **Native KubeJS 7.2 Support**: Register custom machine/multiblock recipes and custom Infinite Cells/Units (`SakuraInfinite`) natively.

***

## 📦 Dependencies

-   **Minecraft**: `1.21.1` (NeoForge)
-   **Required**: `Applied Energistics 2 (AE2)`, `GuideME`, `Just Enough Items (JEI)`, `AE2 JEI Integration`

***

## 🧩 KubeJS 7.2 Quick Examples

Sakura Memorial registers native KubeJS 7.2 `RecipeSchema`s under `event.recipes.sakuramemorial.<machine_id>(...)` (including `sakura_dreamweaver` and `permafrost_pantheon`), plus the global `SakuraInfinite` helper for custom Infinite Cells & Mnemosyne Athenaeum Infinite Units:

```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial

  // Example 1: Sakura Calciner (item -> item)
  sm.sakura_calciner(
    ['2x minecraft:iron_ingot'],
    ['minecraft:raw_iron']
  ).recipeGroup('minecraft:smelting')
   .energy(2000)
   .time(80)

  // Example 2: Sakura Phasor (fluid -> fluid)
  sm.sakura_phasor([], [])
    .fluidInput('1000x minecraft:water')
    .fluidOutput(Fluid.of('sakuramemorial:molten_sakura', 90))
    .recipeGroup('sakuramemorial:melting')
    .energy(4000)
    .time(40)

  // Example 3: Permafrost Pantheon (multiblock recipe)
  sm.permafrost_pantheon(
    ['1x minecraft:nether_star'],
    ['4x minecraft:diamond_block']
  ).minTier('sakura')
   .energy(1000000)

  // Example 4: Custom Infinite Cell & Mnemosyne Athenaeum Infinite Unit
  // Supports mixing items, fluid:<id>, chemical:<id>, sakura:<aspect>, and 'fe' (AppliedFlux)
  const customCell = SakuraInfinite.cell([
    'minecraft:glowstone_dust',
    'fluid:minecraft:water',
    'chemical:mekanism:oxygen',
    'sakura:radiant_gleam'
  ], 'Starlight Infinite Cell', '#66E8FF')

  event.shaped(customCell, ['GRG', 'RCR', 'GRG'], {
    G: 'minecraft:glowstone',
    R: 'minecraft:redstone_block',
    C: 'sakuramemorial:sakura_memorial_cell_housing'
  })

  const customUnit = SakuraInfinite.unit([
    'minecraft:nether_star',
    'fluid:mekanism:brine',
    'chemical:mekanism:hydrogen',
    'fe'
  ], 'Endgame Infinite Unit', '#FF8CE0')

  sm.permafrost_pantheon(
    [customUnit],
    ['64x minecraft:nether_star', 'sakuramemorial:mnemosyne_athenaeum_blank_unit', 'sakuramemorial:fathomless_sigil']
  ).minTier('fathomless')
   .energy(16777216)
})
```

-   **Supported Machine IDs**: `sakura_forger`, `sakura_vacuum_station`, `sakura_bottling_station`, `sakura_mixer`, `sakura_polymerizer`, `sakura_refluentor`, `sakura_calciner`, `sakura_germinator`, `sakura_disintegrator`, `sakura_phasor`, `sakura_synthesizer`, `sakura_collapsor`, `sakura_dreamweaver`, `sakura_fabricator`, and `permafrost_pantheon`.
-   **Chainable Optional Methods (Machines)**: `.recipeGroup(id)` (default `sakuramemorial:blank_module`), `.catalyst(ingredient)`, `.fluidInput(sizedFluid)`, `.fluidOutput(fluidStack)`, `.chemicalInput(chemStack)`, `.chemicalOutput(chemStack)`, `.energy(double)` (default `16000`), `.time(int)` (default `200`).
-   **Custom Infinite Helper (`SakuraInfinite`)**: `SakuraInfinite.cell(entries, title?, color?)` (`sakuramemorial:custom_infinite_cell`) and `SakuraInfinite.unit(entries, title?, color?)` (`sakuramemorial:mnemosyne_athenaeum_infinite_custom`) with built-in JEI subtype support. See the in-game **GuideME → KubeJS** chapter for full syntax and examples.

***

## 📜 Credits & License

-   **Author**: `Sakura-Rina`
-   **License**: GNU General Public License v3.0 (**GPLv3**)
-   Includes third-party attributions (such as **Neo ECO AE Extension** by `DancingSnow0517`, GPLv3). See `LICENSE` and `NOTICE` on GitHub for full details.

---

# 🌸 AE2: Sakura Memorial

> 一款以**繁櫻**為主題的 **Minecraft 1.21.1 (NeoForge)** 高效能應用能源 2 (AE2) 附屬模組 —— 帶來單方塊處理機器、五座終局多方塊巨構，以及深度的整合包連動支援。

***

## ✨ 核心特色

### 🏛️ 五大終局多方塊巨構與幻夢法杖

-   **幻夢法杖**：輕鬆搭建與安全拆除多方塊結構的工具，支援全息投影預覽、障礙物紅框高亮、連接 ME 網路自動建造，以及原地單元替換。
-   **星界聚能塔**：終局發電廠與超大容量 AE/FE 能量庫。
-   **永凍聖殿**：全能處理中心，整合專屬配方、模組化加工與跨模組配方。
-   **織夢星盤**：支援動態拆分的 AE2 合成 CPU，並支援**循環自動合成**。
-   **繁櫻幻夢仙境**：高速分子裝配矩陣，支援自動上傳樣板與一鍵轉移樣板。
-   **幻憶秘閣**：終極 AE2 核心 —— 集結**超級 ME 控制器**、無線共享頻道池、虛擬量子橋艙室、專屬 IO 端口、分級與自訂無限儲存單元、自動化運算核心，以及**動態寬度全能終端與無線終端**（支援 Curios 飾品欄與神化附魔控制）。

### ⚙️ 加工機器與升級版 AE2 儲存

-   **20 台單方塊機器**：支援 ME 網路供電、FE 線纜供電，或使用內建電池槽離網運作。採用精簡的**模塊系統**、13 種切石機模具，以及通用的寰宇壓印模板支援。
-   **7 階升級系統**：可逐步提升加速、並行、節能與容量，並配備專屬 AE 輸出卡、六面輸入輸出設定、配方白名單與自動平衡功能。
-   **高容量 AE2 方塊**：40 格**繁櫻幻憶驅動器**、54 格**樣板供應器**、36 格**ME 接口**、7 階能量元件，以及 **1k–256M 儲存元件、可攜式元件與無限儲存元件**。

### ⚔️ 終局裝備、工具與裝飾

-   **幻憶琉璃套裝**：100% 全透明的終局 AE 裝甲，完整展現你的玩家外觀並伴隨櫻花花瓣飄落特效 —— 賦予**創造模式飛行**、環境傷害免疫、**AE 能量護盾**，以及致命傷害復活被動（_往昔幻影_）。
-   **霜華光劍**：AE 能量與霜華靈液雙儲槽光劍，擁有 5 格攻擊距離、待機投射物反彈、摔落免疫，以及_居合斬_、_冰氣爆發_與_召喚冰兒_ 技能。
-   **稜光晶弓**：純 AE 供電的無箭水晶弓，支援水晶箭、不破壞方塊的_爆炸箭_、_反衝箭_與_天箭_。
-   **寰宇全能工具**：多功能合一工具（可挖掘 ATM 等級礦物、自由調整挖掘速度、內建時運 X / 絲綢之觸 / 自動熔煉、10 格瞬移、建築法杖、天使方塊放置與 8 種連鎖挖礦形狀）。
-   **實用工具與裝飾**：**繁櫻幻憶卡**（無線連接與連鎖貼上設定）、**幻憶手杖**（無損採集母岩／基岩）、星空展示台與氛圍塔柱。

### 📖 內建手冊與深度整合包連動

-   **三語 GuideME 手冊**：內建完整的繁體中文、簡體中文與英文遊戲內指南（將游標移至任意物品上按 `G` 即可查看）。
-   **豐富的跨模組支援**：完整支援 JEI 與 Jade，並軟依賴連動 **機械動力、通用機械、龍之研究、末影接口、Powah、合成拓展、無盡貪婪：重生、神化附魔、資源蜜蜂、神秘農業、Curios**，以及各大主流 AE2 附屬模組（**ExtendedAE、高級 AE、應用通量、應用通用機械、AE2WTLib、ME 請求器** 等）。
-   **原生 KubeJS 7.2 支援**：可原生註冊自訂機器／多方塊配方，以及自訂無限儲存元件／單元（`SakuraInfinite`）。

***

## 📦 前置需求

-   **Minecraft**：`1.21.1` (NeoForge)
-   **必要前置**：`Applied Energistics 2 (AE2)`、`GuideME`、`Just Enough Items (JEI)`、`AE2 JEI Integration`

***

## 🧩 KubeJS 7.2 快速範例

Sakura Memorial 在 `event.recipes.sakuramemorial.<machine_id>(...)` 下註冊了原生的 KubeJS 7.2 `RecipeSchema`（包含 `sakura_dreamweaver` 與 `permafrost_pantheon`），並提供全域輔助物件 `SakuraInfinite` 用於建立自訂無限元件與幻憶秘閣無限單元：

```js
ServerEvents.recipes(event => {
  const sm = event.recipes.sakuramemorial

  // 範例 1：Sakura Calciner（物品 -> 物品）
  sm.sakura_calciner(
    ['2x minecraft:iron_ingot'],
    ['minecraft:raw_iron']
  ).recipeGroup('minecraft:smelting')
   .energy(2000)
   .time(80)

  // 範例 2：Sakura Phasor（流體 -> 流體）
  sm.sakura_phasor([], [])
    .fluidInput('1000x minecraft:water')
    .fluidOutput(Fluid.of('sakuramemorial:molten_sakura', 90))
    .recipeGroup('sakuramemorial:melting')
    .energy(4000)
    .time(40)

  // 範例 3：Permafrost Pantheon（多方塊配方）
  sm.permafrost_pantheon(
    ['1x minecraft:nether_star'],
    ['4x minecraft:diamond_block']
  ).minTier('sakura')
   .energy(1000000)

  // 範例 4：自訂無限元件與幻憶秘閣無限單元
  // 支援混合填入物品、fluid:<id>、chemical:<id>、sakura:<aspect> 與 'fe' (AppliedFlux)
  const customCell = SakuraInfinite.cell([
    'minecraft:glowstone_dust',
    'fluid:minecraft:water',
    'chemical:mekanism:oxygen',
    'sakura:radiant_gleam'
  ], 'Starlight Infinite Cell', '#66E8FF')

  event.shaped(customCell, ['GRG', 'RCR', 'GRG'], {
    G: 'minecraft:glowstone',
    R: 'minecraft:redstone_block',
    C: 'sakuramemorial:sakura_memorial_cell_housing'
  })

  const customUnit = SakuraInfinite.unit([
    'minecraft:nether_star',
    'fluid:mekanism:brine',
    'chemical:mekanism:hydrogen',
    'fe'
  ], 'Endgame Infinite Unit', '#FF8CE0')

  sm.permafrost_pantheon(
    [customUnit],
    ['64x minecraft:nether_star', 'sakuramemorial:mnemosyne_athenaeum_blank_unit', 'sakuramemorial:fathomless_sigil']
  ).minTier('fathomless')
   .energy(16777216)
})
```

-   **支援的機器 ID**：`sakura_forger`、`sakura_vacuum_station`、`sakura_bottling_station`、`sakura_mixer`、`sakura_polymerizer`、`sakura_refluentor`、`sakura_calciner`、`sakura_germinator`、`sakura_disintegrator`、`sakura_phasor`、`sakura_synthesizer`、`sakura_collapsor`、`sakura_dreamweaver`、`sakura_fabricator` 與 `permafrost_pantheon`。
-   **可鏈式呼叫的選用方法（機器）**：`.recipeGroup(id)`（預設 `sakuramemorial:blank_module`）、`.catalyst(ingredient)`、`.fluidInput(sizedFluid)`、`.fluidOutput(fluidStack)`、`.chemicalInput(chemStack)`、`.chemicalOutput(chemStack)`、`.energy(double)`（預設 `16000`）、`.time(int)`（預設 `200`）。
-   **自訂無限儲存輔助 (`SakuraInfinite`)**：`SakuraInfinite.cell(entries, title?, color?)`（`sakuramemorial:custom_infinite_cell`）與 `SakuraInfinite.unit(entries, title?, color?)`（`sakuramemorial:mnemosyne_athenaeum_infinite_custom`），皆內建 JEI 子類型支援。完整語法與範例請參閱遊戲內的 **GuideME → KubeJS** 章節。

***

## 📜 製作人員與授權條款

-   **作者**：`Sakura-Rina`
-   **授權條款**：GNU General Public License v3.0 (**GPLv3**)
-   包含第三方開源致謝（例如由 `DancingSnow0517` 製作的 **Neo ECO AE Extension**，採 GPLv3 授權）。完整細節請參閱 GitHub 儲存庫中的 `LICENSE` 與 `NOTICE` 檔案。