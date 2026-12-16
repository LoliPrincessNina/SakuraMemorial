---
navigation:
  title: Sakura Collapsor
  icon: sakuramemorial:sakura_collapsor
  parent: sakuramemorial/index.md
  position: 43
item_ids:
  - sakuramemorial:sakura_collapsor
  - sakuramemorial:matter_ball_module
  - sakuramemorial:singularity_module
  - sakuramemorial:singularity_block_module
---
# Sakura Collapsor

High-throughput matter compression machine with **24 input slots (6x4)** and 3 output slots.

## Available Modules & Unlocked Recipes

| Available Module | Unlocked Recipe Types | Required Addon Mod |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:matter_ball_module" /> | 256 Cobblestone → 1 Matter Ball | - |
| <ItemLink id="sakuramemorial:singularity_module" /> | 64 Matter Balls → 1 Singularity | - |
| <ItemLink id="sakuramemorial:singularity_block_module" /> | 32 Singularities → 1 Singularity Block | Data Energistics |
| <ItemLink id="sakuramemorial:ec_compressor_module" /> | Quantum Compressor Singularities (cumulative buffer >64, unconsumed catalyst) | Extended Crafting |
| <ItemLink id="sakuramemorial:avaritia_compressor_module" /> | Neutron Compressor Singularities (cumulative buffer >64) | Re-Avaritia |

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

<RecipeFor id="sakuramemorial:sakura_collapsor" />

## Base Module Crafting Recipes

<RecipeFor id="sakuramemorial:matter_ball_module" />

<RecipeFor id="sakuramemorial:singularity_module" />
