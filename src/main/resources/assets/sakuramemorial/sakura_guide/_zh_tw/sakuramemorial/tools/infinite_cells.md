---
navigation:
  title: 無限磁盤
  icon: sakuramemorial:infinite_cell_water
  parent: sakuramemorial/tools/index.md
  position: 9
item_ids:
  - sakuramemorial:infinite_cell_water
  - sakuramemorial:infinite_cell_lava
  - sakuramemorial:infinite_cell_milk
  - sakuramemorial:infinite_cell_powder_snow
  - sakuramemorial:infinite_cell_gravel
  - sakuramemorial:infinite_cell_dirt
  - sakuramemorial:infinite_cell_sand
  - sakuramemorial:infinite_cell_clay_ball
  - sakuramemorial:infinite_cell_mud
  - sakuramemorial:infinite_cell_cobblestone
  - sakuramemorial:infinite_cell_cobbled_deepslate
  - sakuramemorial:infinite_cell_andesite
  - sakuramemorial:infinite_cell_diorite
  - sakuramemorial:infinite_cell_granite
  - sakuramemorial:infinite_cell_tuff
  - sakuramemorial:infinite_cell_calcite
  - sakuramemorial:infinite_cell_netherrack
  - sakuramemorial:infinite_cell_blackstone
  - sakuramemorial:infinite_cell_obsidian
  - sakuramemorial:infinite_cell_end_stone
  - sakuramemorial:infinite_cell_ice
  - sakuramemorial:infinite_cell_snowball
  - sakuramemorial:infinite_cell_glacial_aether
  - sakuramemorial:infinite_cell_liquid_memory
  - sakuramemorial:infinite_cell_dyes
  - sakuramemorial:infinite_cell_concrete
  - sakuramemorial:infinite_cell_cherry_log
  - sakuramemorial:infinite_cell_cherry_leaves
  - sakuramemorial:infinite_cell_cherry_sapling
  - sakuramemorial:infinite_cell_pink_petals
  - sakuramemorial:infinite_cell_sky_stone_dust
  - sakuramemorial:infinite_cell_matter_ball
  - sakuramemorial:infinite_cell_singularity
  - sakuramemorial:infinite_cell_blank_pattern
  - sakuramemorial:infinite_cell_sakura_memorial
  - sakuramemorial:infinite_cell_voltaic_surge
  - sakuramemorial:infinite_cell_cosmic_reverie
  - sakuramemorial:infinite_cell_mortal_devotion
  - sakuramemorial:infinite_cell_astral_dust
  - sakuramemorial:infinite_cell_chrono_echo
  - sakuramemorial:infinite_cell_ethereal_haze
  - sakuramemorial:infinite_cell_weeping_rime
  - sakuramemorial:infinite_cell_abyssal_dread
  - sakuramemorial:infinite_cell_vitality_prima
  - sakuramemorial:infinite_cell_blight_ichor
  - sakuramemorial:infinite_cell_radiant_gleam
  - sakuramemorial:infinite_cell_oxygen
  - sakuramemorial:infinite_cell_hydrogen
  - sakuramemorial:infinite_cell_chlorine
  - sakuramemorial:infinite_cell_steam
  - sakuramemorial:infinite_cell_brine
  - sakuramemorial:infinite_cell_sodium
  - sakuramemorial:custom_infinite_cell
---
# 無限磁盤

<Row gap="6">
  <ItemImage id="sakuramemorial:infinite_cell_water" scale="2" />
  <ItemImage id="sakuramemorial:infinite_cell_cobblestone" scale="2" />
  <ItemImage id="sakuramemorial:infinite_cell_dyes" scale="2" />
  <ItemImage id="sakuramemorial:infinite_cell_singularity" scale="2" />
  <ItemImage id="sakuramemorial:custom_infinite_cell" scale="2" />
</Row>

**無限磁盤** 可以讓你的 ME 網路以 **零耗電** 無限供應常見基礎資源，同時多餘的同種資源匯入網路時也會自動無限回收銷毀，不再塞滿磁盤空間。

## 使用方法
- 放入 **ME 驅動器**、[繁櫻幻憶驅動器](../machines/sakura_memorial_drive.md) 或 **ME 箱子** 即可生效。
- 在終端中會直接顯示 **`∞`**，且 **ME 自動合成** 計算材料時會將其視作無限來源。
- 待機耗電固定為 **`0 AE/t`**。

## 入門款與量產款
只有兩款入門級無限磁盤可以直接在工作台輕鬆合成：
- <ItemLink id="sakuramemorial:infinite_cell_water" />
- <ItemLink id="sakuramemorial:infinite_cell_cobblestone" />

<RecipeFor id="sakuramemorial:infinite_cell_water" />

<RecipeFor id="sakuramemorial:infinite_cell_cobblestone" />

前中期還可以在 [繁櫻構築儀](../machines/sakura_fabricator.md) 中用 `16K` 儲存組件製作兩款多資源磁盤：
- <ItemLink id="sakuramemorial:infinite_cell_dyes" />：投入全部 `16` 色原版染料各 `64` 個。
- <ItemLink id="sakuramemorial:infinite_cell_concrete" />：投入 `256` 沙子、`256` 礫石、<ItemLink id="sakuramemorial:infinite_cell_water" /> 與 <ItemLink id="sakuramemorial:infinite_cell_dyes" /> 各 `1` 個。

中期還可以在 [繁櫻匠作站](../machines/sakura_forger.md) 中製作 <ItemLink id="sakuramemorial:infinite_cell_blank_pattern" />（需要 `256K` 儲存組件、`256` 張空白樣板，以及 `3` 種 AE2 印刷電路板和輝光星宇、繁櫻幻憶 `2` 種印刷電路各 `8` 片）。放入 ME 網路後，樣板編碼終端與幻憶閱覽台都會自動免費拉取無限空白樣板，無須再手動補充。

其餘所有常規內建無限磁盤都需要在 **奇蹟階 [永凍聖殿](../multiblocks/permafrost_pantheon.md)** 中投入 `256M` 儲存組件、`神諭·奇蹟聖冕` 與大量對應資源製成（`無限幻憶靈泉磁盤` 成本更高）；<ItemLink id="sakuramemorial:infinite_cell_sakura_memorial" />、<ItemLink id="sakuramemorial:infinite_cell_voltaic_surge" />、<ItemLink id="sakuramemorial:infinite_cell_cosmic_reverie" /> 與 <ItemLink id="sakuramemorial:infinite_cell_mortal_devotion" /> 則需在 **滿配溟瀚階聖殿** 中投入 **`256M` 單位源質**、**`4` 枚溟瀚銘印** 與 `256M` 儲存組件製成（完整配方請在 JEI 查看）。

## 10 大主題系列與秘閣融合路線
集齊同一主題下的所有無限磁盤後，可以在 **溟瀚階永凍聖殿**（聖構主題需 **滿配溟瀚階聖殿**）中把它們合成為對應的 **幻憶秘閣主題無限單元**，直接裝進 [幻憶秘閣](../multiblocks/mnemosyne_athenaeum.md) 的書牆存儲槽位，省下大量驅動器位置！

| 主題 | 包含的無限磁盤 | 合成後的秘閣無限單元 |
| :--- | :--- | :--- |
| **基礎流體** | 水、熔岩、牛奶、細雪 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_fluids" /> |
| **基礎地貌** | 礫石、泥土、沙子、黏土球、泥巴 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_terrain" /> |
| **基礎石材** | 圓石、深板岩圓石、安山岩、閃長岩、花崗岩、凝灰岩、方解石、地獄石、黑石、黑曜石、終界石 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_stone" /> |
| **基礎冰雪** | 冰、雪球、霜華靈液、幻憶靈泉 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_frost" /> |
| **基礎染料** | <ItemLink id="sakuramemorial:infinite_cell_dyes" />（全部 16 色染料）、<ItemLink id="sakuramemorial:infinite_cell_concrete" />（全部 16 色混凝土） | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_dye" /> |
| **櫻色** | 櫻花原木、櫻花樹葉、櫻花樹苗、粉紅色花瓣 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_sakura" /> |
| **基礎 AE2 材料** | 隕石粉、物質球、奇點、空白樣板 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_ae2" /> |
| **聖構源質** | 繁櫻幻憶、天霆電弧、星河殘夢、眾生願力 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_monument" /> |
| **環境精華** | 星宇粉、歲月殘響、縹緲薄靄、泣霜結晶、冥淵夢魘、生機原質、腐蝕瘴髓、聖輝流光 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_essence" /> |
| **基礎化學品** *（需安裝通用機械與 AppMek）* | 氧氣、氫氣、氯氣、水蒸氣、鹽水*（流體）*、鈉 | 幻憶秘閣基礎化學品無限單元 |

> 💡 **無限染料磁盤** 與 **無限混凝土磁盤** 各自為獨立的多資源磁盤，單盤即可供應全部 16 種原版顏色！將滑鼠停在任意無限磁盤或秘閣無限單元上按住 **Shift**，還能多行展開查看全部資源圖案。

## 自訂無限磁盤（整合包擴展）
<ItemLink id="sakuramemorial:custom_infinite_cell" /> 預設沒有生存配方，是留給整合包作者自由配置的空白範本，可在單盤內混寫任意物品、流體、化學品、繁櫻概念鍵或能量。設定方式請見 [自訂無限磁盤與單元（KubeJS）](../kubejs/custom_infinite.md)。
