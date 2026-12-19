---
navigation:
  title: Sakura Starbreaker
  icon: sakuramemorial:sakura_starbreaker
  parent: sakuramemorial/machines/index.md
  position: 10
item_ids:
  - sakuramemorial:sakura_starbreaker
---
# Sakura Starbreaker

<ItemImage id="sakuramemorial:sakura_starbreaker" scale="3" />

A **16-slot parallel virtual block breaker**. Place any tool in the top-left Tool Slot, feed blocks into the 4×4 input grid, and harvest their drops automatically without placing blocks in the world—and **without ever consuming tool durability or tool energy**!

## At a Glance
| Feature | Details |
| :--- | :--- |
| Tool Slot | Top-left corner (1 slot); accepts **any vanilla or modded tool** (never loses durability or FE/J/AE energy) |
| Input | 4×4 (16 slots), **each slot breaks independently in parallel** |
| Output | 4×4 (16 slots) shared output pool (auto-stacks and supports **AE Output Card**) |
| Auto-Balance | Built-in button below the progress arrow evenly splits input blocks across empty slots |
| Power | 10 AE/t per active slot (scaled by Acceleration Cards and parallel batch size); supports ME Network, FE/AE pipes, and battery slot |

## Tool Adaptation & Multi-Tools
- Accepts pickaxes, axes, shovels, hoes, shears, swords, and modded tools.
- Fully supports modded multi-tools including **AIOTs**, **Paxels**, **Mekanism Atomic Disassembler**, and **Meka-Tool**.
- Even if an electric tool is **uncharged / empty**, the Starbreaker virtually energizes an internal copy so it still applies its proper mining speed, harvest tier, and module effects without draining any power from your tool.

## Vanilla Breaking Rules & Enchantments
- Uses vanilla `LootParams` block-drop simulation, so **Fortune**, **Silk Touch**, shears drops, datapacks, and Global Loot Modifiers all work naturally.
- Respects vanilla tool-requirement rules (`requiresCorrectToolForDrops`):
  - Using the wrong tool applies vanilla's slower breaking divisor (**100** instead of **30**), and blocks that require a proper tool yield no drops.
  - Unbreakable blocks (`destroyTime < 0`, such as Bedrock) are safely ignored.
- Works bare-handed if the Tool Slot is empty (using vanilla hand speed and harvest rules).

## Break Time Formula, Speed & Parallel Upgrades
Each of the 16 input slots tracks its own breaking timer based on the exact vanilla formula, and upon completion breaks up to `N` blocks at once according to your installed **Parallel Cards** (capped by the slot's current stack size, rolling `N` loot drops and deducting corresponding energy sequentially):
1. Takes the block's hardness (`destroyTime`) and the tool's `getDestroySpeed` against that block.
2. Applies the **Efficiency** enchantment bonus (`level² + 1`) when the tool is effective on the block.
3. Divides by the vanilla tool coefficient (**30** for correct tool, **100** for wrong tool) to compute the exact base ticks.
4. Divides the base ticks by your installed **Acceleration Card** speed multiplier (an Infinite Acceleration Card reduces every break to **1 tick**).

## Recommended Upgrades
- **Acceleration Card**: dramatically shortens break time on top of Efficiency.
- **Parallel Card**: increases the number of blocks broken simultaneously per input slot on each completion (multiplying with all 16 independent slots).
- **Capacity Card**: increases stack limits in the 16 input and 16 output slots to feed high-tier Parallel Cards.
- **Energy Card**: expands internal energy buffer for high-tier Acceleration Cards.
- **AE Output Card**: sends all block drops straight into your ME Network.

## Crafting
<RecipeFor id="sakuramemorial:sakura_starbreaker" />
