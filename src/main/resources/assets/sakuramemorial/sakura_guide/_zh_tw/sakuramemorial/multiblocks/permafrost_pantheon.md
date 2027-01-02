---
navigation:
  title: 永凍聖殿
  icon: sakuramemorial:permafrost_pantheon_core
  parent: sakuramemorial/multiblocks/index.md
  position: 3
item_ids:
  - sakuramemorial:permafrost_pantheon_casing
  - sakuramemorial:permafrost_pantheon_blank_unit
  - sakuramemorial:permafrost_pantheon_iridescent_glass
  - sakuramemorial:permafrost_pantheon_core
  - sakuramemorial:permafrost_pantheon_item_input_unit
  - sakuramemorial:permafrost_pantheon_item_output_unit
  - sakuramemorial:permafrost_pantheon_fluid_input_unit
  - sakuramemorial:permafrost_pantheon_fluid_output_unit
  - sakuramemorial:permafrost_pantheon_pattern_unit
  - sakuramemorial:permafrost_pantheon_module_unit
  - sakuramemorial:permafrost_pantheon_catalyst_unit
  - sakuramemorial:permafrost_pantheon_upload_unit
  - sakuramemorial:permafrost_pantheon_link_unit
  - sakuramemorial:permafrost_pantheon_anchor_unit
  - sakuramemorial:permafrost_pantheon_speed_unit_sakura
  - sakuramemorial:permafrost_pantheon_speed_unit_glacial
  - sakuramemorial:permafrost_pantheon_speed_unit_astral
  - sakuramemorial:permafrost_pantheon_speed_unit_memorial
  - sakuramemorial:permafrost_pantheon_speed_unit_miracle
  - sakuramemorial:permafrost_pantheon_speed_unit_fathomless
  - sakuramemorial:permafrost_pantheon_speed_unit_genesis
  - sakuramemorial:permafrost_pantheon_parallel_unit_sakura
  - sakuramemorial:permafrost_pantheon_parallel_unit_glacial
  - sakuramemorial:permafrost_pantheon_parallel_unit_astral
  - sakuramemorial:permafrost_pantheon_parallel_unit_memorial
  - sakuramemorial:permafrost_pantheon_parallel_unit_miracle
  - sakuramemorial:permafrost_pantheon_parallel_unit_fathomless
  - sakuramemorial:permafrost_pantheon_parallel_unit_genesis
  - sakuramemorial:permafrost_pantheon_thread_unit_sakura
  - sakuramemorial:permafrost_pantheon_thread_unit_glacial
  - sakuramemorial:permafrost_pantheon_thread_unit_astral
  - sakuramemorial:permafrost_pantheon_thread_unit_memorial
  - sakuramemorial:permafrost_pantheon_thread_unit_miracle
  - sakuramemorial:permafrost_pantheon_thread_unit_fathomless
  - sakuramemorial:permafrost_pantheon_thread_unit_genesis
  - sakuramemorial:permafrost_pantheon_lightning_collapse_matrix_unit
  - sakuramemorial:permafrost_pantheon_multiplication_unit
---
# 永凍聖殿

<Row gap="6">
  <ItemImage id="sakuramemorial:permafrost_pantheon_core" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_iridescent_glass" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_pattern_unit" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_module_unit" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_speed_unit_genesis" scale="2" />
</Row>

**永凍聖殿** 是一座 `47 × 46 × 47` 的冰晶巨碑大聖堂造型終局全能加工神殿，搭配 [幻夢法杖](dreamwand.md) 投影並自動搭建，就能一路從手動起步升級到 **創世級瞬間直出**！

---

## 第一步：起步順序

即使還沒做好樣板單元，也能先啟動永凍聖殿：

1. 先準備好聖殿外殼、空白單元、虹彩琉璃、**永凍聖殿核心**與物品／流體輸入輸出單元。
2. 搭建完成並連入 ME 網路，確認中央祭壇與光柱預留空間保持空氣。
3. 把原料直接放進輸入單元手動合成第一顆 <ItemLink id="sakuramemorial:permafrost_pantheon_pattern_unit" />，再裝到神龕牆上開啟 AE 自動合成。

| 方塊 | 合成地點 | 作用說明 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:permafrost_pantheon_casing" /> | [繁櫻匠作站](../machines/sakura_forger.md) | 聖殿主體外殼 |
| <ItemLink id="sakuramemorial:permafrost_pantheon_blank_unit" /> | [繁櫻匠作站](../machines/sakura_forger.md) | 用來填滿暫時空著的功能牆或槽位 |
| <ItemLink id="sakuramemorial:permafrost_pantheon_iridescent_glass" /> | [繁櫻迴流儀](../machines/sakura_refluentor.md) | 聖殿高窗與穹頂玻璃 |
| <ItemLink id="sakuramemorial:permafrost_pantheon_core" /> | [繁櫻構築儀](../machines/sakura_fabricator.md) | 主控核心，連網時整座聖殿只佔 **1 個 AE 頻道** |
| 物品／流體輸入輸出單元 | [繁櫻織夢儀](../machines/sakura_dreamweaver.md) | 27 格物品與 `1,024,000 mB` 流體緩衝（各需 1 個繁櫻幻憶接口） |
| <ItemLink id="sakuramemorial:permafrost_pantheon_link_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_anchor_unit" /> | **永凍聖殿（基礎）** | 量子聯網（`22 AE/t`）與區塊強制載入（`80 + n(n+1)/2 AE/t`） |
| **繁櫻階** 速度・並行・線程單元 | **永凍聖殿（基礎）** | 入門效能單元（需 **`侍祭·繁櫻誓章`**） |
| <ItemLink id="sakuramemorial:permafrost_pantheon_pattern_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_module_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_catalyst_unit" /> / <ItemLink id="sakuramemorial:permafrost_pantheon_upload_unit" /> | **永凍聖殿（基礎）** | 各提供 **54 格**樣板、模塊、催化劑槽位，以及自動上傳樣板功能（樣板單元需 1 個繁櫻幻憶樣板供應器） |
| **霜華階～奇蹟階** 效能單元 | **永凍聖殿（前一階）** | 每一階須先在前一階聖殿祝聖對應 **信仰聖物**（司祭·霜華聖徽 → 星使·星宇聖印 → 聖徒·幻憶聖匣 → 神諭·奇蹟聖冕） |
| **溟瀚階～創世級** 效能單元 | **永凍聖殿（奇蹟階／滿配溟瀚）** | 溟瀚階需 `溟瀚銘印`；創世級需滿配溟瀚聖殿與 `1` 本 <ItemLink id="sakuramemorial:genesis_codex" /> + 對應溟瀚階單元 |

> ✨ **專屬副產源質 — 眾生願力**：永凍聖殿每完成 **`32` 次** 加工批次，會自動向 ME 網路注入 **`1,000` 眾生願力**（可在伺服器設定調整）。此外，奇蹟物質增殖、奇蹟晶圓與奇蹟處理器皆在 **幻憶階聖殿** 中合成；**奇蹟硬幣** 則需放入 `硬幣模具` 並以 **`1` 頂神諭·奇蹟聖冕 + `16` 奇蹟物質** 鍛造 `16` 枚。

---

## 第二步：6 格核心功能槽、聯網與區塊載入

- **核心正上方（6 格可互換核心功能槽）**：專用於放置**速度、並行、線程、上傳、鏈結、錨點單元**（同一類別上限 **1 顆**），空位可填**空白單元**。
- **前排 I/O 最外側左右（2 格可互換聯動擴充槽）**：未使用時保持**永凍聖殿外殼**即可（不影響滿配判定），安裝對應聯動模組時可換上：
  - <ItemLink id="sakuramemorial:permafrost_pantheon_lightning_collapse_matrix_unit" /> *（安裝 AE2 閃電科技時可用，幻憶階聖殿合成；允許以 `8 高壓 → 1 極高壓` 閃電替代）*
  - <ItemLink id="sakuramemorial:permafrost_pantheon_multiplication_unit" /> *（安裝數據能源時可用，滿配溟瀚聖殿合成；對應配方 `2×` 產出／`1.5×` 耗電）*

- **聯網方式（成型非必填，連網必填）**：右鍵 <ItemLink id="sakuramemorial:permafrost_pantheon_link_unit" /> 放入配對好的**量子糾纏奇點**（可與 AE2 量子橋或其他多方塊的鏈結單元配對；佔 **1 個 AE 頻道**、`22 AE/t`）。
- **區塊載入（選填）**：安裝 <ItemLink id="sakuramemorial:permafrost_pantheon_anchor_unit" />，成型且在線時僅強制載入聖殿所佔區塊（`80 + n(n+1)/2 AE/t`，短暫斷電保有 10 秒緩衝）。
- **樣板自動上傳**：裝上 <ItemLink id="sakuramemorial:permafrost_pantheon_upload_unit" /> 後可自動拉取 ME 網路中的合法處理樣板，並解鎖樣板編碼終端（含無線終端）的**上傳至聖殿**按鈕。

---

## 第三步：單元擺放與支援加工範圍

### 1. 北側「凜冬王座」主祭壇（面對核心由左到右）
- **前排**：`[ 聯動槽 ] [ 流體輸入 ] [ 物品輸入 ] [ 永凍聖殿核心 ] [ 物品輸出 ] [ 流體輸出 ] [ 聯動槽 ]`
- **上排**：`[ 核心槽 ] [ 核心槽 ] [ 核心槽 ] [ 冰晶稜光塊 ] [ 核心槽 ] [ 核心槽 ] [ 核心槽 ]`
- 4 個輸入／輸出接口位置可用**空白單元**或**永凍聖殿外殼**代替。
- **嚴格滿配終局配方**：
  - 合成 <ItemLink id="sakuramemorial:genesis_codex" /> 時，須滿足速度／並行／線程**全為溟瀚階以上**、整座聖殿 **0 空白單元**、**288 格神龕全數填滿**樣板／模塊／催化劑單元，且 **4 個接口位全部換成永凍聖殿外殼**。
  - 合成 <ItemLink id="sakuramemorial:creative_sakura_memorial_cell" /> 或 <ItemLink id="ae2:creative_energy_cell" /> 須滿足相同滿配規則，且速度／並行／線程**全為創世級**（創造元件需 `1` 本創世原典、全部 `12` 種專屬源質各 `65,536`、`幻憶秘閣環境精華無限單元` 與 `幻憶秘閣聖構無限單元` 各 `1` 座；詳見 **[創世原典](../materials/genesis.md)**）。

### 2. 四象限雙層冰晶神龕迴廊（4 區 × 72 格 = 共 288 格）
- 聖殿四個象限各設一座 `1F + 2F` 雙層神龕迴廊（每區包含兩面正交的 `6×3` 牆面，每層僅 3 格高免跳躍即可輕鬆點擊，並附四座對稱冰梯直通二樓；四區合計 **288 格共享槽位**）。
- 可自由混裝**樣板單元**（每顆 54 格，上限可達 `15,552` 張樣板）、**模塊單元**（54 格）、**催化劑單元**（54 格，可放入配方中不消耗的催熟水晶、種子、樹苗、模具等催化物，寫樣板時就不用塞入或回收）或**空白單元**，所有格子必須填滿。
- **樣板異常診斷**：打開樣板單元時，異常樣板會以彩色邊框標示（**紅框**＝不支援、**黃框**＝缺少對應模塊、**橘框**＝缺少對應催化劑）；按住 **Shift** 可查看原始樣板。
- **跨模組特殊樣板相容**：永凍聖殿可直接放入常見 AE2 附屬模組的特殊處理樣板（例如高級處理樣板、共鳴樣板、過載樣板、萬象樣板）並視同一般處理樣板執行；使用過載樣板時若輸入或輸出開啟忽略附加資料，聖殿也會依該設定進行比對；使用萬象樣板處理純流體或化學品配方時，會自動相容以 1B（1,000 mB）為倍數對齊的配方數量。
- **全能加工範圍**：支援所有永凍聖殿專屬配方（含物品、流體、特殊材料與通用機械化學品）、各模塊型繁櫻機器（繁櫻聚能儀、繁櫻凝能儀、繁櫻汐影儀、繁櫻碎星儀除外）、內建繁櫻混合儀／繁櫻灌裝站／繁櫻真空站配方、繁櫻百匯儀交易、繁櫻共鳴儀轉換與跨模組模塊配方。一般不需要模塊的配方可直接執行，不需額外放入空白模塊。
- **配方階級門檻**：部分高階專屬配方要求速度、並行與線程三項單元皆達到指定階級以上，可在 JEI 中查看對應需求。
- 內建 5 種後期基礎材料**批量量產配方**（繁櫻水晶塊 ×32、繁櫻珍珠塊 ×32、繁櫻塊 ×32、霜華靈髓塊 ×32、星宇塊 ×16）。

| 階級 | 速度（單次耗時） | 並行上限 | 同時任務數（線程） |
| :--- | :---: | :---: | :---: |
| 無單元（基礎） | `12.5 秒` | `64` | `1` |
| **繁櫻階** | `10 秒` | `256` | `4` |
| **霜華階** | `8 秒` | `2,048` | `16` |
| **星宇階** | `5 秒` | `16,384` | `64` |
| **幻憶階** | `2.5 秒` | `262,144` | `256` |
| **奇蹟階** | `0.25 秒` | `1,048,576` | `1,024` |
| **溟瀚階** | `0.05 秒`（`1t`） | 近乎無限 | 極高 |
| **創世級** | **瞬間完成（一般產物 ×4）** | 無限級 | 無限級 |

---

## 第四步：創世速度 ×4 與豁免清單

安裝**創世速度單元**後，一般合法樣板會跳過等待並產出 **4 倍**結果。以下產物固定維持 **1 倍**：
1. <ItemLink id="sakuramemorial:genesis_codex" />
2. 任意多方塊的創世級單元、<ItemLink id="sakuramemorial:energy_cell_genesis" /> 以及四種創世級升級卡（加速／並行／能量／容量）
3. <ItemLink id="sakuramemorial:creative_sakura_memorial_cell" />
4. 物品 ID 中含有 `creative` 的創造級產物

---

## 第五步：供電、防護與特效開關

- **ME 網路供電與保留電量**：永凍聖殿直接使用相連 ME 網路的電量，核心介面左側欄（`[?] → [介面高度] → [特效] → [ME 保留電量]`）可設定**至少保留的 AE 電量**，只有超過保留線的部分才會用於合成，避免基地斷電。
- **合成核心優先**：樣板加工完成後會優先直接交付給等待中的 AE2 合成核心（含織夢星盤子核心），多餘產物才會存入 ME 儲存。
- **原地替換與生怪防護**：手持任意相容的聖殿單元右鍵空白單元或外殼佔位格即可直接原地替換；成型後的聖殿也會自動阻止敵對與可反擊中立生物在範圍內及頂部生成。
- **特效開關**：可在核心介面開關光柱與粒子特效；但成型時中央祭壇預留空間仍必須保持淨空。
- **排查方式**：右鍵核心或用 Jade 查看，會顯示精確的缺漏座標或單元衝突提示。
