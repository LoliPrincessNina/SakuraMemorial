---
navigation:
  title: 繁櫻幻夢仙境
  icon: sakuramemorial:sakura_wonderland_core
  parent: sakuramemorial/multiblocks/index.md
  position: 5
item_ids:
  - sakuramemorial:sakura_wonderland_border_block
  - sakuramemorial:sakura_wonderland_border_barrier
  - sakuramemorial:sakura_wonderland_core
  - sakuramemorial:sakura_wonderland_blank_unit
  - sakuramemorial:sakura_wonderland_pattern_unit
  - sakuramemorial:sakura_wonderland_upload_unit
  - sakuramemorial:sakura_wonderland_link_unit
  - sakuramemorial:sakura_wonderland_anchor_unit
  - sakuramemorial:sakura_wonderland_speed_unit_sakura
  - sakuramemorial:sakura_wonderland_speed_unit_glacial
  - sakuramemorial:sakura_wonderland_speed_unit_astral
  - sakuramemorial:sakura_wonderland_speed_unit_memorial
  - sakuramemorial:sakura_wonderland_speed_unit_miracle
  - sakuramemorial:sakura_wonderland_speed_unit_fathomless
  - sakuramemorial:sakura_wonderland_speed_unit_genesis
  - sakuramemorial:sakura_wonderland_parallel_unit_sakura
  - sakuramemorial:sakura_wonderland_parallel_unit_glacial
  - sakuramemorial:sakura_wonderland_parallel_unit_astral
  - sakuramemorial:sakura_wonderland_parallel_unit_memorial
  - sakuramemorial:sakura_wonderland_parallel_unit_miracle
  - sakuramemorial:sakura_wonderland_parallel_unit_fathomless
  - sakuramemorial:sakura_wonderland_parallel_unit_genesis
  - sakuramemorial:sakura_wonderland_thread_unit_sakura
  - sakuramemorial:sakura_wonderland_thread_unit_glacial
  - sakuramemorial:sakura_wonderland_thread_unit_astral
  - sakuramemorial:sakura_wonderland_thread_unit_memorial
  - sakuramemorial:sakura_wonderland_thread_unit_miracle
  - sakuramemorial:sakura_wonderland_thread_unit_fathomless
  - sakuramemorial:sakura_wonderland_thread_unit_genesis
---
# 繁櫻幻夢仙境

<Row gap="6">
  <ItemImage id="sakuramemorial:sakura_wonderland_core" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_pattern_unit" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_upload_unit" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_speed_unit_genesis" scale="2" />
  <ItemImage id="sakuramemorial:sakura_wonderland_border_block" scale="2" />
</Row>

**繁櫻幻夢仙境** 是一座 `47 × 48 × 47` 的終局分子裝配矩陣（瘋帽匠的繁櫻午茶亭），最多可放入 **`15,552` 張分子裝配樣板**（四座 L 形撲克花色花廊，共 **`288` 格**樣板單元槽），並支援自動上傳樣板、泣雪催化與副產繁櫻幻憶。

---

## 第一步：邊界方塊、聯網與區塊載入

- **邊界方塊與透明結界**：免疫爆炸與凋零，生存模式下需使用已充能的 <ItemLink id="sakuramemorial:cosmilite_omni_tool" /> 才能破壞；手持工具或邊界結界時可看見結界輪廓。
- **單一入口與封閉穹頂**：穹頂由邊界結界完整封閉，僅正面留有入口；結構木柱使用去皮櫻花原木以防止誤去皮。
- **中央祭壇（核心周圍 8 格可互換槽）**：圍繞 <ItemLink id="sakuramemorial:sakura_wonderland_core" /> 的 **8 個槽位**完全可以自由互換，依需求放入**速度、並行、線程、上傳、鏈結、錨點單元**（每類至多 **1 顆**），空位請填入**空白單元**或**邊界方塊**：
  - **聯網方式（成型非必填，連網必填）**：右鍵 <ItemLink id="sakuramemorial:sakura_wonderland_link_unit" /> 放入配對好的**量子糾纏奇點**即可接入 ME 網路（唯一聯網方式，佔 **1 個 AE 頻道**、`22 AE/t`）。
  - **區塊載入（選填）**：安裝 <ItemLink id="sakuramemorial:sakura_wonderland_anchor_unit" />，成型且在線時僅強制載入仙境所佔區塊（`80 + n(n+1)/2 AE/t`，短暫斷電保有 10 秒緩衝）。
- **左側欄按鈕**：`[?]（GuideME）` → `[介面高度]` → `[特效]` → `[ME 保留電量]` → `[泣雪催化]` → `[清除非法樣板]`；預留的中央特效空間在成型時需保持淨空。

---

## 第二步：花廊槽位與快捷操作

- **花廊牆（共 288 格）**：四象限八面 `9×4` 花廊共可放置 `288` 顆 <ItemLink id="sakuramemorial:sakura_wonderland_pattern_unit" />（每顆 **54 張**分子裝配樣板，支援工作台、切石、鍛造等分子裝配樣板，合計 **`15,552` 張**），會自動顯示在 AE 樣板訪問終端。
- **快速投樣與終端上傳**：可將編碼好的樣板直接點入核心介面的快速投入槽自動分配到空位（自動跳過去重）；裝有上傳單元時，也可在樣板編碼終端（含無線終端）點擊**上傳至仙境**按鈕一鍵上傳。
- **原地替換與快捷開啟**：手持相容單元右鍵空白單元或邊界方塊即可原地替換；右鍵任意成型功能單元（樣板與鏈結單元除外）皆可直接開啟核心介面。

---

## 第三步：單元數值表

所有仙境方塊皆在 [永凍聖殿](permafrost_pantheon.md) 合成：邊界方塊、透明結界、空白單元、樣板單元（需 1 個繁櫻幻憶樣板供應器）、上傳單元、鏈結單元與錨點單元只需**基礎聖殿**；**核心**需**幻憶階**聖殿；**繁櫻～溟瀚階**效能單元須對應**同階聖殿**，**創世級**則需**創世級滿配聖殿**。

| 階級 | 單次耗時 | 並行上限 | 同時任務數（線程） | 合成地點 |
| :--- | :---: | :---: | :---: | :---: |
| 空白單元 | `10 秒` | `1` | `1` | 永凍聖殿（基礎） |
| **繁櫻階** | `5 秒` | `64` | `4` | 永凍聖殿（繁櫻階） |
| **霜華階** | `2.5 秒` | `512` | `16` | 永凍聖殿（霜華階） |
| **星宇階** | `1.25 秒` | `4,096` | `64` | 永凍聖殿（星宇階） |
| **幻憶階** | `0.5 秒` | `32,768` | `256` | 永凍聖殿（幻憶階） |
| **奇蹟階** | `0.25 秒` | `262,144` | `1,024` | 永凍聖殿（奇蹟階） |
| **溟瀚階** | `0.05 秒`（`1t` 直出） | 近乎無限 | 極高 | 永凍聖殿（溟瀚階） |
| **創世級** | **瞬間完成（一般產物 ×4）** | 無限級 | 無限級 | 永凍聖殿（創世滿配；`1` 本創世原典 + 對應溟瀚階單元） |

> ⚠️ 安裝**創世速度單元**時，<ItemLink id="sakuramemorial:genesis_codex" />、任意創世級多方塊單元、<ItemLink id="sakuramemorial:energy_cell_genesis" />、四種創世級升級卡、<ItemLink id="sakuramemorial:creative_sakura_memorial_cell" /> 以及 ID 含 `creative` 的創造級產物固定維持 **1 倍**產量。

---

## 第四步：泣雪催化、耗電、防護與自動上傳

- **泣雪催化**：開啟後，對空白～奇蹟階單元每啟動一個新線程／批次消耗 **`100` 泣霜結晶**，將速度、並行與線程效果提升一階（泣霜結晶不足時會自動恢復原階；溟瀚階與創世級不消耗）。
- **耗電與 ME 保留電量**：核心待機消耗 `100 AE/t`（另加鏈結 `+22 AE/t` 與錨點 `+80 + n(n+1)/2 AE/t`），每次合成消耗 `10 AE`；核心介面可設定**至少保留的 AE 電量**，只有高於保留線的電量會被用於合成。
- **副產物**：每完成 `64` 次合成，會自動向 ME 網路注入 `1,000` 繁櫻幻憶。
- **自動上傳、白名單樣板轉移、清理與生怪防護**：裝上 <ItemLink id="sakuramemorial:sakura_wonderland_upload_unit" /> 後會在 ME 庫存變化時自動把可用的分子裝配樣板拉入空槽並跳過重複樣板。若你原本已把樣板放在其他供應器中，可以在核心介面左側點選**「白名單樣板轉移」**按鈕，填寫允許拉取的模組 ID（以逗號分隔，例如 `ae2,extendedae,ae2cs`）並可設定每 tick 轉移速度（預設 `16`，上限 `1,024`），即可將這些模組供應器內可用的分子裝配樣板安全移入仙境（轉移期間會在介面與 Jade 顯示即時進度，轉完後自動消失），同時避免誤動其他多方塊機器。若資料包變動導致樣板失效，可在核心或樣板單元介面點選**「清除非法樣板」**一鍵取出。成型後的仙境也會自動阻止敵對與中立生物在範圍內及頂部生成。

---

## 第五步：前往「愛麗絲夢遊仙境」
當已成型的繁櫻幻夢仙境，其**速度、並行與執行緒單元**皆實體達到**幻憶階**以上時，把一隻**仙境白兔**（使用 <ItemLink id="sakuramemorial:white_rabbit_egg" /> 召喚）帶進涼亭，並在核心周圍擺放一張**粉紅色床**。無論白天或黑夜，右鍵躺上粉紅色床即可隨著白兔入夢進入全新維度 **愛麗絲夢遊仙境**！詳情請見 [愛麗絲夢遊仙境](../alice_in_wonderland/index.md)。
