---
navigation:
  title: Sakura Memorial Card
  icon: sakuramemorial:sakura_memorial_card
  parent: sakuramemorial/tools/index.md
  position: 1
item_ids:
  - sakuramemorial:sakura_memorial_card
---
# Sakura Memorial Card

<ItemImage id="sakuramemorial:sakura_memorial_card" scale="2" />

A dedicated configuration and loadout copy card for Sakura machines. Configure one machine, then **paste its exact settings, upgrades, and module** onto other machines — even an entire connected array at once!

> 💡 Unlike the vanilla AE2 <ItemLink id="ae2:memory_card" />, the Sakura Memorial Card copies side IO, whitelists, upgrades, modules, and supports chain-pasting across Sakura machines.

## What Can It Copy?
- **Side IO** (including Auto-Import/Export and AE Output Priority)
- **Recipe Whitelist**
- **Redstone Mode**
- **Auto-Balance**
- **Upgrade Slots** (all 5 upgrade card slots, plus the machine's **AE Output Priority** mode: Respect Side IO vs. ME Network First)
- **Module Slot** (copies the top-left module/press slot; also copies the **Fishing Rod slot** on [Sakura Tideveil](../machines/sakura_tideveil.md) and the **Tool slot** on [Sakura Starbreaker](../machines/sakura_starbreaker.md))

Every option can be toggled individually:
- When pasting **Upgrade Slots** or **Module Slot**, matching slots are skipped automatically, required items are deducted and installed (free in Creative mode), and any different existing item in the slot is safely returned to your inventory, linked AE network, or dropped at your feet — never deleted.

## AE Wireless Linking
- Place the Sakura Memorial Card inside an AE2 **Wireless Access Point** to bind it to your ME network.
- Once bound, the card's tooltip displays the linked Wireless Access Point coordinates in **green text**.
- Whenever pasting needs to deduct upgrade cards, modules, fishing rods, or tools, items are extracted in **Player Inventory → Linked AE Network** order (and displaced items are returned in the same order).

## Paste Mode (Exact vs. Fuzzy)
You can switch the card's **Paste Mode** inside the configuration GUI:
- **Exact Mode (default)**: Only allows pasting onto machines of the **exact same type** as the recorded source machine (and chain-paste only spreads to matching machines).
- **Fuzzy Mode**: Allows pasting compatible configuration items onto **any machine from this mod** (and chain-paste spreads across adjacent Sakura machines of any type).

## Controls

| Action | Effect |
| :--- | :--- |
| **Shift + Right-click air** | Opens the settings menu: pick which of the 6 categories to sync, switch Paste Mode (Exact / Fuzzy), toggle **Default Chain-Paste** (**OFF** by default), and set the chain limit (`1`–`1,024` machines, default **`64`**) |
| **Shift + Right-click a machine** | **Copies** that machine's configuration and slots onto the card |
| **Right-click a machine** | **Pastes** selected options onto that machine (and connected compatible machines if default chain-paste is enabled) |
| **Ctrl + Right-click a machine** | **Force Chain-Paste**: hold `Ctrl` to chain-paste across all connected compatible machines (according to Exact / Fuzzy mode) regardless of your toggle — release without changing your saved setting |

> 💡 **Live Preview**: While holding a configured card with chain-paste enabled or while holding `Ctrl` and aiming at a machine, a **translucent Sakura Pink glowing wireframe** highlights every machine that will receive the settings at a glance.

## Crafting
Surround 1 AE2 **Memory Card** with 8 Sakura Crystals.

<RecipeFor id="sakuramemorial:sakura_memorial_card" />
