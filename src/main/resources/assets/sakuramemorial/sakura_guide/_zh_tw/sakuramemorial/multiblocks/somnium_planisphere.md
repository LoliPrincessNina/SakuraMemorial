---
navigation:
  title: 織夢星盤
  icon: sakuramemorial:somnium_planisphere_core
  parent: sakuramemorial/multiblocks/index.md
  position: 4
item_ids:
  - sakuramemorial:somnium_planisphere_casing
  - sakuramemorial:somnium_planisphere_core
  - sakuramemorial:somnium_planisphere_blank_unit
  - sakuramemorial:somnium_planisphere_storage_unit_sakura
  - sakuramemorial:somnium_planisphere_storage_unit_glacial
  - sakuramemorial:somnium_planisphere_storage_unit_astral
  - sakuramemorial:somnium_planisphere_storage_unit_memorial
  - sakuramemorial:somnium_planisphere_storage_unit_miracle
  - sakuramemorial:somnium_planisphere_storage_unit_fathomless
  - sakuramemorial:somnium_planisphere_storage_unit_genesis
  - sakuramemorial:somnium_planisphere_parallel_unit_sakura
  - sakuramemorial:somnium_planisphere_parallel_unit_glacial
  - sakuramemorial:somnium_planisphere_parallel_unit_astral
  - sakuramemorial:somnium_planisphere_parallel_unit_memorial
  - sakuramemorial:somnium_planisphere_parallel_unit_miracle
  - sakuramemorial:somnium_planisphere_parallel_unit_fathomless
  - sakuramemorial:somnium_planisphere_parallel_unit_genesis
  - sakuramemorial:somnium_planisphere_thread_unit
  - sakuramemorial:somnium_planisphere_link_unit
  - sakuramemorial:somnium_planisphere_anchor_unit
  - sakuramemorial:somnium_planisphere_ignore_component_unit
---
# 織夢星盤

<Row gap="6">
  <ItemImage id="sakuramemorial:somnium_planisphere_core" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_casing" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_storage_unit_genesis" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_parallel_unit_genesis" scale="2" />
  <ItemImage id="sakuramemorial:somnium_planisphere_thread_unit" scale="2" />
</Row>

**織夢星盤** 是一座 `47 × 44 × 47` 的開放式銀河紫星晷造型 **AE2 動態分裂合成核心**，並支援**循環自動合成**。只需要這一座結構，就能依照下單需求自動分裂出獨立子核心，而且純電驅動、不需冷卻液。

---

## 第一步：結構、聯網與區塊載入

1. **中央懸浮星盤主控與橋口核心槽（8 格可互換核心槽）**：<ItemLink id="sakuramemorial:somnium_planisphere_core" /> 搭乘精緻的懸浮小星舟鎮守在中央星雲水池正上方（站在二樓中空圓環四方的水晶護欄邊即可直接右鍵開啟介面，免搭橋也免飛行）。二樓四座主星橋橋口兩側共有 **8 格可自由互換的核心槽**（對稱分布，走路即可輕鬆替換），依需求放入**並行單元、線程單元、鏈結單元**（上限 1 個）與**錨點單元**（上限 1 個），空位以**空白單元**或**織夢星盤外殼**補齊：
   - **聯網方式（成型非必填，連網必填）**：右鍵 <ItemLink id="sakuramemorial:somnium_planisphere_link_unit" /> 放入配對好的**量子糾纏奇點**即可接入 ME 網路（唯一聯網方式，佔 **1 個 AE 頻道**、`22 AE/t`）。
   - **區塊載入（選填）**：安裝 <ItemLink id="sakuramemorial:somnium_planisphere_anchor_unit" />，成型且在線時僅強制載入星盤所佔區塊（`80 + n(n+1)/2 AE/t`，短暫斷電保有 10 秒緩衝）。
2. **雙區槽位配置（共 64 格）**：
   - **上層中空圓環觀星台（16 座星晶基座）**：環繞中央銀河星池的 `16` 座對稱蓮萼基座。
   - **外圈低矮弧形護牆（48 格雙聯拱龕）**：四個象限各 `6` 組雙格拱龕，提供充足空間放置大量 <ItemLink id="sakuramemorial:somnium_planisphere_ignore_component_unit" />。
   - 兩區槽位皆可自由混放**算力單元**、<ItemLink id="sakuramemorial:somnium_planisphere_ignore_component_unit" /> 或 <ItemLink id="sakuramemorial:somnium_planisphere_blank_unit" />；全結構算力總和須嚴格低於目前最高階的下一階上限。
3. **介面操作與中央星核**：
   - **左側欄按鈕**：`[?]（GuideME）` → `[介面高度]` → `[特效]` → `[下單模式]` → `[+ 新建訂單]` → `[全部取消]`（3.5 秒內連點兩次取消全部子核心）。
   - **快捷與循環合成**：右鍵任意成型功能單元（鏈結單元除外）皆可開啟狀態介面，可單獨暫停／繼續或取消子核心；AE2 合成終端也會在星盤為唯一可用核心時自動跳轉至星盤下單介面，支援循環合成計畫、無限與創造儲存元件辨識，以及過載樣板開啟忽略耐久度、附魔等附加資料（NBT）時的輸入輸出比對。
   - **混搭護欄與動線**：四座主星橋兩側配有連續的**星宇牆**護欄，二樓中空圓環內圈配有連續的**繁櫻水晶牆**護欄，四個對角角落設有階梯可安全往返一樓星盤廣場與外圈步道。
   - 中央預留的特效空間在成型時需保持淨空。

---

## 第二步：功能單元數值與規則

所有織夢星盤組件皆在 [永凍聖殿](permafrost_pantheon.md) 合成：外殼、空白單元、鏈結單元、錨點單元與無視組件單元只需**基礎聖殿**；**核心**需**幻憶階**聖殿與 `聖徒·幻憶聖匣`；**線程單元**需**奇蹟階**聖殿與 `神諭·奇蹟聖冕`；**繁櫻階～奇蹟階**算力與並行單元須對應**同階聖殿與對應信仰聖物**；**溟瀚階**需 `溟瀚銘印`；**創世級**升級則需**創世級滿配聖殿**（`1` 本 <ItemLink id="sakuramemorial:genesis_codex" /> + 對應溟瀚階單元）。

> 🌌 **專屬副產源質 — 星河殘夢**：織夢星盤每向機器發配 **`64` 組** 樣板材料（對應 64 次樣板產出），會自動向 ME 網路注入 **`1,000` 星河殘夢**（可在伺服器設定調整）。

### 1. 算力單元
| 等級 | 單顆算力 | 執行時扣減 | 疊加規則（全結構算力總和） |
| :--- | :---: | :---: | :--- |
| 繁櫻階 | `256 MB` | 是 | 嚴格小於 `< 64 GB` |
| 霜華階 | `64 GB` | 是 | 嚴格小於 `< 256 TB` |
| 星宇階 | `256 TB` | 是 | 嚴格小於 `< 64 PB` |
| 幻憶階 | `64 PB` | 是 | 嚴格小於 `< 約 9.22 EB` |
| 奇蹟階 | `8 EB` | 是 | 嚴格小於 `< 約 9.22 EB`（最多 1 顆奇蹟階單元） |
| 溟瀚階 | **無限算力池** | **否** | **互斥：全結構限放 1 顆** |
| 創世級 | **無限算力池** | **否** | **互斥：全結構限放 1 顆** |

### 2. 並行單元（只取最高階，不疊加）
| 無單元 | 繁櫻階 | 霜華階 | 星宇階 | 幻憶階 | 奇蹟階 | 溟瀚階 | 創世級 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| `64` | `1,024` | `16,384` | `262,144` | `4,194,304` | `67,108,864` | 近乎無限 | 無限級 |

### 3. 線程單元
- **未安裝**：最多同時執行 **4** 個獨立合成任務。
- **安裝 <ItemLink id="sakuramemorial:somnium_planisphere_thread_unit" />**：可同時執行幾乎無上限的合成任務（線程單元只有單一階級）。

### 4. 無視組件單元與特殊配方處理
- **安裝 <ItemLink id="sakuramemorial:somnium_planisphere_ignore_component_unit" />**：右鍵開啟 **54 格白名單**（支援手持點擊、Shift+點擊背包物品或直接從 JEI 拖入；本模組所有模塊無法加入）。星盤在合成白名單內的物品時，會忽略耐久度、附魔等組件（NBT），只要物品種類正確就會自動發配與回收——非常適合需要**扣工具耐久**（例如工程師錘敲金屬板）的自動合成。
- **剩餘容器與不消耗催化劑**：像水桶、水瓶等合成後留下的容器會自動歸還至 ME 網路；若配方使用**完全不消耗耐久的催化劑**（例如大師灌注水晶）並交由 [繁櫻幻夢仙境](sakura_wonderland.md) 執行，只要備好 1 顆催化劑，星盤就會依仙境的並行上限一次同時完成多筆合成。

---

## 第三步：耗電與防護說明

- **核心待機**：固定 **`100 AE/t`**（`2,000 AE／秒`）。
- **核心運作中**：同時有 `N` 個任務時，消耗 **`6,400 × N AE/t`**（`128,000 × N AE／秒`，取代待機耗電）。
- **額外單元維持費**：安裝鏈結單元額外 `+22 AE/t`，安裝錨點單元額外 `+80 + n(n+1)/2 AE/t`。
- **生怪防護與排查**：成型後的星盤會自動阻止敵對與中立生物在範圍內及頂部生成；若顯示未成型，右鍵控制器或用 Jade 查看即可看到缺漏方塊、阻擋位置或算力互斥提示。
