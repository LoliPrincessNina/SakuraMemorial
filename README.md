# AE2: Sakura Memorial（AE2: 繁櫻幻憶）

> An Applied Energistics 2 (AE2) high-performance addon for Minecraft 1.21.1 (NeoForge), themed around **Sakura Blossoms** and **Enlightened Astral** energy.
>
> 以「繁櫻」與「輝光星宇」為主題的 Applied Energistics 2（AE2）高效能附屬模組（Minecraft 1.21.1 / NeoForge）。

---

## 核心特色（繁體中文）

1. **主題定位與零頻道高效率架構**：
   - 以「繁櫻（`#FFD9E7`）」、「輝光星宇」與「霜華靈髓」為核心視覺與材料體系的 AE2 附屬模組，僅強依賴 `minecraft`、`neoforge` 與 `ae2`。
   - 全部 **20 台處理機器**與 **8 階繁櫻幻憶能源元件**皆採用統一櫻花粉介面與 **0 頻道、0 待機耗電**設計，支援 ME 網路、FE 管道（`1 AE = 2 FE`）與每機內建的綠色電池槽離網供電（全面相容 AE2 原版與附屬模組能源元件，含創造能源元件）。
2. **雙模塊驅動的多功機器體系（20 台機器 + 40 格驅動器 + 8 階能源元件）**：
   - 採用極簡**雙模塊架構**（`blank_module` 空白模塊 + 透過 `sakuramemorial:recipe_group` 驅動的 `filled_module` 已填充模塊）與切石機 **13 種模具**，搭配可替換壓印模板（含可不消耗通配所有兩輸入壓印配方的「寰宇壓印模板」），以精簡機器涵蓋全流程加工：
     - **能源與基礎站**：**繁櫻聚能儀**（被動 `100 AE/t` + 32 格固體／液體／Mekanism 化學燃料並行發電，支援冷卻液槽增效：水 `1.5×`、**霜華靈液 `16×`**）、**繁櫻凝能儀**（32 格 AE/FE 並行充能 + 玩家盔甲／副手槽）、**繁櫻匠作站**（合成功能模塊）、**繁櫻真空站**與**繁櫻灌裝站**（流體與 Mekanism 化學品容器自動化抽灌）、**繁櫻混合儀**（免烈焰粉 AE 釀造藥水 + 3 瓶自動均分 + 容量卡破堆疊）。
     - **核心加工機器**：**繁櫻匯鑄儀**、**繁櫻迴流儀**、**繁櫻鍛冶儀**（16 格同時燒煉）、**繁櫻培育儀**（4 格獨立不消耗催化劑，支援全原版植物與 15 個水晶家族）、**繁櫻解絡儀**（16 格同時粉碎與模塊逆向拆解）、**繁櫻嬗變儀**（固／液／氣四相變、熔融鑄造與 Mekanism 20 種化學機整合）、**繁櫻模造儀**（壓印、通用 2×2／3×3 壓縮拆解與模具成型）、**繁櫻坍縮儀**（物質球／奇點／奇點立方與大宗壓縮累積緩衝）。
     - **生態與特化機器**：**繁櫻碎星儀**（4×4 並行虛擬破壞方塊，黃底不耗耐久／電量工具槽適配 AIOTs／Paxel／MEK 工具，支援原版挖掘時間公式、效率與加速／並行卡及自動分配按鈕）、**繁櫻汐影儀**（左上角黃底釣魚竿專屬槽 + 32 格大容量輸出自動釣魚）、**繁櫻百匯儀**（自動化村民交易）、**繁櫻共鳴儀**（標籤統一與礦辭轉換）。
     - **終極跨介質與大格陣機器**：**繁櫻織夢儀**（16 格通用 AE 鍵輸入／輸出，直接吞吐流體、化學品與各類自訂 AE 鍵，整合神化附魔灌注與引力世界交互等配方，內建倍增卡與閃電坍縮矩陣加成槽）、**繁櫻構築儀**（9×9 超大 81 格輸入，支援龍之研究 4 階聚合與悖論無限能量卡超頻至最高 `2E AE`、擴展合成、無盡貪婪與農夫樂事烹飪）。
   - **存儲與能源**：**40 格繁櫻幻憶驅動器**（僅佔 1 頻道，支援 40 槽磁碟 3D 模型與即時 LED 狀態燈渲染，內建優先級面板）、**8 階繁櫻幻憶能源元件**（基礎 `12.8M AE` 至悖論無限 `26.84T AE`），以及專為 **9 種繁櫻幻憶專屬 AE 鍵**打造的 **1k–256M 存儲元件、便攜存儲元件與創造磁盤**。
3. **8 階升級卡與極致自動化體驗**：
   - 完整 **8 階升級卡體系**（基礎 → 高級 → 精英 → 終極 → 絕對 → 至尊 → 寰宇支配 → 悖論無限），涵蓋加速（最高 `256x` 並啟用 `1 tick` 超頻）、並行（最高 `65,536x`）、能量（最高 `536.87G AE` / `100%` IO）與容量，另設獨立 **AE 輸出卡**槽位（支援 ME 優先 / 側面 IO 優先雙模式切換與手動一鍵匯出）。
   - 支援 **6 面獨立 IO 配置**、**16 格配方白名單**（支援 JEI 直接拖放）、**4 種紅石模式**、**自動均分**、**GUI 儲罐直接左鍵灌入／右鍵抽出**，以及破壞保留 NBT（單獨放入工作台可清空 NBT）。
4. **畢業級 AE 能源武器、全能工具與全透明套裝**（全系列永不損壞，支援綁定 AE2 無線訪問點自動補電）：
   - **霜華光劍（Cryo-Saber）**：AE 電力（`8,192,000 AE`）與**霜華靈液**（`256,000 mB`）雙槽驅動（支援 ME 網路無線自動雙補），5 格超長攻擊距離、劍／斧／鋤三系相容、手持待機原路反彈投射物與免摔落傷害；內建短按右鍵**居合斬**、潛行右鍵**冰氣爆發**、蓄力右鍵**召喚／收回冰精靈夥伴「冰兒（Icy）」**。
   - **稜光晶弓（Aurora Bow）**：`8,192,000 AE` 純電能源晶弓，免箭矢且 100% 防誤傷自身與冰兒；左鍵連射無重力直線**水晶矢**，右鍵具備短按**爆炸箭**（不炸方塊）、潛行**反衝箭**（穿透並反彈最多 10 次）與蓄力**天箭**（5～16 枝箭雨，室內外皆可用）。
   - **寰宇全能工具（Cosmilite Omni-Tool）**：`32,768,000 AE` 八合一全能工具（鎬、斧、鏟、鋤、剪刀、刷子、跨模組通用扳手、打火石），支援手挖 Allthemodium 三大礦物、掉落物直入背包、1～128 調速、內建幸運 X／絲綢之觸／自動熔煉、無聲 10 格瞬移、免摔傷與自帶 Create 工程師護目鏡，並搭載 **8 種幾何形狀連鎖挖掘**（最高 1,024 格、`Ctrl` 強制連鎖與流光線框預覽）。
   - **幻憶琉璃套裝（Memorial Riuri Armor）**：由幻憶琉璃紗、羽衣、輕裳、鈴組成的全透明 AE 能量盔甲（單件 `419.4G AE`），穿戴 100% 展示角色皮膚並飄落櫻花花瓣；穿齊四件且有電時提供免費**創造飛行**、多種環境傷害免疫、**AE 能量護盾**均攤抵傷與致命傷保命絕技「**往昔幻影**」。
5. **實用工具、新材料與世界機制**：
   - **繁櫻幻憶卡**：支援 6 類設定與升級卡／模塊／釣竿／工具槽選擇性複製、AE2 無線訪問點遠端取物與安全退回、**精準／模糊貼上模式**、最高 **1,024 台**連鎖貼上（`Ctrl + 右鍵` 強制連鎖）與**櫻花粉線框預覽**。
   - **幻憶手杖（`1,024,000 AE`）**：消耗 `1,000 AE`/格無損採集各類水晶母岩、絲綢之觸類方塊、基岩、強化深板岩、生怪磚與蒼穹轉換核心；支援最高 **1,024 格連鎖採集**、`Ctrl + 右鍵` 強制連鎖與半透明發光線框預覽。
   - **繁櫻占位符**：鎖定機器槽位上限為 1 且完全免疫外部管道與自動化，防混料神器。
   - **霜華靈髓與霜華靈液**：新增霜華靈髓、霜華靈髓粉、15 級發光霜華靈髓塊，以及兼具細雪級冰凍特性與發電機 16 倍冷卻增效的**霜華靈液**；**繁櫻琉璃**與**繁櫻幻憶琉璃**升級為無縫連接透明方塊。
   - **4 階繁櫻水晶母岩**（可用繁櫻染料直接右鍵轉化 AE2 賽特斯母岩）與 **下界最高處朝上放置 ME 破壞面板自動產出星宇粉**機制。
6. **深度跨模組生態聯動、原生 KubeJS 7.2 與三語指南**：
   - 零強依賴動態整合 **Create、Draconic Evolution、Mekanism、MekMM、Ender IO、Actually Additions、Powah、AllTheOres、Extended Crafting、Re-Avaritia、Farmer's Delight、Avaritia's Delight**，以及 **ExtendedAE、EAEP、AdvancedAE、ECO、ECOP、AE2CS、AppGen、AE2LT、AE2 GVT、Data Energistics、AE2TS、Molecular Manipulator**。
   - 原生提供 **KubeJS 7.2 `RecipeSchema`**、完整 **JEI** 配方與自訂 AE 鍵支援、**Jade** 即時提示，以及全面重構的**三語（繁中／簡中／英文）GuideME 萌新圖文指南與 KubeJS 教學**（懸停機器、裝備或模塊按 `G` 鍵快速跳轉）。

### 製作團隊（Credits）
- **擁有者**：`LoliPrincessNina`
- **基本架構**：能工智人
- **主程序**：氖貓（思考等級：高）
- **主美術**：碳貓（思考等級：高）
- **翻譯**：氫貓（思考等級：中）

---

## Core Features (English)

1. **Theme & Zero-Channel High-Performance Architecture**:
   - A Sakura Blossom (`#FFD9E7`), Enlightened Astral, and Glacial Prism-themed high-performance addon for Applied Energistics 2 (AE2), requiring only `minecraft`, `neoforge`, and `ae2`.
   - All **20 processing machines** and **8-tier Sakura Memorial Energy Cells** share a cohesive Sakura-pink UI and run with **0 AE2 channels** and **0 idle power drain**, supporting ME network power, FE pipes (`1 AE = 2 FE`), and a built-in Lime Battery Slot for off-grid operation (compatible with AE2 & addon energy cells, including Creative Energy Cells).
2. **Dual-Module Multi-Purpose Machine Ecosystem (20 Machines + 40-Slot Drive + 8-Tier Energy Cells)**:
   - Driven by a streamlined **Dual-Module architecture** (`blank_module` + `filled_module` keyed by `sakuramemorial:recipe_group`) and **13 Stonecutter Molds**, plus universal **Cosmilite Press** wildcard support for 2-input inscribing:
     - **Power & Utility Stations**: **Sakura Generator** (`100 AE/t` passive + 32-slot parallel solid, fluid, and Mekanism chemical burning with a coolant tank for `1.5×` Water or `16×` **Glacial Aether** output boost), **Sakura Galvanizer** (32-slot AE/FE charging with Armor & Offhand slots), **Sakura Forger** (module crafting), **Sakura Vacuum & Bottling Stations** (fluid & Mekanism chemical container draining/filling), and **Sakura Mixer** (AE-powered brewing without blaze powder, 3-bottle auto-balance, and Capacity Card potion stacking).
     - **Modular Processing Machines**: **Sakura Polymerizer**, **Sakura Refluentor**, **Sakura Calciner** (16-slot simultaneous smelting), **Sakura Germinator** (4 unconsumed catalyst slots for vanilla plants & 15 crystal families), **Sakura Disintegrator** (16-slot simultaneous crushing & module reverse-decomposition), **Sakura Phasor** (all-phase transitions, melting/casting, and 20 Mekanism chemical machines), **Sakura Synthesizer** (inscribing, universal 2×2/3×3 packing & unpacking, and molds), and **Sakura Collapsor** (Matter Balls, Singularities, and persistent cumulative compression buffer).
     - **Specialized & Utility Machines**: **Sakura Starbreaker** (4×4 parallel virtual block breaking with a lossless tool slot for AIOTs/Paxels/Mekanism tools, vanilla mining-time scaling, Acceleration & Parallel cards, and Auto-Distribute), **Sakura Tideveil** (dedicated fishing rod slot + 32-slot output automatic fishing), **Sakura Emporium** (automated villager trading), and **Sakura Harmonizer** (tag unification).
     - **Endgame Multi-Medium & Massive Grid Machines**: **Sakura Dreamweaver** (16 generic AEKey input/output slots for fluids, chemicals, and custom AE Keys, supporting Apothic Enchanting & Gravitational World Interaction, plus Multiplication Card & Lightning Collapse Matrix bonus slots) and **Sakura Fabricator** (9×9 81-slot grid supporting Draconic Evolution 4-tier Fusion with Infinite Energy Card overdrive up to `2E AE`, Extended Crafting, Re-Avaritia, and Farmer's Delight cooking).
   - **Storage & Energy**: **40-slot Sakura Memorial Drive** (1 channel, 40-bay 3D storage cell rendering with live LED status indicators, built-in Priority UI), **8-tier Sakura Memorial Energy Cells** (`12.8M AE` up to `26.84T AE`), and **1k–256M Storage Cells, Portable Cells & Creative Cell** for **9 custom Sakura Memorial AE Keys**.
3. **8-Tier Upgrade Cards & Advanced Automation**:
   - **8-tier Upgrade Cards** (Basic → Infinite) for Acceleration (up to `256x` + `1-tick` overclock), Parallel (up to `65,536x`), Energy (up to `536.87G AE` / `100%` IO), and Capacity, plus a dedicated **AE Output Card** slot (ME First vs. Side IO First priority toggle and one-click manual export).
   - Full **6-side IO configuration**, **16-slot Recipe Whitelist** (with JEI ghost drag-and-drop), **4 Redstone modes**, **Auto-Balance**, **direct GUI tank click interaction**, and NBT retention on break (craft alone to wipe NBT).
4. **Endgame AE Weapons, Omni-Tool & Transparent Armor** (unbreakable, with AE2 Wireless Access Point auto-refill):
   - **Cryo-Saber**: Dual-tank **AE Energy** (`8,192,000 AE`) & **Glacial Aether** (`256,000 mB`) energy blade with wireless dual auto-refill, 5-block reach, Sword/Axe/Hoe compatibility, idle projectile reflection, and fall-damage immunity; features Tap Right-Click **Glacial Iaijutsu**, Shift + Right-Click **Cryo Burst**, and Charged Right-Click **Summon / Recall Icy** (ice spirit companion).
   - **Aurora Bow**: Pure AE-powered crystalline bow (`8,192,000 AE`), arrowless and 100% friendly-fire safe for you and Icy; Left-Click fires straight-flying **Crystal Arrows**, while Right-Click packs Tap **Explosive Arrow** (block-safe), Shift **Rebound Arrow** (piercing with up to 10 bounces), and Charged **Sky Arrow** (5–16 arrow barrage indoors or outdoors).
   - **Cosmilite Omni-Tool**: `32,768,000 AE` 8-in-1 tool (Pickaxe, Axe, Shovel, Hoe, Shears, Brush, Universal Wrench, Flint & Steel) capable of mining Allthemodium-tier ores, with direct-to-inventory drops, adjustable 1–128 mining speed, built-in Fortune X / Silk Touch / Auto-Smelt, silent 10-block blink, fall immunity, built-in Create Engineer's Goggles, and **8-shape chain mining** (up to 1,024 blocks, `Ctrl` force-chain, and wireframe preview).
   - **Memorial Riuri Armor**: Completely transparent endgame AE armor set (`419.4G AE` per piece — Veil, Plume, Silks, Chimes) that shows 100% of your player skin with ambient sakura petals; full powered set grants free **Creative Flight**, environmental immunities, **AE Energy Shield** damage absorption, and the **Phantom of the Past** lethal-damage revival passive.
5. **Utility Tools, Materials & World Mechanics**:
   - **Sakura Memory Card**: Selective sync across 6 config categories plus upgrade/module/rod/tool slots, AE2 Wireless Access Point remote pull & safe return, **Exact / Fuzzy paste modes**, chain paste up to **1,024 connected machines** (`Ctrl + Right-Click`), and glowing **wireframe preview**.
   - **Memorial Staff (`1,024,000 AE`)**: Losslessly harvests budding blocks, Silk-Touch blocks, Bedrock, Reinforced Deepslate, Spawners, Vaults, and Firmament Conversion Cores for `1,000 AE` per block, with **chain harvesting up to 1,024 blocks**, `Ctrl + Right-Click` override, and wireframe preview.
   - **Sakura Placeholder**: Locks a slot to stack size 1 and blocks all pipes/automation.
   - **Glacial Prism & Glacial Aether**: New Glacial Prism, Glacial Dust, light-15 Glacial Prism Block, and **Glacial Aether** fluid with powder-snow freezing behavior and `16×` Sakura Generator cooling boost; **Sakura Riuri** and **Sakura Memorial Riuri** feature connected transparent textures.
   - **4-Stage Budding Sakura Crystals** (right-click AE2 Budding Certus Quartz with Sakura Dye to convert in-place) and **Nether max build height upward ME Annihilation Plane Astral Dust generation**.
6. **Deep Cross-Mod Ecosystem, Native KubeJS 7.2 & Trilingual Handbook**:
   - Soft-dependency integration with **Create, Draconic Evolution, Mekanism, MekMM, Ender IO, Actually Additions, Powah, AllTheOres, Extended Crafting, Re-Avaritia, Farmer's Delight, Avaritia's Delight**, and major AE2 addons (**ExtendedAE, EAEP, AdvancedAE, ECO, ECOP, AE2CS, AppGen, AE2LT, AE2 GVT, Data Energistics, AE2TS, Molecular Manipulator**).
   - Native **KubeJS 7.2 `RecipeSchema`**, full **JEI** & **Jade** integration, and a completely rebuilt trilingual (`en_us` / `zh_cn` / `zh_tw`) **GuideME** beginner handbook & KubeJS scripting guide (hover any machine, gear, or module and press `G`).

### Credits
- **Owner**: `LoliPrincessNina`
- **Architecture / Base Framework**: ME
- **Lead Programmer**: Gemini 4 Neon High
- **Lead Artist**: Gemini 4 Carbon High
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
