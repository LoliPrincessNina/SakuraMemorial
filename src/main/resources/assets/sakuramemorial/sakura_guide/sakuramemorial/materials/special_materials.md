---
navigation:
  title: Special Materials (AE Keys)
  icon: sakuramemorial:creative_sakura_memorial_cell
  parent: sakuramemorial/materials/index.md
  position: 10
---
# Special Materials (AE Keys), Fathomless & Genesis Guide

"Special Materials" are neither items nor fluids — they are digital resources stored directly inside your **ME Network** (known in AE2 as "AE Keys"). They can only be stored inside [Sakura Memorial Storage Cells](../tools/storage_cells.md).

## Measurement Unit
Like fluids: **1,000 units = 1 U**.

## All 12 Special Materials
| Name | Primary Survival Acquisition | Key Uses |
| :--- | :--- | :--- |
| **Sakura Memorial** | [Sakura Wonderland](../multiblocks/sakura_wonderland.md) byproduct (`+1,000` every `64` completed crafts) | Dreamweaver default recipes, Miracle Diadem & Genesis Quintessence |
| **Voltaic Surge** | [Astral Convergence Spire](../multiblocks/astral_convergence_spire.md) byproduct (`+1,000` every `16M AE` generated) | `ae2lt` HV/EHV lightning, Miracle Diadem, Lightning Collapse Matrix Unit & Genesis Quintessence |
| **Cosmic Reverie** | [Somnium Planisphere](../multiblocks/somnium_planisphere.md) byproduct (`+1,000` every `64` pattern dispatches) | Miracle Diadem, Multiplication Unit & Genesis Quintessence |
| **Mortal Devotion** | [Permafrost Pantheon](../multiblocks/permafrost_pantheon.md) byproduct (`+1,000` every `32` completed crafts) | Miracle Diadem, Multiplication Unit & Genesis Quintessence |
| **Chrono Echo** | Dreamweaver Bottle o' Enchanting (`1 → 10`), Annihilation Plane liquid XP, or F&A Experience (`1:1`) | Experience / Hephaestus modules & Genesis Quintessence |
| **Ethereal Haze** | ME Annihilation Plane facing air in mountains (`128 < Y < Top - 1`) | [Permafrost Pantheon](../multiblocks/permafrost_pantheon.md) (<ItemLink id="sakuramemorial:fathomless_sigil" />, Genesis Quintessence) |
| **Weeping Rime** | ME Annihilation Plane in cold biomes consuming coolants / ice / Glacial Prism Block | Permafrost Pantheon (Wonderland Fathomless units `2.048M` each) & Wonderland catalysis (`100`/craft) |
| **Abyssal Dread** | ME Annihilation Plane facing air in Deep Dark / Soul Sand Valley, or F&A Soul (`1:10`) | Hephaestus modules, Fathomless Sigil & Genesis Quintessence |
| **Vitality Prima** | ME Annihilation Plane in Flower Forest (flowers/saplings/leaves, **no logs**) or F&A Blood (`1:1`) | Hephaestus modules & Genesis Quintessence |
| **Blight Ichor** | ME Annihilation Plane facing air in swamps (`Sea Level < Y < Top - 1`) | Permafrost Pantheon (<ItemLink id="sakuramemorial:fathomless_sigil" />, Genesis Quintessence) |
| **Radiant Gleam** | ME Annihilation Plane consuming **non-SakuraMemorial** light-emitting blocks, or F&A Aureal (`1:1`) | Hephaestus modules & Genesis Quintessence |
| **Genesis Quintessence** | Ars Nouveau Source (`1:1`) or **Permafrost Pantheon bulk recipe (`×1,024,000`)** | Ars Nouveau modules & **<ItemLink id="sakuramemorial:genesis_codex" />** |

---

## ME Annihilation Plane Harvesting Rules

### 1. Harvesting from Air (Every 10 Seconds)
Point a networked **ME Annihilation Plane** at open air in the matching biome to generate AE Keys directly into your ME Network (make sure you have a Sakura Memorial Storage Cell with free space):

| AE Key | Biome | Height (`Y`) | Yield (per 10s) |
| :--- | :--- | :--- | :---: |
| **Ethereal Haze** | Mountain biomes | `128 < Y < World Top - 1` *(avoids world-top sky stone / astral dust)* | `250` |
| **Abyssal Dread** | Deep Dark *(high yield)* / Soul Sand Valley *(low yield)* | Any *(world-top upward still produces sky stone / astral dust)* | `400` / `100` |
| **Blight Ichor** | Swamp biomes | `Sea Level < Y < World Top - 1` | `250` |

### 2. Harvesting Blocks & Fluids (Consumes Target Without Dropping Items)
> Tip: Every block and fluid harvest below can also be automated inside a [Sakura Starbreaker](../machines/sakura_starbreaker.md) (install an **ME Annihilation Plane** and an **AE Output Card** — no in-world block placement needed). If your modpack or server turns off in-world Annihilation Plane block/fluid conversion so planes keep their normal block-breaking behavior, use the **Sakura Starbreaker** instead!

- **Chrono Echo** *(any biome — liquid XP)*: Consumes a compatible liquid experience source block (`1,000 mB`) → **`50` Chrono Echo**.
- **Weeping Rime** *(cold biomes)*: Water `20` | Glacial Aether `200` | Stellar Permafrost `1,000` | Snow Block `25` | Ice `50` | Packed Ice `100` | Blue Ice `250` | **Glacial Prism Block `1,600`**.
- **Vitality Prima** *(Flower Forest)*: Flowers `100` | Saplings `80` | Leaves `40` (**logs are not consumed**).
- **Radiant Gleam** *(any biome)*: Consumes any light-emitting block **not from Sakura Memorial** (torches, lanterns, glow lichen, candles, beacons, dragon eggs, etc.). Yield scales with the block's light level and item rarity (`Light Level × 10 × Rarity Multiplier`: Common `1`, Uncommon `4`, Rare `16`, Epic `64`).

---

## Dreamweaver & Cross-Mod Conversions
- **Vanilla Bottle o' Enchanting** *(always available)*: Place a **Blank Module** in a [Sakura Dreamweaver](../machines/sakura_dreamweaver.md) to convert `1 × Bottle o' Enchanting` → **`10` Chrono Echo**.
- **Forbidden & Arcanus** *(optional)*: Convert Hephaestus Forge essence items or containers in a Blank-Module Dreamweaver into their matching AE Keys (empty containers are returned).
- **Ars Nouveau Source → Genesis Quintessence**: Without **Ars Energistique**, pull directly from a Source Jar with an ME Import Bus (`1:1`); with **Ars Energistique** installed, convert Source Keys `1:1` in a Blank-Module Dreamweaver.

---

## Permafrost Pantheon Endgame Recipes

<Row gap="6">
  <ItemImage id="sakuramemorial:fathomless_sigil" scale="2" />
  <ItemImage id="sakuramemorial:genesis_codex" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_core" scale="2" />
</Row>

Crafted exclusively inside the [Permafrost Pantheon](../multiblocks/permafrost_pantheon.md):

1. **<ItemLink id="sakuramemorial:fathomless_sigil" /> × 1**:
   - Inputs: `Ethereal Haze ×8,000` + `Abyssal Dread ×8,000` + `Blight Ichor ×8,000` + <ItemLink id="sakuramemorial:miracle_relic" /> `×2` + `Miracle Matter ×16` + **all 9 pre-Fathomless Coins ×64** *(every coin except Fathomless Coin)* + **all 3 Nuggets ×36** + `Water 256,000 mB`
   - Used to forge **Fathomless-tier** endgame units and equipment.
2. **<ItemLink id="sakuramemorial:genesis_codex" /> × 1** *(Ultimate Relic Material — **exempt from Genesis Speed ×4 multiplier**)*:
   - **Strict Structure Requirements** (all required):
     1. All three functional units above the controller (**Speed, Parallel, Thread**) must be **Fathomless or Genesis tier**.
     2. **Zero Blank Units** allowed anywhere as placeholders.
     3. All **288 two-tier side shrine slots** must be completely filled with **Pattern, Module, or Catalyst Units**.
     4. **Zero Item or Fluid I/O Units** anywhere (replace the 4 front slots with **Permafrost Pantheon Casing** and operate purely via your ME Network).
   - **Ingredients** (largest to smallest):
     - Genesis Quintessence × `9,223,372,036,854,775,807`
     - Sakura Crystal × `1,073,741,824`
     - Glacial Prism × `16,777,216`
     - Enlightened Astral Ingot × `262,144`
     - Miracle Matter × `65,536`
     - Fathomless Sigil × `8,192`
     - <ItemLink id="sakuramemorial:the_community" /> × `1` *(forged in a Memorial-tier Permafrost Pantheon from every [Fumo plushie](../fumo/index.md))*
     - <ItemLink id="sakuramemorial:yuzakura_ingot" /> × `1` *(alloyed in a Memorial-tier Permafrost Pantheon from <ItemLink id="sakuramemorial:hizakura_ingot" />, <ItemLink id="sakuramemorial:dream_ashes" />, and <ItemLink id="sakuramemorial:exo_prism" />)*
     - <ItemLink id="sakuramemorial:shinra_essence" /> × `1` *(united in a Memorial-tier Permafrost Pantheon from <ItemLink id="sakuramemorial:myriad_feast" />, <ItemLink id="sakuramemorial:hyakka_crown" />, <ItemLink id="sakuramemorial:banboku_heart" />, <ItemLink id="sakuramemorial:bountiful_sheaf" />, <ItemLink id="sakuramemorial:evergrowing_soil" />, <ItemLink id="sakuramemorial:celestial_wood" />, <ItemLink id="sakuramemorial:calabash_vine" />, and <ItemLink id="sakuramemorial:elemental_core" />)*
   - See **[Genesis Codex](genesis.md)** for all Genesis recipes (including Genesis multiblock units, Omniverse Storage Unit, Genesis Energy Cell & Upgrade Cards, **[Creative Sakura Memorial Cell](../tools/creative_cell.md)**, and **ME Creative Energy Cell**).
3. **Genesis Quintessence × 1,024,000**:
   - Inputs: **All other 11 AE Keys ×1,000** + `Water 64,000 mB` + `Lava 64,000 mB` + `Miracle Matter ×16` + `Fathomless Sigil ×4` + `Enlightened Astral Block ×16`

## Blank Module Default Recipes
With a **Blank Module** installed in the [Sakura Dreamweaver](../machines/sakura_dreamweaver.md):
- `1 × Sakura Ingot` + `1,000 Sakura Memorial` → `1 × Sakura Memorial Alloy`
- `1 × Sakura Block` + `8,000 Sakura Memorial` → `1 × Sakura Memorial Block`
- `1 × Bottle o' Enchanting` → `10 Chrono Echo`
