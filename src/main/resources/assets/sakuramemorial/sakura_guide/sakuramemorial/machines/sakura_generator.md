---
navigation:
  title: Sakura Generator
  icon: sakuramemorial:sakura_generator
  parent: sakuramemorial/machines/index.md
  position: 1
item_ids:
  - sakuramemorial:sakura_generator
---
# Sakura Generator

<ItemImage id="sakuramemorial:sakura_generator" scale="3" />

A fuel-burning power generator. **Even with no fuel at all, it steadily produces 100 AE/t!**

## At a Glance
| Feature | Details |
| :--- | :--- |
| Fuel Slots | 32 slots (any burnable solid fuel) |
| Coolant Tank | 1 tank (between the Energy Bar and Fuel Tank — boosts efficiency!) |
| Fuel Tank | 1 tank (liquid fuels) |
| Chemical Fuel Tank | 1 tank (to the right of the liquid tanks; supports Mekanism chemical pipes/containers, disabled safely if Mekanism is absent) |
| Function Slot | None |
| Power Output | Feeds your ME Network, charges items in the battery slot, and outputs FE from any side |

## Power Generation Rules
- **Base Generation**: always **100 AE/t** (no fuel needed).
- **Fuel Bonus**: while each fuel unit burns, it adds **+20 AE/t**.
  - Example: 1 Coal (burns for 1,600 ticks) = 32,000 bonus AE.
  - Liquid fuels are counted in **100 mB units**. Lava gives 20 burn ticks per mB, so 1 bucket of Lava = 400,000 AE!
  - Chemical fuels are counted in **10 mB units** (or the remaining amount if under 10 mB), and fully benefit from Parallel Cards and Coolant multipliers.
- When the **internal battery is full**, the generator pauses automatically (including base generation) so no fuel or coolant is wasted.

## Coolant Efficiency Boost
Pour coolant into the **Coolant Tank** (located to the right of the Energy Bar and left of the Fuel Tank) to multiply the generator's total working efficiency (both passive output and fuel output):

| Coolant | Efficiency Multiplier |
| :--- | :--- |
| Water | **1.5×** |
| [Liquid Powder Snow](../materials/coins_and_fluids.md) (<ItemLink id="sakuramemorial:powder_snow_bucket" />) | **4×** |
| [Glacial Aether](../materials/glacial_prism.md) (<ItemLink id="sakuramemorial:glacial_aether_bucket" />) | **16×** |

> 💡 You can view the full list of supported fuels and coolants directly in **JEI**.

## Supported Fuels
- **Bio Fuels (High Priority)**: items tagged `#c:fuels/bio` (such as Mekanism Bio-Fuel) are checked **before standard furnace fuels**, matching Mekanism Generators' Bio-Generator output (14,000 AE = 700 burn ticks per item) so they are never wasted at low furnace fuel rates.
- **Solid**: anything you can burn in a Furnace. ⚠️ **Buckets and items that leave a container behind cannot go in the fuel slots**—pour liquid fuels into the fuel tank instead.
- **Liquid**: Lava, fluids with a fuel bucket, fluids tagged `#c:fuels` / `#c:liquid_fuels`, plus fuels from Ender IO (Hootch, Fire Water, Rocket Fuel, etc.), Actually Additions (Canola Oil series), and more.
- **Chemicals (requires Mekanism)**: supports Mekanism Generators' Gas-Burning Generator chemical fuels (such as **Ethene / Ethylene** and **Hydrogen**, dynamically reading Mekanism's chemical fuel data map) via the **Chemical Fuel Tank** to the right of the liquid tanks, with pipe/capability input, Parallel Card scaling, and Coolant efficiency multipliers.

## Upgrade Effects
| Card | Effect |
| :--- | :--- |
| Acceleration Card | Burns fuel faster for more AE/t (total energy per fuel **stays the same**) |
| Parallel Card | Burns more fuel units at once (up to 65,536 units) |
| Energy Card | Larger internal battery and faster output rate |
| Capacity Card | Higher fuel slot stack limit and larger fuel tank capacity |
| AE Output Card | ❌ Not supported |

Redstone mode also controls whether it runs (including base generation). The GUI shows current output, such as "100 + 400 AE/t".

## Crafting
<RecipeFor id="sakuramemorial:sakura_generator" />
