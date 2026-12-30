---
navigation:
  title: Dreamwand
  icon: sakuramemorial:dreamwand
  parent: sakuramemorial/multiblocks/index.md
  position: 1
item_ids:
  - sakuramemorial:dreamwand
---
# Dreamwand

<Row gap="6">
  <ItemImage id="sakuramemorial:dreamwand" scale="2" />
  <ItemImage id="sakuramemorial:miracle_matter" scale="2" />
  <ItemImage id="sakuramemorial:sakura_memorial_alloy" scale="2" />
</Row>

The **<ItemLink id="sakuramemorial:dreamwand" />** requires no energy and helps you preview, build, and safely dismantle all five large multiblocks. Craft it diagonally with **1× <ItemLink id="sakuramemorial:miracle_matter" />** (top-left) and **2× <ItemLink id="sakuramemorial:sakura_memorial_alloy" />** (center and bottom-right).

---

## Core Features

### 1. Settings Menu
- **Sneak + Right-Click** air or a normal block to open the settings menu, switch between **Build** and **Dismantle** mode, pick a blueprint, adjust **animation mode & speed**, or clear your preview.

### 2. Build & Dismantle Animations
- The Dreamwand offers four animation modes (cycle via the button; applied to **both building and dismantling**):
  - **Sakura Mirage** (Default): Dual pink-and-cyan octagonal magic circles sweep upward while building (or downward while dismantling), with a guide beam, blossom particles, and a golden shockwave on completion.
  - **Minimal Shimmer**: Clean glowing pop-in/out outlines with gentle cherry blossom particles.
  - **Starpath Weave**: Curved starlight trails fly from the controller to each block as it forms (or fly back to the controller as it dissolves).
  - **Instant Build**: Skips animation and builds or dismantles at high speed.
- Customize the animation duration with the slider or input box (**20–1200 ticks**, i.e. **1–60 seconds**, default **160 ticks / 8.0 s**).

### 3. ME Network Binding
- **Sneak + Right-Click** an **ME Wireless Access Point** (or place the Dreamwand into the Wireless Access Point's linking slot) to link your ME network.
- During building, items are pulled from your inventory first and then from ME storage. During dismantling, recovered blocks and unit contents go into your **linked ME storage first**, overflowing into your inventory if ME storage is full.

### 4. Build Mode
- **Right-Click** an already-placed controller/core to automatically select its matching blueprint and align the preview directly to its position and facing; clicking the ground locks the currently selected blueprint one block above it.
- Any block obstructing the frame or reserved hollow space flashes with a **red outline** so you can clear it before building.
- **Sneak + Right-Click** the controller/core to start auto-building from the bottom layer upward, automatically using the highest-tier matching units available (and Blank Units where needed).

### 5. Safe Dismantle Mode
- In **Dismantle** mode, **Sneak + Right-Click** the matching controller/core to remove the structure from top to bottom. The **controller/core itself is preserved** so you can break it manually with a wrench afterward.
- **Survival protection**: checks linked ME storage and inventory space before breaking each block, safely recovers items inside dismantled units (such as patterns, modules, catalysts, and singularities), and pauses with the core intact if space runs out.
- **Creative mode**: clears structure blocks cleanly without dropping items (preserving the controller/core).

### 6. Unit Slot Highlight & Quick Replace
- Once a multiblock is built, simply hold any matching **functional unit** in your main hand or offhand—every **available slot** where it can be placed will light up with a golden highlight so you can spot valid positions at a glance (important central slots even glow subtly through walls so they are easy to spot).
- Slots that already have a functional unit installed will not light up, helping you avoid accidentally replacing them.
- **Right-Click** a highlighted placeholder block (such as a Blank Unit, Casing, Border Block, or Sea Lantern) to swap your held unit directly into place—the replaced block is automatically returned to your inventory, with no need to break it first!

---

## Quick Controls

| Action | Effect |
| :--- | :--- |
| **Sneak + Right-Click** (Wireless Access Point) | Bind ME Network |
| **Sneak + Right-Click** (Air / Normal Block) | Open settings menu (mode, blueprint, clear preview) |
| **Sneak + Right-Click** (Controller) | Auto-build in Build mode; safely dismantle in Dismantle mode |
| **Right-Click** (No preview locked, Build mode) | Align to a clicked controller, or lock one block above ground |
| **Right-Click** (Preview locked) | Clear the preview |
| **Right-Click with Functional Unit** (Highlighted Slot) | Swap the held unit directly into place and return the old block |
