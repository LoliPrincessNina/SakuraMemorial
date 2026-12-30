---
navigation:
  title: Memorial Staff
  icon: sakuramemorial:memorial_staff
  parent: sakuramemorial/tools/index.md
  position: 2
item_ids:
  - sakuramemorial:memorial_staff
---
# Memorial Staff

<ItemImage id="sakuramemorial:memorial_staff" scale="3" />

An AE-powered "lossless harvest" wand. **Right-click** or **Shift + Right-click** blocks that normally can't be mined — or require **Silk Touch** to obtain intact — to scoop them **straight into your inventory**, preserving their stored data (like a Spawner's mob type or Beehive bees)!

## Energy
| Stat | Value |
| :--- | :--- |
| Max Energy | 1,024,000 AE |
| Cost per Block | 1,000 AE (1,024 uses per full charge; free in Creative mode) |
| When Freshly Crafted | 0 AE — charge it first! |
| Durability | None — never breaks |
| How to Charge | AE2 Charger, or [Sakura Galvanizer](../machines/sakura_galvanizer.md) |

## Harvestable Blocks
- **Silk Touch blocks**: Any vanilla or modded block that requires Silk Touch to drop itself intact (Glass, Ice, Packed/Blue Ice, Ores, Sea Lantern, Glowstone, Sculk, Ender Chest, Beehive, Crystal Buds/Clusters, etc.)
- **Budding blocks**: Budding Amethyst, AE2 Budding Certus Quartz, Budding Sakura Crystal, and budding blocks from other mods
- **Bedrock**, **Reinforced Deepslate**, **End Portal Frame**
- **Spawner**, **Trial Spawner**, and **Vault**
- AE2 Lightning Tech's **Firmament Conversion Core** & cross-mod special blocks (EvilCraft Environmental Accumulator, Malum Void Conduit / Weeping Well Center, Apotheosis Boss Spawner)

If your inventory is full, harvested blocks drop at your feet.

## Chain Harvesting & Controls

The Memorial Staff supports batch lossless harvesting of connected identical blocks (including diagonally connected ore veins and blocks), strictly deducting energy based on the **actual number of blocks harvested** (**1,000 AE** per block).

| Control | Effect |
| :--- | :--- |
| **Right-Click / Shift + Right-Click Air** | Opens the settings screen: toggle **Default Chain Harvesting** (**OFF** by default) and adjust the **Chain Limit** (`1`–`1,024`, default **`64`**) |
| **Right-Click / Shift + Right-Click Block** | Losslessly harvests the target block (and connected identical blocks if default chain harvesting is enabled) |
| **Ctrl + Right-Click Block** | **Force Chain Harvest**: hold `Ctrl` to trigger chain harvesting regardless of your toggle — release to return to normal without changing your saved setting |

> 💡 **Live Preview**: Whenever chain harvesting is enabled or you hold `Ctrl` while aiming at a harvestable block, a **translucent glowing wireframe** highlights every block that will be harvested in advance.

## Crafting
Put a <ItemLink id="sakuramemorial:sakura_memorial_alloy" /> in the top-right corner and two Enlightened Astral Ingots diagonally below it.

<RecipeFor id="sakuramemorial:memorial_staff" />
