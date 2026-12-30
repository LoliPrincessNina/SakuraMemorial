---
navigation:
  title: Sakura Germinator
  icon: sakuramemorial:sakura_germinator
  parent: sakuramemorial/machines/index.md
  position: 14
item_ids:
  - sakuramemorial:sakura_germinator
---
# Sakura Germinator

<ItemImage id="sakuramemorial:sakura_germinator" scale="3" />

A machine for **growing crystals and plants**. The "seeds" (catalysts) you put inside are **never consumed**, giving you endless output!

## At a Glance
| Feature | Details |
| :--- | :--- |
| Catalyst Slots | 4 slots (each processes independently, **not consumed**) |
| Output | 16 slots |
| Fluid Tank | 1 input + 1 output (plants usually need water) |
| Function Slot | ✅ |
| Auto-Balance | ✅ Supported (evenly splits catalysts) |

## Crystal Growth
Put a **crystal block** or **budding block** in a Catalyst Slot, then pick what to grow with a Module:

| Module | Output | Regular Crystal Block | Budding Block |
| :--- | :--- | :--- | :--- |
| <ModuleLink group="sakuramemorial:crystal" /> | Crystal | 1 | **4** |
| <ModuleLink group="sakuramemorial:crystal_dust" /> | Crystal Dust | 1 | **4** |
| <ModuleLink group="sakuramemorial:crystal_cluster" /> | Crystal Cluster | ❌ | 1 |
| <ModuleLink group="sakuramemorial:large_crystal_bud" /> | Large Crystal Bud | ❌ | 1 |
| <ModuleLink group="sakuramemorial:medium_crystal_bud" /> | Medium Crystal Bud | ❌ | 1 |
| <ModuleLink group="sakuramemorial:small_crystal_bud" /> | Small Crystal Bud | ❌ | 1 |

Each cycle uses 1,500 AE and 100 ticks. Besides Sakura Crystals, it **automatically supports** Amethyst, AE2 Certus Quartz, and crystals from many AE2 addons (AE2 Gravity Tech, Data Energistics, AE2 Lightning Tech, AE2 Crystal Science, Applied Generators, ExtendedAE, ECO Prototype, AE2 Time Tech, Molecular Manipulator, etc.).

## Plant Growth
| Module | Purpose | Required Mod |
| :--- | :--- | :--- |
| <ModuleLink group="sakuramemorial:planting" /> | Saplings, seeds, flowers, aquatic plants, coral, and more—auto-adapts to vanilla and modded plants | — |
| <ModuleLink group="immersiveengineering:cloche" /> | Garden Cloche | Immersive Engineering |

- Saplings yield logs, leaves, etc.; seeds yield crops.
- **Cherry Saplings** also produce bonus **Sakura Dye**!
- **Moss Blocks** produce all vanilla Bone Meal products (Moss Block, Moss Carpet, Short Grass, Tall Grass, Azalea, and Flowering Azalea).
- **Sculk** grows the natural Sculk block family (Sculk, Sculk Vein, Sculk Sensor, Sculk Catalyst, and Sculk Shrieker).
- Also supports Mystical Agriculture seeds (producing essence).

## Catalysts & Upgrades
Each Catalyst Slot holds **only 1 item** by default and produces 1 batch per cycle. Want more?
1. Install a [Capacity Card](../upgrades/capacity.md) to raise the Catalyst Slot limit (up to 65,536).
2. Install a [Parallel Card](../upgrades/parallel.md): parallel count per slot = min(parallel level, catalyst count in that slot).

## Crafting
<RecipeFor id="sakuramemorial:sakura_germinator" />
