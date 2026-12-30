---
navigation:
  title: Glacial Prism, Stardust & Frost-Sakura
  icon: sakuramemorial:glacial_prism
  parent: sakuramemorial/materials/index.md
  position: 3
item_ids:
  - sakuramemorial:glacial_prism
  - sakuramemorial:glacial_dust
  - sakuramemorial:glacial_prism_block
  - sakuramemorial:glacial_aether_bucket
  - sakuramemorial:stardust_shard
  - sakuramemorial:frost_sakura_core
---
# Glacial Prism, Stardust & Frost-Sakura

<ItemImage id="sakuramemorial:glacial_prism" scale="2" />
<ItemImage id="sakuramemorial:glacial_dust" scale="2" />
<ItemImage id="sakuramemorial:glacial_prism_block" scale="2" />
<ItemImage id="sakuramemorial:glacial_aether_bucket" scale="2" />

## Glacial Prism
<ItemLink id="sakuramemorial:glacial_prism" /> is a condensed frost crystal core used to assemble <ItemLink id="sakuramemorial:sakura_memorial_processor" /> and to produce high-efficiency generator coolant.

**How to obtain**: Place a <ItemLink id="sakuramemorial:blank_module" /> into a [Sakura Polymerizer](../machines/sakura_polymerizer.md):
- 1× Blue Ice + 8× Snow Block + 2× Sea Lantern + 8× Redstone Dust (`#c:dusts/redstone`) → **1× Glacial Prism**

## Glacial Dust
<ItemLink id="sakuramemorial:glacial_dust" /> is the finely crushed crystalline powder of <ItemLink id="sakuramemorial:glacial_prism" /> (tagged with `#c:dusts`, `#c:dusts/glacial`, and `#c:dusts/glacial_prism`).

- **Crushing**: Crush <ItemLink id="sakuramemorial:glacial_prism" /> in a [Sakura Disintegrator](../machines/sakura_disintegrator.md) with <ModuleLink group="ae2:crushing" /> (or a Mekanism Crusher) → **1× Glacial Dust**.
- **Recrystallizing**: Solidify 1× Glacial Dust + **250 mB Water** in a [Sakura Phasor](../machines/sakura_phasor.md) with <ModuleLink group="sakuramemorial:solidification" /> (or enrich in Mekanism) → **1× Glacial Prism**.
- **Melting**: Like Glacial Prism, 1× Glacial Dust can be irreversibly melted into **1,000 mB** Glacial Aether.

## Glacial Prism Block
<ItemLink id="sakuramemorial:glacial_prism_block" /> is a luminous decorative and storage block (9× Glacial Prism ↔ 1× Glacial Prism Block) with **Light Level 15**.

<RecipeFor id="sakuramemorial:glacial_prism_block" />

## Glacial Aether
Install <ModuleLink group="sakuramemorial:melting" /> in a [Sakura Phasor](../machines/sakura_phasor.md) to melt Glacial Prisms into **Glacial Aether** (<ItemLink id="sakuramemorial:glacial_aether_bucket" />):
- 1× Glacial Prism or 1× Glacial Dust → **1,000 mB** Glacial Aether
- 1× Glacial Prism Block → **9,000 mB** Glacial Aether

> ⚠️ **Irreversible**: Once melted into Glacial Aether, it **cannot** be cast or solidified back into Glacial Prism or Glacial Prism Block!

### Special Properties
- **Powder Snow Freezing**: Any entity standing in placed Glacial Aether continuously accumulates freeze ticks just like vanilla **Powder Snow**, receiving frost slowness, the freezing overlay, and freeze damage.
- **16× Generator Coolant**: Pumping Glacial Aether into the **Coolant Tank** of a [Sakura Generator](../machines/sakura_generator.md) multiplies the generator's working efficiency by **16×** (compared to **1.5×** for Water).
## Stardust Shard
<ItemImage id="sakuramemorial:stardust_shard" scale="2" />

<ItemLink id="sakuramemorial:stardust_shard" /> bridges Tier 2 (Glacial) and Tier 3 (Astral) crafting.

**How to obtain**: Place a <ItemLink id="sakuramemorial:blank_module" /> into a [Sakura Polymerizer](../machines/sakura_polymerizer.md):
- **500 mB Water** + 2× <ItemLink id="sakuramemorial:glacial_prism" /> + 4× <ItemLink id="sakuramemorial:sakura_crystal_dust" /> + 2× Glowstone Dust + 2× Nether Quartz → **4× Stardust Shard**

Used to craft <ItemLink id="sakuramemorial:frost_sakura_core" />, infuse <ItemLink id="sakuramemorial:astral_ingot" /> in the Refluentor, craft 64K Storage Components, and assemble <ItemLink id="sakuramemorial:miracle_processor" />.

## Frost-Sakura Core
<ItemImage id="sakuramemorial:frost_sakura_core" scale="2" />

<ItemLink id="sakuramemorial:frost_sakura_core" /> is the mid-tier machine core sitting between <ItemLink id="sakuramemorial:sakura_machine_core" /> and <ItemLink id="sakuramemorial:sakura_memorial_machine_core" />.

- **Crafting Table**: 2× <ItemLink id="sakuramemorial:glacial_prism" /> + 4× <ItemLink id="sakuramemorial:stardust_shard" /> + 2× <ItemLink id="sakuramemorial:sakura_riuri" /> + 1× <ItemLink id="sakuramemorial:sakura_machine_core" />.
- **Used for**: Mid-tier utility machines (Sakura Mixer, Bottling Station, Vacuum Station, Tideveil, Harmonizer, Emporium, Starbreaker), 64K/256K Sakura Memorial Storage Components, and Astral Convergence Spire Coolant Units.

<RecipeFor id="sakuramemorial:frost_sakura_core" />
