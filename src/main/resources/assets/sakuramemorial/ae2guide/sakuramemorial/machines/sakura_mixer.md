---
navigation:
  title: Sakura Mixer
  icon: sakuramemorial:sakura_mixer
  parent: sakuramemorial/index.md
  position: 48
item_ids:
  - sakuramemorial:sakura_mixer
---
# Sakura Mixer

High-speed AE2 automated brewing machine with **1 reagent slot**, **3 vertical balanced bottle input slots**, **3 vertical output slots**, and a **Water-only fluid tank**. Adapts all vanilla and modded **Brewing Stand (`PotionBrewing`)** recipes without Blaze Powder fuel.

## Features & Processing Logic
- **No Function Slot**: Works out of the box without any module or mold.
- **Water-Only Fluid Tank**: Dedicated to the Water Filling recipe (`3× Glass Bottle + 1,000 mB Water -> 3× Water Bottle`).
- **Balanced 3-Slot Input & 1:1 Output**: Bottle input slots only accept identical items and automatically distribute inserted items evenly across all 3 slots. Processing starts only when **all 3 bottle slots** contain the same item, and each slot outputs directly to its **corresponding output slot**.
- **Capacity Card Potion Stacking**: Installing any Capacity Card lifts the stack limit of both bottle input and potion output slots (including non-stackable potions) to the Capacity Card limit.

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

<RecipeFor id="sakuramemorial:sakura_mixer" />
