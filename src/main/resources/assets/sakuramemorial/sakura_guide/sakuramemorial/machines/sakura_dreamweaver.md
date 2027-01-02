---
navigation:
  title: Sakura Dreamweaver
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/machines/index.md
  position: 16
item_ids:
  - sakuramemorial:sakura_dreamweaver
---
# Sakura Dreamweaver

<ItemImage id="sakuramemorial:sakura_dreamweaver" scale="3" />

This mod's **flagship machine**. It handles items, fluids, Mekanism chemicals, and special resources from other mods (AE Keys) all at once—built specifically to replace complex machines that juggle multiple fluids or gases.

## At a Glance
| Feature | Details |
| :--- | :--- |
| Items | 16 input slots / 16 output slots |
| AE Key Slots | 4×4 input / 4×4 output (each slot holds one fluid, chemical, or other AE Key; no duplicates) |
| Special Slots | 2 slots (see below) |
| Function Slot | ✅ |

You can click AE Key slots directly with fluid containers or Mekanism chemical tanks to pour in or extract, and automate them via Side IO and AE Output Cards.

## Special Slots
| Position | Insert | Effect |
| :--- | :--- | :--- |
| Above progress arrow | Data Energistics **Multiplier Card** | Data Energistics recipes produce **2×** output for 1.5× energy |
| Below progress arrow | AE2LT **Lightning Collapse Matrix** | In AE2LT recipes, 8 high-voltage charges can substitute for 1 ultra-high-voltage charge |

## Blank Module Default Recipes
- 1 Sakura Ingot + 1,000 [Sakura Memorial](../materials/special_materials.md) → 1 Sakura Memorial Alloy
- 1 Sakura Block + 8,000 Sakura Memorial → 1 Sakura Memorial Block
- **Forbidden & Arcanus** essence items / containers → **Radiant Gleam** (1:1 Aureal), **Abyssal Dread** (1:10 Souls), **Chrono Echo** (1:1 Experience), **Vitality Prima** (1:1 Blood)
- **Ars Énergistique** Source AE Key → **Genesis Quintessence** (1:1, when Ars Énergistique is installed)

## Supported Modules
| Category | Modules |
| :--- | :--- |
| **Create** | <ModuleLink group="create:compacting" />, <ModuleLink group="create:compacting_heated" />, <ModuleLink group="create:compacting_superheated" />, <ModuleLink group="create:mixing" />, <ModuleLink group="create:mixing_heated" />, <ModuleLink group="create:mixing_superheated" />, <ModuleLink group="create:milling" />, <ModuleLink group="create:crushing" />, <ModuleLink group="create:splashing" />, <ModuleLink group="create:haunting" />, <ModuleLink group="create:sandpaper_polishing" />, <ModuleLink group="create:mechanical_crafting" />, <ModuleLink group="create:sequenced_assembly" /> |
| **Mekanism** | <ModuleLink group="mekanism:chemical_infusing" />, <ModuleLink group="mekanism:separating" />, <ModuleLink group="mekanism:pigment_mixing" />, <ModuleLink group="mekanism:evaporating" />, <ModuleLink group="mekanism:sps" />, <ModuleLink group="mekanism_extras:naquadah_reactor" /> |
| **AE2 Addons** | <ModuleLink group="extendedae:crystal_assembler" />, <ModuleLink group="extendedae_plus:crystal_assembler_plus" />, <ModuleLink group="advanced_ae:reaction" />, <ModuleLink group="neoecoae:integrated_working_station" />, <ModuleLink group="neoecoae:large_integrated_working_station" />, <ModuleLink group="ae2lt:lightning_simulation" />, <ModuleLink group="ae2lt:lightning_assembly" />, <ModuleLink group="ae2lt:overload_processing" />, <ModuleLink group="appgen:synthesizing" />, <ModuleLink group="data_energistics:data_reassembler" />, <ModuleLink group="data_energistics:data_integrated_charger" />, <ModuleLink group="ae2_gvt:gravity_factory" /> |
| **Ender IO** | <ModuleLink group="enderio:slicing" /> (no axe/shears needed), <ModuleLink group="enderio:soul_binding" /> (XP replaced with AE energy) |
| **Immersive Engineering** | <ModuleLink group="immersiveengineering:arc_furnace" />, <ModuleLink group="immersiveengineering:mixer" />, <ModuleLink group="immersiveengineering:refinery" />, <ModuleLink group="immersiveengineering:blueprint" /> |
| **Industrial Foregoing** | <ModuleLink group="industrialforegoing:dissolution_chamber" />, <ModuleLink group="industrialforegoingextra:arcane_dragon_egg_forging" /> |
| **Mystical Agriculture** | <ModuleLink group="mysticalagriculture:enchanter" /> |
| **Multi-Fluid Machines** | <ModuleLink group="oritech:refinery" />, <ModuleLink group="pneumaticcraft:refinery" />, <ModuleLink group="pneumaticcraft:fluid_mixer" />, <ModuleLink group="bigreactors:fluidizerfluidmixing" /> |
| **NuclearCraft** | <ModuleLink group="nuclearcraft:chemical_reactor" />, <ModuleLink group="nuclearcraft:centrifuge" />, <ModuleLink group="nuclearcraft:electrolyzer" />, <ModuleLink group="nuclearcraft:leacher" />, <ModuleLink group="nuclearcraft:fusion_reactor" />, <ModuleLink group="nuclearcraft:heat_exchanger" /> |
| **Forbidden & Arcanus** | <ModuleLink group="forbidden_arcanus:hephaestus_forge_tier_1" /> – <ModuleLink group="forbidden_arcanus:hephaestus_forge_tier_5" /> (consumes Radiant Gleam / Abyssal Dread / Chrono Echo / Vitality Prima) |
| **Ars Nouveau** | <ModuleLink group="ars_nouveau:imbuement" />, <ModuleLink group="ars_nouveau:enchanting_apparatus" /> (consumes Genesis Quintessence 1:1 for Source) |
| **Apotheosis** | <ModuleLink group="apotheosis:infusion" /> (Enchantment Infusion; consumes Liquid Experience or Chrono Echo) |

> 💡 Create heat levels **do not downgrade**: Heated Modules only run heated recipes, and Superheated Modules only run superheated recipes.
> 💡 The ECO Large Integrated Working Station Module is **backward-compatible** with regular Integrated Working Station recipes.
> 💡 The MEKE **Naquadah Reactor Module** consumes Water and Naquadah Uranium Fuel (or Rich Naquadah Fuel + Rich Uranium Fuel) to output Polonium-Containing Steam when `mekanismgenerators` is installed, or Steam + Polonium otherwise.

## Crafting
<RecipeFor id="sakuramemorial:sakura_dreamweaver" />
