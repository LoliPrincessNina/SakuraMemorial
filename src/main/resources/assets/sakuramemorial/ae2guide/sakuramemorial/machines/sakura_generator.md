---
navigation:
  title: Sakura Generator
  icon: sakuramemorial:sakura_generator
  parent: sakuramemorial/index.md
  position: 18
item_ids:
  - sakuramemorial:sakura_generator
---
# Sakura Generator

An ME-networked parallel dual-mode AE power generator with 24 solid fuel slots (8x3) and a liquid fuel tank.

## Generation Mechanics
- **Passive Baseline**: Generates a steady **100 AE/t** into the connected ME network even with no fuel.
- **Parallel Fuel Burning**: Consumes up to `maxParallel` fuel units simultaneously (up to **256x** with an Ultimate Parallel Card) across solid slots and the fuel tank (100 mB per fluid unit), immediately deducting fuel on ignition to prevent removal exploits.
- **Supported Fuels**:
  - **Solid Fuels**: Any burnable solid item (buckets and container-returning items are strictly rejected from the 24 solid slots).
  - **Liquid Fuels**: Vanilla Lava (`20 burn ticks/mB`), any fluid whose bucket has a furnace burn time, `#c:fuels` / `#c:liquid_fuels`, plus Ender IO (`hootch`, `fire_water`, `rocket_fuel`) and Actually Additions (`canola_oil`, `refined_canola_oil`, `crystallized_oil`, `empowered_oil`).

## Applicable Upgrade Cards
- **Acceleration Card**: Speeds up burn rate and per-tick AE output (total energy strictly conserved).
- **Parallel Card**: Increases fuel units ignited simultaneously per burn cycle (up to 256x).
- **Energy Card**: Expands internal AE buffer and maximum output rate.
- **Capacity Card**: Expands both the fuel fluid tank (up to 8,192,000 mB) and the 24 solid fuel slots' stack size (up to 8,192).

## Crafting Recipe

<RecipeFor id="sakuramemorial:sakura_generator" />
