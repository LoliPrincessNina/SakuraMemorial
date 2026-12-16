# AE2: Sakura Memorial（AE2: 繁櫻幻憶）

> An Applied Energistics 2 (AE2) high-performance addon for Minecraft 1.21.1 (NeoForge), themed around **Sakura Blossoms** and **Enlightened Astral** energy.
>
> 以「繁櫻」與「輝光星宇」為主題的 Applied Energistics 2（AE2）高效能附屬模組（Minecraft 1.21.1 / NeoForge）。

---

## 核心特色（繁體中文）

1. **主題定位與統一視覺**：
   - 以「繁櫻（`#FFD9E7`）」與「輝光星宇」為核心視覺與材料體系的 AE2 附屬模組，僅強依賴 `minecraft`、`neoforge` 與 `ae2`。
   - 全部 13 台處理機器與 4 階能量元件均採用統一櫻花粉方塊與 4 直格上下平齊 GUI（淺藍功能／升級槽、淺藍流體槽、淺黃化學品槽、Lime 閃電電池槽與粉灰漸層玩家背包區）。
2. **模組化多功機器體系（13 台機器 + 驅動器 + 4 階能量元件）**：
   - 透過替換**模塊（`Module: ...`）**、**模具（`Mold: ...`）**與**壓印模板**，以精簡機器整合壓印、粉碎、16 格並行鍛冶（含 Mekanism 充能冶煉與 Ender IO 獨立單格燒煉）、4 格獨立催化劑育晶／種植、熔融鑄造、相變轉換、通用 2×2／3×3 壓縮解壓、染色與水晶修復等流程。
   - **繁櫻混合儀（Sakura Mixer）**：自動適配原版與模組釀造台配方（免烈焰粉、直接耗 AE，含 3 瓶自動平均分配與注水配方，容量卡同步提升藥水堆疊上限）。
   - **繁櫻灌裝站（Sakura Bottling Station）**：自動處理全流體桶／藥水瓶灌裝與任意流體／通用機械化學品容器填充（並行卡倍率提升單次灌裝量）。
   - **繁櫻聚合核心（Sakura Fusion Core）**：條件聯動 **Draconic Evolution（龍之研究）**，支援 4 階遞進聚合模具（向下相容）與 36 格輸入加總檢索引擎。
   - **全能充電器（Omni Galvanizer）**：32 格並行 AE/FE 充能並內建玩家盔甲與副手槽，支援未滿電輸入／滿電輸出過濾。
   - **繁櫻發電機（Sakura Generator）**：32 格固體與流體燃料並行發電，支援 AE 輸出卡切換「優先向 ME 網路輸電」或「優先充綠色電池槽」。
   - **40 格繁櫻幻憶驅動器**（附專屬優先級面板）與 **4 階繁櫻能量元件**。
3. **進階自動化與交互體驗**：
   - **全機型 Lime 能量物品槽**：耗能機可放入任意 AE/FE 電池（含本模組 4 階能量元件）離網供電，發電機則反向充電。
   - **完整像素圖案化 6 面 IO 面板**、**AE 輸出卡雙圖案優先級切換**（ME 優先 `◇`／尊重側面 IO `□→`）與 **GUI 儲罐直接左鍵裝入／右鍵取出互動**（按住 Shift 批次裝取）。
   - 配方 JSON 全面採用 `mold` 完整物品 ID（方便 KubeJS 自訂配方），並提供 `#c:modules` 統一標籤。
4. **繁櫻水晶、世界機制與實用工具**：
   - 新增 4 階繁櫻水晶母岩體系、晶芽／晶簇與全形態熔融流體／硬幣鑄造系統。
   - **下界世界高度星宇粉採集**：參照 AE2 原版隕石粉機制，在下界（`minecraft:the_nether`）最高處朝上放置 ME 破壞面板即可每 10 秒自動向 ME 網路產出星宇粉（與 AE2LT 末地蒼穹粉完全相容無衝突）。
   - 提供 **AE 充能型幻憶手杖（Memorial Staff）**，消耗 AE 能量即可無損採集各類母岩、基岩與蒼穹轉換核心。
5. **深度跨模組生態聯動與遊戲內指引**：
   - 軟依賴動態整合 **Draconic Evolution、Mekanism、MekMM、Ender IO、Actually Additions、Powah、AllTheOres**，以及 **ExtendedAE、EAEP、AdvancedAE、ECO（大工作站模塊向下相容工作站）、ECOP、AE2CS、AppGen、AE2LT、AE2 GVT、Data Energistics、AE2TS、Molecular Manipulator**。
   - 完整支援 **JEI** 獨立配方頁與催化劑、**Jade** 即時在線與進度提示，以及三語（繁中／簡中／英文）**GuideME** 圖文指南（對機器與模塊按 `G` 鍵快速跳轉）。

### 製作團隊（Credits）
- **擁有者**：`LoliPrincessNina`
- **基本架構**：能工智人
- **主程序**：氖貓（思考等級：高）
- **主美術**：氖貓（思考等級：中）
- **翻譯**：氫貓（思考等級：高）

---

## Core Features (English)

1. **Theme & Unified Visuals**:
   - A Sakura Blossom (`#FFD9E7`) & Enlightened Astral-themed high-performance addon for Applied Energistics 2 (AE2), requiring only `minecraft`, `neoforge`, and `ae2`.
   - All 13 processing machines and 4-tier Energy Cells share a cohesive Sakura Pink block & unified 4-row-aligned GUI design (sky-blue Function/Upgrade slots, light-blue Fluid tanks, pastel-yellow Chemical tanks, lime lightning Battery slots, and a pink-to-gray gradient into the player inventory).
2. **Modular Multi-Purpose Machines (13 Machines + Drive + 4-Tier Energy Cells)**:
   - Swap **Modules** (`Module: ...`), **Molds** (`Mold: ...`), and **Presses** for inscribing, crushing, simultaneous 16-slot calcining (including Mekanism Energized Smelter & dedicated Ender IO single-item smelting), 4-slot independent catalyst crystal/plant germination, melting & casting, phase transitions, universal 2×2 / 3×3 packing & unpacking, dyeing, and crystal fixing.
   - **Sakura Mixer**: Adapts vanilla & modded brewing stand recipes on AE power (no blaze powder), featuring auto-balanced 3-bottle slots, water-bottling, and Capacity Card potion stack expansion.
   - **Sakura Bottling Station**: Handles all bucket/bottle fluid filling and arbitrary fluid/Mekanism chemical container filling (Parallel Card scales per-cycle fill volume).
   - **Sakura Fusion Core**: Conditionally integrates **Draconic Evolution** Fusion Crafting with 4 progressive downward-compatible Fusion Molds and a 36-slot aggregated input matcher.
   - **Omni Galvanizer**: 32-slot parallel AE & FE charger with integrated Player Armor & Offhand slots and smart not-full input / full-only output filtering.
   - **Sakura Generator**: 32-slot parallel solid & fluid fuel generator supporting AE Output Card power-routing priority (ME Network First vs. Green Battery Slot First).
   - **40-Slot Sakura Memorial Drive** (with dedicated Priority panel) and **4-Tier Sakura Energy Cells**.
3. **Advanced Automation & UX**:
   - **Universal Lime Battery Slot**: Discharges any AE/FE battery (including all 4 Sakura Energy Cells) on consuming machines even off-grid, and charges AE/FE items on the Sakura Generator.
   - **Icon-driven 6-Side IO Panel**, **AE Output Card Dual-Icon Export Priority Toggle** (`◇` ME First vs. `□→` Machine Side IO First), and **Direct GUI Tank Click Interaction** (left-click insert, right-click extract, Shift for max).
   - Data-driven JSON recipes use explicit `mold` item IDs for effortless KubeJS customization, plus the unified `#c:modules` item tag.
4. **Sakura Budding Crystals, World Mechanics & Utility Tools**:
   - Adds a 4-stage Budding Sakura Crystal system, buds & cluster, and all-form molten fluid & coin casting.
   - **Nether World-Height Astral Dust Generation**: Mirrors AE2's Sky Stone Dust mechanic—placing an upward-facing ME Annihilation Plane at max build height in `minecraft:the_nether` continuously generates **Astral Dust** directly into the ME network (fully compatible with AE2LT's End Firmament Dust).
   - Includes the AE-powered **Memorial Staff** (`640,000 AE`) for lossless harvesting of budding blocks, Bedrock, and Firmament Conversion Cores.
5. **Deep Soft-Dependency Integration & In-Game Guidance**:
   - Dynamically integrates with **Draconic Evolution, Mekanism, MekMM, Ender IO, Actually Additions, Powah, AllTheOres**, and AE2 addons including **ExtendedAE, EAEP, AdvancedAE, ECO (Large Working Station Module downward-compatible with Working Station), ECOP, AE2CS, AppGen, AE2LT, AE2 GVT, Data Energistics, AE2TS, and Molecular Manipulator**.
   - Full support for **JEI** categories & catalysts, **Jade** live status tooltips, and trilingual (`en_us` / `zh_cn` / `zh_tw`) **GuideME** documentation (hover any machine or module and press `G`).

### Credits
- **Owner**: `LoliPrincessNina`
- **Architecture / Base Framework**: ME
- **Lead Programmer**: Gemini 4 Neon High
- **Lead Artist**: Gemini 4 Neon Medium
- **Translation**: Gemini 4 Hydrogen Medium

---

## KubeJS 7.2 Integration（魔改指南）

Sakura Memorial registers a native KubeJS 7.2 `RecipeSchema` for every machine under `event.recipes.sakuramemorial.<machine_id>(item_outputs, item_inputs)`:

```js
ServerEvents.recipes(event => {
  // Example 1: Sakura Calciner (item -> item)
  event.recipes.sakuramemorial.sakura_calciner(
    ['2x minecraft:iron_ingot'],
    ['minecraft:raw_iron']
  ).module('sakuramemorial:furnace_module')
   .energy(2000)
   .time(80)

  // Example 2: Sakura Phasor (fluid -> fluid)
  event.recipes.sakuramemorial.sakura_phasor([], [])
    .fluidInput('1000x minecraft:water')
    .fluidOutput(Fluid.of('mekanism:heavy_water', 1000))
    .module('sakuramemorial:heavy_water_module')
    .energy(4000)
    .time(40)
})
```

- **Supported Machine IDs**: `sakura_phasor`, `sakura_calciner`, `sakura_germinator`, `sakura_collapsor`, `sakura_synthesizer`, `sakura_disintegrator`, `sakura_polymerizer`, `sakura_refluentor`, `sakura_mixer`, `sakura_bottling_station`, `sakura_vacuum_station`, `sakura_fusion_core`, `sakura_dreamweaver`.
- **Chainable Optional Methods**: `.module(id)` (defaults to `sakuramemorial:blank_module`), `.catalyst(ingredient)`, `.fluidInput(sizedFluid)`, `.fluidOutput(fluidStack)`, `.energy(double)` (default `1000`), `.time(int)` (default `100`).
