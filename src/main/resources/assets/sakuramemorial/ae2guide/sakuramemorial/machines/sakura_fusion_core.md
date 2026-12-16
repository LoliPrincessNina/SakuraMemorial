---
navigation:
  title: Sakura Fusion Core
  icon: sakuramemorial:sakura_fusion_core
  parent: sakuramemorial/index.md
  position: 51
---
# Sakura Fusion Core

A high-speed AE2 single-block mega-crafting machine equipped with **9×9 (81) summed input slots** and **1×9 vertical output slots**. No external mod is required to craft the core itself — simply insert the corresponding cross-mod module into the function slot to unlock each crafting system.

## Supported Modules & Crafting Systems
- **Input Summation Engine**: Automatically sums identical items across all 81 input slots (supports stacked or scattered placement).
- **Draconic Evolution** (4 progressive tiers — higher tiers include lower tiers):
  - `basic_fusion_module` (includes Fusion Crafting Core), `wyvern_fusion_module`, `draconic_fusion_module`, `chaotic_fusion_module`
- **Create**: `create_mechanical_crafting_module` (Mechanical Crafter recipes)
- **Extended Crafting**:
  - Crafting Tables (4 progressive tiers): `ec_basic_table_module`, `ec_advanced_table_module`, `ec_elite_table_module`, `ec_ultimate_table_module`
  - Special Tables: `ec_combination_module`, `ec_ender_crafting_module`, `ec_flux_crafting_module`
- **Re-Avaritia**:
  - Crafting Tables (4 progressive tiers): `avaritia_sculk_table_module`, `avaritia_nether_table_module`, `avaritia_end_table_module`, `avaritia_extreme_table_module`
  - Extreme Smithing: `avaritia_smithing_module`
- **Farmer's Delight & Avaritia Delight**:
  - `fd_cooking_module` (Cooking Pot)
  - `avaritia_cooking_module` (Extreme Cooking Pot)

## Upgrade Cards
Supports all 4-tier **Acceleration**, **Parallel**, **Energy**, and **Capacity Cards**, plus the dedicated **AE Output Card** slot.

### Draconic Module + Ultimate Energy Card Dynamic Energy Scaling
When any of the 4 Draconic Evolution fusion modules is placed in the function slot **and** at least **1 Ultimate Energy Card** is installed in the upgrade slots, the internal energy buffer and per-tick throughput (`capacity / 100`) dynamically scale with the module tier:
- **Basic**: `2 G AE` (`2,000,000,000 AE`)
- **Wyvern**: `200 G AE` (`200,000,000,000 AE`)
- **Draconic**: `20 T AE` (`20,000,000,000,000 AE`)
- **Chaotic**: `2 E AE` (`2,000,000,000,000,000,000 AE`)

When the module or Ultimate Energy Card is removed, excess energy is returned to the connected ME network first and any remainder is safely clamped.

## Recipe

<RecipeFor id="sakuramemorial:sakura_fusion_core" />
