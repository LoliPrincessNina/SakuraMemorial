---
navigation:
  title: Astral Pedestal & Monoliths
  icon: sakuramemorial:astral_pedestal
  parent: sakuramemorial/materials/index.md
  position: 14
item_ids:
  - sakuramemorial:astral_pedestal
  - sakuramemorial:sakura_monolith
  - sakuramemorial:frost_monolith
  - sakuramemorial:stardust_monolith
---
# Astral Pedestal & Monoliths

Want to give your base a magical showcase and dreamy atmosphere? Here are two decorative features that require **zero AE or FE power**!

---

## Astral Pedestal

<ItemImage id="sakuramemorial:astral_pedestal" scale="2" />

An ornate single-block pedestal crafted from an Enlightened Astral base and a shimmering Sakura Memorial Riuri tray, letting your prized treasures float in midair.

### Controls
| Action | Effect |
| :--- | :--- |
| **Right-click with item** | Places **1 item** onto the pedestal (when empty) |
| **Empty-hand right-click** | Takes the displayed item back into your hand |
| **Sneak (Shift) + Empty-hand right-click** | **Starts / pauses** rotation of the floating display (freezes smoothly at its current angle!) |
| **Break the pedestal** | Safely drops the stored item |

### ✨ Special Effect: Miniature Glowing Fluid & Chemical Cubes!
The Astral Pedestal automatically inspects containers in the following priority order:
1. **Filled Fluid Buckets & Tanks** (vanilla water/lava buckets, Molten Sakura buckets, Glacial Aether buckets, or any modded fluid tank):
   The pedestal **hides the bucket or tank** and renders the contained liquid's texture and tint as a **floating 0.45-block glowing miniature fluid cube**!
2. **Filled Mekanism Chemical Tanks** (when Mekanism is installed):
   Likewise **hides the chemical tank** and renders the stored gas or chemical as a **0.45-block glowing miniature chemical cube**!
3. **Empty Containers & Regular Items**:
   Float normally above the tray and obey your **Sneak + Empty-hand right-click** rotation toggle.

> 💡 **Redstone Tip**: A **Redstone Comparator** reading an Astral Pedestal outputs signal strength **`15`** when holding an item and **`0`** when empty — great for secret doors or display-case lighting!

<RecipeFor id="sakuramemorial:astral_pedestal" />

---

## 3-Block-Tall Ambient Monoliths

<Row>
<ItemImage id="sakuramemorial:sakura_monolith" scale="2" />
<ItemImage id="sakuramemorial:frost_monolith" scale="2" />
<ItemImage id="sakuramemorial:stardust_monolith" scale="2" />
</Row>

3-block-tall architectural pillars that fill the surrounding sky with drifting petals, snow, or stardust — **purely decorative and zero power cost**:

| Monolith | Material Style | Ambient Particle Effect |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_monolith" /> | Sakura Crystal Pillar | Gently falling **cherry blossom petals** |
| <ItemLink id="sakuramemorial:frost_monolith" /> | Glacial Prism Pillar | Drifting **snowflakes and ice crystals** |
| <ItemLink id="sakuramemorial:stardust_monolith" /> | Astral Pillar | Floating golden & sky-blue **stardust motes** |

### Placement & Usage Guide
1. **Leave 2 Blocks Clear Above**: Each monolith stands **3 blocks tall**. Make sure the two blocks above are clear before placing; breaking the bottom, middle, or top block drops the entire monolith intact.
2. **Redstone Activation (Bottom Block Only!)**:
   Monoliths are **OFF by default**. Powering the **lowest base block** with redstone lights up the apex core and starts emitting particles!
   - *Builder Trick*: Hide a **Redstone Torch** or **Lever** underneath the floor block directly below the monolith for invisible wireless-looking activation. (Signals sent to the middle or top segments are ignored.)
3. **Right-Click to Cycle Spread Radius**:
   **Right-click** any part of the monolith to cycle the particle radius through **`8 → 16 → 32` blocks**, shown right above your hotbar!

### Crafting Recipes
<RecipeFor id="sakuramemorial:sakura_monolith" />

<RecipeFor id="sakuramemorial:frost_monolith" />

<RecipeFor id="sakuramemorial:stardust_monolith" />
