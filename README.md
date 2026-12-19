# AE2: Sakura Memorial（AE2: 繁櫻幻憶）

> An Applied Energistics 2 (AE2) high-performance addon for Minecraft 1.21.1 (NeoForge), themed around **Sakura Blossoms** and **Enlightened Astral** energy.
>
> 以「繁櫻」與「輝光星宇」為主題的 Applied Energistics 2（AE2）高效能附屬模組（Minecraft 1.21.1 / NeoForge）。

---

## 最新版本更新（v21.0.3）

1. **新增機器「繁櫻碎星儀（Sakura Starbreaker）」**：
   - 支援 **4×4 並行虛擬破壞方塊**，左上角配置黃底專屬工具槽（不消耗工具耐久度與電量，全面適配 AIOTs／Paxel／Mekanism 原子再造機與 Meka-Tool 等多功能工具）。
   - 採用原版挖掘時間公式並疊加效率附魔與加速卡加速，支援並行卡提高單槽同時挖掘數量，內建自動分配按鈕與完整 GuideME 說明。
2. **繁櫻汐影儀（釣魚機）介面與容量優化**：
   - 釣魚竿移至左上角黃底專屬槽位，輸出區大幅擴充至 **32 格**，並同步更新 JEI 與 GuideME 說明。
3. **跨模組相容與配方擴充**：
   - **神化附魔灌注（Apothic Enchanting）**移至**繁櫻織夢儀**執行並無視環境條件，補齊 13 格滿配書架合成配方。
   - 修復 **MEKE 硅岩反應堆模塊**（圖標、功能與 330 塊多方塊完整配方）。
   - **繁櫻模造儀**支援「**寰宇壓印模板**」不消耗通配所有兩輸入壓印配方。
   - **引力世界交互模塊**新增黑洞／白洞 `1:1` 轉換混沌物質，以及 `paradox_crystal_seed` + 福魯伊克斯塊培育近乎無瑕的悖論水晶母岩。
   - 修復**數據重組模塊**輸入／輸出 AE 鍵完整提取。
4. **操作與視覺體驗優化**：
   - 所有機器能源槽全面相容 AE2 原版與附屬模組電池（含創造能源元件）。
   - 統一所有機器 JEI 流體／化學品為 `100%` 滿槽且不溢界顯示。
   - 實作模組顯示名稱多語系切換（物品 Tooltip 與 Jade 準星提示）。

---

## 核心特色（繁體中文）

1. **主題定位與零頻道高效率架構**：
   - 以「繁櫻（`#FFD9E7`）」與「輝光星宇」為核心視覺與材料體系的 AE2 附屬模組，僅強依賴 `minecraft`、`neoforge` 與 `ae2`。
   - 全部 **20 台處理機器**與 **8 階繁櫻幻憶能源元件**皆採用統一櫻花粉介面與 **0 頻道、0 待機耗電**設計，支援 ME 網路、FE 管道（`1 AE = 2 FE`）與每機內建的綠色電池槽離網供電（全面相容 AE2 原版與附屬模組能源元件，含創造能源元件）。
2. **雙模塊驅動的多功機器體系（20 台機器 + 40 格驅動器 + 8 階能源元件）**：
   - 採用極簡**雙模塊架構**（`blank_module` 空白模塊 + 透過 `sakuramemorial:recipe_group` 驅動的 `filled_module` 已填充模塊）與切石機 **13 種模具**，搭配可替換壓印模板（含可不消耗通配所有兩輸入壓印配方的「寰宇壓印模板」），以精簡機器涵蓋全流程加工：
     - **能源與基礎站**：**繁櫻聚能儀**（被動 `100 AE/t` + 32 格固體／流體燃料並行發電）、**繁櫻凝能儀**（32 格 AE/FE 並行充能 + 玩家盔甲／副手槽）、**繁櫻匠作站**（合成功能模塊）、**繁櫻真空站**與**繁櫻灌裝站**（流體與 Mekanism 化學品容器自動化抽灌）、**繁櫻混合儀**（免烈焰粉 AE 釀造藥水 + 3 瓶自動均分 + 容量卡破堆疊）。
     - **核心加工機器**：**繁櫻匯鑄儀**、**繁櫻迴流儀**、**繁櫻鍛冶儀**（16 格同時燒煉）、**繁櫻培育儀**（4 格獨立不消耗催化劑，支援全原版植物與 15 個水晶家族）、**繁櫻解絡儀**（16 格同時粉碎與模塊逆向拆解）、**繁櫻嬗變儀**（固／液／氣四相變、熔融鑄造與 Mekanism 20 種化學機整合）、**繁櫻模造儀**（壓印、通用 2×2／3×3 壓縮拆解與模具成型）、**繁櫻坍縮儀**（物質球／奇點／奇點立方與大宗壓縮累積緩衝）。
     - **生態與特化機器**：**繁櫻碎星儀**（4×4 並行虛擬破壞方塊，黃底不耗耐久／電量工具槽適配 AIOTs／Paxel／MEK 工具，支援原版挖掘時間公式、效率與加速／並行卡及自動分配按鈕）、**繁櫻汐影儀**（左上角黃底釣魚竿專屬槽 + 32 格大容量輸出自動釣魚）、**繁櫻百匯儀**（自動化村民交易）、**繁櫻共鳴儀**（標籤統一與礦辭轉換）。
     - **終極跨介質與大格陣機器**：**繁櫻織夢儀**（16 格通用 AE 鍵輸入／輸出，直接吞吐流體、化學品與各類自訂 AE 鍵，整合神化附魔灌注與引力世界交互等配方，內建倍增卡與閃電坍縮矩陣加成槽）、**繁櫻構築儀**（9×9 超大 81 格輸入，支援龍之研究 4 階聚合與悖論無限能量卡超頻至最高 `2E AE`、擴展合成、無盡貪婪與農夫樂事烹飪）。
   - **存儲與能源**：**40 格繁櫻幻憶驅動器**（僅佔 1 頻道，內建優先級面板）、**8 階繁櫻幻憶能源元件**（基礎 `12.8M AE` 至悖論無限 `26.84T AE`），以及專為 **9 種繁櫻幻憶專屬 AE 鍵**打造的 **1k–256M 存儲元件、便攜存儲元件與創造磁盤**。
3. **8 階升級卡與極致自動化體驗**：
   - 全新 **8 階升級卡體系**（基礎 → 高級 → 精英 → 終極 → 絕對 → 至尊 → 寰宇支配 → 悖論無限），涵蓋加速（最高 `256x` 並啟用 `1 tick` 超頻）、並行（最高 `65,536x`）、能量（最高 `536.87G AE` / `100%` IO）與容量，另設獨立 **AE 輸出卡**槽位（支援 ME 優先 / 側面 IO 優先雙模式切換與手動一鍵匯出）。
   - 支援 **6 面獨立 IO 配置**、**16 格配方白名單**（支援 JEI 直接拖放）、**4 種紅石模式**、**自動均分**、**GUI 儲罐直接左鍵灌入／右鍵抽出**，以及破壞保留 NBT（單獨放入工作台可清空 NBT）。
4. **實用工具與世界機制**：
   - **繁櫻幻憶卡**：支援選擇性同步（IO／白名單／紅石／自動均分）與最高 **1,024 台同種機器 BFS 連鎖貼上**（`Ctrl + 右鍵`）。
   - **幻憶手杖（`640,000 AE`）**：消耗 `10,000 AE` 即可無損採集各類水晶母岩、基岩、強化深板岩、生怪磚與蒼穹轉換核心。
   - **繁櫻占位符**：鎖定機器槽位上限為 1 且完全免疫外部管道與自動化，防混料神器。
   - **4 階繁櫻水晶母岩**（可用繁櫻染料直接右鍵轉化 AE2 賽特斯母岩）與 **下界最高處朝上放置 ME 破壞面板自動產出星宇粉**機制。
5. **深度跨模組生態聯動、原生 KubeJS 7.2 與三語指南**：
   - 零強依賴動態整合 **Create、Draconic Evolution、Mekanism、MekMM、Ender IO、Actually Additions、Powah、AllTheOres、Extended Crafting、Re-Avaritia、Farmer's Delight、Avaritia's Delight**，以及 **ExtendedAE、EAEP、AdvancedAE、ECO、ECOP、AE2CS、AppGen、AE2LT、AE2 GVT、Data Energistics、AE2TS、Molecular Manipulator**。
   - 原生提供 **KubeJS 7.2 `RecipeSchema`**、完整 **JEI** 配方與自訂 AE 鍵支援、**Jade** 即時提示，以及全面重構的**三語（繁中／簡中／英文）GuideME 萌新圖文指南與 KubeJS 教學**（懸停機器或模塊按 `G` 鍵快速跳轉）。

### 製作團隊（Credits）
- **擁有者**：`LoliPrincessNina`
- **基本架構**：能工智人
- **主程序**：氖貓（思考等級：高）
- **主美術**：氖貓（思考等級：中）
- **翻譯**：氫貓（思考等級：高）

---

## What's New in v21.0.3

1. **New Machine — Sakura Starbreaker**:
   - Performs **4×4 parallel virtual block breaking** with a dedicated top-left yellow-tinted Tool Slot (zero durability and energy consumption; supports multi-tools such as AIOTs, Paxels, Mekanism Atomic Disassembler, and Meka-Tool).
   - Follows vanilla mining-time formulas stacked with Efficiency enchantments and Acceleration Cards, supports Parallel Cards to mine more blocks per slot simultaneously, and includes an Auto-Distribute button plus full GuideME documentation.
2. **Sakura Tideveil (Fishing Machine) UI & Capacity Upgrade**:
   - Moved the fishing rod to a dedicated top-left yellow-tinted slot and expanded the output inventory to **32 slots**, with updated JEI and GuideME pages.
3. **Cross-Mod Compatibility & Recipe Expansion**:
   - Moved **Apothic Enchanting** infusion recipes to the **Sakura Dreamweaver** with environmental requirements ignored, and completed the 13-slot full-bookshelf crafting recipe.
   - Fixed the **MEKE Naquadah Reactor Module** (icon, functionality, and complete 330-block multiblock recipe).
   - **Sakura Synthesizer** now supports the **Cosmilite Press** as an unconsumed wildcard press for all 2-input inscriber recipes.
   - **Gravitational World Interaction Module** adds `1:1` Black Hole / White Hole conversion to Chaotic Matter, plus `paradox_crystal_seed` + Fluix Block cultivation for Flawless-tier Paradox Budding Crystals.
   - Fixed complete input/output AEKey extraction for the **Data Reconstruction Module**.
4. **UX & Visual Polish**:
   - All machine battery slots now support vanilla AE2 and addon energy cells (including Creative Energy Cells).
   - Unified all machine JEI fluid and chemical tanks to render at `100%` full without overflowing boundaries.
   - Implemented localized mod display name switching for item tooltips and Jade HUD overlays.

---

## Core Features (English)

1. **Theme & Zero-Channel High-Performance Architecture**:
   - A Sakura Blossom (`#FFD9E7`) & Enlightened Astral-themed high-performance addon for Applied Energistics 2 (AE2), requiring only `minecraft`, `neoforge`, and `ae2`.
   - All **20 processing machines** and **8-tier Sakura Memorial Energy Cells** share a cohesive Sakura-pink UI and run with **0 AE2 channels** and **0 idle power drain**, supporting ME network power, FE pipes (`1 AE = 2 FE`), and a built-in Lime Battery Slot for off-grid operation (compatible with AE2 & addon energy cells, including Creative Energy Cells).
2. **Dual-Module Multi-Purpose Machine Ecosystem (20 Machines + 40-Slot Drive + 8-Tier Energy Cells)**:
   - Driven by a streamlined **Dual-Module architecture** (`blank_module` + `filled_module` keyed by `sakuramemorial:recipe_group`) and **13 Stonecutter Molds**, plus universal **Cosmilite Press** wildcard support for 2-input inscribing:
     - **Power & Utility Stations**: **Sakura Generator** (`100 AE/t` passive + 32-slot parallel solid/fluid burning), **Sakura Galvanizer** (32-slot AE/FE charging with Armor & Offhand slots), **Sakura Forger** (module crafting), **Sakura Vacuum & Bottling Stations** (fluid & Mekanism chemical container draining/filling), and **Sakura Mixer** (AE-powered brewing without blaze powder, 3-bottle auto-balance, and Capacity Card potion stacking).
     - **Modular Processing Machines**: **Sakura Polymerizer**, **Sakura Refluentor**, **Sakura Calciner** (16-slot simultaneous smelting), **Sakura Germinator** (4 unconsumed catalyst slots for vanilla plants & 15 crystal families), **Sakura Disintegrator** (16-slot simultaneous crushing & module reverse-decomposition), **Sakura Phasor** (all-phase transitions, melting/casting, and 20 Mekanism chemical machines), **Sakura Synthesizer** (inscribing, universal 2×2/3×3 packing & unpacking, and molds), and **Sakura Collapsor** (Matter Balls, Singularities, and persistent cumulative compression buffer).
     - **Specialized & Utility Machines**: **Sakura Starbreaker** (4×4 parallel virtual block breaking with a lossless tool slot for AIOTs/Paxels/Mekanism tools, vanilla mining-time scaling, Acceleration & Parallel cards, and Auto-Distribute), **Sakura Tideveil** (dedicated fishing rod slot + 32-slot output automatic fishing), **Sakura Emporium** (automated villager trading), and **Sakura Harmonizer** (tag unification).
     - **Endgame Multi-Medium & Massive Grid Machines**: **Sakura Dreamweaver** (16 generic AEKey input/output slots for fluids, chemicals, and custom AE Keys, supporting Apothic Enchanting & Gravitational World Interaction, plus Multiplication Card & Lightning Collapse Matrix bonus slots) and **Sakura Fabricator** (9×9 81-slot grid supporting Draconic Evolution 4-tier Fusion with Infinite Energy Card overdrive up to `2E AE`, Extended Crafting, Re-Avaritia, and Farmer's Delight cooking).
   - **Storage & Energy**: **40-slot Sakura Memorial Drive** (1 channel, built-in Priority UI), **8-tier Sakura Memorial Energy Cells** (`12.8M AE` up to `26.84T AE`), and **1k–256M Storage Cells, Portable Cells & Creative Cell** for **9 custom Sakura Memorial AE Keys**.
3. **8-Tier Upgrade Cards & Advanced Automation**:
   - **8-tier Upgrade Cards** (Basic → Infinite) for Acceleration (up to `256x` + `1-tick` overclock), Parallel (up to `65,536x`), Energy (up to `536.87G AE` / `100%` IO), and Capacity, plus a dedicated **AE Output Card** slot (ME First vs. Side IO First priority toggle and one-click manual export).
   - Full **6-side IO configuration**, **16-slot Recipe Whitelist** (with JEI ghost drag-and-drop), **4 Redstone modes**, **Auto-Balance**, **direct GUI tank click interaction**, and NBT retention on break (craft alone to wipe NBT).
4. **Utility Tools & World Mechanics**:
   - **Sakura Memory Card**: Selective config sync (IO, Whitelist, Redstone, Auto-Balance) and **BFS chain paste** across up to **1,024 connected identical machines** (`Ctrl + Right-Click`).
   - **Memorial Staff (`640,000 AE`)**: Losslessly harvests budding blocks, Bedrock, Reinforced Deepslate, Spawners, Vaults, and Firmament Conversion Cores for `10,000 AE` per use.
   - **Sakura Placeholder**: Locks a slot to stack size 1 and blocks all pipes/automation.
   - **4-Stage Budding Sakura Crystals** (right-click AE2 Budding Certus Quartz with Sakura Dye to convert in-place) and **Nether max build height upward ME Annihilation Plane Astral Dust generation**.
5. **Deep Cross-Mod Ecosystem, Native KubeJS 7.2 & Trilingual Handbook**:
   - Soft-dependency integration with **Create, Draconic Evolution, Mekanism, MekMM, Ender IO, Actually Additions, Powah, AllTheOres, Extended Crafting, Re-Avaritia, Farmer's Delight, Avaritia's Delight**, and major AE2 addons (**ExtendedAE, EAEP, AdvancedAE, ECO, ECOP, AE2CS, AppGen, AE2LT, AE2 GVT, Data Energistics, AE2TS, Molecular Manipulator**).
   - Native **KubeJS 7.2 `RecipeSchema`**, full **JEI** & **Jade** integration, and a completely rebuilt trilingual (`en_us` / `zh_cn` / `zh_tw`) **GuideME** beginner handbook & KubeJS scripting guide (hover any machine or module and press `G`).

### Credits
- **Owner**: `LoliPrincessNina`
- **Architecture / Base Framework**: ME
- **Lead Programmer**: Gemini 4 Neon High
- **Lead Artist**: Gemini 4 Neon Medium
- **Translation**: Gemini 4 Hydrogen Medium

---

## KubeJS 7.2 Quick Example

Sakura Memorial registers native KubeJS 7.2 `RecipeSchema`s under `event.recipes.sakuramemorial.<machine_id>(item_outputs, item_inputs)` (and generic `event.recipes.sakuramemorial.machine_processing(machine, item_outputs, item_inputs)`):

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
})
```

- **Supported Machine IDs (14)**: `sakura_forger`, `sakura_vacuum_station`, `sakura_bottling_station`, `sakura_mixer`, `sakura_polymerizer`, `sakura_refluentor`, `sakura_calciner`, `sakura_germinator`, `sakura_disintegrator`, `sakura_phasor`, `sakura_synthesizer`, `sakura_collapsor`, `sakura_dreamweaver`, `sakura_fabricator`.
- **Chainable Optional Methods**: `.recipeGroup(id)` (default `sakuramemorial:blank_module`), `.catalyst(ingredient)`, `.fluidInput(sizedFluid)`, `.fluidOutput(fluidStack)`, `.energy(double)` (default `16000`), `.time(int)` (default `200`).
