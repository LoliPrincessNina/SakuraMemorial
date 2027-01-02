---
navigation:
  title: Sakura Starbreaker
  icon: sakuramemorial:sakura_starbreaker
  parent: sakuramemorial/machines/index.md
  position: 24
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
- Even if an electric tool is **uncharged / empty**, the Starbreaker still applies its full mining speed, harvest tier, and installed tool upgrades without draining any power from your tool.

## Vanilla Breaking Rules & Enchantments
- Follows standard block-drop rules, so **Fortune**, **Silk Touch**, shears drops, and modded loot tables all work naturally.
- Follows standard tool-requirement rules:
  - Using the wrong tool applies vanilla's slower breaking divisor (**100** instead of **30**), and blocks that require a proper tool yield no drops.
  - Unbreakable blocks (such as Bedrock) are safely ignored.
- Works bare-handed if the Tool Slot is empty (using vanilla hand speed and harvest rules).

## Break Time Formula, Speed & Parallel Upgrades
Each of the 16 input slots tracks its own breaking timer based on the exact vanilla formula, and upon completion breaks up to `N` blocks at once according to your installed **Parallel Cards** (capped by the slot's current stack size, rolling `N` loot drops and deducting corresponding energy sequentially):
1. Starts from the block's hardness and the tool's mining speed against that block.
2. Applies the **Efficiency** enchantment bonus (`level² + 1`) when the tool is effective on the block.
3. Divides by the vanilla tool coefficient (**30** for correct tool, **100** for wrong tool) to compute the exact base ticks.
4. Divides the base ticks by your installed **Acceleration Card** speed multiplier (an Infinite Acceleration Card reduces every break to **1 tick**).

## Recommended Upgrades
- **Acceleration Card**: dramatically shortens break time on top of Efficiency.
- **Parallel Card**: increases the number of blocks broken simultaneously per input slot on each completion (multiplying with all 16 independent slots).
- **Capacity Card**: increases stack limits in the 16 input and 16 output slots to feed high-tier Parallel Cards.
- **Energy Card**: expands internal energy buffer for high-tier Acceleration Cards.
- **AE Output Card**: sends all block drops straight into your ME Network.

## Hidden Collector Modes (Requires AE Output Card)
For readers who check the guide first — the top-left slot of the Sakura Starbreaker also accepts special collector devices! All modes below **strictly require an AE Output Card** and an online ME network, and will display the exact missing condition in the GUI or Jade if a requirement is not met:

- **ME Annihilation Plane**:
  - **Sakura AE Keys**: harvests all Sakura Memorial AE Keys while respecting their exact biome and Y-level rules (Deep Dark / Soul Sand Valley, Mountain high altitude, Swamp, Cold biomes, Flower Forest, light-emitting blocks, and liquid XP). Fluid and chemical targets can be fed via water bottles, buckets, or fluid/chemical tanks — once a container has less than one settlement unit left, it is automatically moved to the output grid.
  - **Top-Layer Dusts** *(must be placed at the very top build layer)*: **Sky Stone Dust** (Overworld), **Astral Dust** (Nether), and **Firmament Dust** (The End, requires AE2 Lightning Tech).
  - **Floating Matter** *(requires AE2 Lightning Tech & **Silk Touch** on the plane)*: feed **Shulker Shells** (consumed per craft) or a **Shulker Spawn Egg** (never consumed, continuous output).
  - **Environment Sampling Cards**: place sampled <ItemLink id="sakuramemorial:biome_card" />, <ItemLink id="sakuramemorial:height_card" />, or <ItemLink id="sakuramemorial:dimension_card" /> in the 4×4 input grid (unconsumed) to satisfy these biome, height, or dimension conditions anywhere! See [Environment Sampling Cards](../upgrades/environment_cards.md).
- **Lightning Collector** *(AE2 Lightning Tech)*: feed **Charged Snowballs** or **Lightning Rods** for **High Voltage Lightning** (1:1), or **Thunderstorm Condensates** for **Extreme High Voltage Lightning** (1:1).
- **Graviton Collector** *(AE2 Gravity Tech)*: place a **Black Hole** or **White Hole** (never consumed) together with any junk items to convert them into **Gravitons** or **Anti-Gravitons**. When both Black Holes and White Holes are present, junk items are split proportionally by their counts to produce both simultaneously (for example, 1 Black Hole + 1 White Hole consumes 2 items per cycle for 1 Graviton and 1 Anti-Graviton, scaling up with Parallel Cards).
- **Star Sea Calculation Mainframe** *(Omnisequence Transfinite)*: passively collects **Star Signal Flow** directly into ME while at **night under open sky**, inside the **Detached Signal Realm**, or with a **Dimension Card** sampled in the Detached Signal Realm inside the 4×4 input grid.
- **Data Extractor** *(Data Energistics)*: extracts **Data Flow**, **Blood**, and **Experience** into ME on the standard extraction cycle — place an **Armor Stand** (not consumed, Data Flow only), a **Witch Spawn Egg** (not consumed, Data Flow + Blood), or any **other Spawn Egg** (consumed, Data Flow + Blood + Experience).
- **Data Sanctum** *(Data Energistics)*: feed any junk items to dissolve them into **Data Flow** directly into ME.
  - *Junk Protection*: both the Graviton Collector and Data Sanctum apply built-in junk protection by default, keeping tools, armor, containers, storage cells, enchanted items, and rare items safe from accidental deletion (customizable in the server config).
- **Digitalized Meteorite & Residual Data Ore** *(Data Energistics)*: in regular mining mode with an **AE Output Card** and a tool **without Silk Touch**, breaking these blocks automatically writes bonus **Binary** into ME (scaled by Fortune).

## Crafting
<RecipeFor id="sakuramemorial:sakura_starbreaker" />

## Module: Vanilla Tool Right-Click
Craft the **Vanilla Tool Right-Click** module in the **Sakura Forger** using a Blank Module + Diamond Axe, Diamond Shovel, Diamond Hoe, Shears, and Brush, then place it into the Starbreaker's function slot.
- Automatically performs vanilla right-click tool block actions: stripping logs, waxing off / scraping copper, tilling soil into farmland, flattening into dirt paths, carving pumpkins (with seeds), and brushing suspicious sand/gravel.
- If a block has multiple possible results (such as Dirt -> Farmland or Dirt Path), place your desired output into the machine's **Whitelist** to choose which one to make.

## Module: Waxing
Craft the **Waxing** module in the **Sakura Forger** using a Blank Module + 16 Honeycomb + 4 Honeycomb Blocks, then place it into the Starbreaker's function slot. Put any waxable copper block together with Honeycomb in the input grid to automatically wax copper in batches.
