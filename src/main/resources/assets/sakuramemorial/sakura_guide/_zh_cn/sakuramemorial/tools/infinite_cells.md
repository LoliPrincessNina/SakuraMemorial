---
navigation:
  title: 无限磁盘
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
# 无限磁盘

<Row gap="6">
  <ItemImage id="sakuramemorial:infinite_cell_water" scale="2" />
  <ItemImage id="sakuramemorial:infinite_cell_cobblestone" scale="2" />
  <ItemImage id="sakuramemorial:infinite_cell_dyes" scale="2" />
  <ItemImage id="sakuramemorial:infinite_cell_singularity" scale="2" />
  <ItemImage id="sakuramemorial:custom_infinite_cell" scale="2" />
</Row>

**无限磁盘** 可以让你的 ME 网络以 **零耗电** 无限供应常见基础资源，同时多余的同种资源输入网络时也会自动无限回收销毁，不再占满磁盘空间。

## 使用方法
- 放入 **ME 驱动器**、[繁樱幻忆驱动器](../machines/sakura_memorial_drive.md) 或 **ME 箱子** 即可生效。
- 在终端中会直接显示 **`∞`**，且 **ME 自动合成** 计算材料时会将其视为无限来源。
- 待机耗电固定为 **`0 AE/t`**。

## 入门款与量产款
只有两款入门级无限磁盘可以直接在工作台轻松合成：
- <ItemLink id="sakuramemorial:infinite_cell_water" />
- <ItemLink id="sakuramemorial:infinite_cell_cobblestone" />

<RecipeFor id="sakuramemorial:infinite_cell_water" />

<RecipeFor id="sakuramemorial:infinite_cell_cobblestone" />

前中期还可以在 [繁樱构筑仪](../machines/sakura_fabricator.md) 中用 `16K` 存储组件制作两款多资源磁盘：
- <ItemLink id="sakuramemorial:infinite_cell_dyes" />：投入全部 `16` 色原版染料各 `64` 个。
- <ItemLink id="sakuramemorial:infinite_cell_concrete" />：投入 `256` 沙子、`256` 沙砾、<ItemLink id="sakuramemorial:infinite_cell_water" /> 与 <ItemLink id="sakuramemorial:infinite_cell_dyes" /> 各 `1` 个。

中期还可以在 [繁樱匠作站](../machines/sakura_forger.md) 中制作 <ItemLink id="sakuramemorial:infinite_cell_blank_pattern" />（需要 `256K` 存储组件、`256` 张空白样板，以及 `3` 种 AE2 印刷电路板和辉光星宇、繁樱幻忆 `2` 种印刷电路各 `8` 片）。放入 ME 网络后，样板编码终端与幻忆阅览台都会自动免费拉取无限空白样板，无需再手动补充。

其余所有常规内置无限磁盘都需要在 **奇迹阶 [永冻圣殿](../multiblocks/permafrost_pantheon.md)** 中投入 `256M` 存储组件、`神谕·奇迹圣冕` 与大量对应资源制成（`无限幻忆灵泉磁盘` 成本更高）；<ItemLink id="sakuramemorial:infinite_cell_sakura_memorial" />、<ItemLink id="sakuramemorial:infinite_cell_voltaic_surge" />、<ItemLink id="sakuramemorial:infinite_cell_cosmic_reverie" /> 与 <ItemLink id="sakuramemorial:infinite_cell_mortal_devotion" /> 则需在 **满配溟瀚阶圣殿** 中投入 **`256M` 单位源质**、**`4` 枚溟瀚铭印** 与 `256M` 存储组件制成（完整配方请在 JEI 查看）。

## 10 大主题系列与秘阁融合路线
集齐同一主题下的所有无限磁盘后，可以在 **溟瀚阶永冻圣殿**（圣构主题需 **满配溟瀚阶圣殿**）中把它们合成为对应的 **幻忆秘阁主题无限单元**，直接装进 [幻忆秘阁](../multiblocks/mnemosyne_athenaeum.md) 的书墙存储槽位，省下大量驱动器位置！

| 主题 | 包含的无限磁盘 | 合成后的秘阁无限单元 |
| :--- | :--- | :--- |
| **基础流体** | 水、熔岩、牛奶、细雪 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_fluids" /> |
| **基础地貌** | 沙砾、泥土、沙子、黏土球、泥巴 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_terrain" /> |
| **基础石材** | 圆石、深板岩圆石、安山岩、闪长岩、花岗岩、凝灰岩、方解石、下界岩、黑石、黑曜石、末地石 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_stone" /> |
| **基础冰雪** | 冰、雪球、霜华灵液、幻忆灵泉 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_frost" /> |
| **基础染料** | <ItemLink id="sakuramemorial:infinite_cell_dyes" />（全部 16 色染料）、<ItemLink id="sakuramemorial:infinite_cell_concrete" />（全部 16 色混凝土） | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_dye" /> |
| **樱色** | 樱花原木、樱花树叶、樱花树苗、粉红色花簇 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_sakura" /> |
| **基础 AE2 材料** | 陨石粉、物质球、奇点、空白样板 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_ae2" /> |
| **圣构源质** | 繁樱幻忆、天霆电弧、星河残梦、众生愿力 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_monument" /> |
| **环境精华** | 星宇粉、岁月残响、缥缈薄霭、泣霜结晶、冥渊梦魇、生机原质、腐蚀瘴髓、圣辉流光 | <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_essence" /> |
| **基础化学品** *（需安装通用机械与 AppMek）* | 氧气、氢气、氯气、水蒸气、盐水*（流体）*、钠 | 幻忆秘阁基础化学品无限单元 |

> 💡 **无限染料磁盘** 与 **无限混凝土磁盘** 各自为独立的多资源磁盘，单盘即可供应全部 16 种原版颜色！将鼠标悬停在任意无限磁盘或秘阁无限单元上按住 **Shift**，还能多行展开查看全部资源图标。

## 自定义无限磁盘（整合包扩展）
<ItemLink id="sakuramemorial:custom_infinite_cell" /> 默认没有生存配方，是留给整合包作者自由配置的空白模板，可在单盘内混写任意物品、流体、化学品、繁樱概念键或能量。配置方式请见 [自定义无限磁盘与单元（KubeJS）](../kubejs/custom_infinite.md)。
