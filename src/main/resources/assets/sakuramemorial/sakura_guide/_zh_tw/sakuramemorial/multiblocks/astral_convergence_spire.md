---
navigation:
  title: 星界聚能塔
  icon: sakuramemorial:astral_convergence_spire_core
  parent: sakuramemorial/multiblocks/index.md
  position: 2
item_ids:
  - sakuramemorial:astral_convergence_spire_casing
  - sakuramemorial:astral_convergence_spire_core
  - sakuramemorial:astral_convergence_spire_blank_unit
  - sakuramemorial:astral_convergence_spire_coolant_unit
  - sakuramemorial:astral_convergence_spire_solid_fuel_unit
  - sakuramemorial:astral_convergence_spire_fluid_fuel_unit
  - sakuramemorial:astral_convergence_spire_chemical_fuel_unit
  - sakuramemorial:astral_convergence_spire_download_unit
  - sakuramemorial:astral_convergence_spire_upload_unit
  - sakuramemorial:astral_convergence_spire_link_unit
  - sakuramemorial:astral_convergence_spire_anchor_unit
  - sakuramemorial:astral_convergence_spire_ae_cell_sakura
  - sakuramemorial:astral_convergence_spire_ae_cell_glacial
  - sakuramemorial:astral_convergence_spire_ae_cell_astral
  - sakuramemorial:astral_convergence_spire_ae_cell_memorial
  - sakuramemorial:astral_convergence_spire_ae_cell_miracle
  - sakuramemorial:astral_convergence_spire_ae_cell_fathomless
  - sakuramemorial:astral_convergence_spire_ae_cell_genesis
  - sakuramemorial:astral_convergence_spire_fe_cell_sakura
  - sakuramemorial:astral_convergence_spire_fe_cell_glacial
  - sakuramemorial:astral_convergence_spire_fe_cell_astral
  - sakuramemorial:astral_convergence_spire_fe_cell_memorial
  - sakuramemorial:astral_convergence_spire_fe_cell_miracle
  - sakuramemorial:astral_convergence_spire_fe_cell_fathomless
  - sakuramemorial:astral_convergence_spire_fe_cell_genesis
---
# 星界聚能塔

<Row gap="6">
  <ItemImage id="sakuramemorial:astral_convergence_spire_core" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_casing" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_download_unit" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_upload_unit" scale="2" />
  <ItemImage id="sakuramemorial:astral_convergence_spire_ae_cell_genesis" scale="2" />
</Row>

**星界聚能塔** 是一座 `47 × 80 × 47` 的戴森星環與黑日蝕高塔造型終局發電與儲能巨構。建議搭配 [幻夢法杖](dreamwand.md) 投影預覽，再從底層一步步自動蓋起來。

---

## 第一步：認識所有方塊與合成地點

聚能塔的控制器與功能單元相鄰放置時，外觀會無縫拼合成一整面控制牆。

| 方塊 | 合成地點 | 作用說明 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:astral_convergence_spire_casing" /> | **[永凍聖殿](permafrost_pantheon.md)（基礎）** | 塔身外殼，也是各類功能單元的基礎材料 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_blank_unit" /> | **永凍聖殿（基礎）** | 功能單元基底材料，也用來填補主控台與四象限迴廊上暫時空著的格子 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_core" /> | **永凍聖殿（幻憶階）** | 整座塔的主控方塊（位於一樓中央 `3×3` 主控台正中央），連網時整座塔僅佔用 **1 個 AE 頻道** |
| <ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" /> | **永凍聖殿（基礎）** | 放在控制器周圍 8 格核心槽，透過管道或桶子右鍵輸入冷卻液 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_solid_fuel_unit" /> | **永凍聖殿（基礎）** | 放在外圈四象限電池與燃料迴廊（共 `240` 格），補充固體燃料 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_fluid_fuel_unit" /> | **永凍聖殿（基礎）** | 放在外圈四象限電池與燃料迴廊（共 `240` 格），補充液體燃料 |
| **星界聚能塔化學品燃料單元** *（需安裝通用機械）* | **永凍聖殿（基礎）** | 放在外圈四象限電池與燃料迴廊（共 `240` 格），透過加壓管道輸入化學品燃料 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_download_unit" /> | **永凍聖殿（基礎）** | 放在控制器周圍 8 格核心槽，啟用控制器左側的「下載單元設定」按鈕，從 ME 網路自動拉取冷卻液與燃料 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_upload_unit" /> | **永凍聖殿（基礎）** | 放在控制器周圍 8 格核心槽，自動將冷卻液產生的副產物回傳至 ME 網路 |
| <ItemLink id="sakuramemorial:astral_convergence_spire_link_unit" /> | **永凍聖殿（基礎）** | 放在控制器周圍 8 格核心槽（上限 1 個）；放入配對量子糾纏奇點以連入 ME 網路（`22 AE/t`） |
| <ItemLink id="sakuramemorial:astral_convergence_spire_anchor_unit" /> | **永凍聖殿（基礎）** | **選填**，放在控制器周圍 8 格核心槽（上限 1 個）；強制載入聚能塔所在區塊（`80 + n(n+1)/2 AE/t`） |
| <ItemLink id="sakuramemorial:astral_convergence_spire_ae_cell_sakura" /> ~ `genesis` | **永凍聖殿（同階；創世級需創世滿配）** | 儲存 AE 電力，挖掉時會保留已存電量（T1 繁櫻電池使用 4 顆繁櫻能量單元與 `侍祭·繁櫻誓章`） |
| <ItemLink id="sakuramemorial:astral_convergence_spire_fe_cell_sakura" /> ~ `genesis` | **永凍聖殿（同階；創世級需創世滿配）** | 儲存 FE 電力，可直接接外部 FE 線纜取電；安裝 **Applied Flux** 時塔內 FE 會直接併入 ME 網路 |

> 💡 **小提醒**：控制器本體不負責儲電，所有電力都儲存在功能牆上的 AE／FE 能量單元之中。  
> ⚡ **專屬副產源質 — 天霆電弧**：聚能塔每累計發電 **`16,000,000 AE`**，會自動向 ME 網路注入 **`1,000` 天霆電弧**（在安裝 AE2LT 時，可在繁櫻織夢儀用 `8,000` 天霆電弧轉換 `1` HV 閃電，再用 `8` HV + `64,000` 天霆電弧轉換 `1` EHV 閃電）。

---

## 第二步：結構分層

聚能塔支援四個水平朝向，由上而下分成四段（所有操作區都在一樓，地面步行即可進入，無需飛行！）：

1. **黑日蝕與雙金環日冕王冠**：高空頂端懸浮的黑日蝕球體與香檳金日冕光環，發電時射出貫穿天地的星界光柱。
2. **四根引力戰戟巨柱與中庭戴森星籠**：內彎收束的白金星宇巨柱與繁櫻青漸層琉璃導管，環抱中庭懸浮的三環黃金戴森星籠與迷你恆星核心。
3. **一樓中央星淵與 `3×3` 主控台**：四個方位皆有寬敞的台階拱門入口，中央凹坑星淵旁佇立著高 3 格的主控台，前後皆可步行操作與接線。
4. **外圈四象限有頂電池與燃料迴廊**：四座對稱的拱廊內牆整齊排開 `240` 格電池與燃料槽位，方便步行點擊或從牆外直連 FE 線纜與管道。

---

## 第三步：主控台與四象限迴廊怎麼擺？

### 1. 一樓中央 `3×3` 主控台（共 `1 + 8` 格）
- **正中央（1 格）**：**控制器**位於主控台正中央。
- **核心周圍 8 格核心槽（圍繞控制器的 `3×3` 外圈）**：
  - 這 8 格完全可以自由互換，依需求放入**鏈結單元**（上限 1 個）、**錨點單元**（上限 1 個）、**下載單元**、**上傳單元**、**冷卻液單元**或**空白單元**：
  - **聯網方式**：右鍵 <ItemLink id="sakuramemorial:astral_convergence_spire_link_unit" /> 放入配對好的**量子糾纏奇點**即可接入 ME 網路（佔 **1 個 AE 頻道**、`22 AE/t`）。不裝鏈結單元也能離線成型並透過線纜輸出 FE，但若要連入 ME 網路（供電、下載／上傳單元、錨點載入）則必須安裝。
  - **區塊載入（選填）**：放置 <ItemLink id="sakuramemorial:astral_convergence_spire_anchor_unit" />，成型且在線時會強制載入聚能塔所佔區塊（`80 + n(n+1)/2 AE/t`，短暫斷電時保有 10 秒緩衝時間）。
  - **冷卻液單元**：建議放置 1～3 個 <ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" />（每個冷卻單元分別裝載不同階級的冷卻液：T1／T2／T3）。

### 2. 四象限電池與燃料迴廊（`4` 區 × `2` 面 × `10×3` ＝ 共 `240` 格共享槽位）
每一格都可以自由放置：
- **任意階級的 AE／FE 能量單元**
- **固體／液體／化學品燃料單元**
- **空白單元**

成型後，直接右鍵主控台或迴廊上的任意單元與能量單元（鏈結單元會開啟奇點槽）即可快捷打開控制器介面；手持液體桶或儲罐右鍵冷卻／液體燃料單元還可直接倒液或取液。

---

## 第四步：成型檢查清單

若顯示「未成型」，打開控制器介面或用 Jade 查看，就能看到問題方塊的座標。常見原因如下：

1. 一樓主控台與四象限迴廊所有槽位不能留空洞，用不到的格子請補上空白單元。
2. 控制器放在 `3×3` 主控台**正中央**，下載、上傳、冷卻、鏈結與錨點單元務必放在控制器周圍 **8 格核心槽**（放外圈迴廊會無法成型）。
3. 至少安裝 **1 顆任意階級的 AE 能量單元**。
4. 至少安裝 **1 個冷卻液單元**（若已安裝合法的**創世級**能量單元，可免裝）。
5. 中央星淵光柱與高空戴森恆星預留空間內必須完全淨空，不能留有墊腳方塊或火把。

> 🛡️ 當聚能塔邊緣的區塊暫時卸載時，控制器會暫緩檢查，不會誤判解體；成型後的聚能塔也會自動阻止範圍內與頂部生成敵對及中立生物。

---

## 第五步：控制器操作、下載單元與上傳單元

### 控制器內建功能
- **內建 `4×4` 固體燃料槽**：控制器本身自帶 16 格固體燃料欄，就算不額外裝固體燃料單元，也能直接手動投入或接收自動拉取的固體燃料。
- **紅石控制模式**：點擊左側翼按鈕可循環切換**忽略／高電平／低電平／脈衝**（脈衝收到訊號後運行 10 秒）。

### 下載單元（ME 自動補料）
在控制器周圍 **8 格核心槽** 放上 <ItemLink id="sakuramemorial:astral_convergence_spire_download_unit" />，控制器介面左側翼就會解鎖「**下載單元設定**」按鈕（向下箭頭）：
- **冷卻液自動拉取**：可分別開關 T3／T2／T1 冷卻液、設定目標存量（預設 `256,000 mB`，每 `50 ticks` 拉取 `1,000 mB`），並可左鍵開啟下拉選單（或右鍵快捷切換）選擇「自動」或指定單一冷卻液／化學品。化學品冷卻劑自動拉取同樣需要通用機械與 Applied Mekanistics。
- **固體／流體／化學品燃料自動拉取**：
  - 可分別開關、設定目標存量（預設 `64` 個物品／`16,000 mB` 流體／`16,000 mB` 化學品）、拉取間隔與單次拉取量（預設每 `50 ticks` 拉取 `64` 個物品／`1,000 mB` 流體／`1,000 mB` 化學品）。
  - 燃料區提供**白名單過濾槽**（固體 6 格、流體 3 格、化學品 3 格），手持目標燃料物品或容器點擊即可加入（右鍵或空手點擊清除），避免誤燒珍貴材料。
  - 化學品燃料自動拉取需要同時安裝通用機械與 Applied Mekanistics。

### 上傳單元（回傳冷卻副產物）
在控制器周圍 **8 格核心槽** 放上 <ItemLink id="sakuramemorial:astral_convergence_spire_upload_unit" /> 後，就會自動把冷卻單元產生的**副產物**（例如水蒸氣、過熱鈉、過熱氦等，化學品需搭配 Applied Mekanistics）直接送回 ME 網路，方便搭建循環利用產線。

---

## 第六步：發電公式、高階燃料與冷卻液

`每秒最終 AE 發電量 = (被動發電 + 燃料發電) × 冷卻液倍率`  
*（發電時也會同步以 **`1 AE = 2 FE`** 的比例產出 FE，注入塔內的 FE 能量單元與 ME 通量儲存！）*

### 1. 被動發電（基礎 `320,000 AE／秒` × 維度倍率）
| 維度與環境 | 倍率 | 被動發電量（每秒） |
| :--- | :---: | :---: |
| 主世界（白天） | `×1` | `320,000 AE` |
| 主世界（夜晚） | `×2` | `640,000 AE` |
| 地獄基岩層上方（高度 ≥ 128） | **`×4`** | **`1,280,000 AE`** |
| 地獄基岩層下方（高度 < 128） | `×0.0625` | `20,000 AE` |
| 終界 | `×2.5` | `800,000 AE` |
| 其他維度（露天） | `×2` | `640,000 AE` |
| 其他維度（室內） | `×0.5` | `160,000 AE` |

### 2. 專屬高階燃料
除支援 [繁櫻聚能儀](../machines/sakura_generator.md) 的全部燃料外，聚能塔也可直接燃燒：

| 專屬高階燃料 | 基礎加成（每秒／未乘冷卻） | 燃燒時間 |
| :--- | :---: | :---: |
| <ItemLink id="ae2:charged_certus_quartz_crystal" /> | `+80,000 AE` | `5 秒` |
| <ItemLink id="ae2:matter_ball" /> | `+160,000 AE` | `5 秒` |
| <ItemLink id="minecraft:dragon_breath" /> | `+320,000 AE` | `10 秒` |
| <ItemLink id="sakuramemorial:astral_dust" /> / <ItemLink id="sakuramemorial:astral_ingot" /> | `+640,000 AE` | `10 秒` |
| <ItemLink id="sakuramemorial:enlightened_astral_ingot" /> | `+720,000 AE` | `10 秒` |
| <ItemLink id="sakuramemorial:galvanized_sakura_crystal" /> / <ItemLink id="sakuramemorial:galvanized_sakura_pearl" /> / <ItemLink id="sakuramemorial:galvanized_sakura_ingot" /> | `+1,280,000 AE` | `20 秒` |
| <ItemLink id="minecraft:nether_star" /> | `+1,600,000 AE` | `20 秒` |
| <ItemLink id="ae2:singularity" /> | `+1,920,000 AE` | `30 秒` |
| <ItemLink id="sakuramemorial:sakura_memorial_dust" /> / <ItemLink id="sakuramemorial:sakura_memorial_alloy" /> | `+3,200,000 AE` | `30 秒` |
| <ItemLink id="sakuramemorial:enlightened_astral_block" /> | `+7,200,000 AE` | `10 秒` |
| <ItemLink id="sakuramemorial:miracle_matter" /> | `+10,000,000 AE` | `5 分鐘` |
| <ItemLink id="sakuramemorial:sakura_memorial_block" /> | `+32,000,000 AE` | `30 秒` |
| <ItemLink id="sakuramemorial:fathomless_sigil" /> | `+80,000,000 AE` | `10 分鐘` |
| <ItemLink id="sakuramemorial:genesis_codex" /> | **`+1,280,000,000 AE`** | **`60 分鐘`** |

> 💡 **高階流體／化學品與跨模組燃料**：聚能塔同時支援本模組高階流體（<ItemLink id="sakuramemorial:magma_bucket" />、<ItemLink id="sakuramemorial:molten_sakura_bucket" />、<ItemLink id="sakuramemorial:molten_astral_bucket" />、<ItemLink id="sakuramemorial:molten_sakura_memorial_bucket" />、<ItemLink id="sakuramemorial:liquid_memory_bucket" />），以及 **AE2GVT**、**通用機械**（丸與化學品）、**Powah**、**龍之研究**、**極限反應爐**、**工業先鋒**、**沉浸工程**、**Ad Astra**、**Oritech**、**氣動工藝** 等跨模組高階燃料（完整數值請於 JEI 查看）。

### 3. 三階冷卻液（各階不可重複）
每個放在核心 8 格槽位的冷卻液單元分別裝入不同階級的冷卻液（最多同時運作 3 個階級）。系統會優先消耗最高階，用完自動降級：

| 優先級 | 冷卻液 | 倍率 | 消耗速率 |
| :---: | :--- | :---: | :--- |
| 1 | 三階：[永凍星霜](../materials/stellar_permafrost.md) ／ UU 物質 *（MekMM）* ／ 氦氣 *（Mekanism Elements）* ／ 凜冰溶液 *（ECO）* | **`×64`** ～ `×32` | `50` ～ `125 mB/秒` |
| 2 | 二階：[幻憶靈泉](../materials/memorial_alloy.md) ／ 不穩定維度氣體 *（MekMM）* ／ [霜華靈液](../materials/glacial_prism.md) ／ 極寒凜冰冰淇淋 *（ECOP）* ／ 鈉 ／ 氨 | **`×24`** ～ `×8` | `20` ～ `100 mB/秒` |
| 3 | 一階：[細雪流體](../materials/coins_and_fluids.md) *（含 ECOP 液態細雪）* ／ 氮 ／ 鋰 ／ 氣態鹽水 ／ 氯 ／ 氧 ／ 水 | **`×4`** ～ `×1.5` | `20` ～ `40 mB/秒` |
| — | 無冷卻液 | `×1` | 無消耗 |

> 💡 **固體／化學品冷卻劑與副產物**：冷卻液單元除了液體外，也支援直接輸入**固體冷卻劑**（如雪球、雪片、雪塊、冰、浮冰、藍冰、乾冰、霜華稜晶塊等，完整清單與倍率請查看 JEI），以及在安裝**通用機械**（及可選的 **Mekanism Elements**）時透過加壓管道輸入化學品冷卻劑，並產出受熱副產物（例如**水 → 水蒸氣**、**鈉 → 過熱鈉**、**氦 → 過熱氦**）。你可以用管道從冷卻液單元抽出副產物，或安裝**上傳單元**直接送回 ME 網路；預設情況下副產物滿槽時多餘部分不會產出，不會卡住發電冷卻。

---

## 第七步：7 階儲能梯度

| 階級 | 繁櫻階 | 霜華階 | 星宇階 | 幻憶階 | 奇蹟階 | 溟瀚階 | 創世級 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **單顆容量** | `16P` | `64P` | `256P` | `1E` | `4E` | 約 `9.22E`（上限） | **無限 AE／FE** |

- **可自由疊加（繁櫻～溟瀚）**：繁櫻階到溟瀚階的能量單元都能自由堆疊與混裝，總容量直接累加。
- **創世級互斥規則**：只有**創世級**能量單元互斥——同一類型（AE 或 FE）**只能放 1 顆**，也不可與其他同類型單元混裝（否則結構無法成型）；裝好後會提供無限 AE／FE 並**停用冷卻液消耗**。
- **ME 網路直連 FE（Applied Flux）**：只要安裝了 **Applied Flux** 且聚能塔已連入 ME 網路，塔內所有 FE 能量單元中的電量都會直接顯示並可供 ME 網路存取（無需額外安裝上傳單元）；安裝**創世級 FE 能量單元**時，更會在網路中直接提供無限（`∞`）FE 電源。
- **核心特效**：控制器左側翼可開關中央核心特效（成型時中央星淵光柱與高空戴森恆星預留區仍需保持淨空）；核心會隨離線、待機、發電、滿電呈現四種視覺狀態。
