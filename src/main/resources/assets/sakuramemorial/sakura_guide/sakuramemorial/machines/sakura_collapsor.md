---
navigation:
  title: Sakura Collapsor
  icon: sakuramemorial:sakura_collapsor
  parent: sakuramemorial/machines/index.md
  position: 15
item_ids:
  - sakuramemorial:sakura_collapsor
---
# Sakura Collapsor

<ItemImage id="sakuramemorial:sakura_collapsor" scale="3" />

**Compresses huge amounts of matter into a single point**: Matter Balls, Singularities, and compressor singularities from other mods.

## At a Glance
| Feature | Details |
| :--- | :--- |
| Input / Output | 16 slots / 8 slots |
| Fluid Tank | 1 input (**4×** the capacity of regular machines) |
| Function Slot | ✅ |

## Supported Modules
| Module | Purpose | Required Mod |
| :--- | :--- | :--- |
| <ModuleLink group="ae2:matter_ball" /> | **Any 256 items** (or 256,000 mB of any fluid) → 1 Matter Ball | — |
| <ModuleLink group="ae2:singularity" /> | Matter Ball → Singularity | — |
| <ModuleLink group="data_energistics:singularity_block" /> | Singularity → Singularity Block | Data Energistics |
| <ModuleLink group="extendedcrafting:compressor" /> | Quantum Compressor Singularities | Extended Crafting |
| <ModuleLink group="avaritia:compressor" /> | Neutronium Compressor Singularities | Re:Avaritia |

## Handles Massive Recipes Effortlessly
Singularities from Extended Crafting and Avaritia often require **thousands or tens of thousands** of items. The Collapsor **keeps a running count** of everything fed into it (preserved even if you break the machine) and produces the singularity as soon as enough items accumulate.

## Junk Protection
When condensing Matter Balls, the Collapsor automatically protects **tools, armor, enchanted or renamed items, containers (such as Shulker Boxes and Bundles), rechargeable energy items, AE2 storage cells/patterns, Sakura Memorial modules, and rare/epic items** from being destroyed by accident. All categories and extra allow/deny lists can be customized in the server config.

## Crafting
<RecipeFor id="sakuramemorial:sakura_collapsor" />
