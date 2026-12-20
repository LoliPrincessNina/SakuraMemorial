---
navigation:
  title: Upgrades & Modules
  icon: sakuramemorial:infinite_acceleration_card
  max_depth: 2
  position: 40
item_ids:
  - sakuramemorial:blank_sakura_card
  - sakuramemorial:blank_sakura_memorial_card
---
# Upgrades & Modules

Want your machines to do more and run faster? This chapter has everything you need!

## How Do Upgrade Slots Work?
Every machine has **5 upgrade slots** on the right side of its UI:

| Slot | What Fits |
| :--- | :--- |
| Top slot (slightly separated from the rest) | Only the <ItemLink id="sakuramemorial:ae_output_card" /> |
| Bottom 4 slots | Acceleration, Parallel, Energy, and Capacity cards (any mix) |

Each slot holds 1 card. **Shift + Left-Click** a card to drop it straight into the right slot.

## The Upgrade Series
| Series | Effect | Details |
| :--- | :--- | :--- |
| ⏩ **Acceleration Card** | Faster processing (uses more power per craft) | [Acceleration Cards](acceleration.md) |
| 🔀 **Parallel Card** | Processes multiple copies at once | [Parallel Cards](parallel.md) |
| 🔋 **Energy Card** | Bigger internal battery and faster charging | [Energy Cards](energy.md) |
| 📦 **Capacity Card** | Bigger item slots and larger fluid tanks | [Capacity Cards](capacity.md) |
| 📤 **AE Output Card** | Sends outputs straight into your ME Network | [AE Output Card](ae_output.md) |

## 8 Tiers
Each main series has 8 tiers: **Basic → Advanced → Elite → Ultimate → Absolute → Supreme → Cosmic → Infinite**.

## Stacking Rule (Important!)
You can stack multiple cards of the same series — their bonuses **add together**, but with a cap:
> **No matter how many lower-tier cards you stack, they can never beat a single card of the next tier.**

For example, 4 base Acceleration Cards (2× each) cap out at 4× — equal to 1 Advanced Acceleration Card. So **upgrading to the next tier** is always better than stacking lower ones.

## Machine Restrictions
| Machine | Allowed Upgrade Cards |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_galvanizer" /> | Only **Acceleration, Energy, and AE Output** cards |
| <ItemLink id="sakuramemorial:sakura_generator" /> | Acceleration / Parallel / Energy / Capacity (**no** AE Output Card) |
| All other machines | Everything works |

## Base Upgrade Ingredients
| Item | Recipe | Use |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:blank_sakura_card" /> | AE2 Basic Card + 4 Sakura Ingots | Makes the base Acceleration and Energy cards |
| <ItemLink id="sakuramemorial:blank_sakura_memorial_card" /> | AE2 Advanced Card + 4 Sakura Memorial Processors | Makes every other card |

**Tier-up formula**: surround 1 Blank Sakura Memorial Card with 8 cards of the previous tier → 1 card of the next tier.

<RecipeFor id="sakuramemorial:blank_sakura_card" />

<RecipeFor id="sakuramemorial:blank_sakura_memorial_card" />

## Modules & Molds
For the items that decide *what* a machine does, see [Modules & Molds](modules_and_molds.md).
