---
navigation:
  title: 特殊材料（AE 鍵）
  icon: sakuramemorial:creative_sakura_memorial_cell
  parent: sakuramemorial/materials/index.md
  position: 10
---
# 特殊材料（AE 鍵）與溟瀚／創世體系指南

「特殊材料」不是物品，也不是流體，而是直接存在於 **ME 網路裡的數位資源**（AE2 稱為「AE 鍵」）。
它們只能存放在 [繁櫻幻憶存儲元件](../tools/storage_cells.md) 中。

## 計量單位
和流體很像：**1,000 單位 = 1 U**。

## 全部 12 種特殊材料總覽
| 名稱 | 主要生存獲取方式 | 核心用途 |
| :--- | :--- | :--- |
| **繁櫻幻憶** | [繁櫻幻夢仙境](../multiblocks/sakura_wonderland.md) 運作副產物（每完成 `64` 次合成自動注入 `1,000`） | 繁櫻織夢儀預設配方、奇蹟聖冕與創世靈萃 |
| **天霆電弧** | [星界聚能塔](../multiblocks/astral_convergence_spire.md) 運作副產物（每累計發電 `16M AE` 自動注入 `1,000`） | `ae2lt` HV/EHV 閃電、奇蹟聖冕、閃電坍縮矩陣單元與創世靈萃 |
| **星河殘夢** | [織夢星盤](../multiblocks/somnium_planisphere.md) 運作副產物（每發配 `64` 組樣板自動注入 `1,000`） | 奇蹟聖冕、倍增單元與創世靈萃 |
| **眾生願力** | [永凍聖殿](../multiblocks/permafrost_pantheon.md) 運作副產物（每完成 `32` 次加工自動注入 `1,000`） | 奇蹟聖冕、倍增單元與創世靈萃 |
| **歲月殘響** | **常駐**織夢儀轉化經驗瓶（`1 → 10`）、ME 破壞面板液態經驗或 F&A 經驗（`1:1`） | 經驗類與赫菲斯托斯鍛爐模塊、創世靈萃 |
| **縹緲薄靄** | ME 破壞面板（高山群系對空氣，`128 < Y < 世界頂層 - 1`） | [永凍聖殿](../multiblocks/permafrost_pantheon.md)（<ItemLink id="sakuramemorial:fathomless_sigil" />、創世靈萃） |
| **泣霜結晶** | ME 破壞面板（寒冷群系 消耗冷卻液／冰雪／霜華靈髓塊） | 永凍聖殿（創世靈萃、**[繁櫻幻夢仙境](../multiblocks/sakura_wonderland.md) 溟瀚階單元每件 `2.048M`**）與仙境泣雪催化（`100`/次） |
| **冥淵夢魘** | ME 破壞面板（深暗之域／靈魂沙谷對空氣）或 F&A 靈魂（`1:10`） | 赫菲斯托斯鍛爐模塊、溟瀚銘印、創世靈萃 |
| **生機原質** | ME 破壞面板（繁花森林消耗花朵／樹苗／樹葉，**不含原木**）或 F&A 鮮血（`1:1`） | 赫菲斯托斯鍛爐模塊、創世靈萃 |
| **腐蝕瘴髓** | ME 破壞面板（沼澤群系 對空氣，`海平面 < Y < 世界頂層 - 1`） | 永凍聖殿（<ItemLink id="sakuramemorial:fathomless_sigil" />、創世靈萃） |
| **聖輝流光** | ME 破壞面板（任意群系消耗**非本模組**發光方塊）或 F&A 輝光（`1:1`） | 赫菲斯托斯鍛爐模塊、創世靈萃 |
| **創世靈萃** | 新生魔藝魔源（`1:1` 直抽／轉化）或 **永凍聖殿批量合成（`×1,024,000`）** | 新生魔藝模塊與 **<ItemLink id="sakuramemorial:genesis_codex" />** 終局合成 |

---

## ME 破壞面板採集全規則

### 1. 對空氣採集（每 10 秒一次）
將連網的 **ME 破壞面板** 面向目標群系的**空氣**，每 **10 秒**自動產出對應 AE 鍵直入 ME 網路（請確保網路中有空間的繁櫻幻憶存儲元件）：

| AE 鍵 | 生物群系條件 | 高度（`Y`）條件 | 單次產量（每 10 秒） |
| :--- | :--- | :--- | :---: |
| **縹緲薄靄** | 山地生態域 | `128 < Y < 世界頂層 - 1` *（自動避開頂層產隕石粉／星宇粉）* | `250` |
| **冥淵夢魘** | `minecraft:deep_dark` *（高產）*／`minecraft:soul_sand_valley` *（低產）* | 任意 *（世界頂層朝上仍維持原隕石粉／星宇粉邏輯）* | `400` / `100` |
| **腐蝕瘴髓** | 沼澤／紅樹林沼澤生態域 | `海平面 < Y < 世界頂層 - 1` | `250` |

### 2. 對目標方塊／流體採集（沿用原版破壞面板週期 — 消耗目標且不掉落原物）
當 **ME 破壞面板** 面對符合條件的方塊或流體源時，會直接**刪除／消耗該方塊或流體（不會掉落原物）**，並將對應 AE 鍵直接寫入 ME 網路：

> 小提醒：以上所有方塊與流體採集也都能在 [繁櫻碎星儀](../machines/sakura_starbreaker.md) 裡完成（放入 **ME 破壞面板** 與 **AE 輸出卡** 即可，不用在世界裡擺放方塊）。如果你遊玩的整合包或伺服器為了保留破壞面板原本的挖礦用途而關閉了世界內直接轉化，改用 **繁櫻碎星儀** 就能照常生產！

- **歲月殘響** *（任意群系 — 液態經驗相容）*：
  - 若有安裝提供液態經驗的模組，破壞面板面對該流體源方塊（`1,000 mB`）時會消耗並轉化為 **`50` 歲月殘響**（`20 mB = 1 XP = 1 歲月殘響`）。
- **泣霜結晶** *（寒冷群系）*：
  - **冷卻液流體源**（等級越高產量越多）：水（T1）→ `20` ｜ 霜華靈液（T2）→ `200` ｜ 永凍星霜（T3）→ `1,000`
  - **冰雪／靈髓方塊**：雪塊 → `25` ｜ 冰 → `50` ｜ 浮冰 → `100` ｜ 藍冰 → `250` ｜ **霜華靈髓塊** → **`1,600`**
- **生機原質** *（繁花森林 `minecraft:flower_forest`）*：
  - 任意花朵 → `100` ｜ 樹苗 → `80` ｜ 樹葉 → `40`
  - **不包含原木**。
- **聖輝流光** *（任意群系）*：
  - 面對任意**非本模組**的發光方塊（包含火把、燈籠、螢光地衣、蠟燭、烽火台、龍蛋等非完整方塊）。
  - 產量由目標方塊的**發光亮度**與**物品稀有度**共同決定：`亮度 × 10 × 稀有度倍率`（普通 = `1`、少見 = `4`、稀有 = `16`、史詩 = `64`；例如火把 `140`、燈籠／螢光石 `150`、烽火台 `2,400`、龍蛋 `640`）。

---

## 織夢儀與跨模組轉化
- **原版經驗瓶常駐轉化** *（無需安裝「禁忌與奧秘」！）*：在 [繁櫻織夢儀](../machines/sakura_dreamweaver.md) 放入 **空白模塊**，投入 `1 × 經驗瓶` 即可常駐轉化為 **`10` 歲月殘響**。
- **禁忌與奧秘（Forbidden & Arcanus）** *（選配聯動）*：於空白模塊織夢儀投入赫菲斯托斯鍛爐精華物品或容器（奧術水晶粉、靈魂、血液試管等），即可轉化為對應 AE 鍵（空容器會返還）。
- **新生魔藝魔源 → 創世靈萃**：未安裝 **Ars Energistique（應用魔藝）** 時用輸入匯流排直抽魔源罐（`1:1`）；已安裝 **Ars Energistique** 時於空白模塊織夢儀將魔源鍵 `1:1` 轉化。

---

## 永凍聖殿終局專屬配方

<Row gap="6">
  <ItemImage id="sakuramemorial:fathomless_sigil" scale="2" />
  <ItemImage id="sakuramemorial:genesis_codex" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_core" scale="2" />
</Row>

於 [永凍聖殿](../multiblocks/permafrost_pantheon.md) 專屬合成：

1. **<ItemLink id="sakuramemorial:fathomless_sigil" /> × 1**：
   - 輸入：`縹緲薄靄 ×8,000` + `冥淵夢魘 ×8,000` + `腐蝕瘴髓 ×8,000` + <ItemLink id="sakuramemorial:miracle_relic" /> `×2` + `奇蹟物質 ×16` + **溟瀚硬幣以外的全部 9 種硬幣各 ×64** + **3 種粒各 ×36** + `水 256,000 mB`
   - 用於鍛造五大終局多方塊的 **溟瀚階** 單元與裝備。
2. **<ItemLink id="sakuramemorial:genesis_codex" /> × 1** *（創世級終極遺物材料，屬於特例產物，**不觸發創世速度 ×4 倍率**）*：
   - **嚴格結構要求**（以下條件缺一不可）：
     1. 控制器正上方的**速度、並行、線程單元**必須全數達到 **溟瀚階或創世級**。
     2. 整座永凍聖殿內**不可存在任何空白單元佔位**。
     3. 兩側雙層神龕功能牆全部 **288 個槽位**必須**塞滿樣板單元、模塊單元或催化劑單元**。
     4. 整座聖殿**不可安裝任何物品或流體輸入／輸出單元**（前排 4 個接口槽位請改放**永凍聖殿外殼**，純粹透過 ME 網路運作）。
   - **所需材料**（依數量由大到小排列）：
     - 創世靈萃 × `9,223,372,036,854,775,807`
     - 繁櫻水晶 × `1,073,741,824`
     - 霜華靈髓 × `16,777,216`
     - 輝光星宇錠 × `262,144`
     - 奇蹟物質 × `65,536`
     - 溟瀚銘印 × `8,192`
     - <ItemLink id="sakuramemorial:the_community" /> × `1` *（集齊所有[角色玩偶](../fumo/index.md)於幻憶級永凍聖殿合成）*
     - <ItemLink id="sakuramemorial:yuzakura_ingot" /> × `1` *（以 <ItemLink id="sakuramemorial:hizakura_ingot" /> + <ItemLink id="sakuramemorial:dream_ashes" /> + <ItemLink id="sakuramemorial:exo_prism" /> 於幻憶級永凍聖殿合鑄）*
     - <ItemLink id="sakuramemorial:shinra_essence" /> × `1` *（以 <ItemLink id="sakuramemorial:myriad_feast" /> + <ItemLink id="sakuramemorial:hyakka_crown" /> + <ItemLink id="sakuramemorial:banboku_heart" /> + <ItemLink id="sakuramemorial:bountiful_sheaf" /> + <ItemLink id="sakuramemorial:evergrowing_soil" /> + <ItemLink id="sakuramemorial:celestial_wood" /> + <ItemLink id="sakuramemorial:calabash_vine" /> + <ItemLink id="sakuramemorial:elemental_core" /> 於幻憶級永凍聖殿合鑄）*
   - 完整清單與 **ME 創造能量單元** 等終局配方請見 **[創世原典](genesis.md)**。
3. **創世靈萃 × 1,024,000**：
   - 輸入：**其餘 11 種 AE 鍵各 ×1,000** + `水 64,000 mB` + `岩漿 64,000 mB` + `奇蹟物質 ×16` + `溟瀚銘印 ×4` + `輝光星宇塊 ×16`

## 空白模塊預設用途
[繁櫻織夢儀](../machines/sakura_dreamweaver.md) 放 **空白模塊** 時：
- `1 × 繁櫻錠` + `1,000 繁櫻幻憶` → `1 × 繁櫻幻憶合金`
- `1 × 繁櫻塊` + `8,000 繁櫻幻憶` → `1 × 繁櫻幻憶塊`
- `1 × 經驗瓶` → `10 歲月殘響`
