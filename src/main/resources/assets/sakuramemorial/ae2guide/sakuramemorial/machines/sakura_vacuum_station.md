---
navigation:
  title: Sakura Vacuum Station
  icon: sakuramemorial:sakura_vacuum_station
  parent: sakuramemorial/index.md
  position: 50
---
# Sakura Vacuum Station

A high-speed AE2 fluid and chemical emptying machine equipped with **3 vertical item input slots**, **3 vertical item output slots**, **1 fluid output tank**, and **1 Mekanism chemical output tank**. **No function-slot module is required** — simply supply AE power and insert filled containers.

## Emptying Modes
- **Standard Buckets, Bottles & Create Emptying (shown in standalone JEI category, Parallel Card supported)**:
  - Automatically empties all registered fluid buckets (`Fluid Bucket → Empty Bucket + 1,000 mB Fluid`) and water/potion bottles (`Water Bottle → Glass Bottle + 250 mB Water`).
  - When **Create** is installed, automatically supports all `create:emptying` recipes (such as Honey Bottles, Chocolate Buckets, and custom emptying recipes).
- **Arbitrary Fluid / Chemical Containers (Parallel Card boosts transfer per cycle)**:
  - Insert portable tanks, fluid drums, or Mekanism chemical tanks (requires `mekanism`) to drain their contents directly into the output tank.
  - Emptied containers automatically move to the output slots (or directly into the ME Network when an AE Output Card is installed).

## Upgrade Cards
Equipped with **1 dedicated AE Output Card slot** and **4 general upgrade slots**:
- **Acceleration / Parallel / Energy / Capacity Cards**: Standard 4-tier scaling.
- **AE Output Card**: Automatically exports emptied containers, fluids, and chemicals (`appmek`) back to the ME Network.

## Recipe

<RecipeFor id="sakuramemorial:sakura_vacuum_station" />
