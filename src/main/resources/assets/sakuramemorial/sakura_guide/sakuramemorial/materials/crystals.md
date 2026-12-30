---
navigation:
  title: Crystals & Pearls
  icon: sakuramemorial:sakura_crystal
  parent: sakuramemorial/materials/index.md
  position: 2
item_ids:
  - sakuramemorial:sakura_crystal
  - sakuramemorial:galvanized_sakura_crystal
  - sakuramemorial:sakura_crystal_dust
  - sakuramemorial:sakura_crystal_block
  - sakuramemorial:galvanized_sakura_crystal_block
  - sakuramemorial:sakura_pearl
  - sakuramemorial:galvanized_sakura_pearl
  - sakuramemorial:sakura_pearl_dust
  - sakuramemorial:sakura_pearl_block
  - sakuramemorial:galvanized_sakura_pearl_block
  - sakuramemorial:damaged_budding_sakura_crystal
  - sakuramemorial:chipped_budding_sakura_crystal
  - sakuramemorial:flawed_budding_sakura_crystal
  - sakuramemorial:flawless_budding_sakura_crystal
  - sakuramemorial:small_sakura_crystal_bud
  - sakuramemorial:medium_sakura_crystal_bud
  - sakuramemorial:large_sakura_crystal_bud
  - sakuramemorial:sakura_crystal_cluster
---
# Crystals & Pearls

## Sakura Crystal
<ItemImage id="sakuramemorial:sakura_crystal" scale="2" />

| How to Get It | Details |
| :--- | :--- |
| Sakura Refluentor (<ModuleLink group="sakuramemorial:dyeing" />) | Sakura Dye + Nether Quartz **or** AE2 Certus Quartz Crystal |
| Sakura Phasor (<ModuleLink group="sakuramemorial:solidification" />) | 250 mB Water + 1 Sakura Crystal Dust |
| Mining **Sakura Crystal Clusters** | Works just like amethyst, affected by Fortune |
| Sakura Germinator | "Grow" them from a Sakura Crystal Block or budding block (see below) |

Charge it to get <ItemLink id="sakuramemorial:galvanized_sakura_crystal" /> (alloy ingredient).
Crush it for <ItemLink id="sakuramemorial:sakura_crystal_dust" />; compress 9 plain crystals into a <ItemLink id="sakuramemorial:sakura_crystal_block" />.
**Galvanized Bulk Storage**: Compress 9 Galvanized Sakura Crystals **9-in-1** in a crafting table into a <ItemLink id="sakuramemorial:galvanized_sakura_crystal_block" />, and unpack **1-to-9** back anytime — great for compact storage and discounted block-level [Sakura Memorial Block](memorial_alloy.md) crafting!

## Sakura Pearl
| How to Get It | Details |
| :--- | :--- |
| Sakura Refluentor (Dyeing) | Sakura Dye + Ender Pearl |
| Sakura Phasor (Solidification) | 250 mB Water + 1 Sakura Pearl Dust |
| [Sakura Polymerizer](../machines/sakura_polymerizer.md) (Blank Module) | **1 → 4 Replication**: 1 Sakura Pearl + 1 Sakura Dye + 1 Sakura Crystal Dust → **4 Sakura Pearl** |

Charge it to get <ItemLink id="sakuramemorial:galvanized_sakura_pearl" /> (alloy ingredient).
Also comes in <ItemLink id="sakuramemorial:sakura_pearl_dust" /> and <ItemLink id="sakuramemorial:sakura_pearl_block" /> forms.
**Galvanized Bulk Storage**: Likewise supports **9-in-1** compression into <ItemLink id="sakuramemorial:galvanized_sakura_pearl_block" /> and **1-to-9** unpacking in a crafting table.

## Budding Sakura Crystal (4 Tiers)
Works identically to AE2's Budding Certus Quartz:

| Tier | Block |
| :--- | :--- |
| Damaged | <ItemLink id="sakuramemorial:damaged_budding_sakura_crystal" /> |
| Chipped | <ItemLink id="sakuramemorial:chipped_budding_sakura_crystal" /> |
| Flawed | <ItemLink id="sakuramemorial:flawed_budding_sakura_crystal" /> |
| Flawless | <ItemLink id="sakuramemorial:flawless_budding_sakura_crystal" /> |

- Budding blocks grow **Small → Medium → Large Buds → Crystal Clusters** on adjacent sides.
- Every growth cycle, non-flawless budding blocks have a **1/12** chance to degrade one tier (eventually turning into a plain Sakura Crystal Block).
- **Flawless budding blocks never degrade!**
- Breaking crystal buds drops **Sakura Crystal Dust**; breaking clusters drops **Sakura Crystals**.

### How to Get Budding Blocks?
1. **Easiest**: **Right-click** an AE2 Budding Certus Quartz block in the world with **Sakura Dye** to convert it on the spot!
2. Sakura Refluentor (Dyeing): Sakura Dye + the matching tier of AE2 budding block.
3. With ExtendedAE installed, use <ModuleLink group="extendedae:crystal_fixer" /> to repair it up tier by tier.
4. Need to move a budding block? Use the [Memorial Staff](../tools/memorial_staff.md) to pick it up intact (normal mining degrades it).

### Automating with the Sakura Germinator
Put a Sakura Crystal Block or budding block into the Catalyst Slot of a [Sakura Germinator](../machines/sakura_germinator.md) — **it is never consumed**, letting you produce endlessly:
- Plain crystal block: 1 crystal / crystal dust per craft.
- **Budding block: 4 per craft**, plus it unlocks the bud and cluster growth modules.
