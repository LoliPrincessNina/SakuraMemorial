---
navigation:
  title: Sakura Bottling Station
  icon: sakuramemorial:sakura_bottling_station
  parent: sakuramemorial/index.md
  position: 49
item_ids:
  - sakuramemorial:sakura_bottling_station
---
# Sakura Bottling Station

High-speed AE2 fluid & chemical bottling machine with **1 Fluid Input Tank**, **1 Mekanism Chemical Input Tank**, **3 vertical item input slots**, and **3 vertical item output slots**. Works out of the box with **no Function Slot**.

## Features & Bottling Modes
- **Standard Bucket & Glass Bottle Filling (Shown in JEI — Parallel Card Active)**:
  - Automatically discovers all registered fluids: `1,000 mB Fluid + Empty Bucket -> Filled Bucket`.
  - Automatically supports `250 mB Water + Glass Bottle -> Water Bottle` as well as any modded bottle-fillable potion fluids.
- **Arbitrary Fluid & Chemical Container Filling (GuideME Only — Not Listed in JEI, Parallel Card Scales Fill Volume)**:
  - Insert any fluid container item (Portable Tanks, Fluid Cells, Drums, etc.) or Mekanism chemical container item (Chemical Tanks, etc., requires `mekanism`) — excluding Buckets and Glass Bottles.
  - Transfers as much fluid or chemical from the input tank into the container as possible, leaving any excess in the input tank.
  - Once the container is completely filled, it moves to the output slot (or exports to ME with an AE Output Card). If the tank empties before the container is full, a single partially filled container remains in the input slot so it can continue filling.
  - **Parallel Card Scaling**: Transfers up to `1,000 mB × Parallel` per cycle (1B / 4B / 16B / 64B / 256B per cycle).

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

<RecipeFor id="sakuramemorial:sakura_bottling_station" />
