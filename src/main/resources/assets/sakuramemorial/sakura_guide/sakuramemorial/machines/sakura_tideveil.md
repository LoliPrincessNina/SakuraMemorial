---
navigation:
  title: Sakura Tideveil
  icon: sakuramemorial:sakura_tideveil
  parent: sakuramemorial/machines/index.md
  position: 7
item_ids:
  - sakuramemorial:sakura_tideveil
---
# Sakura Tideveil

<ItemImage id="sakuramemorial:sakura_tideveil" scale="3" />

A **fully automatic fishing machine**. Give it water and power, and it keeps reeling in fish, junk, and treasure nonstop!

## At a Glance
| Feature | Details |
| :--- | :--- |
| Catalyst Slot | Top-left corner (1 slot), accepts a **Fishing Rod** (never consumed or damaged) |
| Output | 32 slots (8×4 grid) |
| Fluid Tank | Water |
| Function Slot | None |
| Per Cast | **100 mB water + 400 AE**, base 80 ticks (4 seconds) |

## Fishing Rod Enchantments Work!
- **Luck of the Sea**: boosts treasure chance and lowers junk chance (same formula as vanilla).
- **Lure**: cuts fishing time by 15% per level (45% faster with Lure III).
- Works even without a Fishing Rod—just without enchantment bonuses.

## Drops
Uses the vanilla **fishing loot table** (fish, junk, treasure), so it automatically supports fishing items added by datapacks and other mods. When **Productive Bees** is installed, it also supports `bee_fishing` recipes to fish up Bee Spawn Eggs directly. No entities are spawned.

## Recommended Upgrades
- **Parallel Card**: casts multiple lines at once.
- **Acceleration Card**: shortens the time per cast.
- **AE Output Card**: sends catches straight to your ME Network so those 32 slots never fill up.

## Crafting
<RecipeFor id="sakuramemorial:sakura_tideveil" />
