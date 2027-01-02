---
navigation:
  title: Somnium Planisphere
  icon: sakuramemorial:somnium_planisphere_core
  parent: sakuramemorial/multiblocks/index.md
  position: 4
item_ids:
  - sakuramemorial:somnium_planisphere_casing
  - sakuramemorial:somnium_planisphere_core
  - sakuramemorial:somnium_planisphere_blank_unit
  - sakuramemorial:somnium_planisphere_storage_unit_sakura
  - sakuramemorial:somnium_planisphere_storage_unit_glacial
  - sakuramemorial:somnium_planisphere_storage_unit_astral
  - sakuramemorial:somnium_planisphere_storage_unit_memorial
  - sakuramemorial:somnium_planisphere_storage_unit_miracle
  - sakuramemorial:somnium_planisphere_storage_unit_fathomless
  - sakuramemorial:somnium_planisphere_storage_unit_genesis
  - sakuramemorial:somnium_planisphere_parallel_unit_sakura
  - sakuramemorial:somnium_planisphere_parallel_unit_glacial
  - sakuramemorial:somnium_planisphere_parallel_unit_astral
  - sakuramemorial:somnium_planisphere_parallel_unit_memorial
  - sakuramemorial:somnium_planisphere_parallel_unit_miracle
  - sakuramemorial:somnium_planisphere_parallel_unit_fathomless
  - sakuramemorial:somnium_planisphere_parallel_unit_genesis
  - sakuramemorial:somnium_planisphere_thread_unit
  - sakuramemorial:somnium_planisphere_link_unit
  - sakuramemorial:somnium_planisphere_anchor_unit
  - sakuramemorial:somnium_planisphere_ignore_component_unit
---
# Somnium Planisphere

<Row gap="6">
  <ItemImage id="sakuramemorial:somnium_planisphere_core" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_casing" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_storage_unit_genesis" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_parallel_unit_genesis" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_thread_unit" scale="2" />
</Row>

The **Somnium Planisphere** (`47 × 44 × 47`) is an open-air nebula-purple astrolabe **dynamic-splitting AE2 Crafting CPU** with **cyclic autocrafting support**. It splits off sub-CPUs on demand for every job and runs purely on AE power with no coolant required.

---

## Step 1: Structure, Networking & Chunk Loading
1. **Central Floating Star-Skiff & Bridgehead Core Slots (8 Interchangeable Core Slots)**: <ItemLink id="sakuramemorial:somnium_planisphere_core" /> hovers atop a compact star-skiff right at the center above the nebula star-pool—simply walk to any cardinal inner railing on the 2F ring and right-click it directly (no bridges or flight required). **8 interchangeable core slots** sit symmetrically in pairs flanking all four Star-Bridge entrances on the 2F ring deck. Place **Parallel**, **Thread**, **Link** (max 1), and **Anchor** (max 1) Units in any of these 8 positions, filling unused slots with **Blank Units** or **Somnium Planisphere Casing**:
   - **Networking (Optional for formation, required for ME)**: Right-click <ItemLink id="sakuramemorial:somnium_planisphere_link_unit" /> to insert a paired **Quantum Entangled Singularity** (sole ME connection; **1 AE channel**, `22 AE/t`).
   - **Chunk Loading (Optional)**: Place <ItemLink id="sakuramemorial:somnium_planisphere_anchor_unit" /> to force-load only the chunks occupied by the Planisphere while formed and online (`80 + n(n+1)/2 AE/t`, with a 10-second grace period on temporary power loss).
2. **Dual-Zone Unit Layout (64 Slots Total)**:
   - **Upper Hollow Oculus Ring Deck (16 Lotus Pedestals)**: 16 symmetric pedestals encircling the central nebula star-pool.
   - **Outer Curved Parapet Walls (48 Twin-Slot Niches)**: 4 quadrants × 6 arched twin niches, giving generous room for <ItemLink id="sakuramemorial:somnium_planisphere_ignore_component_unit" />s.
   - Both zones freely accept **Storage Units**, <ItemLink id="sakuramemorial:somnium_planisphere_ignore_component_unit" />s, or <ItemLink id="sakuramemorial:somnium_planisphere_blank_unit" />s in any mix. Total storage across all installed units must stay strictly below the next tier's single-unit cap of your highest installed tier.
3. **Controls & Central VFX Zone**:
   - **Left Sidebar Controls**: `[?] (GuideME)` → `[GUI Length]` → `[VFX]` → `[Order Mode]` → `[+ New Order]` → `[Cancel All]` (click twice within 3.5s to cancel all active sub-CPUs).
   - **Dedicated CPU Screens & Auto-Redirect**: Right-clicking any formed functional unit (other than Link Unit) opens the Status GUI directly, where you can pause/resume or cancel individual sub-CPUs. AE2 crafting terminals also add a Planisphere button and automatically open the Planisphere Confirm-Order console (supporting cyclic crafting plans, infinite/creative storage cells, and Overload Pattern inputs/outputs set to ignore extra item data such as durability or enchantments (NBT)) when it is the sole eligible CPU.
   - **Mixed Continuous Railings & Walkways**: All four cardinal bridges feature continuous **Astral Wall** railings, the inner 2F oculus ring is rimmed with continuous **Sakura Crystal Wall** railings, and four corner staircases safely connect the upper gallery to the lower star-compass plaza.
   - Keep the reserved central VFX air space completely clear of blocks to form.

---

## Step 2: Unit Tiers

All Somnium Planisphere components are crafted in the [Permafrost Pantheon](permafrost_pantheon.md): Casing, Blank Unit, Link Unit, Anchor Unit, and Component-Ignore Unit require a **Base** Pantheon; the **Core** requires **Memorial** tier and `Saint's Memorial Reliquary`; the **Thread Unit** requires **Miracle** tier and `Oracle's Miracle Diadem`; **Sakura–Miracle** Storage & Parallel Units require the **same** Pantheon tier and matching Faith Relic; **Fathomless** requires `Fathomless Sigil`; and **Genesis** upgrades require a **Full Genesis Pantheon** (`1×` <ItemLink id="sakuramemorial:genesis_codex" /> + the matching Fathomless Unit).

> 🌌 **Exclusive Byproduct — Cosmic Reverie**: Every **`64`** pattern ingredient sets dispatched, the Planisphere inserts **`1,000` Cosmic Reverie** into your ME network (configurable).

### 1. Storage Units
| Tier | Storage | Deducted on Use | Stacking Rule (Overall Total Across All Units) |
| :--- | :---: | :---: | :--- |
| Sakura | `256 MB` | Yes | Strictly below `< 64 GB` |
| Glacial | `64 GB` | Yes | Strictly below `< 256 TB` |
| Astral | `256 TB` | Yes | Strictly below `< 64 PB` |
| Memorial | `64 PB` | Yes | Strictly below `< ~9.22 EB` |
| Miracle | `8 EB` | Yes | Strictly below `< ~9.22 EB` (max 1 Miracle unit) |
| Fathomless | **Infinite Pool** | **No** | **Max 1 (exclusive)** |
| Genesis | **Infinite Pool** | **No** | **Max 1 (exclusive)** |

### 2. Parallel Units (Highest Tier Wins)
`None: 64` → `Sakura: 1,024` → `Glacial: 16,384` → `Astral: 262,144` → `Memorial: 4,194,304` → `Miracle: 67,108,864` → `Fathomless: Near-limitless` → **Genesis: Limitless**

### 3. Thread Unit
- **Without**: up to **4** simultaneous crafting jobs.
- **With <ItemLink id="sakuramemorial:somnium_planisphere_thread_unit" />**: virtually unlimited simultaneous jobs (single tier).

### 4. Component-Ignore Unit & Special Recipes
- **With <ItemLink id="sakuramemorial:somnium_planisphere_ignore_component_unit" />**: right-click to open a **54-slot whitelist** (click with an item, Shift-click from your inventory, or drag from JEI; Sakura Memorial modules cannot be added). Whenever the Planisphere crafts with whitelisted items, it ignores durability, enchantments, and other components (NBT)—matching by item type alone for both dispatch and return. This is ideal for recipes that damage a tool (such as an Engineer's Hammer).
- **Leftover Containers & Non-Consumed Catalysts**: leftover containers like empty buckets or glass bottles return to your ME network automatically. For recipes using a **non-consumed catalyst** (such as a Master Infusion Crystal) crafted inside a [Sakura Wonderland](sakura_wonderland.md), a single catalyst lets the Planisphere dispatch up to the Wonderland's full parallel limit at once.

---

## Step 3: Power Usage & Protection
- **Controller Standby**: **`100 AE/t`** (`2,000 AE / sec`).
- **Controller Active (`N` jobs)**: **`6,400 × N AE/t`** (`128,000 × N AE / sec`, replaces standby draw).
- **Additional Unit Upkeep**: Add `+22 AE/t` when a Link Unit is installed, plus `+80 + n(n+1)/2 AE/t` when an Anchor Unit is installed.
- **Spawn Guard & Troubleshooting**: A formed Planisphere prevents hostile and neutral mobs from spawning inside or atop the structure. Right-click the controller or inspect it with Jade to locate any missing block, obstruction, or storage limit issue.
