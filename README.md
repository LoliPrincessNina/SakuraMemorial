# AE2: Sakura Memorial（AE2: 繁櫻幻憶）

> An Applied Energistics 2 (AE2) high-performance addon for Minecraft 1.21.1 (NeoForge), themed around **Sakura Blossoms**, **Glacial Prism**, and **Enlightened Astral** energy.
>
> 以「繁櫻」、「霜華靈髓」與「輝光星宇」為主題的 Applied Energistics 2（AE2）高效能附屬模組（Minecraft 1.21.1 / NeoForge）。

---

## 核心特色（繁體中文）

1. **主題定位與零頻道高效率架構**：
   - 以「繁櫻（`#FFD9E7`）」、「霜華靈髓」、「輝光星宇」至「奇蹟／溟瀚／創世」為核心視覺與材料體系的 AE2 附屬模組，強依賴 `minecraft`、`neoforge`、`ae2` 與 `ae2jeiintegration`。
   - 全部 **20 台單方塊處理機器**與 **7 階繁櫻幻憶能量單元**皆採用統一櫻花粉介面與 **0 頻道、0 待機耗電**設計，支援 ME 網路、FE 管道（`1 AE = 2 FE`）與每機內建的綠色電池槽離網供電（全面相容 AE2 原版與附屬模組能量單元，含創造能量單元）。
2. **五大終局大型多方塊結構與幻夢法杖**：
   - **幻夢法杖（Dreamwand）**：零耗能多方塊建構與安全拆除工具，支援藍圖虛影預覽、阻擋紅框提示、綁定 ME 網路由下而上自動搭建、安全拆除（保留核心、優先回傳 ME 並回收單元內容）以及手持功能單元金框高亮原地替換。
   - **星界聚能塔（Astral Convergence Spire，`25 × 59 × 25`）**：火箭造型終局發電與 AE／FE 儲能巨構，內建三面 `9×9` 功能牆、7 階儲能單元（最高創世級無限 AE／FE）、同步 `1 AE = 2 FE` 雙電輸出、三階冷卻液（永凍星霜最高 **`×64`**）、下載單元 ME 自動補料與上傳單元通量／副產物自動回傳。
   - **永凍聖殿（Permafrost Pantheon，`43 × 35 × 47`）**：冰晶神殿終局全能加工中樞，具 6 格可互換核心功能槽與 288 格雙層神龕牆（54 格樣板／模塊／催化劑單元），整合專屬配方、各類模塊型機器與跨模組加工，創世速度單元可達**瞬間完成且一般產物 ×4**。
   - **織夢星盤（Somnium Planisphere，`45 × 27 × 45`）**：懸浮渾儀動態分裂合成核心，依需求自動分裂獨立子核心並支援**循環自動合成（`Δ+` / `Δ=0`）**，純 AE 供電、免冷卻液，算力與並行最高可擴充至無限級。
   - **繁櫻幻夢仙境（Sakura Wonderland，`47 × 45 × 47`）**：童話花園分子裝配矩陣，四象限八面 `6×6` 花廊共 288 格樣板單元（最高 **`15,552` 張分子裝配樣板**），支援泣霜結晶催化、自動上傳樣板與副產繁櫻幻憶。
   - **幻憶秘閣（Mnemosyne Athenaeum，`47 × 47 × 47`）**：三層八角穹頂大圖書館，整合**超級 ME 控制器**、**無線共享頻道池（幻憶節點 + 繁櫻幻憶線纜）**、**虛擬量子橋艙室**、**128 格免種類稅存儲牆（含 7 階分階存儲、不可堆疊／大宗／溢出／萬象／10 種主題無限單元）**、**自動請求與量子合成大腦**，以及基於官方 AE2 架構打造的 **14 頁可變寬度（9 / 12 / 15 / 18 欄）全能終端與幻憶秘閣無線終端**（含雙模式附魔台、神化附魔參數面板與 10 格升級／10 格視圖元件槽）。
3. **雙模塊驅動的多功機器體系（20 台處理機 + AE 網路中樞 + 7 階能量單元）**：
   - 採用精簡**雙模塊架構**（空白模塊 + 配方組已填充模塊）與切石機 **13 種模具**，搭配可不消耗通配兩輸入壓印配方的「寰宇壓印模板」：
     - **能源與基礎站**：**繁櫻聚能儀**（被動 `100 AE/t` + 32 格固體／液體／Mekanism 化學燃料並行發電，支援冷卻液槽增效：水 `1.5×`、**霜華靈液 `16×`**）、**繁櫻凝能儀**（32 格 AE/FE 並行充能 + 玩家盔甲／副手槽）、**繁櫻匠作站**、**繁櫻真空站**、**繁櫻灌裝站**、**繁櫻混合儀**。
     - **核心加工機器**：**繁櫻匯鑄儀**、**繁櫻迴流儀**、**繁櫻鍛冶儀**（16 格並行燒煉）、**繁櫻培育儀**（4 格不消耗催化劑，支援全原版植物與 15 個水晶家族）、**繁櫻解絡儀**（16 格粉碎與模塊拆解）、**繁櫻嬗變儀**（四相變、熔融鑄造與 Mekanism 20 種化學機整合）、**繁櫻模造儀**、**繁櫻坍縮儀**。
     - **生態與特化機器**：**繁櫻碎星儀**（4×4 並行虛擬破壞方塊與不耗耐久工具槽）、**繁櫻汐影儀**（自動釣魚）、**繁櫻百匯儀**（自動化村民交易）、**繁櫻共鳴儀**（標籤統一與礦辭轉換）。
     - **終極跨介質與大格陣機器**：**繁櫻織夢儀**（16 格通用 AE 鍵輸入／輸出，直接吞吐流體、化學品與各類自訂 AE 鍵，內建倍增卡與閃電坍縮矩陣加成槽）、**繁櫻構築儀**（9×9 超大 81 格輸入，支援龍之研究 4 階聚合、擴展合成、無盡貪婪與農夫樂事烹飪）。
   - **存儲與 AE 網路設備**：**40 格繁櫻幻憶驅動器**（佔 1 頻道，支援 3D 磁碟與 LED 狀態燈渲染）、**繁櫻幻憶樣板供應器**（54 格樣板槽 + 9 格退回物品欄，佔 1 頻道）、**繁櫻幻憶接口**（36 格超大存量接口，佔 1 頻道）、**7 階繁櫻幻憶能量單元**（繁櫻 `25.6M AE` 至創世 **`8E AE`**），以及專為 **9 種繁櫻幻憶專屬 AE 鍵**打造的 **1k–256M 存儲元件、便攜存儲元件、創造繁櫻幻憶磁盤**與 **47 種單品無限磁盤**。
4. **7 階升級卡與極致自動化體驗**：
   - 完整 **7 階升級卡體系**（繁櫻 → 霜華 → 星宇 → 幻憶 → 奇蹟 → 溟瀚 → 創世），涵蓋加速（無耗電懲罰，最高溟瀚 `1 tick`／創世 `0 tick` 瞬間直出）、並行（最高創世無上限）、能量（最高創世 `8E AE` / `100%` IO）與容量（最高 `2,000,000,000`），另設獨立 **AE 輸出卡**槽位（支援 ME 優先 / 側面 IO 優先雙模式與一鍵匯出）。
   - 支援 **6 面獨立 IO 配置**、**16 格配方白名單**（支援 JEI 直接拖放）、**4 種紅石模式**、**自動均分**、**GUI 儲罐直接左鍵灌入／右鍵抽出**，以及破壞保留資料（單獨放入工作台可清空）。
5. **畢業級 AE 能源武器、全能工具與全透明套裝**（全系列永不損壞，支援綁定 AE2 無線訪問點自動補電）：
   - **霜華光劍（Cryo-Saber）**：AE 電力（`8,192,000 AE`）與**霜華靈液**（`256,000 mB`）雙槽驅動（無線自動雙補），5 格攻擊距離、劍／斧／鋤三系相容、原路反彈投射物與免摔傷；內建**居合斬**、**冰氣爆發**與召喚冰精靈夥伴**「冰兒（Icy）」**。
   - **稜光晶弓（Aurora Bow）**：`8,192,000 AE` 純電能源晶弓，免箭矢且 100% 防誤傷自身與冰兒；具備**水晶矢**、**爆炸箭**（不炸方塊）、**反衝箭**（最多反彈 10 次）與**天箭**（5～16 枝箭雨）。
   - **寰宇全能工具（Cosmilite Omni-Tool）**：`32,768,000 AE` 八合一全能工具（鎬、斧、鏟、鋤、剪刀、刷子、跨模組通用扳手、打火石），支援手挖 Allthemodium 三大礦物、掉落物直入背包、1～1,024 調速、內建幸運 X／絲綢之觸／自動熔煉、無聲 10 格瞬移、自帶 Create 工程師護目鏡，以及 **8 種幾何形狀連鎖挖掘**（最高 1,024 格）。
   - **幻憶琉璃套裝（Memorial Riuri Armor）**：全透明 AE 能量盔甲（單件 **`104,857,600,000 AE`**），100% 展示角色皮膚並飄落櫻花花瓣；四件有電時提供免費**創造飛行**、多種環境傷害免疫、**AE 能量護盾**均攤抵傷與致命傷保命被動「**往昔幻影**」（消耗 `52.43G AE`）。
6. **世界結構、實用工具與新材料體系**：
   - **四大探索結構**：**櫻花紀念館**、**極地觀察站**、**失落星界飛船**與**奇蹟之樹**，藏有終局關鍵資源與**奇蹟物質**寶箱。
   - **終局材料與裝飾**：涵蓋**霜華靈髓／霜華靈液**、**奇蹟物質**、**永凍星霜**、**溟瀚銘印**、**創世靈萃／創世原典**、無縫連接透明**繁櫻琉璃／繁櫻幻憶琉璃**、**星空展示台**與塔柱（櫻花／霜華／星塵塔柱）。
   - **繁櫻幻憶卡**（6 類設定＋槽位選擇性同步、無線取物、最高 1,024 台連鎖貼上）、**幻憶手杖**（無損採集母岩／基岩／生怪磚，最高 1,024 格連鎖）與**繁櫻占位符**。
7. **深度跨模組生態聯動、原生 KubeJS 7.2 與三語指南**：
   - 零強依賴動態整合 **Create、Draconic Evolution、Mekanism、MekMM、Ender IO、Actually Additions、Powah、AllTheOres、Extended Crafting、Re-Avaritia、Farmer's Delight、Avaritia's Delight、Apothic Enchanting、Productive Bees**，以及各大 AE2 附屬（**AE2WTLib、Applied Flux、Applied Mekanistics、ExtendedAE、EAEP、AdvancedAE、ME Requester、ECO、ECOP、AE2CS、AppGen、AE2LT、AE2 GVT、Data Energistics、AE2TS、Molecular Manipulator**）。
   - 原生提供 **KubeJS 7.2 `RecipeSchema`**（含單機、繁櫻織夢儀、永凍聖殿與自訂無限磁盤／單元）、完整 **JEI** 與 **Jade** 支援，以及**三語（繁中／簡中／英文）GuideME 新手圖文指南**（懸停物品按 `G` 鍵快速跳轉）。

### 製作團隊（Credits）
- **擁有者**：`Sakura-Rina`
- **基本架構**：能工智人
- **主程序**：氖貓（思考等級：中）
- **主美術**：碳貓（思考等級：高）、氖貓（思考等級：極高）
- **翻譯**：氖貓（思考等級：中）、氫貓（思考等級：中）

---

## Core Features (English)

1. **Theme & Zero-Channel High-Performance Architecture**:
   - A Sakura Blossom (`#FFD9E7`), Glacial Prism, and Enlightened Astral-themed high-performance addon for Applied Energistics 2 (AE2), requiring `minecraft`, `neoforge`, `ae2`, and `ae2jeiintegration`.
   - All **20 single-block processing machines** and **7-tier Sakura Memorial Energy Cells** share a cohesive Sakura-pink UI and run with **0 AE2 channels** and **0 idle power drain**, supporting ME network power, FE pipes (`1 AE = 2 FE`), and a built-in Lime Battery Slot for off-grid operation (compatible with AE2 & addon energy cells, including Creative Energy Cells).
2. **Five Endgame Multiblock Structures & Dreamwand**:
   - **Dreamwand**: Zero-energy multiblock builder and safe dismantler featuring hologram previews, red obstruction highlights, ME-linked bottom-to-top auto-building, safe dismantling (preserves the core, returns items to ME first, and recovers internal unit contents), and golden slot highlighting with in-place unit swapping.
   - **Astral Convergence Spire (`25 × 59 × 25`)**: Rocket-shaped endgame power plant and AE/FE vault with three `9×9` functional walls, 7-tier energy cells (up to infinite Genesis AE/FE), simultaneous `1 AE = 2 FE` generation, 3-tier coolants (up to **`×64`** with Stellar Permafrost), Download Unit ME auto-pull, and Upload Unit Flux/byproduct export.
   - **Permafrost Pantheon (`43 × 35 × 47`)**: Glacier-temple all-in-one processing hub with 6 interchangeable core functional slots and 288 two-tier shrine slots (54-slot Pattern, Module, and Catalyst Units), unifying exclusive, modular, and cross-mod processing up to **Genesis instant crafting with ×4 normal output**.
   - **Somnium Planisphere (`45 × 27 × 45`)**: Floating armillary dynamic-splitting AE2 Crafting CPU with **cyclic autocrafting (`Δ+` / `Δ=0`)**, pure AE power (no coolant), and scalable infinite crafting storage and parallel processing.
   - **Sakura Wonderland (`47 × 45 × 47`)**: Fairy-tale molecular assembly matrix with 288 Pattern Unit slots across eight `6×6` gallery walls (up to **`15,552` molecular patterns**), Weeping Rime catalysis, auto pattern upload, and Sakura Memorial byproducts.
   - **Mnemosyne Athenaeum (`47 × 47 × 47`)**: Three-story octagonal grand library combining a **Super ME Controller**, **wireless shared channel pools (Mnemosyne Nodes + Sakura Memorial Cable)**, **virtual Quantum Bridge cabins**, **128 zero-type-tax storage wall slots (7 tiered types + Unstackable / Bulk / Overflow / Omniverse / 10 Themed Infinite Units)**, **Request & Quantum Crafter automation brains**, and a **14-tab dynamic-width (`9 / 12 / 15 / 18` cols) AE2-native Omniterminal & Wireless Terminal** (including Dual-Mode Enchanting, Apothic controls, 10 upgrade slots, and 10 View Cell slots).
3. **Dual-Module Multi-Purpose Machine Ecosystem (20 Machines + AE Hub Blocks + 7-Tier Energy Cells)**:
   - Driven by a streamlined **Dual-Module architecture** (Blank Module + recipe-group Filled Module) and **13 Stonecutter Molds**, plus universal **Cosmilite Press** wildcard support for 2-input inscribing:
     - **Power & Utility Stations**: **Sakura Generator** (`100 AE/t` passive + 32-slot parallel solid/fluid/Mekanism chemical burning with `1.5×` Water or `16×` **Glacial Aether** cooling boost), **Sakura Galvanizer** (32-slot AE/FE charging + Armor & Offhand), **Sakura Forger**, **Sakura Vacuum & Bottling Stations**, and **Sakura Mixer**.
     - **Modular Processing Machines**: **Sakura Polymerizer**, **Sakura Refluentor**, **Sakura Calciner** (16-slot smelting), **Sakura Germinator** (4 unconsumed catalyst slots for vanilla plants & 15 crystal families), **Sakura Disintegrator** (16-slot crushing & module decomposition), **Sakura Phasor** (all-phase transitions, melting/casting, and 20 Mekanism chemical machines), **Sakura Synthesizer**, and **Sakura Collapsor**.
     - **Specialized & Utility Machines**: **Sakura Starbreaker** (4×4 parallel virtual block breaking with lossless tool slot), **Sakura Tideveil** (automated fishing), **Sakura Emporium** (automated villager trading), and **Sakura Harmonizer** (tag unification).
     - **Endgame Multi-Medium & Massive Grid Machines**: **Sakura Dreamweaver** (16 generic AE Key input/output slots for fluids, chemicals, and custom resources, plus Multiplication Card & Lightning Collapse Matrix bonus slots) and **Sakura Fabricator** (9×9 81-slot grid supporting Draconic Evolution 4-tier Fusion, Extended Crafting, Re-Avaritia, and Farmer's Delight cooking).
   - **Storage & AE Network Blocks**: **40-slot Sakura Memorial Drive** (1 channel, 3D cell & live LED rendering), **Sakura Memorial Pattern Provider** (54 pattern slots + 9 return slots, 1 channel), **Sakura Memorial Interface** (36 high-capacity stock slots, 1 channel), **7-tier Sakura Memorial Energy Cells** (Sakura `25.6M AE` up to Genesis **`8E AE`**), **1k–256M Storage Cells, Portable Cells & Creative Cell** for **9 custom Sakura Memorial AE Keys**, plus **47 Infinite Storage Cells**.
4. **7-Tier Upgrade Cards & Advanced Automation**:
   - **7-tier Upgrade Cards** (Sakura → Glacial → Astral → Memorial → Miracle → Fathomless → Genesis) for Acceleration (no energy penalty, up to `1-tick` Fathomless / `0-tick` instant Genesis), Parallel (up to unlimited Genesis), Energy (up to `8E AE` / `100%` IO), and Capacity (up to `2,000,000,000`), plus a dedicated **AE Output Card** slot (ME First vs. Side IO First toggle and one-click manual export).
   - Full **6-side IO configuration**, **16-slot Recipe Whitelist** (with JEI drag-and-drop), **4 Redstone modes**, **Auto-Balance**, **direct GUI tank click interaction**, and data retention on break (craft alone to wipe).
5. **Endgame AE Weapons, Omni-Tool & Transparent Armor** (unbreakable, with AE2 Wireless Access Point auto-refill):
   - **Cryo-Saber**: Dual-tank **AE Energy** (`8,192,000 AE`) & **Glacial Aether** (`256,000 mB`) blade with wireless dual auto-refill, 5-block reach, Sword/Axe/Hoe support, idle projectile reflection, fall immunity, **Glacial Iaijutsu**, **Cryo Burst**, and **Summon / Recall Icy**.
   - **Aurora Bow**: Pure AE-powered crystalline bow (`8,192,000 AE`), arrowless and 100% friendly-fire safe for you and Icy, featuring **Crystal Arrows**, **Explosive Arrow** (block-safe), **Rebound Arrow** (up to 10 bounces), and **Sky Arrow** (5–16 arrow barrage).
   - **Cosmilite Omni-Tool**: `32,768,000 AE` 8-in-1 tool (Pickaxe, Axe, Shovel, Hoe, Shears, Brush, Universal Wrench, Flint & Steel) capable of mining Allthemodium-tier ores, direct-to-inventory drops, adjustable 1–1,024 speed, built-in Fortune X / Silk Touch / Auto-Smelt, silent 10-block blink, built-in Create Engineer's Goggles, and **8-shape chain mining** (up to 1,024 blocks).
   - **Memorial Riuri Armor**: Completely transparent endgame AE armor set (**`104,857,600,000 AE`** per piece — Veil, Plume, Silks, Chimes) showing 100% of your player skin with ambient sakura petals; full powered set grants free **Creative Flight**, environmental immunities, **AE Energy Shield**, and the **Phantom of the Past** lethal-damage revival passive (`52.43G AE`).
6. **Worldgen Structures, Utility Tools & Materials**:
   - **4 Worldgen Structures**: **Sakura Memorial Hall**, **Polar Observatory**, **Lost Astral Ship**, and **Tree of Miracles**, featuring endgame resources and **Miracle Matter** loot chests.
   - **Endgame Materials & Decor**: **Glacial Prism & Glacial Aether**, **Miracle Matter**, **Stellar Permafrost**, **Fathomless Sigil**, **Genesis Quintessence & Genesis Codex**, connected transparent **Sakura Riuri / Sakura Memorial Riuri**, Astral Pedestal, and decorative Monoliths.
   - **Sakura Memory Card** (selective config + slot sync, wireless pull, up to 1,024 chain paste), **Memorial Staff** (lossless budding/Bedrock/Spawner harvesting up to 1,024 chain), and **Sakura Placeholder**.
7. **Deep Cross-Mod Ecosystem, Native KubeJS 7.2 & Trilingual Handbook**:
   - Soft-dependency integration with **Create, Draconic Evolution, Mekanism, MekMM, Ender IO, Actually Additions, Powah, AllTheOres, Extended Crafting, Re-Avaritia, Farmer's Delight, Avaritia's Delight, Apothic Enchanting, Productive Bees**, and major AE2 addons (**AE2WTLib, Applied Flux, Applied Mekanistics, ExtendedAE, EAEP, AdvancedAE, ME Requester, ECO, ECOP, AE2CS, AppGen, AE2LT, AE2 GVT, Data Energistics, AE2TS, Molecular Manipulator**).
   - Native **KubeJS 7.2 `RecipeSchema`** (machines, Sakura Dreamweaver, Permafrost Pantheon, and custom Infinite Cells/Units), full **JEI** & **Jade** integration, and a trilingual (`en_us` / `zh_cn` / `zh_tw`) **GuideME** handbook (hover any item and press `G`).

### Credits
- **Owner**: `Sakura-Rina`
- **Architecture / Base Framework**: Myself
- **Lead Programmer**: Gemini 4 Neon Medium
- **Lead Artist**: Gemini 4 Carbon High, Gemini 4 Neon Extra High
- **Translation**: Gemini 4 Neon Medium, Gemini 4 Hydrogen Medium

---

## KubeJS 7.2 Quick Example

Sakura Memorial registers native KubeJS 7.2 `RecipeSchema`s under `event.recipes.sakuramemorial.<machine_id>(...)`, including `sakura_dreamweaver` and `permafrost_pantheon`, plus the global `SakuraInfinite` helper for custom Infinite Cells & Mnemosyne Athenaeum Infinite Units:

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

- **Supported Machine IDs**: `sakura_forger`, `sakura_vacuum_station`, `sakura_bottling_station`, `sakura_mixer`, `sakura_polymerizer`, `sakura_refluentor`, `sakura_calciner`, `sakura_germinator`, `sakura_disintegrator`, `sakura_phasor`, `sakura_synthesizer`, `sakura_collapsor`, `sakura_dreamweaver`, `sakura_fabricator`, and `permafrost_pantheon`.
- **Chainable Optional Methods (Machines)**: `.recipeGroup(id)` (default `sakuramemorial:blank_module`), `.catalyst(ingredient)`, `.fluidInput(sizedFluid)`, `.fluidOutput(fluidStack)`, `.chemicalInput(chemStack)`, `.chemicalOutput(chemStack)`, `.energy(double)` (default `16000`), `.time(int)` (default `200`).
- **Custom Infinite Helper (`SakuraInfinite`)**: `SakuraInfinite.cell(entries, title?, color?)` (`sakuramemorial:custom_infinite_cell`) and `SakuraInfinite.unit(entries, title?, color?)` (`sakuramemorial:mnemosyne_athenaeum_infinite_custom`) with built-in JEI subtype support. See the in-game **GuideME → KubeJS** chapter for full syntax and examples.

---

## 授權條款（License）

本專案採用 **GNU General Public License v3.0 (GPLv3)** 授權發布，完整條文請見 [LICENSE](LICENSE)，第三方來源說明請見 [NOTICE](NOTICE)。

- 本專案早期版本採用 MIT 授權；為符合參照／改寫 **Neo ECO AE Extension (ECO)**（`DancingSnow0517/NeoECOAEExtension`，GPLv3）相關設計與邏輯之授權要求，現已轉為 **GPLv3**。
- 凡參照或改寫自 ECO 的實作，均將保留原作歸屬並於對應檔案與 [NOTICE](NOTICE) 標明修改內容。

This project is licensed under the **GNU General Public License v3.0 (GPLv3)**. See [LICENSE](LICENSE) for the full text and [NOTICE](NOTICE) for third-party attributions (including **Neo ECO AE Extension** by `DancingSnow0517`, GPLv3). Earlier versions were licensed under the MIT License; the project transitioned to GPLv3 to comply with copyleft obligations where ECO designs or logic are referenced.
