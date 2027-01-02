---
navigation:
  title: Modules & Molds
  icon: sakuramemorial:blank_module
  parent: sakuramemorial/upgrades/index.md
  position: 10
item_ids:
  - sakuramemorial:blank_module
  - sakuramemorial:filled_module
---
# Modules & Molds

**Modules** are the heart of this mod: drop one into a machine's top-left **Function Slot** to choose what the machine does right now.

## Two Kinds of Modules
| Module | Description |
| :--- | :--- |
| <ItemLink id="sakuramemorial:blank_module" /> | Blank Module. Putting it in a machine activates that machine's "default mode" (such as fluid infusion in the Sakura Refluentor or alloy crafting in the Sakura Polymerizer). Also used to craft every Filled Module. |
| <ItemLink id="sakuramemorial:filled_module" /> | Filled Module. Holds a **recipe group** (like `minecraft:smelting`) and shows a name such as "Module: Smelting". |

Hovering over a Filled Module shows:
- **Source mod** (like Minecraft, Mekanism...)
- **Recipe group ID** (in green text, like `minecraft:smelting`)

## How to Get Filled Modules
Craft them in a [Sakura Forger](../machines/sakura_forger.md): **Blank Module + specific ingredients → Filled Module**.
Most cross-mod modules ask for "**16 of that mod's original machine**", for example:
- <ModuleLink group="ae2:charger" />: Blank Module + 16 AE2 Chargers
- <ModuleLink group="mekanism:crushing" />: Blank Module + Mekanism Crushing Factories, etc.

In JEI, press **`R`** on a module to check its recipe, or **`U`** to see every recipe it unlocks.

### Built-In Sakura Memorial Modules
| Module | Sakura Forger Ingredients (plus 1 Blank Module) |
| :--- | :--- |
| <ModuleLink group="sakuramemorial:dyeing" /> | 16 Sakura Dye + 64 Pink Dye |
| <ModuleLink group="sakuramemorial:enlightening" /> | 64 Astral Dust + 64 Glowstone |
| <ModuleLink group="sakuramemorial:melting" /> | 64 Fire Charges + 64 Magma Blocks |
| <ModuleLink group="sakuramemorial:solidification" /> | 64 Blue Ice + 64 Snow Blocks |
| <ModuleLink group="sakuramemorial:decomposition" /> | 16 Grindstones + 64 Sakura Crystal Dust |
| <ModuleLink group="sakuramemorial:planting" /> | 64 seeds + 64 flowers + 64 saplings (any kind) |
| <ModuleLink group="sakuramemorial:crystal" /> | 64 Sakura Crystals |
| <ModuleLink group="sakuramemorial:crystal_dust" /> | 16 Inscribers + 64 Sakura Crystal Dust |
| <ModuleLink group="sakuramemorial:crystal_cluster" /> | 1 Sakura Crystal Cluster |
| <ModuleLink group="sakuramemorial:large_crystal_bud" /> | 1 Large Sakura Crystal Bud |
| <ModuleLink group="sakuramemorial:medium_crystal_bud" /> | 1 Medium Sakura Crystal Bud |
| <ModuleLink group="sakuramemorial:small_crystal_bud" /> | 1 Small Sakura Crystal Bud |
| <ModuleLink group="minecraft:smelting" /> and other vanilla cooking | Check JEI |

## The 13 Molds
Molds are a special kind of Filled Module. Put <ModuleLink group="sakuramemorial:solidification" /> into a **Stonecutter** to cut it into any of these molds:

| Mold | Compatible Machines |
| :--- | :--- |
| <ModuleLink group="sakuramemorial:nugget_mold" />, <ModuleLink group="sakuramemorial:ingot_mold" />, <ModuleLink group="sakuramemorial:gem_mold" />, <ModuleLink group="sakuramemorial:block_mold" />, <ModuleLink group="sakuramemorial:ball_mold" />, <ModuleLink group="sakuramemorial:coin_mold" /> | Sakura Synthesizer **and** Sakura Phasor (casting) |
| <ModuleLink group="sakuramemorial:rod_mold" />, <ModuleLink group="sakuramemorial:plate_mold" />, <ModuleLink group="sakuramemorial:gear_mold" />, <ModuleLink group="sakuramemorial:wire_mold" /> | Sakura Synthesizer (the Wire Mold automatically turns matching metal ingots from any mod into their standard wires) |
| <ModuleLink group="sakuramemorial:packing_mold_2x2" />, <ModuleLink group="sakuramemorial:packing_mold_3x3" />, <ModuleLink group="sakuramemorial:unpacking_mold" /> | Sakura Synthesizer (universal packing / unpacking) |

## Recycling Modules
Put <ModuleLink group="sakuramemorial:decomposition" /> in a Sakura Disintegrator to break a **Filled Module** back down into its Sakura Forger ingredients (except molds).

## Other Items That Fit in the Function Slot
| Item | Machine | Effect |
| :--- | :--- | :--- |
| Any Inscriber Press | Sakura Synthesizer | AE2 inscriber recipes |
| <ItemLink id="sakuramemorial:cosmilite_press" /> | Sakura Synthesizer | Stands in for **any** inscriber press |
| Fluid-filled container (water bucket, etc.) | Sakura Refluentor | AE2 in-world transform recipes (like tossing items in water) |
| AE2 Tiny TNT | Sakura Refluentor | AE2 explosion transform recipes |
| Villager workstation block | Sakura Emporium | Trade with villagers of that profession |

## Good to Know
- **Modules only go into their own machine** — wrong machines won't accept them.
- If a module's required mod isn't installed, it won't fit either (its tooltip still tells you which machine it belongs to).
- A Filled Module with no recipe group shows "Unset" and won't be accepted by any machine.
- In Creative mode, **Shift + Right-Click** while holding a module to open a picker screen and choose any recipe group directly.
- All modules share a common module category, making them easy to filter together in storage or automation setups.
