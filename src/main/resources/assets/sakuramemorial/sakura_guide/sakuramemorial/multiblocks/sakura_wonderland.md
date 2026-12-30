---
navigation:
  title: Sakura Wonderland
  icon: sakuramemorial:sakura_wonderland_core
  parent: sakuramemorial/multiblocks/index.md
  position: 5
item_ids:
  - sakuramemorial:sakura_wonderland_border_block
  - sakuramemorial:sakura_wonderland_border_barrier
  - sakuramemorial:sakura_wonderland_core
  - sakuramemorial:sakura_wonderland_blank_unit
  - sakuramemorial:sakura_wonderland_pattern_unit
  - sakuramemorial:sakura_wonderland_upload_unit
  - sakuramemorial:sakura_wonderland_link_unit
  - sakuramemorial:sakura_wonderland_anchor_unit
  - sakuramemorial:sakura_wonderland_speed_unit_sakura
  - sakuramemorial:sakura_wonderland_speed_unit_glacial
  - sakuramemorial:sakura_wonderland_speed_unit_astral
  - sakuramemorial:sakura_wonderland_speed_unit_memorial
  - sakuramemorial:sakura_wonderland_speed_unit_miracle
  - sakuramemorial:sakura_wonderland_speed_unit_fathomless
  - sakuramemorial:sakura_wonderland_speed_unit_genesis
  - sakuramemorial:sakura_wonderland_parallel_unit_sakura
  - sakuramemorial:sakura_wonderland_parallel_unit_glacial
  - sakuramemorial:sakura_wonderland_parallel_unit_astral
  - sakuramemorial:sakura_wonderland_parallel_unit_memorial
  - sakuramemorial:sakura_wonderland_parallel_unit_miracle
  - sakuramemorial:sakura_wonderland_parallel_unit_fathomless
  - sakuramemorial:sakura_wonderland_parallel_unit_genesis
  - sakuramemorial:sakura_wonderland_thread_unit_sakura
  - sakuramemorial:sakura_wonderland_thread_unit_glacial
  - sakuramemorial:sakura_wonderland_thread_unit_astral
  - sakuramemorial:sakura_wonderland_thread_unit_memorial
  - sakuramemorial:sakura_wonderland_thread_unit_miracle
  - sakuramemorial:sakura_wonderland_thread_unit_fathomless
  - sakuramemorial:sakura_wonderland_thread_unit_genesis
---
# Sakura Wonderland

<Row gap="6">
  <ItemImage id="sakuramemorial:sakura_wonderland_core" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_pattern_unit" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_upload_unit" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_speed_unit_genesis" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_border_block" scale="2" />
</Row>

**Sakura Wonderland** (`47 × 48 × 47`) is an endgame molecular assembly matrix (Mad Hatter's Sakura Tea Pavilion) holding up to **`15,552` molecular patterns** (crafting, stonecutting, smithing, and compatible molecular assembler patterns across four L-shaped card-suit galleries = `288` Pattern Unit slots), with auto pattern upload, Weeping Rime catalysis, and Sakura Memorial byproducts.

---

## Step 1: Borders, Networking & Chunk Loading
- **Border Blocks & Barriers**: Immune to explosions and the Wither; breakable in Survival with a charged <ItemLink id="sakuramemorial:cosmilite_omni_tool" />. Hold the tool or border barrier to highlight invisible barriers (rendered nearest-to-farthest).
- **Single Entrance & Enclosed Ceiling**: The roof is sealed by border barriers with only the front entrance open; structural logs use stripped cherry logs to prevent accidental stripping.
- **Central Altar (8 Interchangeable Core Slots)**: All **8 slots** immediately surrounding the <ItemLink id="sakuramemorial:sakura_wonderland_core" /> are completely interchangeable—place **Speed**, **Parallel**, **Thread**, **Upload**, **Link**, and **Anchor** Units in any order (max **1 per category**), and fill any unused slots with **Blank Units** or **Border Blocks**:
  - **Networking (Optional for formation, required for ME)**: Right-click <ItemLink id="sakuramemorial:sakura_wonderland_link_unit" /> to insert a paired **Quantum Entangled Singularity** (sole ME connection; **1 AE channel**, `22 AE/t`).
  - **Chunk Loading (Optional)**: Place <ItemLink id="sakuramemorial:sakura_wonderland_anchor_unit" /> to force-load only the chunks occupied by the Wonderland while formed and online (`80 + n(n+1)/2 AE/t`, with a 10-second grace period on temporary power loss).
- **Left Sidebar Controls**: `[?] (GuideME)` → `[GUI Length]` → `[VFX]` → `[ME Reserve Energy]` → `[Weeping Rime Catalysis]` → `[Clear Illegal Patterns]`. Keep the central reserved air volume empty to form.

---

## Step 2: Unit Slots & Shortcuts
- **Flower Galleries (288 slots)**: Four quadrants of eight `9×4` gallery walls hold up to `288` <ItemLink id="sakuramemorial:sakura_wonderland_pattern_unit" />s (**54** molecular patterns each, `15,552` total) and appear in the ME Pattern Access Terminal.
- **Quick Pattern Deposit & Encoding Upload**: You can drop encoded molecular patterns directly into the Core GUI's quick-deposit slot to auto-route them into the first open Pattern Unit slot (skipping duplicates), or—with an Upload Unit installed—click **Upload to Wonderland** inside the Pattern Encoding Terminal (including wireless encoding terminals).
- **In-Place Swapping & Shortcuts**: Hold any compatible unit and right-click a Blank Unit or Border Block placeholder to swap it in-place. Right-clicking any formed functional unit (except Pattern or Link Units) opens the Core GUI directly.

---

## Step 3: Tier Table
All Sakura Wonderland blocks are crafted in the [Permafrost Pantheon](permafrost_pantheon.md): Border Blocks, Barriers, Blank Units, Pattern Units (requires 1× Sakura Memorial Pattern Provider), Upload Units, Link Units, and Anchor Units require a **Base** Pantheon; the **Core** requires **Memorial** tier; **Sakura–Fathomless** performance units require the **same** Pantheon tier; and **Genesis** requires a **Full Genesis Pantheon**.

| Tier | Time | Parallel | Threads | Crafted In |
| :--- | :---: | :---: | :---: | :---: |
| Blank | `10s` | `1` | `1` | Permafrost Pantheon (Base) |
| **Sakura** | `5s` | `64` | `4` | Permafrost Pantheon (Sakura) |
| **Glacial** | `2.5s` | `512` | `16` | Permafrost Pantheon (Glacial) |
| **Astral** | `1.25s` | `4,096` | `64` | Permafrost Pantheon (Astral) |
| **Memorial** | `0.5s` | `32,768` | `256` | Permafrost Pantheon (Memorial) |
| **Miracle** | `0.25s` | `262,144` | `1,024` | Permafrost Pantheon (Miracle) |
| **Fathomless** | `0.05s` (`1t` direct) | Near-limitless | Ultra-high | Permafrost Pantheon (Fathomless) |
| **Genesis** | **Instant (normal outputs ×4)** | Limitless | Limitless | Permafrost Pantheon (Full Genesis; `1×` Genesis Codex + Fathomless unit) |

> ⚠️ With a **Genesis Speed Unit**, <ItemLink id="sakuramemorial:genesis_codex" />, any Genesis-tier multiblock unit, <ItemLink id="sakuramemorial:energy_cell_genesis" />, all four Genesis upgrade cards, <ItemLink id="sakuramemorial:creative_sakura_memorial_cell" />, and any creative item whose ID contains `creative` stay at **1×** output.

---

## Step 4: Catalysis, Power, Protection & Auto-Upload
- **Weeping Rime Catalysis**: spends `100` Weeping Rime per new thread/batch execution to boost Blank–Miracle Speed, Parallel, and Thread tiers by +1 (auto-falls back if low; Fathomless and Genesis do not consume Rime).
- **Power Usage & ME Reserve**: Core standby uses `100 AE/t` (plus `+22 AE/t` for Link Unit and `+80 + n(n+1)/2 AE/t` for Anchor Unit), and each craft uses `10 AE` drawn only from energy above your **Minimum Reserved AE Energy** setting.
- **Byproduct**: every `64` completed crafts adds `1,000` Sakura Memorial to your ME network.
- **Auto-Upload, Whitelist Pattern Transfer, Cleanup & Spawn Guard**: <ItemLink id="sakuramemorial:sakura_wonderland_upload_unit" /> automatically pulls newly stored molecular patterns from ME storage into open slots while skipping duplicates. If your patterns are already stored in other pattern providers on the same ME network, click the **Whitelist Pattern Transfer** tab on the left side of the Core GUI, enter the comma-separated mod IDs you want to pull from (such as `ae2,extendedae,ae2cs`) along with your preferred transfer rate per tick (default `16`, max `1,024`), and safely move all valid molecular patterns into the Wonderland (live progress appears in the GUI and Jade while running and disappears automatically when done) without touching other multiblocks. Click **Clear Illegal Patterns** in the Core or Pattern Unit GUI to remove any patterns invalidated by datapack changes. A formed Wonderland also prevents hostile and neutral mobs from spawning inside or atop the structure.

---

## Step 5: Entering Alice in Wonderland
When a formed Sakura Wonderland has its **Speed**, **Parallel**, and **Thread** units all physically upgraded to **Memorial tier or higher**, bring a **White Rabbit** (summoned with a <ItemLink id="sakuramemorial:white_rabbit_egg" />) inside and place a **Pink Bed** on the gazebo floor near the Core. Right-click the Pink Bed (day or night!) to drift into the **Alice in Wonderland** dimension! See [Alice in Wonderland](../alice_in_wonderland/index.md) for details.
