---
navigation:
  title: Sakura Synthesizer
  icon: sakuramemorial:sakura_synthesizer
  parent: sakuramemorial/machines/index.md
  position: 17
item_ids:
  - sakuramemorial:sakura_synthesizer
---
# Sakura Synthesizer

<ItemImage id="sakuramemorial:sakura_synthesizer" scale="3" />

Handles **inscribing, packing, unpacking, and molding** all in one block. Use it as 16 AE2 Inscribers or as an all-purpose compactor.

## At a Glance
| Feature | Details |
| :--- | :--- |
| Input / Output | 16 slots / 16 slots |
| Function Slot | ✅ (also accepts Inscriber Presses) |
| Auto-Balance | ✅ Supported |

## Inscriber Mode: Put a Press Directly in the Function Slot
- Any AE2 Press (Silicon, Logic, Calculation, Engineering, etc.) → the matching AE2 Inscriber recipe.
- <ItemLink id="sakuramemorial:enlightened_astral_press" /> → Printed Enlightened Astral Circuit.
- <ItemLink id="sakuramemorial:sakura_memorial_press" /> → Printed Sakura Memorial Circuit.
- <ItemLink id="sakuramemorial:cosmilite_press" /> → **replaces any Inscriber Press**!

## Mold Mode
| Module | Purpose |
| :--- | :--- |
| <ModuleLink group="sakuramemorial:packing_mold_2x2" /> | Universal 2×2 packing (4 → 1, e.g., 4 Quartz → Block of Quartz) |
| <ModuleLink group="sakuramemorial:packing_mold_3x3" /> | Universal 3×3 packing (9 → 1, e.g., 9 Iron Ingots → Block of Iron) |
| <ModuleLink group="sakuramemorial:unpacking_mold" /> | Universal unpacking (block → 9 items) |
| <ModuleLink group="sakuramemorial:plate_mold" /> | Plates (1 → 1); also runs Create Pressing recipes |
| <ModuleLink group="sakuramemorial:rod_mold" /> | Rods (1 → 2); 4 Blaze Powder → Blaze Rod, 6 Wind Charge → Breeze Rod |
| <ModuleLink group="sakuramemorial:gear_mold" /> | Gears (4 → 1) |
| <ModuleLink group="sakuramemorial:coin_mold" /> | Coins: 1 ingot → 3 coins, 3 nuggets → 1 coin |
| Nugget / Ingot / Gem / Block / Wire / Ball Molds | Matching shaping recipes |

> 💡 With AllTheOres installed, plate, rod, gear, and other molds support even more metals.

## Cross-Mod Modules
| Module | Required Mod |
| :--- | :--- |
| <ModuleLink group="extendedae:circuit_cutter" /> | ExtendedAE |
| <ModuleLink group="extendedae_plus:circuit_cutter_plus" /> | ExtendedAE Plus |
| <ModuleLink group="immersiveengineering:metal_press" /> | Immersive Engineering |
| <ModuleLink group="pneumaticcraft:assembly_drill" />, <ModuleLink group="pneumaticcraft:assembly_laser" /> | PneumaticCraft |
| <ModuleLink group="ad_astra:compressing" /> | Ad Astra |

## Tip
Enable **Auto-Balance** using the toggle button underneath the progress arrow to automatically spread incoming materials evenly across all 16 input slots (ignoring any slots locked with a [Sakura Placeholder](../tools/placeholder.md)).

## Crafting
<RecipeFor id="sakuramemorial:sakura_synthesizer" />
