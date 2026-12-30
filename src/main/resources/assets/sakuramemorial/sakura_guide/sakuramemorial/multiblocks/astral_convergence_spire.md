---
navigation:
  title: Astral Convergence Spire
  icon: sakuramemorial:astral_convergence_spire_core
  parent: sakuramemorial/multiblocks/index.md
  position: 2
item_ids:
  - sakuramemorial:astral_convergence_spire_casing
  - sakuramemorial:astral_convergence_spire_core
  - sakuramemorial:astral_convergence_spire_blank_unit
  - sakuramemorial:astral_convergence_spire_coolant_unit
  - sakuramemorial:astral_convergence_spire_solid_fuel_unit
  - sakuramemorial:astral_convergence_spire_fluid_fuel_unit
  - sakuramemorial:astral_convergence_spire_chemical_fuel_unit
  - sakuramemorial:astral_convergence_spire_download_unit
  - sakuramemorial:astral_convergence_spire_upload_unit
  - sakuramemorial:astral_convergence_spire_link_unit
  - sakuramemorial:astral_convergence_spire_anchor_unit
  - sakuramemorial:astral_convergence_spire_ae_cell_sakura
  - sakuramemorial:astral_convergence_spire_ae_cell_glacial
  - sakuramemorial:astral_convergence_spire_ae_cell_astral
  - sakuramemorial:astral_convergence_spire_ae_cell_memorial
  - sakuramemorial:astral_convergence_spire_ae_cell_miracle
  - sakuramemorial:astral_convergence_spire_ae_cell_fathomless
  - sakuramemorial:astral_convergence_spire_ae_cell_genesis
  - sakuramemorial:astral_convergence_spire_fe_cell_sakura
  - sakuramemorial:astral_convergence_spire_fe_cell_glacial
  - sakuramemorial:astral_convergence_spire_fe_cell_astral
  - sakuramemorial:astral_convergence_spire_fe_cell_memorial
  - sakuramemorial:astral_convergence_spire_fe_cell_miracle
  - sakuramemorial:astral_convergence_spire_fe_cell_fathomless
  - sakuramemorial:astral_convergence_spire_fe_cell_genesis
---
# Astral Convergence Spire

<Row gap="6">
  <ItemImage id="sakuramemorial:astral_convergence_spire_core" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_casing" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_download_unit" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_upload_unit" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_ae_cell_genesis" scale="2" />
</Row>

The **Astral Convergence Spire** is a `47 × 80 × 47` Dyson-cage and solar-eclipse endgame power tower and energy vault. Pair it with the [Dreamwand](dreamwand.md) to preview and auto-build it from the ground up.

---

## Step 1: Blocks & Where to Craft Them

Adjacent Spire controllers and functional units visually connect into a seamless console wall.

| Block | Crafted In | Purpose |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:astral_convergence_spire_casing" /> | **[Permafrost Pantheon](permafrost_pantheon.md) (Base)** | Main fuselage shell and base crafting ingredient |
| <ItemLink id="sakuramemorial:astral_convergence_spire_blank_unit" /> | **Permafrost Pantheon (Base)** | Unit base ingredient and filler for unused slots on the core monolith and quadrant cloisters |
| <ItemLink id="sakuramemorial:astral_convergence_spire_core" /> | **Permafrost Pantheon (Memorial)** | Main controller (center of the 1F `3×3` core monolith); the entire tower uses only **1 AE channel** when linked |
| <ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" /> | **Permafrost Pantheon (Base)** | Placed in any of the 8 core functional slots around the controller; accepts coolants via pipes or bucket right-click |
| <ItemLink id="sakuramemorial:astral_convergence_spire_solid_fuel_unit" /> | **Permafrost Pantheon (Base)** | Placed in the four-quadrant battery & fuel cloisters (`240` slots); buffers solid fuels |
| <ItemLink id="sakuramemorial:astral_convergence_spire_fluid_fuel_unit" /> | **Permafrost Pantheon (Base)** | Placed in the four-quadrant battery & fuel cloisters (`240` slots); buffers liquid fuels |
| **Chemical Fuel Unit** *(requires Mekanism)* | **Permafrost Pantheon (Base)** | Placed in the four-quadrant battery & fuel cloisters (`240` slots); accepts Mekanism chemical fuels |
| <ItemLink id="sakuramemorial:astral_convergence_spire_download_unit" /> | **Permafrost Pantheon (Base)** | Placed in any of the 8 core functional slots; unlocks ME auto-pull settings for coolants and fuels in the controller |
| <ItemLink id="sakuramemorial:astral_convergence_spire_upload_unit" /> | **Permafrost Pantheon (Base)** | Placed in any of the 8 core functional slots; automatically returns coolant byproducts to your ME network |
| <ItemLink id="sakuramemorial:astral_convergence_spire_link_unit" /> | **Permafrost Pantheon (Base)** | Placed in any of the 8 core functional slots (max 1); insert a paired **Quantum Entangled Singularity** to connect to ME (`22 AE/t`) |
| <ItemLink id="sakuramemorial:astral_convergence_spire_anchor_unit" /> | **Permafrost Pantheon (Base)** | Optional, placed in any of the 8 core functional slots (max 1); force-loads the tower's own chunks (`80 + n(n+1)/2 AE/t`) |
| <ItemLink id="sakuramemorial:astral_convergence_spire_ae_cell_sakura" /> ~ `genesis` | **Permafrost Pantheon (Same tier; Full Genesis for Genesis)** | Stores AE energy and keeps its charge when broken (Sakura tier uses 4× Sakura Energy Cells & `Votary's Sakura Oath`) |
| <ItemLink id="sakuramemorial:astral_convergence_spire_fe_cell_sakura" /> ~ `genesis` | **Permafrost Pantheon (Same tier; Full Genesis for Genesis)** | Stores FE energy, connects to external FE cables, and appears directly inside your ME network when **Applied Flux** is installed |

> 💡 **Tip**: The controller itself does not store energy — all power lives inside the AE and FE Energy Cells mounted on the walls.  
> ⚡ **Exclusive Byproduct — Voltaic Surge**: Every **`16,000,000 AE`** generated, the Spire inserts **`1,000` Voltaic Surge** into your ME network (with AE2LT installed, convert `8,000` Voltaic Surge → `1` HV lightning and `8` HV + `64,000` Voltaic Surge → `1` EHV lightning in the Sakura Dreamweaver).

---

## Step 2: Structure Layout

From top to bottom, the tower has four sections (all functional areas sit on the ground floor — walk right in without flying!):

1. **Black Solar-Eclipse & Dual Corona Crown**: A floating obsidian-black eclipse sphere wrapped in crossed champagne-gold corona halo rings emitting a sky-piercing plasma beam.
2. **Four Halberd Pillars & Mid-Atrium Dyson Cage**: Four inward-curving white-marble and indigo pillars lined with sakura-cyan crystal conduits cradling a three-ring golden Dyson astrolabe and miniature star core.
3. **1F Sunken Star-Abyss & `3×3` Core Monolith**: Four symmetric arched entrances lead straight to the glowing central pit and the ground-level `3×3` core monolith (accessible from both front and back for easy piping).
4. **Four-Quadrant Vaulted Battery & Fuel Cloisters**: Four covered colonnade wings hold **`240`** neatly organized energy cell and fuel slots, easy to click from the plaza or cable directly from the outside walls.

---

## Step 3: Arranging the Core Monolith & Cloisters

### 1. 1F Central `3×3` Core Monolith (`1 + 8` slots)
- **Dead Center (`1` slot)**: The **Controller** sits at the middle of the `3×3` monolith.
- **8 Core Functional Slots (the ring immediately surrounding the controller)**:
  - All 8 slots are completely interchangeable—place any combination of **Link Unit** (max 1), **Anchor Unit** (max 1), **Download Unit**, **Upload Unit**, **Coolant Unit**, or **Blank Unit** in any order:
  - **Networking**: Right-click the <ItemLink id="sakuramemorial:astral_convergence_spire_link_unit" /> to insert a paired **Quantum Entangled Singularity** (**1 AE channel**, `22 AE/t`). While the tower can form offline without a Link Unit (and still export FE via cables), the Link Unit is the sole way to connect to an ME network (required for AE grid power export, Download/Upload Units, and Anchor Unit chunk loading).
  - **Chunk Loading (Optional)**: Place an <ItemLink id="sakuramemorial:astral_convergence_spire_anchor_unit" /> to force-load only the chunks occupied by the tower while formed and online (`80 + n(n+1)/2 AE/t`, with a 10-second grace period on temporary power loss).
  - **Coolant Units**: Place 1–3 <ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" /> blocks (each Coolant Unit holds one distinct coolant tier: T1, T2, or T3).

### 2. Four-Quadrant Battery & Fuel Cloisters (`4 × 2 × 10×3 = 240` shared slots)
Every cloister slot may hold:
- **Any AE or FE Energy Cell**
- **Solid / Fluid / Chemical Fuel Units**
- **Blank Units**

Once formed, right-clicking any functional unit or energy cell (except the Link Unit, which opens its singularity slot) opens the Controller GUI directly; right-clicking Coolant or Fluid Fuel units with a bucket or tank fills or drains them directly.

---

## Step 4: Formation Checklist

If the tower isn't forming, open the controller or inspect it with Jade to see the exact block position causing trouble:

1. Fill every slot on the core monolith and all four cloister wings (use Blank Units in unused spots).
2. Place the Controller at the **dead center** of the `3×3` monolith, and put Download, Upload, Coolant, Link, and Anchor Units strictly inside the **8 core slots** around it (not in the cloisters).
3. Install at least **1 AE Energy Cell** of any tier.
4. Install at least **1 Coolant Unit** in the 8 core slots (optional when a valid **Genesis** energy cell is installed).
5. Keep the central Star-Abyss beam column and mid-atrium Dyson star space completely clear of blocks.

> 🛡️ Edge chunks unloading temporarily will not break your formed tower, and a formed Spire also prevents hostile and neutral mobs from spawning inside or atop the structure.

---

## Step 5: Controller Controls, Download Unit & Upload Unit

### Controller Features
- **Built-in `4×4` Solid Fuel Bay**: The controller includes 16 built-in solid fuel slots so you can insert fuel manually (or receive auto-pulled solid fuel) even without extra Solid Fuel Units.
- **Redstone Control Mode**: Use the left-wing button to cycle between **Ignore**, **High**, **Low**, and **Pulse** (runs for 10 seconds per rising edge).

### Download Unit (ME Auto-Pull)
Place a <ItemLink id="sakuramemorial:astral_convergence_spire_download_unit" /> in one of the **8 core slots** around the controller to unlock the **Download Unit Settings** tab (down-arrow button) on the controller's left wing:
- **Coolants**: toggle T3 / T2 / T1 individually, set target tank amounts (default `256,000 mB`, pulling `1,000 mB` every `50 ticks`), and click the coolant dropdown selector (or right-click to quick-cycle) to choose between **Auto** or a specific fluid/chemical coolant. Chemical coolant auto-pull requires Mekanism and Applied Mekanistics.
- **Solid / Fluid / Chemical Fuels**:
  - Toggle each category, set target keep quantities (defaults: `64` items / `16,000 mB` fluid / `16,000 mB` chemical), pull interval, and per-pull batch size (defaults: `64` items / `1,000 mB` fluid / `1,000 mB` chemical every `50 ticks`).
  - Use the **whitelist filter slots** (`6` solid, `3` fluid, `3` chemical; click with a fuel item or container, right-click or click empty-handed to clear) so rare items aren't burned by mistake.
  - Chemical fuel auto-pull requires both Mekanism and Applied Mekanistics.

### Upload Unit (Coolant Byproduct Return)
Place an <ItemLink id="sakuramemorial:astral_convergence_spire_upload_unit" /> in one of the **8 core slots** around the controller to automatically send any **coolant byproducts** (such as Steam, Superheated Sodium, or Superheated Helium when Mekanism and Applied Mekanistics are installed) straight back into your ME network for easy closed-loop recycling.

---

## Step 6: Power Generation, Fuels & Cooling

`AE Output / sec = (Passive + Fuel) × Coolant Multiplier`  
*(While generating, the Spire simultaneously produces **FE** at a `1 AE = 2 FE` ratio into your installed FE Energy Cells and ME Flux storage!)*

### 1. Passive Power (`320,000 AE / sec` base × Dimension Multiplier)
| Dimension & Condition | Multiplier | Passive Output / sec |
| :--- | :---: | :---: |
| Overworld (Day) | `×1` | `320,000 AE` |
| Overworld (Night) | `×2` | `640,000 AE` |
| Nether Roof (Y ≥ 128) | **`×4`** | **`1,280,000 AE`** |
| Below Nether Roof (Y < 128) | `×0.0625` | `20,000 AE` |
| The End | `×2.5` | `800,000 AE` |
| Other Dimension (Open Sky) | `×2` | `640,000 AE` |
| Other Dimension (Enclosed) | `×0.5` | `160,000 AE` |

### 2. Exclusive High-Tier Fuels
In addition to every fuel supported by the [Sakura Generator](../machines/sakura_generator.md), the Spire accepts:

| Fuel | Base Output / sec (Before Coolant) | Duration |
| :--- | :---: | :---: |
| <ItemLink id="ae2:charged_certus_quartz_crystal" /> | `+80,000 AE` | `5 s` |
| <ItemLink id="ae2:matter_ball" /> | `+160,000 AE` | `5 s` |
| <ItemLink id="minecraft:dragon_breath" /> | `+320,000 AE` | `10 s` |
| <ItemLink id="sakuramemorial:astral_dust" /> / <ItemLink id="sakuramemorial:astral_ingot" /> | `+640,000 AE` | `10 s` |
| <ItemLink id="sakuramemorial:enlightened_astral_ingot" /> | `+720,000 AE` | `10 s` |
| <ItemLink id="sakuramemorial:galvanized_sakura_crystal" /> / <ItemLink id="sakuramemorial:galvanized_sakura_pearl" /> / <ItemLink id="sakuramemorial:galvanized_sakura_ingot" /> | `+1,280,000 AE` | `20 s` |
| <ItemLink id="minecraft:nether_star" /> | `+1,600,000 AE` | `20 s` |
| <ItemLink id="ae2:singularity" /> | `+1,920,000 AE` | `30 s` |
| <ItemLink id="sakuramemorial:sakura_memorial_dust" /> / <ItemLink id="sakuramemorial:sakura_memorial_alloy" /> | `+3,200,000 AE` | `30 s` |
| <ItemLink id="sakuramemorial:enlightened_astral_block" /> | `+7,200,000 AE` | `10 s` |
| <ItemLink id="sakuramemorial:miracle_matter" /> | `+10,000,000 AE` | `5 min` |
| <ItemLink id="sakuramemorial:sakura_memorial_block" /> | `+32,000,000 AE` | `30 s` |
| <ItemLink id="sakuramemorial:fathomless_sigil" /> | `+80,000,000 AE` | `10 min` |
| <ItemLink id="sakuramemorial:genesis_codex" /> | **`+1,280,000,000 AE`** | **`60 min`** |

> 💡 **Modded & Fluid/Chemical Fuels**: The Spire also natively supports high-tier fluids (<ItemLink id="sakuramemorial:magma_bucket" />, <ItemLink id="sakuramemorial:molten_sakura_bucket" />, <ItemLink id="sakuramemorial:molten_astral_bucket" />, <ItemLink id="sakuramemorial:molten_sakura_memorial_bucket" />, <ItemLink id="sakuramemorial:liquid_memory_bucket" />) plus optional fuels from **AE2GVT**, **Mekanism** (pellets & chemicals), **Powah**, **Draconic Evolution**, **Extreme Reactors**, **Industrial Foregoing**, **Immersive Engineering**, **Ad Astra**, **Oritech**, and **PneumaticCraft** (check JEI for full live stats). 

### 3. 3-Tier Coolants (Distinct Tiers Only)
Each Coolant Unit placed in the 8 core slots holds one distinct tier (up to 3 active tiers at once). The highest available tier is used first and automatically falls back if empty:

| Priority | Coolant | Multiplier | Rate |
| :---: | :--- | :---: | :--- |
| 1 | Tier 3: [Stellar Permafrost](../materials/stellar_permafrost.md) / UU Matter *(MekMM)* / Helium *(Mekanism Elements)* / Cryotheum Solution *(NeoECOAE)* | **`×64`** ~ `×32` | `50` ~ `125 mB/s` |
| 2 | Tier 2: [Liquid Memory](../materials/memorial_alloy.md) / Unstable Dimensional Gas *(MekMM)* / [Glacial Aether](../materials/glacial_prism.md) / Cryotheum Ice Cream *(ECOP)* / Sodium / Ammonia | **`×24`** ~ `×8` | `20` ~ `100 mB/s` |
| 3 | Tier 1: [Liquid Powder Snow](../materials/coins_and_fluids.md) *(incl. ECOP)* / Nitrogen / Lithium / Brine / Chlorine / Oxygen / Water | **`×4`** ~ `×1.5` | `20` ~ `40 mB/s` |
| — | None | `×1` | None |

> 💡 **Solid, Chemical Coolants & Byproducts**: The Coolant Unit also accepts **solid coolants** (such as Snowballs, Snow Layers, Snow Blocks, Ice, Packed Ice, Blue Ice, Dry Ice, and Glacial Prism Blocks — check JEI for all supported items and tiers) as well as **Mekanism** / **Mekanism Elements** chemical coolants via pressurized tubes. Heated byproducts (for example, **Water → Steam**, **Sodium → Superheated Sodium**, and **Helium → Superheated Helium**) can be piped out of the Coolant Unit or sent straight back into your ME network with an **Upload Unit**. By default, if the byproduct tank fills up, excess byproduct is discarded so cooling continues uninterrupted.

---

## Step 7: 7-Tier Energy Cells

| Tier | Sakura | Glacial | Astral | Memorial | Miracle | Fathomless | Genesis |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Capacity** | `16P` | `64P` | `256P` | `1E` | `4E` | `~9.22E` (Max) | **Infinite AE/FE** |

- **Stackable (Sakura – Fathomless)**: Energy cells from Sakura through Fathomless can be freely stacked and mixed together; their capacities add up directly.
- **Genesis Mutual Exclusion**: Only **Genesis** cells are mutually exclusive — at most **1 cell** per energy type (AE or FE) may be installed, and it cannot be mixed with other cells of the same type (otherwise the structure will not form). A valid Genesis cell provides infinite AE/FE and **disables coolant consumption**.
- **Direct ME Flux Access (Applied Flux)**: When **Applied Flux** is installed and the tower is linked to your ME network, all FE stored in the tower's FE Energy Cells is directly accessible inside your ME network without needing an Upload Unit; a **Genesis FE Energy Cell** provides an infinite (`∞`) FE supply to the entire network.
- **Core Visuals**: Core VFX can be toggled on the controller's left wing (the central Star-Abyss beam column and Dyson star space must remain empty air either way); the core displays four visual states (**Offline**, **Standby**, **Generating**, and **Full**).
