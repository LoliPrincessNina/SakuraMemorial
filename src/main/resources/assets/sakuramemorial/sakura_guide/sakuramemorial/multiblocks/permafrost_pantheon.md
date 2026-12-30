---
navigation:
  title: Permafrost Pantheon
  icon: sakuramemorial:permafrost_pantheon_core
  parent: sakuramemorial/multiblocks/index.md
  position: 3
item_ids:
  - sakuramemorial:permafrost_pantheon_casing
  - sakuramemorial:permafrost_pantheon_blank_unit
  - sakuramemorial:permafrost_pantheon_iridescent_glass
  - sakuramemorial:permafrost_pantheon_core
  - sakuramemorial:permafrost_pantheon_item_input_unit
  - sakuramemorial:permafrost_pantheon_item_output_unit
  - sakuramemorial:permafrost_pantheon_fluid_input_unit
  - sakuramemorial:permafrost_pantheon_fluid_output_unit
  - sakuramemorial:permafrost_pantheon_pattern_unit
  - sakuramemorial:permafrost_pantheon_module_unit
  - sakuramemorial:permafrost_pantheon_catalyst_unit
  - sakuramemorial:permafrost_pantheon_upload_unit
  - sakuramemorial:permafrost_pantheon_link_unit
  - sakuramemorial:permafrost_pantheon_anchor_unit
  - sakuramemorial:permafrost_pantheon_speed_unit_sakura
  - sakuramemorial:permafrost_pantheon_speed_unit_glacial
  - sakuramemorial:permafrost_pantheon_speed_unit_astral
  - sakuramemorial:permafrost_pantheon_speed_unit_memorial
  - sakuramemorial:permafrost_pantheon_speed_unit_miracle
  - sakuramemorial:permafrost_pantheon_speed_unit_fathomless
  - sakuramemorial:permafrost_pantheon_speed_unit_genesis
  - sakuramemorial:permafrost_pantheon_parallel_unit_sakura
  - sakuramemorial:permafrost_pantheon_parallel_unit_glacial
  - sakuramemorial:permafrost_pantheon_parallel_unit_astral
  - sakuramemorial:permafrost_pantheon_parallel_unit_memorial
  - sakuramemorial:permafrost_pantheon_parallel_unit_miracle
  - sakuramemorial:permafrost_pantheon_parallel_unit_fathomless
  - sakuramemorial:permafrost_pantheon_parallel_unit_genesis
  - sakuramemorial:permafrost_pantheon_thread_unit_sakura
  - sakuramemorial:permafrost_pantheon_thread_unit_glacial
  - sakuramemorial:permafrost_pantheon_thread_unit_astral
  - sakuramemorial:permafrost_pantheon_thread_unit_memorial
  - sakuramemorial:permafrost_pantheon_thread_unit_miracle
  - sakuramemorial:permafrost_pantheon_thread_unit_fathomless
  - sakuramemorial:permafrost_pantheon_thread_unit_genesis
---
# Permafrost Pantheon

<Row gap="6">
  <ItemImage id="sakuramemorial:permafrost_pantheon_core" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_iridescent_glass" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_pattern_unit" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_module_unit" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_speed_unit_genesis" scale="2" />
</Row>

The **Permafrost Pantheon** (`47 × 46 × 47`) is an endgame glacial monolith cathedral and all-in-one processing temple. Use the [Dreamwand](dreamwand.md) to preview and auto-build it from the ground up.

---

## Step 1: Getting Started

You can run the Pantheon even before crafting your first Pattern Unit:

1. Craft the Casing, Blank Units, Iridescent Glass, **Permafrost Pantheon Core**, and Item/Fluid I/O Units.
2. Build the structure, link it to your ME network, and keep the central altar space clear air.
3. Feed ingredients directly into the input units to craft your first <ItemLink id="sakuramemorial:permafrost_pantheon_pattern_unit" />, then place it on a side wall to enable AE autocrafting.

| Block | Crafted In | Purpose |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:permafrost_pantheon_casing" /> | **[Sakura Forger](../machines/sakura_forger.md)** | Main temple shell |
| <ItemLink id="sakuramemorial:permafrost_pantheon_blank_unit" /> | **[Sakura Forger](../machines/sakura_forger.md)** | Placeholder for unused functional slots |
| <ItemLink id="sakuramemorial:permafrost_pantheon_iridescent_glass" /> | **[Sakura Refluentor](../machines/sakura_refluentor.md)** | Temple windows & dome glass |
| <ItemLink id="sakuramemorial:permafrost_pantheon_core" /> | **[Sakura Fabricator](../machines/sakura_fabricator.md)** | Main core block (uses only **1 AE channel** when linked) |
| Item / Fluid Input & Output Units | **[Sakura Dreamweaver](../machines/sakura_dreamweaver.md)** | 27-slot item buffer & `1,024,000 mB` fluid buffer (each requires 1× Sakura Memorial Interface) |
| <ItemLink id="sakuramemorial:permafrost_pantheon_link_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_anchor_unit" /> | **Permafrost Pantheon (Base)** | ME quantum link (`22 AE/t`) & temple chunk loading (`80 + n(n+1)/2 AE/t`) |
| **Sakura** Speed / Parallel / Thread Units | **Permafrost Pantheon (Base)** | Entry-tier performance units (requires **`Votary's Sakura Oath`**) |
| <ItemLink id="sakuramemorial:permafrost_pantheon_pattern_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_module_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_catalyst_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_upload_unit" /> | **Permafrost Pantheon (Base)** | 54-slot pattern/module/catalyst storage & automatic pattern upload (Pattern Unit requires 1× Sakura Memorial Pattern Provider) |
| **Glacial – Miracle** Performance Units | **Permafrost Pantheon (Previous Tier)** | Consecrate the matching **Faith Relic** in the previous Pantheon tier (Glacial Emblem → Astral Seal → Memorial Reliquary → Miracle Diadem) |
| **Fathomless – Genesis** Performance Units | **Permafrost Pantheon (Miracle / Full Fathomless)** | Fathomless requires `Fathomless Sigil`; Genesis requires a full Fathomless Pantheon + `1×` <ItemLink id="sakuramemorial:genesis_codex" /> + matching Fathomless unit |

> ✨ **Exclusive Byproduct — Mortal Devotion**: Every **`32`** completed recipe crafts, the Pantheon inserts **`1,000` Mortal Devotion** into your ME network (configurable). Miracle Matter replication, Miracle Wafers, and Miracle Processors are all unlocked inside a **Memorial-tier Pantheon**; **Miracle Coins** require a `Coin Mold` module and craft **`1×` Miracle Diadem + `16×` Miracle Matter → `16×` Miracle Coins**.

---

## Step 2: Core Functional Slots, Networking & Chunk Loading

The **6 core functional slots** on the **upper row** directly above the core and I/O row are **completely interchangeable**. You can place **Speed**, **Parallel**, **Thread**, **Upload**, **Link**, and **Anchor** Units in any of these 6 slots (max **1 per category**), and fill unused slots with **Blank Units**. The **2 flanking slots** on either side of the front I/O row accept the optional addon units <ItemLink id="sakuramemorial:permafrost_pantheon_lightning_collapse_matrix_unit" /> *(when AE2 Lightning Tech is installed: crafted in a Memorial-tier Pantheon; allows `8 HV → 1 EHV` lightning substitution)* and <ItemLink id="sakuramemorial:permafrost_pantheon_multiplication_unit" /> *(when Data Energistics is installed: crafted in a Full Fathomless Pantheon; `2×` output at `1.5×` energy)* — interchangeable left/right, and defaulting to **Permafrost Pantheon Casing** (which does not count as a Blank Unit placeholder):

- **Networking (Optional for formation, required for ME)**: Right-click the <ItemLink id="sakuramemorial:permafrost_pantheon_link_unit" /> to insert a paired **Quantum Entangled Singularity** (can pair with an AE2 Quantum Bridge or another multiblock Link Unit; uses **1 AE channel** and **`22 AE/t`**).
- **Chunk Loading (Optional)**: Place an <ItemLink id="sakuramemorial:permafrost_pantheon_anchor_unit" /> to force-load only the chunks occupied by the Pantheon while formed and online (**`80 + n(n+1)/2 AE/t`**, with a 10-second grace period on temporary power loss).
- **Auto Pattern Upload**: Installing an <ItemLink id="sakuramemorial:permafrost_pantheon_upload_unit" /> automatically pulls valid processing patterns from ME storage and unlocks the **Upload to Pantheon** button inside the Pattern Encoding Terminal (including wireless encoding terminals).

---

## Step 3: Unit Placement & What It Processes

### 1. North "Frost Throne" High Altar (facing the Core)
- **Front row**: `[ Addon Slot ] [ Fluid Input ] [ Item Input ] [ Permafrost Pantheon Core ] [ Item Output ] [ Fluid Output ] [ Addon Slot ]`
- **Upper row**: `[ Core Slot ] [ Core Slot ] [ Core Slot ] [ Glacial Prism Block ] [ Core Slot ] [ Core Slot ] [ Core Slot ]`
- Any of the 4 I/O positions can be replaced with a **Blank Unit** or **Permafrost Pantheon Casing**.
- **Strict Full-Build Recipes**:
  - <ItemLink id="sakuramemorial:genesis_codex" /> requires **Fathomless** (or higher) Speed, Parallel, and Thread units, **0 Blank Units** anywhere in the temple, **all 288 shrine slots** filled with Pattern/Module/Catalyst Units, and **all 4 I/O slots** replaced with **Permafrost Pantheon Casing**.
  - <ItemLink id="sakuramemorial:creative_sakura_memorial_cell" /> and <ItemLink id="ae2:creative_energy_cell" /> follow the same strict full-build rules, with Speed, Parallel, and Thread **all at Genesis tier** (the Creative Cell requires `1×` Genesis Codex, `65,536` of all `12` aspects, plus `1×` Infinite Essence Unit and `1×` Monument Infinite Unit; see **[Genesis Codex](../materials/genesis.md)**).

### 2. Four-Quadrant Two-Tier Shrine Galleries (4 × 72 = 288 Slots Total)
- Each of the 4 quadrants features a two-story `1F + 2F` cloister gallery with two orthogonal `6×3` shrine panels (3 blocks tall per floor for easy reach without jumping) and a symmetric crystal staircase up to the 2F balcony (**288 shared slots** total).
- Fill every slot with **Pattern Units** (54 pattern slots each — up to `15,552` patterns), **Module Units** (54 module slots each), **Catalyst Units** (54 non-consumed catalyst slots each — such as budding crystals, seeds, saplings, or metal press molds, so patterns don't need to include or return them), or **Blank Units**.
- **Pattern Diagnostics**: Inside a Pattern Unit, borders highlight invalid patterns (**Red** = unsupported, **Yellow** = missing required Module, **Orange** = missing required Catalyst); hold **Shift** to inspect the raw encoded pattern.
- **Universal Processing Scope**: The Pantheon handles all exclusive Pantheon recipes (items, fluids, special materials, and Mekanism chemicals), all module-driven Sakura machines (except Generator, Galvanizer, Tideveil, and Starbreaker), built-in Mixer/Bottling/Vacuum recipes, Emporium trades, Harmonizer conversions, and dynamic cross-mod module recipes. Recipes that do not require a specific module run directly without needing a Blank Module.
- **Minimum Tier Requirement**: Some endgame Pantheon recipes require all three performance units (Speed, Parallel, and Thread) to meet a minimum tier—check JEI for each recipe's required tier.
- Also includes late-game base-material **mass-production recipes** (Sakura Crystal Block ×32, Sakura Pearl Block ×32, Sakura Block ×32, Glacial Prism Block ×32, Astral Block ×16).

| Tier | Speed | Parallel | Threads |
| :--- | :---: | :---: | :---: |
| Base | `12.5s` | `64` | `1` |
| **Sakura** | `10s` | `256` | `4` |
| **Glacial** | `8s` | `2,048` | `16` |
| **Astral** | `5s` | `16,384` | `64` |
| **Memorial** | `2.5s` | `262,144` | `256` |
| **Miracle** | `0.25s` | `1,048,576` | `1,024` |
| **Fathomless** | `0.05s` (`1t`) | Near-limitless | Ultra-high |
| **Genesis** | **Instant (normal outputs ×4)** | Limitless | Limitless |

---

## Step 4: Genesis ×4 Output & Exemptions
With a **Genesis Speed Unit** installed, normal recipes finish instantly and output **4×**. The following outputs stay at **1×**:
1. <ItemLink id="sakuramemorial:genesis_codex" />
2. Any Genesis-tier multiblock unit, <ItemLink id="sakuramemorial:energy_cell_genesis" />, and all four Genesis upgrade cards (Acceleration, Parallel, Energy, Capacity)
3. <ItemLink id="sakuramemorial:creative_sakura_memorial_cell" />
4. Any creative item whose ID contains `creative`

---

## Step 5: Power, Protection & Visual Effects
- **ME Network Reserve**: The Pantheon draws directly from your ME network. Use the left sidebar (`[?] → [GUI Length] → [VFX] → [ME Reserve Energy]`) to set a **Minimum Reserved AE Energy** with quick presets or manual input so large crafts never drain your base offline.
- **Crafting CPU Priority**: Completed pattern outputs are delivered directly to waiting AE2 Crafting CPUs (including Somnium Planisphere sub-CPUs) before storing any surplus in ME storage.
- **In-Place Swapping & Spawn Guard**: Hold any compatible Pantheon unit and right-click a Blank Unit or Casing placeholder to swap it in-place. A formed Pantheon also prevents hostile and aggressive neutral mobs from spawning inside or atop the temple.
- **VFX Toggle**: Toggle altar beams and particles from the left sidebar; the reserved central altar space must remain empty air either way.
- **Troubleshooting**: Right-click the Core or inspect it with Jade to see exact coordinates for any missing or conflicting block.
