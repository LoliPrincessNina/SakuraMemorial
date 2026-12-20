---
navigation:
  title: Energy Cards
  icon: sakuramemorial:basic_energy_card
  parent: sakuramemorial/upgrades/index.md
  position: 3
item_ids:
  - sakuramemorial:basic_energy_card
  - sakuramemorial:advanced_energy_card
  - sakuramemorial:elite_energy_card
  - sakuramemorial:ultimate_energy_card
  - sakuramemorial:absolute_energy_card
  - sakuramemorial:supreme_energy_card
  - sakuramemorial:cosmic_energy_card
  - sakuramemorial:infinite_energy_card
---
# Energy Cards

Expands a machine's **internal battery capacity** and boosts how fast it charges and discharges each tick.

| Card | Internal Capacity | Max Transfer per Tick |
| :--- | :--- | :--- |
| (No card) | 32,000 AE | 25% of capacity (8,000 AE/t) |
| <ItemLink id="sakuramemorial:basic_energy_card" /> | 256K AE | 25% of capacity |
| <ItemLink id="sakuramemorial:advanced_energy_card" /> | 2.05M AE | 25% of capacity |
| <ItemLink id="sakuramemorial:elite_energy_card" /> | 16.4M AE | 25% of capacity |
| <ItemLink id="sakuramemorial:ultimate_energy_card" /> | 131M AE | 25% of capacity |
| <ItemLink id="sakuramemorial:absolute_energy_card" /> | 1.05G AE | **50% of capacity** |
| <ItemLink id="sakuramemorial:supreme_energy_card" /> | 8.39G AE | 50% of capacity |
| <ItemLink id="sakuramemorial:cosmic_energy_card" /> | 67.1G AE | 50% of capacity |
| <ItemLink id="sakuramemorial:infinite_energy_card" /> | 537G AE | **100% of capacity** |

## Do I Need Energy Cards?
- **Offsetting Acceleration Penalty**: each installed Energy Card **cancels out the energy penalty of 1 [Acceleration Card](acceleration.md) of the exact same tier**, letting you enjoy full overclocked speed without the extra per-craft energy cost!
- **Connected to a powered ME Network**: the machine pulls power straight from the network when low, so Energy Cards also act as a buffer.
- **Powered only by FE or batteries**: Energy Cards let the machine hold more power and charge much faster — very helpful!
- **Sakura Generator**: Energy Cards raise both its storage buffer and its max output rate.

> 💡 Even if a recipe costs more energy than the machine's internal capacity, the machine temporarily expands its buffer to fit it, so it won't get stuck.

> ⚠️ When removing an Energy Card shrinks capacity, extra energy goes back into your ME Network first — anything that doesn't fit is lost.

## Draconic Evolution Bonus
When a [Sakura Fabricator](../machines/sakura_fabricator.md) has a **Draconic Evolution Fusion module** and at least 1 **Infinite Energy Card**, its internal capacity skyrockets based on the module tier:
Basic **2G** → Wyvern **200G** → Draconic **20T** → Chaotic **2E** AE!

## Crafting
- Base tier: <ItemLink id="sakuramemorial:blank_sakura_card" /> + AE2 **Energy Card** (shapeless).
- Advanced and above: surround 1 <ItemLink id="sakuramemorial:blank_sakura_memorial_card" /> with 8 cards of the previous tier.

<RecipeFor id="sakuramemorial:basic_energy_card" />
