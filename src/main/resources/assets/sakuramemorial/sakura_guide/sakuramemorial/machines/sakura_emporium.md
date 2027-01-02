---
navigation:
  title: Sakura Emporium
  icon: sakuramemorial:sakura_emporium
  parent: sakuramemorial/machines/index.md
  position: 23
item_ids:
  - sakuramemorial:sakura_emporium
---
# Sakura Emporium

<ItemImage id="sakuramemorial:sakura_emporium" scale="3" />

Trade **without trapping a single villager**! Put a villager's job site block into the Function Slot to trade with that profession.

## At a Glance
| Feature | Details |
| :--- | :--- |
| Input / Output | 16 slots / 16 slots |
| Function Slot | **Villager job site block**, <ItemLink id="sakuramemorial:blank_module" /> (Wandering Trader), **Brush** (Archaeology), **Frogspawn** (Froglights), or <ItemLink id="sakuramemorial:fathomless_sigil" /> (Fathomless Emporium) |
| Energy Cost | 16,000 AE and 200 ticks per villager/archaeology/froglight trade (Fathomless Emporium trades vary by cost) |
| Whitelist | **Required** for villager/wanderer/archaeology/froglight trades (optional for Fathomless Emporium) |

## How to Use
1. Put a job site block in the Function Slot—for example, a **Lectern** (Librarian) or **Cartography Table** (Cartographer). Insert a Blank Module for the **Wandering Trader**.
2. Open the **Whitelist** on the left and add the **items you want to buy** (such as an Enchanted Book).
3. Place the payment items in the input slots (usually Emeralds).
4. The machine handles the trades automatically!

## Fathomless Emporium
Place a <ItemLink id="sakuramemorial:fathomless_sigil" /> in the top-left Function Slot (it is **never consumed**) to trade <ItemLink id="sakuramemorial:fathomless_coin" /> plus specific guiding items for **6 Spawn Eggs (1 each)** (Warden, Shulker, Witch, Skeleton, Blaze, Enderman) and **10 rare exploration treasures** (Echo Shard, Enchanted Golden Apple, Netherite Upgrade Smithing Template, Dragon's Breath, Heart of the Sea, Trident, Heavy Core, Elytra, Dragon Head, and Dragon Egg duplication). Each exchange uses its own distinct items, so you can automate all of them in a single Emporium without setting a whitelist!

> 💡 You can also hold a **Fathomless Coin** and Right-Click most Sakura processing machines (including the Sakura Starbreaker) to consume 1 coin and finish 1 batch immediately—Parallel Cards apply, and the coin is kept safely if the machine is idle, full, or lacks enough AE power.

## Good to Know
- Automatically supports **all vanilla and modded professions**, plus trades added by other mods.
- Reads trades from all villager levels (1–5) without needing to level anyone up.
- Librarian enchanted book trades list every enchanted book villagers can offer, always using the highest emerald cost for each book.
- Fletcher tipped arrows and Fisherman biome-specific boat trades list all variants; randomly enchanted villager gear is offered unenchanted at its lowest emerald price, and dyed leather armor is offered undyed.
- Place a **Brush** (not consumed) in the Function Slot to brush **Suspicious Sand / Suspicious Gravel** (and Suspicious Clay / Suspicious Soul Sand when Allthemodium is installed) with a **Clock** for any archaeology loot selected in the whitelist (suspicious blocks can be made in the Sakura Polymerizer).
- Place **Frogspawn** (not consumed; craftable from Slimeballs, Lily Pads, and an Egg on a crafting table) in the Function Slot to convert **Magma Cream 1:1** into any **Froglight** (Ochre, Verdant, or Pearlescent) selected in the whitelist.
- Trades requiring two input items are checked first.
- Supports Parallel Cards to complete multiple trades at once.
- Use JEI to browse every trade available for each job site block.

## Crafting
<RecipeFor id="sakuramemorial:sakura_emporium" />
