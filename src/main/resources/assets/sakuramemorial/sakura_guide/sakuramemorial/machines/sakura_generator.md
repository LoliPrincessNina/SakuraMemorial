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
| Fuel Tank | 1 tank (liquid fuels) |
| Function Slot | None |
| Power Output | Feeds your ME Network, charges items in the battery slot, and outputs FE from any side |

## Power Generation Rules
- **Base Generation**: always **100 AE/t** (no fuel needed).
- **Fuel Bonus**: while each fuel unit burns, it adds **+20 AE/t**.
  - Example: 1 Coal (burns for 1,600 ticks) = 32,000 bonus AE.
  - Liquid fuels are counted in **100 mB units**. Lava gives 20 burn ticks per mB, so 1 bucket of Lava = 400,000 AE!
- When the **internal battery is full**, the generator pauses automatically (including base generation) so no fuel is wasted.

## Supported Fuels
- **Solid**: anything you can burn in a Furnace. ⚠️ **Buckets and items that leave a container behind cannot go in the fuel slots**—pour liquid fuels into the fuel tank instead.
- **Liquid**: Lava, fluids with a fuel bucket, fluids tagged `#c:fuels` / `#c:liquid_fuels`, plus fuels from Ender IO (Hootch, Fire Water, Rocket Fuel, etc.), Actually Additions (Canola Oil series), and more.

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
