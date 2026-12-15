---
navigation:
  title: Machine IO & Button Guide
  icon: minecraft:hopper
  parent: sakuramemorial/index.md
  position: 34
---
# Machine IO & Button Guide

Every Sakura Memorial processing machine features a unified **AE2-style Left Side Wing** and collapsible **6-Side IO Configuration Panel** for full automation control.

## Left Side Wing Buttons
- **Help (`?`) Button (Top)**: Opens this machine's dedicated GuideME page directly.
- **IO Config (6-Face Grid) Button (Bottom)**: Toggles the collapsible **Side IO Configuration Panel**. Two small colored dots at the bottom of the button show whether **Auto Input** (Blue) and **Auto Output** (Orange) are currently active.

## Side IO Configuration Panel

### Top Row — Auto Input & Auto Output
- **Auto Input (Downward Arrow + Blue Tray)**: Automatically pulls items, fluids, and Mekanism chemicals from adjacent inventories/tanks on any face set to **Input** or **Input & Output**.
- **Auto Output (Upward Arrow + Orange Tray)**: Automatically pushes completed items, fluids, and Mekanism chemicals to adjacent inventories/tanks on any face set to **Output** or **Input & Output**.

### Center 3×3 Grid — 6-Side Mode & Reset
Each slot represents a face relative to the machine's front (`T` Top, `D` Bottom, `F` Front, `B` Back, `L` Left, `R` Right) and displays the icon of the adjacent block in the world. **Left-Click** or **Right-Click** any face to cycle its IO mode:

| Border Color | Mode | Behavior |
| :--- | :--- | :--- |
| **Blue** | Input | Allows inserting items, fluids, and chemicals from this face. |
| **Orange** | Output | Allows extracting outputs from this face. |
| **Purple** | Input & Output | Allows both insertion and extraction on this face. |
| **Gray** | Disabled | Blocks all external item, fluid, and chemical access on this face (default). |

- **Reset Button (`↺` Circular Arrow, Bottom-Right)**: Resets all 6 faces back to default and turns off Auto Input / Auto Output.

## Top-Right AE Output Card Buttons
When an <ItemLink id="sakuramemorial:ae_output_card" /> is installed in the top upgrade slot, three pastel-blue icon buttons appear in the top-right corner of the GUI:
- **Export Priority Toggle (Leftmost — Two Distinct Icons)**:
  - **Diamond Hub Icon (`◇`) — ME Network First (Default)**: Completed outputs go straight into the connected ME network first; only overflow remains in the machine's output slots/tanks.
  - **Box + Arrow Icon (`□→`) — Machine Side IO First**: Completed outputs enter the machine's output slots/tanks first so Auto Output or external pipes can extract them; only overflow goes into the ME network.
- **Blue Tray + Upward Arrow**: Immediately exports all items, fluids, and chemicals in the **Input** slots/tanks into the connected ME network.
- **Orange Tray + Upward Arrow**: Immediately exports all items, fluids, and chemicals in the **Output** slots/tanks into the connected ME network.

## Energy Bar & Battery Slot (Left Column)
- **Energy Bar**: Displays the machine's internal AE energy buffer and live ME network online/offline status on hover. Machines pull power automatically from a connected ME network or external FE cables (`2 FE = 1 AE`).
- **Battery Slot (Lime Lightning Icon, Below Energy Bar)**: Present on all Sakura Memorial machines.
  - On **energy-consuming machines**: Accepts any item that can discharge **AE** (`IAEItemPowerStorage`, including all 4 tiers of Sakura Memorial Energy Cells and AE2 portable batteries) or **FE** (NeoForge `IEnergyStorage`, converted at `2 FE = 1 AE`), continuously drawing power into the machine's internal energy buffer even when standalone.
  - On the <ItemLink id="sakuramemorial:sakura_generator" />: Works in reverse—accepts any chargeable **AE** or **FE** item/battery and continuously **charges** it from the generator's internal energy buffer (`1 AE = 2 FE`). When an <ItemLink id="sakuramemorial:ae_output_card" /> is installed, the **Export Priority Toggle** controls power routing: **ME Network First (`◇`)** exports energy to the ME network first and charges the green slot with the remainder; **Machine Side IO First (`□→`)** charges the green slot item first and exports overflow to the ME network.
  - On the <ItemLink id="sakuramemorial:omni_galvanizer" />, the player's **Offhand Slot** sits above the energy bar while the lime **Battery Discharge Slot** sits below it, keeping charging and discharging cleanly separated.
