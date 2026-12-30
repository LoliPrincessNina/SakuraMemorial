---
navigation:
  title: Sakura Memorial Drive
  icon: sakuramemorial:sakura_memorial_drive
  parent: sakuramemorial/machines/index.md
  position: 22
item_ids:
  - sakuramemorial:sakura_memorial_drive
---
# Sakura Memorial Drive

<ItemImage id="sakuramemorial:sakura_memorial_drive" scale="3" />

An ME Drive that **holds 40 storage cells at once** (a standard AE2 Drive only holds 10).

## At a Glance
| Feature | Details |
| :--- | :--- |
| Cell Slots | 40 slots (supports all AE2 and addon storage cells) |
| Channels | **Uses 1 channel** |
| Idle Drain | 2 AE/t + each cell's idle drain |
| Upgrades / Side IO | None |

## Priority Settings
Click the **four-square button** on the left side of the GUI to open the priority panel:
- Top row: **+1 / +10 / +100 / +1000**
- Middle: type a number directly (negatives allowed) and press Enter to apply
- Bottom row: **-1 / -10 / -100 / -1000**

The higher the priority, the sooner your ME Network stores incoming items in this drive.

## Notes
- ⚠️ **Breaking the drive drops the storage cells inside** (unlike processing machines).
- Pipes and hoppers can insert or extract cells from any side.
- The block lights up when online, and the top-right of the GUI shows "inserted count / 40".

## Crafting
<RecipeFor id="sakuramemorial:sakura_memorial_drive" />
