---
navigation:
  title: 功能槽與 recipeGroup
  icon: sakuramemorial:blank_module
  parent: sakuramemorial/kubejs/index.md
  position: 3
---
# 功能槽與 recipeGroup

`.recipeGroup()` 決定「**玩家必須在功能槽放什麼，這個配方才會被執行**」。這是最重要、也最容易寫錯的地方，請仔細閱讀！

## recipeGroup 可以填四種東西
| 填入 | 功能槽要放 | 例子 |
| :--- | :--- | :--- |
| ① **省略** 或 `sakuramemorial:blank_module` | 空白模塊 | 不寫 `.recipeGroup()` |
| ② **配方組 ID** | 寫著這個配方組的「已填充模塊」 | `'minecraft:smelting'`、 `'sakuramemorial:dyeing'` |
| ③ **流體 ID** | **任何** 裝著這種流體的容器（水桶、儲罐……） | `'minecraft:water'` |
| ④ **物品 ID** | 那個物品本身 | `'ae2:silicon_press'`（壓印模板） |

（安裝 Mekanism 時，也可以填 **化學品 ID**，功能槽放裝著該化學品的儲罐。）

## ⚠️ 黃金守則：配方組必須「屬於」那台機器
每個內建配方組都 **只屬於特定機器**。例如 `minecraft:smelting` 只屬於 **繁櫻鍛冶儀**。

```js
// ❌ 錯誤：熔爐模塊放不進繁櫻迴流儀，這個配方永遠不會執行！
event.recipes.sakuramemorial.sakura_refluentor(['minecraft:glass'], ['minecraft:sand'])
  .recipeGroup('minecraft:smelting')
// ✅ 正確：熔爐模塊屬於繁櫻鍛冶儀
event.recipes.sakuramemorial.sakura_calciner(['minecraft:glass'], ['minecraft:sand'])
  .recipeGroup('minecraft:smelting')
```

怎麼知道某個配方組屬於哪台機器？
- 查看本指南各機器頁面的「可用模塊」表格；
- 遊戲中把滑鼠移到模塊上，提示會顯示它屬於哪台機器、配方組 ID 是什麼（綠色文字）。

另外，需要其他模組的配方組（例如 `mekanism:crushing`）在該模組 **沒安裝** 時，模塊放不進機器。

## 自訂配方組（自己取名字！）
如果你填了一個 **模組沒有內建的 ID**（例如 `'kubejs:super_smelting'`），本模組會自動把它登記成「這台機器專屬的新配方組」。玩家只要拿到寫著這個配方組的模塊，就能放進那台機器使用。

詳細做法請看 [自訂模塊](custom_modules.md)。

## 常用配方組速查
| 機器 | 常用配方組 |
| :--- | :--- |
| 繁櫻鍛冶儀 | `minecraft:smelting`、 `minecraft:blasting`、 `minecraft:smoking`、 `minecraft:campfire_cooking` |
| 繁櫻迴流儀 | `sakuramemorial:dyeing`、 `sakuramemorial:enlightening`、 `ae2:charger` |
| 繁櫻解絡儀 | `ae2:crushing`、 `sakuramemorial:decomposition` |
| 繁櫻嬗變儀 | `sakuramemorial:melting`、 `sakuramemorial:solidification`、 `sakuramemorial:ingot_mold` 等模具 |
| 繁櫻模造儀 | `sakuramemorial:plate_mold`、 `sakuramemorial:gear_mold`、 `sakuramemorial:coin_mold` 等模具，或壓印模板物品 ID |
| 繁櫻匯鑄儀 | `ae2:processor`、 `enderio:alloying_2x`、 `enderio:alloying_3x` |
| 繁櫻培育儀 | `sakuramemorial:crystal`、 `sakuramemorial:planting` |
| 繁櫻坍縮儀 | `ae2:matter_ball`、 `ae2:singularity` |
| 繁櫻織夢儀 | `create:mixing`、 `create:mixing_heated`、 `create:compacting` … |
| 繁櫻構築儀 | `draconicevolution:fusion_basic` … `extendedcrafting:basic_table` … |

完整列表請參考 [機器圖鑑](../machines/index.md) 中各機器頁面。

## 沒有功能槽的機器
繁櫻匠作站、真空站、灌裝站、混合儀、汐影儀、共鳴儀 **沒有功能槽**，寫了 `.recipeGroup()` 也會被忽略。
