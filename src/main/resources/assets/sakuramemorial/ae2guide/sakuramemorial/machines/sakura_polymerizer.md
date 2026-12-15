---
navigation:
  title: Sakura Polymerizer
  icon: sakuramemorial:sakura_polymerizer
  parent: sakuramemorial/index.md
  position: 46
item_ids:
  - sakuramemorial:sakura_polymerizer
  - sakuramemorial:processor_module
  - sakuramemorial:alloying_module_2x
  - sakuramemorial:alloying_module_3x
  - sakuramemorial:ecop_processor_assembler_module
  - sakuramemorial:circuit_etcher_module
  - sakuramemorial:crystal_aggregator_module
---
# Sakura Polymerizer

2x2 assembly and alloying machine with 4 item input slots, 4 item output slots, plus 1 fluid input tank and 1 fluid output tank (supports fluid-involving AE2 Crystal Science & ECOP recipes).

## Available Modules & Unlocked Recipes

| Available Module | Unlocked Recipe Types | Required Addon Mod |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:processor_module" /> | AE2 3-input Inscriber processor assembly recipes | - |
| <ItemLink id="sakuramemorial:alloying_module_2x" /> | 2-ingredient Alloy Smelter recipes | Ender IO / Mekanism |
| <ItemLink id="sakuramemorial:alloying_module_3x" /> | 3-ingredient Alloying (Sakura Memorial Alloy; also adapts 3-input Alloy Smelter) | - / Ender IO / Mekanism: MoreMachine |
| <ItemLink id="sakuramemorial:ecop_processor_assembler_module" /> | ECOP Processor Assembler recipes | ECOP |
| <ItemLink id="sakuramemorial:circuit_etcher_module" /> | Circuit Etcher recipes | AE2 Crystal Science |
| <ItemLink id="sakuramemorial:crystal_aggregator_module" /> | Crystal Aggregator recipes | AE2 Crystal Science |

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

<RecipeFor id="sakuramemorial:sakura_polymerizer" />

## Base Module Crafting Recipes

<RecipeFor id="sakuramemorial:alloying_module_2x" />

<RecipeFor id="sakuramemorial:alloying_module_3x" />

<RecipeFor id="sakuramemorial:processor_module" />
