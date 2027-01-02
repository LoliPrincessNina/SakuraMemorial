---
navigation:
  title: 星空展示台與氛圍塔柱
  icon: sakuramemorial:astral_pedestal
  parent: sakuramemorial/materials/index.md
  position: 14
item_ids:
  - sakuramemorial:astral_pedestal
  - sakuramemorial:sakura_monolith
  - sakuramemorial:frost_monolith
  - sakuramemorial:stardust_monolith
---
# 星空展示台與氛圍塔柱

想讓自己的基地既精緻又有夢幻氛圍？這裡介紹兩類完全 **不消耗任何電量（AE / FE）** 的高顏值裝飾與展示設施！

---

## 星空展示台（Astral Pedestal）

<ItemImage id="sakuramemorial:astral_pedestal" scale="2" />

由輝光星宇底座與繁櫻幻憶琉璃托盤打造的精緻單格展示台，可以把你最珍貴的藏品漂浮展示在半空中。

### 怎麼操作？
| 操作 | 效果 |
| :--- | :--- |
| **手持物品右鍵** | 將手裡的 **1 個物品** 放到展示台上（僅在空置時可放入） |
| **空手右鍵** | 把展示台上的物品取回手中 |
| **潛行（Shift）+ 空手右鍵** | **開啟／暫停** 上方展示物的旋轉（暫停時會穩穩停在當前角度！） |
| **破壞展示台** | 裡面的物品會安全掉落，絕不吞物品 |

### ✨ 隱藏特效：微縮發光流體塊 & 化學品塊！
展示台可不只是放寶劍和寶石那麼簡單——它會按以下順序自動識別你放上去的容器：
1. **裝有液體的桶或儲罐**（如熔融繁櫻桶、霜華靈液桶、原版水桶／熔岩桶，或任意模組的流體罐）：
   展示台會 **隱藏桶或罐子本身**，直接提取裡面的液體顏色與紋理，在托盤上方懸浮展示一顆 **0.45 格大小的微縮發光流體方塊**！
2. **Mekanism 化學品儲罐**（有安裝通用機械 Mekanism 時）：
   如果放入裝有氣體／化學品的化學品罐，同樣會 **隱藏儲罐本體**，直接化作一顆對應化學品配色的 **0.45 格微縮發光方塊**！
3. **空桶、空罐或普通物品**：
   照常懸浮展示物品本身，同樣可以用 **潛行 + 空手右鍵** 自由開關旋轉。

> 💡 **紅石小提示**：在星空展示台旁邊放一個 **紅石比較器**，放有物品時會輸出滿格訊號 **`15`**，空置時輸出 **`0`**，非常適合做密室機關或展示櫃聯動燈！

<RecipeFor id="sakuramemorial:astral_pedestal" />

---

## 三格高氛圍塔柱（Monolith）

<Row>
<ItemImage id="sakuramemorial:sakura_monolith" scale="2" />
<ItemImage id="sakuramemorial:frost_monolith" scale="2" />
<ItemImage id="sakuramemorial:stardust_monolith" scale="2" />
</Row>

能夠讓整片基地飄滿花瓣、雪花或星塵的 **3 格高** 景觀柱！**純裝飾、零耗電**，一共有 3 款：

| 塔柱 | 外觀材質 | 飄散的粒子特效 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_monolith" /> | 繁櫻水晶柱風格 | 漫天飄落的粉嫩 **櫻花花瓣** |
| <ItemLink id="sakuramemorial:frost_monolith" /> | 霜華靈髓柱風格 | 輕柔飄落的 **雪花與冰晶微粒** |
| <ItemLink id="sakuramemorial:stardust_monolith" /> | 星宇柱風格 | 緩緩升騰飄浮的金色與星藍 **星塵光點** |

### 放置與使用指南（萌新必看！）
1. **上方留空 2 格**：塔柱足足有 **3 格高**，放置前請確認頭頂上方兩格沒有方塊擋住；拆掉上、中、下任意一格都會整根完整掉落。
2. **紅石點亮（僅最底部接收訊號！）**：
   塔柱剛放下時 **預設關閉**（不冒粒子）。只要給 **最底部的那一格底座** 通上紅石訊號，頂端的能量核心就會亮起並開始漫天飄散粒子！
   - *建築師秘訣*：在塔柱正下方的地板底下藏一根 **紅石火把** 或 **控制桿**，地面上看不到任何紅石線，就能讓塔柱一直優雅運轉！（注意：把紅石訊號接到第 2、3 格是不會觸發的喔。）
3. **右鍵切換飄散範圍**：
   直接 **右鍵點擊塔柱**，就能在 **`8 格 → 16 格 → 32 格`** 三檔擴散半徑之間循環切換，快捷欄上方會即時提示當前的粒子範圍。小庭院用 8 格，大廣場開 32 格！

### 合成配方
<RecipeFor id="sakuramemorial:sakura_monolith" />

<RecipeFor id="sakuramemorial:frost_monolith" />

<RecipeFor id="sakuramemorial:stardust_monolith" />
