---
navigation:
  title: Infinite Storage Cells
  icon: sakuramemorial:infinite_cell_water
  parent: sakuramemorial/tools/index.md
  position: 9
item_ids:
  - sakuramemorial:infinite_cell_water
  - sakuramemorial:infinite_cell_lava
  - sakuramemorial:infinite_cell_milk
  - sakuramemorial:infinite_cell_powder_snow
  - sakuramemorial:infinite_cell_gravel
  - sakuramemorial:infinite_cell_dirt
  - sakuramemorial:infinite_cell_sand
  - sakuramemorial:infinite_cell_clay_ball
  - sakuramemorial:infinite_cell_mud
  - sakuramemorial:infinite_cell_cobblestone
  - sakuramemorial:infinite_cell_cobbled_deepslate
  - sakuramemorial:infinite_cell_andesite
  - sakuramemorial:infinite_cell_diorite
  - sakuramemorial:infinite_cell_granite
  - sakuramemorial:infinite_cell_tuff
  - sakuramemorial:infinite_cell_calcite
  - sakuramemorial:infinite_cell_netherrack
  - sakuramemorial:infinite_cell_blackstone
  - sakuramemorial:infinite_cell_obsidian
  - sakuramemorial:infinite_cell_end_stone
  - sakuramemorial:infinite_cell_ice
  - sakuramemorial:infinite_cell_snowball
  - sakuramemorial:infinite_cell_glacial_aether
  - sakuramemorial:infinite_cell_liquid_memory
  - sakuramemorial:infinite_cell_dyes
  - sakuramemorial:infinite_cell_concrete
  - sakuramemorial:infinite_cell_cherry_log
  - sakuramemorial:infinite_cell_cherry_leaves
  - sakuramemorial:infinite_cell_cherry_sapling
  - sakuramemorial:infinite_cell_pink_petals
  - sakuramemorial:infinite_cell_sky_stone_dust
  - sakuramemorial:infinite_cell_matter_ball
  - sakuramemorial:infinite_cell_singularity
  - sakuramemorial:infinite_cell_blank_pattern
  - sakuramemorial:infinite_cell_sakura_memorial
  - sakuramemorial:infinite_cell_voltaic_surge
  - sakuramemorial:infinite_cell_cosmic_reverie
  - sakuramemorial:infinite_cell_mortal_devotion
  - sakuramemorial:infinite_cell_astral_dust
  - sakuramemorial:infinite_cell_chrono_echo
  - sakuramemorial:infinite_cell_ethereal_haze
  - sakuramemorial:infinite_cell_weeping_rime
  - sakuramemorial:infinite_cell_abyssal_dread
  - sakuramemorial:infinite_cell_vitality_prima
  - sakuramemorial:infinite_cell_blight_ichor
  - sakuramemorial:infinite_cell_radiant_gleam
  - sakuramemorial:infinite_cell_oxygen
  - sakuramemorial:infinite_cell_hydrogen
  - sakuramemorial:infinite_cell_chlorine
  - sakuramemorial:infinite_cell_steam
  - sakuramemorial:infinite_cell_brine
  - sakuramemorial:infinite_cell_sodium
  - sakuramemorial:custom_infinite_cell
---
# Infinite Storage Cells

<Row gap="6">
  <ItemImage id="sakuramemorial:infinite_cell_water" scale="2" />
  <ItemImage id="sakuramemorial:infinite_cell_cobblestone" scale="2" />
  <ItemImage id="sakuramemorial:infinite_cell_dyes" scale="2" />
  <ItemImage id="sakuramemorial:infinite_cell_singularity" scale="2" />
  <ItemImage id="sakuramemorial:custom_infinite_cell" scale="2" />
</Row>

**Infinite Storage Cells** give your ME network a **zero-power, endless supply** of everyday resources—and act as an **infinite void sink** whenever extra copies of that same resource flow back into your network.

## How They Work
- Insert any Infinite Cell into an **ME Drive**, [Sakura Memorial Drive](../machines/sakura_memorial_drive.md), or **ME Chest**.
- Terminals display an **`∞`** amount for every resource supplied by the cell, and **ME Autocrafting** automatically treats them as unlimited ingredients.
- Idle power draw is **`0 AE/t`**.

## Starter Cells vs. Mass-Production Cells
Only two starter cells can be crafted right away on a Crafting Table:
- <ItemLink id="sakuramemorial:infinite_cell_water" />
- <ItemLink id="sakuramemorial:infinite_cell_cobblestone" />

<RecipeFor id="sakuramemorial:infinite_cell_water" />

<RecipeFor id="sakuramemorial:infinite_cell_cobblestone" />

In the early-to-mid game, you can also craft two multi-resource cells inside a [Sakura Fabricator](../machines/sakura_fabricator.md) with `16K` storage components:
- <ItemLink id="sakuramemorial:infinite_cell_dyes" />: `64` of each of the `16` vanilla dyes.
- <ItemLink id="sakuramemorial:infinite_cell_concrete" />: `256` Sand, `256` Gravel, one <ItemLink id="sakuramemorial:infinite_cell_water" />, and one <ItemLink id="sakuramemorial:infinite_cell_dyes" />.

In the mid-game, the <ItemLink id="sakuramemorial:infinite_cell_blank_pattern" /> can be crafted inside a [Sakura Forger](../machines/sakura_forger.md) using a `256K` storage component, `256` Blank Patterns, and `8` of each of the `5` printed circuits (the `3` AE2 processor circuits plus the Enlightened Astral and Sakura Memorial circuits). Once placed in your ME network, Pattern Encoding Terminals and the Mnemosyne Lectern automatically draw unlimited Blank Patterns without manual refills.

All other standard built-in Infinite Cells are crafted inside a **Miracle-tier [Permafrost Pantheon](../multiblocks/permafrost_pantheon.md)** using a `256M` storage component, **`Oracle's Miracle Diadem`**, and bulk resources (the **Infinite Liquid Memory Cell** costs extra). <ItemLink id="sakuramemorial:infinite_cell_sakura_memorial" />, <ItemLink id="sakuramemorial:infinite_cell_voltaic_surge" />, <ItemLink id="sakuramemorial:infinite_cell_cosmic_reverie" />, and <ItemLink id="sakuramemorial:infinite_cell_mortal_devotion" /> require a **Full Fathomless Pantheon**, **`256M` units** of the matching AE Key, **`4×` Fathomless Sigil**, and a `256M` storage component (check JEI for exact recipes).

## All 10 Built-In Themes & Mnemosyne Upgrade Path
Once you collect every Infinite Cell in a theme, you can fuse them in a **Fathomless-tier Permafrost Pantheon** (**Full Fathomless Pantheon** for Monument) into a matching **Mnemosyne Athenaeum Themed Infinite Unit** and mount it directly inside your [Mnemosyne Athenaeum](../multiblocks/mnemosyne_athenaeum.md) storage wall—freeing up drive bays!

| Theme | Included Infinite Cells | Combined Athenaeum Unit |
| :--- | :--- | :--- |
| **Basic Fluids** | Water, Lava, Milk, Powder Snow | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_fluids" /> |
| **Basic Terrain** | Gravel, Dirt, Sand, Clay Ball, Mud | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_terrain" /> |
| **Basic Stone** | Cobblestone, Cobbled Deepslate, Andesite, Diorite, Granite, Tuff, Calcite, Netherrack, Blackstone, Obsidian, End Stone | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_stone" /> |
| **Basic Frost** | Ice, Snowball, Glacial Aether, Liquid Memory | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_frost" /> |
| **Basic Dyes** | <ItemLink id="sakuramemorial:infinite_cell_dyes" /> (all 16 dyes), <ItemLink id="sakuramemorial:infinite_cell_concrete" /> (all 16 concretes) | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_dye" /> |
| **Sakura** | Cherry Log, Cherry Leaves, Cherry Sapling, Pink Petals | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_sakura" /> |
| **Basic AE2 Materials** | Sky Stone Dust, Matter Ball, Singularity, Blank Pattern | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_ae2" /> |
| **Monument Essences** | Sakura Memorial, Voltaic Surge, Cosmic Reverie, Mortal Devotion | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_monument" /> |
| **Environmental Essences** | Astral Dust, Chrono Echo, Ethereal Haze, Weeping Rime, Abyssal Dread, Vitality Prima, Blight Ichor, Radiant Gleam | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_essence" /> |
| **Basic Chemicals** *(Mekanism + Applied Mekanistics)* | Oxygen, Hydrogen, Chlorine, Steam, Brine *(Fluid)*, Sodium | Mnemosyne Athenaeum Basic Chemicals Infinite Unit |

> 💡 **Infinite Dyes Cell** and **Infinite Concretes Cell** are standalone multi-resource cells—each supplies all 16 vanilla colors in one disk! Hold **Shift** while hovering over any Infinite Cell or Athenaeum Infinite Unit to expand all resource icons.

## Custom Infinite Cell (Modpacks)
The <ItemLink id="sakuramemorial:custom_infinite_cell" /> has no default survival recipe—it is a blank template that modpack authors can fill with any custom combination of items, fluids, chemicals, Sakura Aspects, or energy. See the [Custom Infinite Cells & Units (KubeJS)](../kubejs/custom_infinite.md) guide for setup instructions.
