---
navigation:
  title: Cryo-Saber
  icon: sakuramemorial:cryo_saber
  icon_components:
    sakuramemorial:stored_energy: 8192000.0
    sakuramemorial:stored_fluid: 256000
  parent: sakuramemorial/tools/index.md
  position: 3
item_ids:
  - sakuramemorial:cryo_saber
---
# Cryo-Saber

<Row gap="8">
  <ChargedItemImage id="sakuramemorial:cryo_saber" scale="3" />
</Row>

> *"The radiance of ice cleaves darkness; the chill of ice freezes life; the blade of ice sways the world."*

An endgame energy blade powered by both **AE Energy** and **Glacial Aether**! Unbreakable, with **5-block attack reach**, automatic idle **projectile reflection**, **Glacial Iaijutsu**, **Cryo Burst**, and an adorable ice spirit companion named **Icy** who fights by your side!

## Before You Use It (Charging & Filling Glacial Aether)
The Cryo-Saber has **no durability** and never breaks. Look at the **two status bars** at the bottom of its icon — both start empty after crafting, so charge and fill it first:
- **Top Bar (Light Blue)**: <ItemLink id="sakuramemorial:glacial_aether_bucket" /> reserve (up to **256,000 mB**)
- **Bottom Bar (Sakura Pink)**: **AE Energy** reserve (up to **8,192,000 AE**)

### 3 Easy Ways to Power & Fill It
1. **AE2 Wireless Auto-Refill (Easiest!)**: Place the Cryo-Saber into an **AE2 Wireless Access Point** to link it to your ME Network (just like the <ItemLink id="sakuramemorial:sakura_memorial_card" />). Whenever your network is powered and stores Glacial Aether, the saber **automatically refills both AE energy and Glacial Aether**!
2. **Machine Charging & Filling**:
   - **Charge AE**: Drop it into a <ItemLink id="sakuramemorial:sakura_galvanizer" /> or an **AE2 Charger**.
   - **Fill Fluid**: Place it in a <ItemLink id="sakuramemorial:sakura_bottling_station" /> supplied with Glacial Aether (or other fluid-filling machines) to fill it automatically.
3. **Click a Machine's Fluid Tank**: Open any Sakura machine holding Glacial Aether, pick up the Cryo-Saber on your cursor, and **Right-Click** the fluid tank to pull **1,000 mB** straight into the saber — or **Shift + Right-Click** to fill as much as possible! (See [Fluid & Chemical Tank Interaction](../automation/tank_interaction.md); right-clicking a machine in-world whose output tank holds Glacial Aether also tops it up.)

> 🛡️ **Safe Handling Tip**: Right-clicking a machine with the Cryo-Saber — or left-clicking a fluid tank inside a machine's UI — will **never** accidentally pour your Glacial Aether out, so interact worry-free!

## Core Abilities & Skill Controls

| Control | Skill | Effect & Cost | Notes / Tribute |
| :--- | :--- | :--- | :--- |
| **Idle While Held** | Projectile Reflection | While held with a full attack bar, reflects incoming arrows, fireballs, etc. **straight back along their path** (**1,000 AE** each; uses no fluid, requires > 0 mB stored) | Classic Ice Saber trait |
| **Tap Right-Click** | Glacial Iaijutsu | Dashes forward at high speed, slashing and freezing every enemy in your path — deals **2× damage** to already frozen or debuffed foes (**80,000 AE** + **50 mB** per frozen target; requires ≥ 1,000 mB stored; **5 s** cooldown) | Tribute to Shadow Crusaders |
| **Shift + Right-Click** | Cryo Burst | Unleashes a 7-block frigid shockwave dealing armor-ignoring true damage, heavy Slowness, deep freezing, and knockback (**80,000 AE** + **1,000 mB**; **5 s** cooldown) | Tribute to Royal Knights |
| **Hold Right-Click** | Summon / Recall Icy | Hold Right-Click for about **0.5 seconds** until the chime rings, then release to summon **Icy** (**100,000 AE**; requires ≥ 8,000 mB stored, **not consumed**); hold again to recall and recover her HP | Tribute to Third Faction |

### Saber Forms (Full Blade vs. Degraded Short-Blade)

| Current State | Form & Capabilities |
| :--- | :--- |
| **Powered + Glacial Aether (Full Blade)** | **24 attack damage**, **5-block reach**, sweep attacks & frostbite (**1,000 AE**/hit, **50 mB** when freezing); fast chopping/hoeing for wood, leaves, hay bales, etc. (**500 AE**/block); reflection & all skills active |
| **Powered, No Fluid (Short-Blade)** | Blade shrinks to a short sword (16 damage, normal reach); **no** projectile reflection, sweep, freezing, skills, or Axe/Hoe mining |
| **Unpowered (Short-Blade)** | Acts like **bare hands** (1 damage, 0 AE used); all bonuses, reflection, and skills disabled |

## Meet Your Companion: Icy
Hold Right-Click to summon **Icy**, an adorable floating ice spirit who fights loyally by your side!
- **Summon Requirements**: **AE > 100,000**, at least **8,000 mB** of Glacial Aether (checked only — **not consumed**), and no Icy currently alive.
- **Shared Health**: Summoning shares half of your current HP with Icy (at ≤ 2 HP she won't take your health and spawns bravely with 1 HP; in Creative she spawns at your full max HP). Hold Right-Click again to **recall** her and get **all of her remaining HP right back**!
- **Combat Traits**: Hovers beside you firing **homing Ice Qi Bolts** at nearby enemies (16-block range, 14 damage, **never hits her master**) and reflects non-ice projectiles aimed at her. Snowballs and ice attacks actually **heal** her — but she is **weak to fire (+50% fire damage)**, so protect her around Blazes and lava!

> ❄️ **Exit Barrage & Lonely Tooltip**:
> - If Icy falls in battle (or if you fall), she erupts into a horizontal ring of **12 homing Ice Qi Bolts** to defend you!
> - If you leave her behind in an unloaded chunk (for example, by heading straight to the Nether), the saber's tooltip changes to *"Master... where are you... Icy is so lonely..."* and she can't be recalled yet — simply return near her to load the chunk and she'll teleport straight back to your side!

## Beginner Tips

> 💡 **Fall Immunity & All-in-One Enchanting**: Holding the Cryo-Saber in your **main hand or off-hand** grants complete **fall damage immunity**! It accepts **Sword, Axe, and Hoe enchantments** all at once (Sharpness, Sweeping Edge, Efficiency, Silk Touch, Unbreaking, etc.), and right-clicking blocks will **never** strip logs or till soil by accident so your skills always fire cleanly.

## Crafting
Crafted in a <ItemLink id="sakuramemorial:sakura_refluentor" /> with a <ItemLink id="sakuramemorial:blank_module" />, **16,000 mB** of <ItemLink id="sakuramemorial:glacial_aether_bucket" />, and:
- 1× Diamond Sword, 4× <ItemLink id="sakuramemorial:sakura_memorial_riuri" />, 8× <ItemLink id="sakuramemorial:enlightened_astral_ingot" />, 4× <ItemLink id="sakuramemorial:sakura_memorial_alloy" />, 64× <ItemLink id="sakuramemorial:glacial_dust" />, 64× <ItemLink id="sakuramemorial:galvanized_sakura_pearl" />, 16× <ItemLink id="sakuramemorial:sakura_memorial_processor" />, 1× <ItemLink id="sakuramemorial:elite_sakura_memorial_energy_cell" />

<RecipeFor id="sakuramemorial:cryo_saber" />

## Inspiration & Tribute
The **Cryo-Saber** is inspired by the iconic **Ice Saber** from the classic game ***Twilight Wars***. It adapts the original idle bullet-deflection trait into Minecraft's projectile mechanics and unites the Ice Saber skills of all three factions into one weapon:
- **Tap Right-Click "Glacial Iaijutsu"**: Tribute to the **Shadow Crusaders**
- **Shift + Right-Click "Cryo Burst"**: Tribute to the **Royal Knights**
- **Charged Right-Click "Summon Icy"**: Tribute to the **Third Faction**

Below is the original Ice Saber for reference:

![Twilight Wars Original Ice Saber](twilight_wars_ice_saber.png)
