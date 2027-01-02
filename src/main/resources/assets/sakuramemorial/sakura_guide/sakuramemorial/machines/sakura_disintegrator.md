---
navigation:
  title: Sakura Disintegrator
  icon: sakuramemorial:sakura_disintegrator
  parent: sakuramemorial/machines/index.md
  position: 11
item_ids:
  - sakuramemorial:sakura_disintegrator
---
# Sakura Disintegrator

<ItemImage id="sakuramemorial:sakura_disintegrator" scale="3" />

An all-in-one machine for **crushing and decomposition**, supporting crusher recipes from tons of mods.

## At a Glance
| Feature | Details |
| :--- | :--- |
| Input / Output | 16 slots / 16 slots (each slot processes independently) |
| Fluid Tank | 1 input + 1 output |
| Function Slot | ✅ |
| Auto-Balance | ✅ Supported |

## Built-In Modules
| Module | Purpose |
| :--- | :--- |
| <ModuleLink group="ae2:crushing" /> | AE2 Inscriber crushing recipes plus this mod's crushing recipes (ingot → dust, Pink Petals → Sakura Dye, Blaze Rod → 4 Blaze Powder, Breeze Rod → 6 Wind Charge, **Cobblestone → Gravel → Dirt → Sand**, **Granite → Red Sand**, **Sand → Silicon**, **Flint → Gunpowder**) |
| <ModuleLink group="sakuramemorial:decomposition" /> | Breaks Sakura Memorial Alloy back into Galvanized materials; breaks Filled Modules back into Sakura Forger ingredients (except molds) |

## Cross-Mod Modules
| Module | Required Mod |
| :--- | :--- |
| <ModuleLink group="mekanism:crushing" />, <ModuleLink group="mekanism:sawing" /> | Mekanism |
| <ModuleLink group="mekmm:recycling" /> | Mekanism: More Machine |
| <ModuleLink group="enderio:sag_milling" /> | Ender IO |
| <ModuleLink group="actuallyadditions:crushing" /> | Actually Additions |
| <ModuleLink group="neoecoprototype:dissociation" /> | ECO Prototype |
| <ModuleLink group="ae2cs:crystal_pulverizer" />, <ModuleLink group="ae2cs:pulse_centrifuge" />, <ModuleLink group="ae2cs:crystal_infuser" /> | AE2 Crystal Science |
| <ModuleLink group="farmersdelight:cutting" /> | Farmer's Delight (Cutting Board, no tool needed) |
| <ModuleLink group="immersiveengineering:crusher" />, <ModuleLink group="immersiveengineering:sawmill" /> | Immersive Engineering |
| <ModuleLink group="industrialforegoing:crusher" /> | Industrial Foregoing |
| <ModuleLink group="mysticalagriculture:reprocessor" /> | Mystical Agriculture |
| <ModuleLink group="oritech:pulverizer" />, <ModuleLink group="oritech:grinder" />, <ModuleLink group="oritech:centrifuge" /> | Oritech |
| <ModuleLink group="nuclearcraft:manufactory" />, <ModuleLink group="nuclearcraft:isotope_separator" />, <ModuleLink group="nuclearcraft:decay_hastener" />, <ModuleLink group="nuclearcraft:rock_crusher" />, <ModuleLink group="nuclearcraft:fuel_reprocessor" />, <ModuleLink group="nuclearcraft:extractor" /> | NuclearCraft |
| <ModuleLink group="occultism:crushing" />, <ModuleLink group="occultism:crystallize" />, <ModuleLink group="occultism:miner" /> | Occultism |
| <ModuleLink group="apotheosis:salvaging" /> | Apotheosis |
| <ModuleLink group="productivebees:gene_extraction" /> | Productive Bees (dynamic gene extraction; see details below) |

## Bee Gene Extraction (<ModuleLink group="productivebees:gene_extraction" />)
Because bee entities carry dynamic gene attributes, this module is **not shown in JEI** to avoid cluttering recipe views.

- **Accepted Inputs**:
  - **Filled Bee Cage**
  - **Filled Sturdy Bee Cage**
  - **Any Bee Spawn Egg** (vanilla or Productive Bees)
- **Output**: Dynamically inspects every gene attribute on the bee (Type, Productivity, Endurance, Temper, Behavior, Weather Tolerance, etc.) and outputs each attribute as a **100% purity Gene** item.
- **Container Return**:
  - **Sturdy Bee Cage**: Because Sturdy Bee Cages do not break, an **empty Sturdy Bee Cage is returned** alongside the extracted genes.
  - **Regular Bee Cage & Bee Spawn Egg**: Consumed normally during extraction.

## Crafting
<RecipeFor id="sakuramemorial:sakura_disintegrator" />
