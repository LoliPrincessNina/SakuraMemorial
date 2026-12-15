---
navigation:
  title: Sakura Calciner
  icon: sakuramemorial:sakura_calciner
  parent: sakuramemorial/index.md
  position: 41
item_ids:
  - sakuramemorial:sakura_calciner
  - sakuramemorial:furnace_module
  - sakuramemorial:blast_furnace_module
  - sakuramemorial:smoker_module
  - sakuramemorial:campfire_module
  - sakuramemorial:mekanism_smelting_module
  - sakuramemorial:enderio_smelting_module
---
# Sakura Calciner

High-speed AE2 cooking & smelting machine with **4x4 input** and **4x4 output** slots. Processes **all 16 input slots independently and simultaneously** in every cycle at **10 AE/tick** for vanilla cooking recipes, and supports Mekanism Energized Smelter & EnderIO single-item Alloy Smelter recipes.

## Available Modules & Unlocked Recipes

| Available Module | Unlocked Recipe Types | Required Addon Mod |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:furnace_module" /> | Furnace Smelting recipes | - |
| <ItemLink id="sakuramemorial:blast_furnace_module" /> | Blast Furnace Blasting recipes | - |
| <ItemLink id="sakuramemorial:smoker_module" /> | Smoker Smoking recipes | - |
| <ItemLink id="sakuramemorial:campfire_module" /> | Campfire Cooking recipes | - |
| <ItemLink id="sakuramemorial:mekanism_smelting_module" /> | Energized Smelter recipes | `mekanism` |
| <ItemLink id="sakuramemorial:enderio_smelting_module" /> | Single-Item Alloy Smelter recipes | `enderio` |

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

<RecipeFor id="sakuramemorial:sakura_calciner" />

## Base Module Crafting Recipes

<RecipeFor id="sakuramemorial:furnace_module" />

<RecipeFor id="sakuramemorial:blast_furnace_module" />

<RecipeFor id="sakuramemorial:smoker_module" />

<RecipeFor id="sakuramemorial:campfire_module" />
