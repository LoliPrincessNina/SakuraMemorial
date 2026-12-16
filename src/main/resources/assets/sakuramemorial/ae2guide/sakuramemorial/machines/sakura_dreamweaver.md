---
navigation:
  title: Sakura Dreamweaver
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/index.md
  position: 22
item_ids:
  - sakuramemorial:sakura_dreamweaver
  - sakuramemorial:lightning_assembly_module
  - sakuramemorial:lightning_simulation_module
  - sakuramemorial:overload_processing_module
  - sakuramemorial:data_reassembler_module
  - sakuramemorial:data_integrated_charger_module
  - sakuramemorial:gravity_factory_module
  - sakuramemorial:create_compacting_module
  - sakuramemorial:create_compacting_heated_module
  - sakuramemorial:create_compacting_superheated_module
  - sakuramemorial:create_mixing_module
  - sakuramemorial:create_mixing_heated_module
  - sakuramemorial:create_mixing_superheated_module
  - sakuramemorial:create_sequenced_assembly_module
---

# Sakura Dreamweaver

The **Sakura Dreamweaver** is the flagship multi-modal processing machine of Sakura Memorial, capable of handling items, fluids, and arbitrary non-item/non-fluid AE Keys simultaneously.

## Slot Layout & Dedicated Addon Slots
- **Dual Input / Output Fluid Tanks**: 2 independent tanks per side (duplicate fluids across the two tanks are disallowed).
- **2×4 Dedicated AE Key Slots (8 Input / 8 Output)**: View-only slots storing distinct non-item/non-fluid AE Keys (Sakura Memorial Special Materials, Mekanism Chemicals, AE2LT Lightning, Data Energistics Keys, Gravitons, Source, etc.), while retaining Mekanism chemical tank interaction and AE Output Card return.
- **4×4 Item Input / Output Grids**: Symmetrical 16-slot grids with Capacity Card and Parallel Card support.
- **Data Energistics Multiplication Card Slot (above progress arrow)**: Insert a `data_energistics:multiplication_card` to grant **2× outputs** (items, fluids, and AE Keys) at **1.5× energy cost** on all Data Energistics recipes.
- **AE2LT Lightning Collapse Matrix Slot (below progress arrow)**: Insert an `ae2lt:lightning_collapse_matrix` so **8× High Voltage (`HIGH_VOLTAGE`)** can substitute for **1× Extreme High Voltage (`EXTREME_HIGH_VOLTAGE`)** in AE2LT recipes.

## Default Recipes (Blank Module)
With <ItemLink id="sakuramemorial:blank_module" /> installed:
- `1× Sakura Ingot` + `1,000 Sakura Memorial` → `1× Sakura Memorial Alloy`
- `1× Sakura Block` + `8,000 Sakura Memorial` → `1× Sakura Memorial Block`

## Cross-Mod Modules
- **AE2LT**: Lightning Assembly Chamber, Lightning Simulation Room, Overload Processing Factory.
- **Data Energistics**: Data Reassembler, Integrated Data Charger.
- **AE2 GVT**: Gravity Factory.
- **Mekanism (Dual-Chemical)**: Chemical Infuser, Electrolytic Separator, Pigment Mixer.
- **Create**:
  - **Compacting & Mixing** (Unheated / Heated / Superheated — strict non-downgrading heat tiers; Compacting excludes 2×2/3×3 packing duplicates and appears in the Dreamweaver JEI page; Mixing registers as a catalyst on Create's Mixing JEI page).
  - **Sequenced Assembly** (`create_sequenced_assembly_module`): Supports recipes using ≤2 fluids, merges all loop steps into a single pass, and preserves weighted output pools (displayed in the Dreamweaver JEI page).

## Recipe

<RecipeFor id="sakuramemorial:sakura_dreamweaver" />
