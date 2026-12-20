---
navigation:
  title: Special Materials (AE Keys)
  icon: sakuramemorial:creative_sakura_memorial_cell
  parent: sakuramemorial/materials/index.md
  position: 8
---
# Special Materials (AE Keys)

"Special materials" aren't items or fluids — they're **digital resources stored directly inside your ME Network** (AE2 calls them "AE keys").
They can only be stored inside [Sakura Memorial Storage Cells](../tools/storage_cells.md).

## Unit of Measurement
Much like fluids: **1,000 units = 1 U**.

## All 9 Special Materials
| Name | Source / Ratio | Usage |
| :--- | :--- | :--- |
| **Sakura Memorial** | Creative Cell (survival acquisition planned) | Sakura Dreamweaver default recipes (Sakura Memorial Alloy / Block) |
| **Genesis Quintessence** | Ars Nouveau **Source** (**1 Source = 1 Genesis Quintessence**) | Ars Nouveau Imbuement Chamber & Enchanting Apparatus modules in [Sakura Dreamweaver](../machines/sakura_dreamweaver.md) |
| **Radiant Gleam** | Forbidden & Arcanus **Aureal** (**1 Aureal = 1 Radiant Gleam**) | Hephaestus Forge (Tier 1–5) modules in [Sakura Dreamweaver](../machines/sakura_dreamweaver.md) |
| **Abyssal Dread** | Forbidden & Arcanus **Souls** (**1 Soul = 10 Abyssal Dread**) | Hephaestus Forge (Tier 1–5) modules in [Sakura Dreamweaver](../machines/sakura_dreamweaver.md) |
| **Chrono Echo** | Forbidden & Arcanus **Experience** (**1 Experience = 1 Chrono Echo**) | Hephaestus Forge (Tier 1–5) modules in [Sakura Dreamweaver](../machines/sakura_dreamweaver.md) |
| **Vitality Prima** | Forbidden & Arcanus **Blood** (**1 Blood = 1 Vitality Prima**) | Hephaestus Forge (Tier 1–5) modules in [Sakura Dreamweaver](../machines/sakura_dreamweaver.md) |
| **Ethereal Haze** | Planned | Planned |
| **Weeping Rime** | Planned | Planned |
| **Blight Ichor** | Planned | Planned |

## How to Obtain
### Forbidden & Arcanus (Dreamweaver Conversion)
Insert a **Blank Module** into a [Sakura Dreamweaver](../machines/sakura_dreamweaver.md) and feed any Hephaestus Forge essence item or essence storage container (such as Arcane Crystal Dust, Souls, Experience Bottles, or Blood Test Tubes) to convert it directly into the corresponding AE key (empty containers like Test Tubes / Utrem Jars are returned).

### Ars Nouveau Source → Genesis Quintessence
- **Without Ars Énergistique (`arseng`)**: Attach an **AE2 Import Bus** directly to a **Source Jar** (or any compatible Source block entity) to extract Source straight into your ME Network as **Genesis Quintessence** at a **1:1** ratio (respects filters, Inverter Cards, and Acceleration Cards).
- **With Ars Énergistique (`arseng`) installed**: Direct Import Bus extraction is automatically disabled to avoid conflicts. Let Ars Énergistique import Source into your ME Network as its native `SourceKey`, then convert `SourceKey` **1:1** into **Genesis Quintessence** inside a [Sakura Dreamweaver](../machines/sakura_dreamweaver.md) with a **Blank Module**.

### Other Planned Materials
**Sakura Memorial**, **Ethereal Haze**, **Weeping Rime**, and **Blight Ichor** do not yet have survival acquisition methods and can currently be obtained via the [Creative Sakura Memorial Cell](../tools/creative_cell.md).

## Default Dreamweaver Uses
When a [Sakura Dreamweaver](../machines/sakura_dreamweaver.md) has a **Blank Module** inside:
- 1 Sakura Ingot + 1,000 Sakura Memorial → 1 Sakura Memorial Alloy
- 1 Sakura Block + 8,000 Sakura Memorial → 1 Sakura Memorial Block
