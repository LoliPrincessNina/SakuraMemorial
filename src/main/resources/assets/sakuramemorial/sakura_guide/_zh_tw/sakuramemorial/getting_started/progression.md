---
navigation:
  title: 進度路線圖
  icon: sakuramemorial:sakura_memorial_alloy
  parent: sakuramemorial/getting_started/index.md
  position: 4
---
# 進度路線圖

不知道下一步做什麼？照著這張「路線圖」走，就不會迷路。整個模組大致分成 **五個階段**。

---

## 🌱 第一階段：櫻花起步
**目標：做出繁櫻機器核心，以及第一批機器。**

1. 繁櫻染料 → 繁櫻錠 → 繁櫻琉璃 → <ItemLink id="sakuramemorial:sakura_machine_core" />（見 [第一步](first_steps.md)）
2. 取得 <ItemLink id="sakuramemorial:astral_ingot" />。
3. 做出 <ItemLink id="sakuramemorial:blank_module" /> 與 <ItemLink id="sakuramemorial:sakura_forger" />。

**這個階段能做的機器**（都使用「繁櫻機器核心 + 星宇錠」）：

| 機器 | 推薦度 | 用途 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_forger" /> | ⭐⭐⭐ 必做 | 製作所有功能模塊 |
| <ItemLink id="sakuramemorial:sakura_refluentor" /> | ⭐⭐⭐ 必做 | 染色、充能、注能，產出後續所有材料 |
| <ItemLink id="sakuramemorial:sakura_polymerizer" /> | ⭐⭐⭐ 必做 | 合成繁櫻幻憶合金、AE2 處理器 |
| <ItemLink id="sakuramemorial:sakura_generator" /> | ⭐⭐ | 燒燃料發電 |
| <ItemLink id="sakuramemorial:sakura_mixer" /> | ⭐ | 自動釀造藥水 |
| <ItemLink id="sakuramemorial:sakura_bottling_station" /> | ⭐ | 自動裝桶／裝瓶 |
| <ItemLink id="sakuramemorial:sakura_tideveil" /> | ⭐ | 自動釣魚 |
| <ItemLink id="sakuramemorial:sakura_harmonizer" /> | ⭐ | 統一不同模組的同種金屬 |
| <ItemLink id="sakuramemorial:sakura_emporium" /> | ⭐ | 自動和村民交易 |

---

## 💎 第二階段：凝能與合金
**目標：做出 <ItemLink id="sakuramemorial:sakura_memorial_alloy" />。**

1. 在繁櫻迴流儀裝上 <ModuleLink group="sakuramemorial:dyeing" />：
   - 繁櫻染料 + 地獄石英（或賽特斯石英水晶）→ <ItemLink id="sakuramemorial:sakura_crystal" />
   - 繁櫻染料 + 終界珍珠 → <ItemLink id="sakuramemorial:sakura_pearl" />
2. 把繁櫻錠、繁櫻水晶、繁櫻珍珠拿去 **充能**（AE2 充能器，或繁櫻迴流儀裝 <ModuleLink group="ae2:charger" />），得到三種 **凝能** 材料。
3. 在繁櫻匯鑄儀放 **空白模塊**，投入 **4 凝能繁櫻錠 + 4 凝能繁櫻水晶 + 4 凝能繁櫻珍珠** → 1 個 **繁櫻幻憶合金**！

---

## ✨ 第三階段：處理器與幻憶核心
**目標：透過繁櫻匠作站做出 <ItemLink id="sakuramemorial:sakura_memorial_machine_core" />。**

1. **壓印模板**：挖掘 AE2 隕石中的 **神秘方塊** 時會額外掉落 <ItemLink id="sakuramemorial:sakura_memorial_press" /> 與 <ItemLink id="sakuramemorial:enlightened_astral_press" />（也可以合成）。
2. **輝光星宇錠**：繁櫻迴流儀裝 <ModuleLink group="sakuramemorial:enlightening" />，把星宇錠變成 <ItemLink id="sakuramemorial:enlightened_astral_ingot" />。
3. **印刷電路**：在 AE2 壓印器中，用壓印模板壓印繁櫻幻憶合金與輝光星宇錠。
4. **處理器**：在 AE2 壓印器（或繁櫻匯鑄儀 + <ModuleLink group="ae2:processor" />）把兩種印刷電路 + <ItemLink id="sakuramemorial:glacial_prism" /> 組成 <ItemLink id="sakuramemorial:sakura_memorial_processor" />。
5. **幻憶琉璃**：繁櫻迴流儀染色：繁櫻染料 + 繁櫻琉璃 + 4 繁櫻幻憶合金 → <ItemLink id="sakuramemorial:sakura_memorial_riuri" />。
6. 在 **[繁櫻匠作站](../machines/sakura_forger.md)** 用 **霜櫻晶核** 等材料鍛造 **繁櫻幻憶機器核心**。

<RecipeFor id="sakuramemorial:sakura_memorial_machine_core" />

詳見 [電路、處理器與壓印模板](../materials/circuits.md)。

---

## 🌌 第四階段：高階機器與無限擴張
**使用「繁櫻幻憶機器核心」在 [繁櫻匠作站](../machines/sakura_forger.md) 製作的高階機器（`1M`～`256M` 儲存組件與 `T1～T3` 升級卡也都在這裡製作）：**

| 機器 | 用途 |
| :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_calciner" /> | 16 格同時燒煉的超級熔爐 |
| <ItemLink id="sakuramemorial:sakura_disintegrator" /> | 粉碎、分解 |
| <ItemLink id="sakuramemorial:sakura_synthesizer" /> | 壓印、壓縮、塑形 |
| <ItemLink id="sakuramemorial:sakura_phasor" /> | 熔融、凝固、各種相變 |
| <ItemLink id="sakuramemorial:sakura_germinator" /> | 種水晶、種植物 |
| <ItemLink id="sakuramemorial:sakura_collapsor" /> | 物質球、奇點 |
| <ItemLink id="sakuramemorial:sakura_starbreaker" /> | 16 格並行虛擬方塊破壞與特殊採集 |
| <ItemLink id="sakuramemorial:sakura_galvanizer" /> | 32 格平行充電 |
| <ItemLink id="sakuramemorial:sakura_vacuum_station" /> | 自動倒空容器 |
| <ItemLink id="sakuramemorial:sakura_dreamweaver" /> | 旗艦級多功能機器 |
| <ItemLink id="sakuramemorial:sakura_fabricator" /> | 9×9 巨型合成機 |
| <ItemLink id="sakuramemorial:sakura_memorial_drive" /> | 40 格 ME 驅動器 |
| <ItemLink id="sakuramemorial:sakura_memorial_pattern_provider" /> | 54 格 ME 樣板供應器 |
| <ItemLink id="sakuramemorial:sakura_memorial_interface" /> | 36 格 ME 接口 |

---

## ⛩️ 第五階段：信仰聖物與四大副產多方塊
**完成小型機器時代後，依序解鎖多方塊進度階梯：**

1. 在 **[繁櫻織夢儀](../machines/sakura_dreamweaver.md)** 凝成 <ItemLink id="sakuramemorial:acolyte_relic" />，並搭配 <ItemLink id="sakuramemorial:energy_cell_memorial" /> 製作 <ItemLink id="sakuramemorial:sakura_fabricator" /> 與 <ItemLink id="sakuramemorial:permafrost_pantheon_core" />。
2. 建造基礎 **[永凍聖殿](../multiblocks/permafrost_pantheon.md)**，再依序於前一階聖殿祝聖下一階 **[信仰聖物](../materials/relics.md)**：<ItemLink id="sakuramemorial:sakura_relic" /> → <ItemLink id="sakuramemorial:glacial_relic" /> → <ItemLink id="sakuramemorial:astral_relic" /> → <ItemLink id="sakuramemorial:memorial_relic" />。
3. 達到**幻憶階**後可建造**[星界聚能塔](../multiblocks/astral_convergence_spire.md)**（副產**天霆電弧**）、**[織夢星盤](../multiblocks/somnium_planisphere.md)**（副產**星河殘夢**）與**[繁櫻幻夢仙境](../multiblocks/sakura_wonderland.md)**（副產**繁櫻幻憶**），搭配永凍聖殿本身的**眾生願力**，開始在幻憶階聖殿釀造 <ItemLink id="sakuramemorial:liquid_memory_bucket" />、增殖 <ItemLink id="sakuramemorial:miracle_matter" /> 並製作 <ItemLink id="sakuramemorial:miracle_relic" />！
4. 之後邁向 **`奇蹟階`**（解鎖 `奇蹟硬幣`、`無線幻憶終端`、`幻憶秘閣核心` 與各類無限磁盤）、**`溟瀚階`**（`溟瀚銘印`、<ItemLink id="sakuramemorial:infinite_cell_sakura_memorial" />、<ItemLink id="sakuramemorial:infinite_cell_voltaic_surge" />、<ItemLink id="sakuramemorial:infinite_cell_cosmic_reverie" />、<ItemLink id="sakuramemorial:infinite_cell_mortal_devotion" /> 與 <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_monument" />），最終以 **`創世原典`** 登頂 **`創世級`**！

詳見：[7 階升級卡](../upgrades/index.md)、[7 階能量單元](../machines/sakura_energy_cells.md)、[無限磁盤](../tools/infinite_cells.md) 與 [大型多方塊結構](../multiblocks/index.md)。🌸
