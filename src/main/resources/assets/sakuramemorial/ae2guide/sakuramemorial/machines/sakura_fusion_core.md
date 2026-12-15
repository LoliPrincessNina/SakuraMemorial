---
navigation:
  title: Sakura Fusion Core
  icon: sakuramemorial:sakura_fusion_core
  parent: sakuramemorial/index.md
  position: 50
item_ids:
  - sakuramemorial:sakura_fusion_core
  - sakuramemorial:basic_fusion_mold
  - sakuramemorial:wyvern_fusion_mold
  - sakuramemorial:draconic_fusion_mold
  - sakuramemorial:chaotic_fusion_mold
---
# Sakura Fusion Core

*(Requires **Draconic Evolution** — hidden when Draconic Evolution is not installed)*

High-speed AE2 single-block machine with **9×4 (36) aggregated input slots** and **2×4 (8) output slots** that replaces the multiblock **Fusion Crafting** setup from Draconic Evolution, powered directly by AE energy.

## Available Molds & Unlocked Recipes

Crafted progressively in the **Sakura Refluentor** with a <ItemLink id="sakuramemorial:blank_module" /> in its Function Slot. Higher-tier molds are **downward-compatible** with all lower-tier Fusion Crafting recipes:

| Available Mold | Unlocked Recipe Tier | Refluentor Ingredients |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:basic_fusion_mold" /> | Basic (Draconium) | 1× Blank Mold + 36× Basic Crafting Injector |
| <ItemLink id="sakuramemorial:wyvern_fusion_mold" /> | Wyvern (and Basic) | 1× Basic Fusion Mold + 36× Wyvern Crafting Injector |
| <ItemLink id="sakuramemorial:draconic_fusion_mold" /> | Draconic (and lower) | 1× Wyvern Fusion Mold + 36× Draconic Crafting Injector |
| <ItemLink id="sakuramemorial:chaotic_fusion_mold" /> | Chaotic (all tiers) | 1× Draconic Fusion Mold + 36× Chaotic Crafting Injector |

- **Aggregated Input Matching**: Sums all identical items across all 36 input slots before matching Fusion Crafting recipes (supports both stacked and scattered placement).

## Applicable Upgrade Cards

This machine has **1 dedicated AE Output Card slot** and **4 general upgrade slots** (only the highest tier of each upgrade type takes effect):

| Upgrade Category | Base | Base Tier | Advanced | Elite | Ultimate |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Acceleration** | 1x speed (1x AE) | 2x speed (1.5x AE) | 8x speed (4x AE) | 32x speed (12x AE) | **1 tick** (32x AE) |
| **Parallel** | 1x batch | 4x batch | 16x batch | 64x batch | 256x batch |
| **Energy** | 16K AE (500 AE/t) | 400K AE (4K AE/t) | 4M AE (40K AE/t) | 32M AE (320K AE/t) | 256M AE (2.56M AE/t) |
| **Capacity** | 64 items / 64B tank | 128 items / 128B tank | 512 items / 512B tank | 2,048 items / 2,048B tank | 8,192 items / 8,192B tank |

**AE Output Card** (Dedicated Slot): Automatically exports completed items, fluids & chemicals (requires `appmek`) to the connected ME network and unlocks the top-right manual export icon buttons (Blue tray = Export Inputs, Orange tray = Export Outputs).

## Crafting Recipe

<RecipeFor id="sakuramemorial:sakura_fusion_core" />
