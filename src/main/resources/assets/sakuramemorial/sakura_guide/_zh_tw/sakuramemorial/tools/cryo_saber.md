---
navigation:
  title: 霜華光劍
  icon: sakuramemorial:cryo_saber
  icon_components:
    sakuramemorial:stored_energy: 8192000.0
    sakuramemorial:stored_fluid: 256000
  parent: sakuramemorial/tools/index.md
  position: 3
item_ids:
  - sakuramemorial:cryo_saber
  - sakuramemorial:cryo_soul
---
# 霜華光劍

<Row gap="8">
  <ChargedItemImage id="sakuramemorial:cryo_saber" scale="3" />
</Row>

> *『冰的光芒劃破黑暗、冰的溫度凍結生命、冰的劍刃左右世界』*

一把由 **AE 電力** 與 **霜華靈液** 雙重驅動的畢業級能源光劍！永不損壞、擁有 **5 格超長攻擊距離**、待機即可**原路反彈**敵人射來的箭矢與火球，還能施展**居合斬**、**冰氣爆發**，並召喚可愛的冰精靈夥伴「**冰兒**」並肩作戰！

## 使用前準備（充能與灌注霜華靈液）
霜華光劍**沒有耐久度**，永遠不會壞。物品圖示底部有兩條進度條，剛做出來時都是空的，使用前請先同時補電與灌液：
- **上方淺藍條**：<ItemLink id="sakuramemorial:glacial_aether_bucket" /> 儲量（上限 **256,000 mB**）
- **下方櫻粉條**：**AE 電力**儲量（上限 **8,192,000 AE**）

### 3 種補電與灌液方法
1. **AE2 無線自動雙補（最省心）**：把光劍放入 **AE2 無線訪問點** 綁定你的 ME 網路（方法同 <ItemLink id="sakuramemorial:sakura_memorial_card" />）。只要網路在線有電，且 ME 網路中存有霜華靈液，光劍就會**自動同時補充 AE 電力和霜華靈液**！
2. **機器充能與灌液**：
   - **充能**：放入 <ItemLink id="sakuramemorial:sakura_galvanizer" /> 或 **AE2 充能器** 即可快速充滿電。
   - **灌液**：放入存有霜華靈液的 <ItemLink id="sakuramemorial:sakura_bottling_station" />（或其他模組灌液機器）即可自動灌滿。
3. **機器流體槽直接灌液**：打開任意存有霜華靈液的繁櫻機器介面，用滑鼠拿起光劍，**右鍵**流體槽即可抽取 **1,000 mB** 灌入光劍，**Shift + 右鍵** 一次盡量灌滿（詳見 [流體與化學品槽操作](../automation/tank_interaction.md)）；在世界中直接拿著光劍右鍵輸出槽有霜華靈液的機器也能順手吸液補充。

> 🛡️ **防呆安全提示**：拿著光劍右鍵機器，或在機器介面裡用光劍左鍵點擊流體槽，**絕對不會**不小心把裡面的霜華靈液倒出去，請放心操作！

## 核心功能與技能操作一覽

| 操作方式 | 技能名稱 | 效果與消耗 | 備註 / 致敬 |
| :--- | :--- | :--- | :--- |
| **手持待機** | 投射物反制 | 手持且攻擊蓄力條滿時，自動將飛向你的箭矢、火球等**原路反彈**回去（每次耗 **1,000 AE**，不扣液但須存有靈液） | 冰劍經典特性 |
| **短按右鍵** | 居合斬 | 高速向前突進斬擊路徑上所有敵人並附帶冰凍，對已冰凍或帶負面效果的目標**傷害翻倍**（耗 **80,000 AE** + 每冰凍一目標耗 **50 mB**，須存液 ≥ 1,000 mB，冷卻 **5 秒**） | 致敬天影十字軍 |
| **潛行 + 右鍵** | 冰氣爆發 | 向四周 7 格範圍釋放極寒衝擊波，對敵對與交戰中的生物造成無視護甲的真實傷害、強力減速、深度冰凍並擊退，**不會誤傷村民與和平生物**（耗 **80,000 AE** + **1,000 mB**，冷卻 **5 秒**） | 致敬皇家騎士團 |
| **蓄力右鍵** | 召喚 / 收回冰兒 | 長按右鍵約 **0.5 秒** 聽到風鈴提示音後放開，召喚冰兒並肩作戰（耗 **100,000 AE**，須存液 ≥ 8,000 mB 且**不扣液**）；再次蓄力可收回並返還血量 | 致敬第三勢力 |

### 光劍形態變化（有液 / 缺液 / 沒電）

| 當前狀態 | 形態與表現 |
| :--- | :--- |
| **有電 + 有霜華靈液（完整光劍）** | **24 點攻擊力**、**5 格超長攻擊距離**、支援橫掃與攻擊冰凍（普攻每次耗 1,000 AE，觸發冰凍耗 50 mB）；可高效砍木頭與挖樹葉/乾草塊等（500 AE/格）；待機反彈與全部技能可用 |
| **有電但無液（退化短劍）** | 光刃縮短為短劍（16 點攻擊力、普通距離）；**無法**反彈投射物、橫掃、冰凍、放技能，也無法當作斧/鋤高效挖掘 |
| **沒電（退化短劍）** | 直接視作**空手**（僅 1 點傷害），不耗電，所有加成、反彈與技能均不可用 |

## 認識你的夥伴「冰兒 (Icy)」
長按右鍵蓄力召喚出來的可愛冰精靈，是你冒險路上最貼心的小護衛！
- **召喚條件**：光劍有 **AE 電力 > 100,000** + 霜華靈液至少 **8,000 mB**（僅檢查不扣除）+ 當前沒有存活的冰兒。
- **血量共享**：召喚時會平分你當前一半血量給冰兒（殘血 ≤ 2 點時不扣血，她會以 1 點血堅強登場；創造模式直接滿血召喚）。再次**蓄力右鍵**收回時，冰兒剩下的血會**全部還給你**！
- **戰鬥特性**：浮空跟隨在你身旁，發射**追蹤冰氣彈**攻擊靠近的敵人（16 格射程、14 點傷害，**絕不誤傷主人**），還能幫你反彈飛向她的非冰屬性投射物；被雪球或冰屬性打中反而會**回血**，但**怕火（火傷 +50%）**，遇到烈焰使者或岩漿要多照顧她喔！

> ❄️ **退場彩蛋與孤獨提示**：
> - 如果冰兒不幸陣亡（或主人陣亡），她會在原地水平爆出一圈 **12 發冰氣彈** 護主！
> - 如果把她落在未載入的區塊（比如你直接去了地獄），光劍提示會變成「*主人…你在哪…冰兒好孤獨…*」，此時暫時無法收回——只要回到她附近載入區塊，她就會自動傳送回到你身邊啦！

## 萌新小貼士

> 💡 **摔落免疫、自動收戰利品與跨模組附魔**：把霜華光劍拿在**主手或副手**即可完全**免疫摔落傷害**！擊殺怪物後的掉落物與經驗會自動收進背包；若身上帶有**無線記憶終端**且開啟了拾取至 ME 網路，掉落物會直接送進 ME 網路，經驗也會自動轉成「歲月殘響」存入 ME 網路（可在織夢儀與玻璃瓶互相轉換為附魔之瓶）。附魔方面同時相容**劍、斧、鋤**三系附魔，安裝**神秘農業**時還支援「神秘啟蒙」與「靈魂虹吸」，安裝**靈災（Malum）**時也可直接擊落精魂！

## 取得方式（合成配方）
在 <ItemLink id="sakuramemorial:sakura_refluentor" /> 中放入 <ItemLink id="sakuramemorial:blank_module" />，輸入 **16,000 mB** <ItemLink id="sakuramemorial:glacial_aether_bucket" /> 與以下物品合成：
- 1× 鑽石劍、4× <ItemLink id="sakuramemorial:sakura_memorial_riuri" />、8× <ItemLink id="sakuramemorial:enlightened_astral_ingot" />、4× <ItemLink id="sakuramemorial:sakura_memorial_alloy" />、64× <ItemLink id="sakuramemorial:glacial_dust" />、64× <ItemLink id="sakuramemorial:galvanized_sakura_pearl" />、16× <ItemLink id="sakuramemorial:sakura_memorial_processor" />、1× <ItemLink id="sakuramemorial:energy_cell_astral" />

<RecipeFor id="sakuramemorial:cryo_saber" />

## Curios 專屬強化飾品：仙劍冰魂 (Cryo-Soul)
<Row gap="8">
  <ChargedItemImage id="sakuramemorial:cryo_soul" scale="3" optional="true" />
</Row>

> *『凝極地之心，鑄霜華之魂。』*

如果你安裝了 **Curios** 飾品模組，還可以製作冰兒的專屬伴生飾品——**仙劍冰魂**！
- **專屬槽位要求**：必須佩戴在專屬的 **`Cryo-Soul`** 飾品槽位中才能生效（預設 1 個槽位）；放入其他任何槽位（包括通用 `curio` 槽位）都**不會生效**。
- **充能方式**：電量上限 **8,192,000 AE**，支援放入 **AE2 無線訪問點** 綁定 ME 網路自動無線充能。只要有電（> 0 AE）圖示就會動態閃耀，沒電（0 AE）則會變暗失效。
- **冰兒戰鬥強化效果（須佩戴在 `Cryo-Soul` 槽位且有電）**：
  1. **免疫主人誤傷（0 AE）**：只要飾品有電（> 0 AE），你召喚的冰兒就會完全免疫來自你的一切傷害（近戰、弓箭、範圍技能等都不會誤傷她），且**完全不耗電**！
  2. **冰彈兩連發（每次耗電 5,000 AE）**：只要電量 **≥ 5,000 AE**，冰兒每次發射追蹤冰彈後，會在 **0.3 秒（6 ticks）** 後朝同一目標追加發射第二發冰彈；如果原目標已陣亡，第二發仍會沿原方向直飛打出（不再追蹤）。
  3. **冰兒一次性不死圖騰（耗電 25% / 2,048,000 AE）**：當冰兒受到致命傷害時，只要本次圖騰尚未用過且電量 **≥ 2,048,000 AE**，就會自動扣除 25% 電量取消死亡（不觸發退場 12 發散射），觸發原版不死圖騰效果並附帶 **3 秒無敵**！
- **圖騰刷新小技巧**：同一隻冰兒只能觸發一次圖騰；用完之後只要用霜華光劍**把冰兒召回再重新召喚**，圖騰就會立刻刷新成可用狀態囉！

### 仙劍冰魂合成配方
在 <ItemLink id="sakuramemorial:sakura_refluentor" /> 中放入 <ItemLink id="sakuramemorial:blank_module" />，輸入 **16,000 mB** <ItemLink id="sakuramemorial:glacial_aether_bucket" /> 與以下物品合成：
- 1× 盾牌、1× 不死圖騰、4× <ItemLink id="sakuramemorial:sakura_memorial_riuri" />、64× <ItemLink id="sakuramemorial:sakura_crystal_dust" />、64× <ItemLink id="sakuramemorial:sakura_pearl_dust" />、64× <ItemLink id="sakuramemorial:sakura_dust" />、16× <ItemLink id="sakuramemorial:sakura_memorial_dust" />、32× <ItemLink id="sakuramemorial:sakura_memorial_processor" />、1× <ItemLink id="sakuramemorial:energy_cell_astral" />

## 靈感來源與彩蛋
**霜華光劍**的靈感源自經典遊戲《**光暈戰記**》中的**冰劍**，而**仙劍冰魂**則致敬《**光暈戰記**》中的**仙劍冰魂 (Immortal Ice Soul)**。光劍將原版待機原路反彈子彈的特色融入 MC 的投射物機制，並把三大陣營的冰劍技能齊聚一身：
- **短按右鍵「居合斬」**：致敬**天影十字軍**
- **潛行右鍵「冰氣爆發」**：致敬**皇家騎士團**
- **蓄力右鍵「召喚冰兒」**：致敬**第三勢力**
- **Curios 飾品「仙劍冰魂」**：致敬《光暈戰記》的**仙劍冰魂 (Immortal Ice Soul)**

以下附上原版冰劍與仙劍冰魂作參考：

![光暈戰記原版冰劍](twilight_wars_ice_saber.png)

![光暈戰記原版仙劍冰魂](twilight_wars_immortal_ice_soul.png)
