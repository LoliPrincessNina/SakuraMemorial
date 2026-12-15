---
navigation:
  title: Fluid & Chemical Tank Interaction
  icon: minecraft:water_bucket
  parent: sakuramemorial/index.md
  position: 35
---
# Fluid & Chemical Tank Interaction

All Sakura Memorial machines with Fluid or Mekanism Chemical tanks support **direct GUI cursor interaction** — simply pick up a container item on your cursor and click directly on the tank bar inside the machine GUI.

## Supported Container Items
- **Buckets**: Empty Buckets (`minecraft:bucket`) and any Fluid Buckets.
- **Bottles**: Glass Bottles (`minecraft:glass_bottle`), Water Bottles, and modded bottle-fillable potion fluids.
- **Fluid Containers**: Any NeoForge `IFluidHandlerItem` container (Portable Tanks, Fluid Cells, Drums, etc.).
- **Chemical Containers** *(requires `mekanism`)*: Any Mekanism `IChemicalHandler` container (Chemical Tanks, etc.).

## Click Controls

| Action | Target Tank | Behavior |
| :--- | :--- | :--- |
| **Left-Click** | Input Tank | Inserts up to **1,000 mB** (or 1 bucket / 1–4 water bottles) from the held container into the tank. |
| **Shift + Left-Click** | Input Tank | Transfers **as much fluid/chemical as possible** from the held container(s) into the tank in one click. |
| **Right-Click** | Input or Output Tank | Extracts up to **1,000 mB** (or 1 bucket / 1 bottle) from the tank into the held container. |
| **Shift + Right-Click** | Input or Output Tank | Extracts **as much fluid/chemical as possible** from the tank into the held container(s) in one click. |

## Tank Rules
- **Output Tanks Are Extract-Only**: Clicking an output fluid or chemical tank with **Left-Click** is strictly rejected; only **Right-Click** (extract) is allowed.
- **Machine Filters Respected**: Machine-specific rules still apply when inserting (e.g., Sakura Mixer only accepts Water, Sakura Generator only accepts fluid fuels, and Sakura Phasor prevents inserting the same fluid/chemical into both input tanks).
- **Clear Tank Button**: The small cross (`×`) icon button underneath each tank empties that tank immediately.
