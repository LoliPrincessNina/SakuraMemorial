---
navigation:
  title: 繁櫻共鳴儀
  icon: sakuramemorial:sakura_harmonizer
  parent: sakuramemorial/machines/index.md
  position: 8
item_ids:
  - sakuramemorial:sakura_harmonizer
---
# 繁櫻共鳴儀

<ItemImage id="sakuramemorial:sakura_harmonizer" scale="3" />

裝了很多模組後，你可能會有 5 種不同的「銅錠」……繁櫻共鳴儀可以把它們 **統一成你喜歡的那一種**（俗稱「礦物詞典轉換」）。

## 一眼看懂
| 項目 | 內容 |
| :--- | :--- |
| 輸入／輸出 | 16 格 ／ 16 格 |
| 功能槽 | 無 |
| 耗能 | 每個物品 100 AE、20 tick |
| 自動平均分配 | ✅ 支援 |

## 怎麼用？
1. 打開左側的 **白名單**，放入你想要的「目標物品」（例如 Mekanism 的銅錠）。
2. 把其他模組的同種物品放進輸入格。
3. 機器會把它們 **1 換 1** 變成白名單中的目標物品。

## 判斷規則
兩個物品必須擁有 **相同的「材料標籤」** 才會轉換，例如 `#c:ingots/copper`、`#c:dusts/iron`、`#c:raw_materials/tin`、`#c:plates/steel`。

- 支援的類別：錠、粒、粉（含小撮／細粉／髒粉）、礦石、粗礦、粗礦塊、儲存方塊、寶石、板、齒輪、棒、線、片、水晶、碎片、礦簇、碾碎礦、顆粒、螺栓、螺絲、環、彈簧等。
- 為了防止作弊，像 `#c:ingots`（所有錠）這種 **太廣泛的標籤不算數**。
- **受損** 或 **有附魔** 的物品不會被轉換。
- 已經是目標物品的東西會被跳過。

## 合成
<RecipeFor id="sakuramemorial:sakura_harmonizer" />
