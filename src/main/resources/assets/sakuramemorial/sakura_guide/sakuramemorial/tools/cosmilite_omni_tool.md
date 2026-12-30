---
navigation:
  title: Cosmilite Omni-Tool
  icon: sakuramemorial:cosmilite_omni_tool
  icon_components:
    sakuramemorial:stored_energy: 32768000.0
  parent: sakuramemorial/tools/index.md
  position: 5
item_ids:
  - sakuramemorial:cosmilite_omni_tool
---
# Cosmilite Omni-Tool

<Row gap="8">
  <ChargedItemImage id="sakuramemorial:cosmilite_omni_tool" scale="3" />
</Row>

One endgame tool to replace them all! Combines **Pickaxe, Axe, Shovel, Hoe, Shears, Brush, Universal Mod Wrench, and Flint & Steel** in a single unbreakable tool — complete with **direct-to-inventory drops**, adjustable mining speed, built-in **Fortune X**, **Silk Touch**, and **Auto-Smelt**.

## Before You Use It (Charging)
The Cosmilite Omni-Tool has **no durability** and never breaks, holding up to **32,768,000 AE**. It starts at 0 AE right after crafting, so charge it first!

- **Wireless Auto-Refill (Recommended)**: Place it into an **AE2 Wireless Access Point** to link it to your ME Network (just like the <ItemLink id="sakuramemorial:sakura_memorial_card" />). Whenever your network is online and powered, it refills automatically right inside your inventory.
- **Manual Charging**: Drop it into a <ItemLink id="sakuramemorial:sakura_galvanizer" /> or an **AE2 Charger** to top it up quickly.

| Power State | Behavior |
| :--- | :--- |
| **Powered** | Energy blade activates; all enabled sub-tools, direct-to-inventory drops, built-in Fortune/Silk Touch/Auto-Smelt, and Silent Blink Dash work normally, with **Iron Sword** melee stats (6 damage) |
| **Unpowered (or below action cost)** | Blade retracts; mining and melee act like **bare hands** (built-in Fortune, Silk Touch, and Auto-Smelt pause), while **Universal Wrench** (if enabled) and **Shift + Right-Click air** (settings) still work for **0 AE** |

## Controls & Core Features

| Control | Action | AE Cost |
| :--- | :--- | :--- |
| **Left-Click Block** | Mines as Pickaxe, Axe, Shovel, Hoe, and Shears — including manual mining of Allthemodium ores (triggers chain mining when enabled or holding `Ctrl`) | Base **500 AE** (scaled by modes below) |
| **Ctrl + Left-Click Block** | **Force Chain Mine**: forces chain mining in the active shape regardless of the toggle, **without changing** the saved setting | Deducted per mined block |
| **Shift + Right-Click Air** | Opens the **Settings Screen** (sub-tool toggles, mining speed, Fortune/Silk Touch, Auto-Smelt, chain mining & shapes) | **0 AE (works unpowered)** |
| **Right-Click Air (Standing)** | **Silent Blink Dash**: dashes up to 10 blocks forward safely with no wall-clipping, no damage, and no teleport sound | **50,000 AE** (not reduced by Unbreaking) |
| **Right-Click Block / Mob** | Brush archaeology, shear sheep/beehives/pumpkins, strip/scrape/wax off, flatten paths/douse campfires, till soil, light fires | **500 AE** (**1,000 AE** for Flint & Steel) |
| **Right-Click / Shift + Right-Click Machine** | **Universal Wrench**: right-click to rotate, Shift + right-click to losslessly dismantle machines | **0 AE (always free, works unpowered)** |
| **Right-Click Lightning Rod (when enabled)** | **Lightning Summoning**: toggle in the Settings Screen (`OFF` / `Normal` / `Natural` when AE2 Lightning Tech is installed) to call harmless utility lightning directly onto a Lightning Rod for HV/EHV energy collection (disabled near an active Queen's Castle) | **24,000 AE** (Normal) / **240,000 AE** (Natural) |

### Favorite Highlights
- **Direct-to-Inventory Drops**: Whenever powered, every block you break — **including all items inside broken chests, furnaces, and barrels** — flies **straight into your inventory** first! Only overflow items drop on the ground.
- **8 Independent Sub-Tool Toggles**: Turn **Pickaxe, Axe, Shovel, Hoe, Shears, Brush, Wrench, and Flint & Steel** on or off individually in the Settings Screen (all ON by default). When multiple right-click actions apply, priority is: **Brush > Shears > Axe > Shovel > Hoe > Wrench > Flint & Steel**.
- **Built-in Speed, Fortune X, Silk Touch & Auto-Smelt**:
  - **Mining Speed**: Defaults to **8** (Diamond tier) and adjusts freely from **1 to 1,024**.
  - **Silk Touch / Fortune (0–X)**: Mutually exclusive (both OFF by default). **Silk Touch** multiplies mining cost by **×2**; **Fortune** adds +50% cost per level (Fortune X = **×6**).
  - **Auto-Smelt**: OFF by default. Automatically smelts smeltable drops into their furnace output (**keeping Fortune-multiplied quantities**), adding a **×4** mining cost multiplier.
- **Handy Passives & Mod Compatibility**:
  - **Fall Damage Immunity**: Simply holding it in your **main hand or off-hand** makes you completely immune to fall damage.
  - **Built-in Create Engineer's Goggles**: Holding it in either hand automatically shows Create's stress, RPM, and fluid HUD overlays — freeing up your helmet slot!
  - **Universal Wrench (Right-Click to rotate, Shift + Right-Click to dismantle)**: Works with AE2, Ender IO, Powah, Ad Astra, Oritech, all Sakura Memorial machines, and other mods using standard wrench tags.
  - **Highest Harvest Tier**: With Pickaxe enabled, mines almost every breakable block plus dedicated manual harvesting for **Allthemodium, Vibranium, and Unobtainium** ores.

## Chain Mining & 8 Exclusive Shapes

The Cosmilite Omni-Tool features the same core chain-mining system as the [Sakura Memorial Card](memory_card.md) and [Memorial Staff](memorial_staff.md) (**OFF** by default, default limit **64** blocks, adjustable up to **1,024** blocks), along with **8 exclusive mining shapes**:

- **Ctrl Force Chain**: Hold `Ctrl` while mining to trigger chain mining on the spot — release to return to normal without changing your saved toggle.
- **Live Preview, Zero Guesswork**: Whenever chain mining is enabled or `Ctrl` is held, an **above-hotbar HUD badge** displays the **active shape and estimated block count**, and targeted blocks light up with a **glowing wireframe** showing exactly what will be mined.
- **Shapeless vs. Geometric Shapes**:
  - **Shapeless**: Chains **identical blocks only** (including diagonally connected ore veins and trees).
  - **The Other 7 Geometric Shapes**: **Any mineable block** within the pattern is cleared together (**automatically skips chests, furnaces, machines, and other blocks with stored contents** so you never break them by accident).

| Chain Shape | Effect & Best Use |
| :--- | :--- |
| **Shapeless (Default)** | Chains connected identical blocks (including diagonals) — great for **mining ore veins and felling trees** |
| **Standard Tunnel (1×2)** | Mines a straight 1-wide × 2-high passage ahead of you — great for **branch mining and narrow tunnels** |
| **Large Tunnel (3×3)** | Mines a straight 3-wide × 3-high tunnel ahead of you — great for **hallways and cable corridors** |
| **Staircase Up (1×3)** | Mines a 1-wide × 3-high 45° upward staircase (with full headroom so you never bonk your head) — great for **digging back to the surface** |
| **Staircase Down (1×3)** | Mines a 1-wide × 3-high 45° downward staircase — great for **digging staircases down into mines** |
| **Horizontal Plane** | Mines a flat rectangular area strictly at the target block's **same height** — great for **leveling terrain and flattening hills** |
| **Vertical Wall** | Mines a rectangular wall facing you — great for **carving clean cliff faces** (never digs below the floor under your feet) |
| **Cube (9×9×9)** | Clears up to a 9×9×9 volume in one swing — great for **excavating underground machine rooms** (never digs below the floor under your feet) |

## Beginner Tips

> 💡 **Enchanting Tip**: Because mining speed, Silk Touch, and up to Fortune X are already built in, **Efficiency, Fortune, Silk Touch, Mending**, and weapon enchantments cannot be applied. Put **Unbreaking** on it instead — each mining or utility action has a chance to cost **0 AE**!

> ⚠️ **Watch High-Multiplier Costs**: Running **Fortune X + Auto-Smelt** together costs **12,000 AE** per block. If remaining power drops below your configured mining cost, the tool pauses mining power until recharged — link it to an **AE2 Wireless Access Point** early so you never run dry.

## Crafting
Crafted in a <ItemLink id="sakuramemorial:sakura_refluentor" /> with a <ItemLink id="sakuramemorial:blank_module" />, **32,000 mB** of <ItemLink id="sakuramemorial:glacial_aether_bucket" />, and:
- 4× <ItemLink id="sakuramemorial:sakura_memorial_alloy" />, 8× <ItemLink id="sakuramemorial:enlightened_astral_ingot" />, 64× <ItemLink id="sakuramemorial:glacial_dust" />
- 1× each of Diamond Pickaxe, Diamond Axe, Diamond Shovel, Diamond Hoe, Shears, Flint and Steel, Brush, and Certus Quartz Wrench

<RecipeFor id="sakuramemorial:cosmilite_omni_tool" />
