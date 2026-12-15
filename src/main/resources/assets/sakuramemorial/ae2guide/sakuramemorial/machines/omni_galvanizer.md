---
navigation:
  title: Omni Galvanizer
  icon: sakuramemorial:omni_galvanizer
  parent: sakuramemorial/index.md
  position: 51
item_ids:
  - sakuramemorial:omni_galvanizer
---
# Omni Galvanizer

Dedicated 32-slot (8×4 grid) parallel charging machine supporting both **AE2 power items** (`IAEItemPowerStorage`, direct AE) and **FE / NeoForge energy items** (`1 AE = 2 FE`).

### Smart IO & Filtering Rules
- **Input**: Only accepts chargeable items that are **not yet full**.
- **Output / AE Output Card**: Only extracts/exports items that are **fully charged** (partially charged items stay in their slots until full).

## Applicable Upgrade Cards

This machine only accepts **Acceleration**, **Energy**, and **AE Output** cards:

| Upgrade Category | Base | Base Tier | Advanced | Elite | Ultimate |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Acceleration** | 500 AE/t per slot | 1K AE/t per slot | 4K AE/t per slot | 16K AE/t per slot | **Instant full charge** |
| **Energy** | 16K AE (500 AE/t) | 400K AE (4K AE/t) | 4M AE (40K AE/t) | 32M AE (320K AE/t) | 256M AE (2.56M AE/t) |

**AE Output Card** (Dedicated Slot): Automatically exports fully charged items back to the connected ME network.

## Crafting Recipe

<RecipeFor id="sakuramemorial:omni_galvanizer" />
