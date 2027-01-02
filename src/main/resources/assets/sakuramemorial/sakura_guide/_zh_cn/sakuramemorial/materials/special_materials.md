---
navigation:
  title: 特殊材料（AE 键）
  icon: sakuramemorial:creative_sakura_memorial_cell
  parent: sakuramemorial/materials/index.md
  position: 10
---
# 特殊材料（AE 键）与溟瀚／创世体系指南

「特殊材料」不是物品，也不是流体，而是直接存在于 **ME 网络里的数字资源**（AE2 称为「AE 键」）。
它们只能存放在 [繁樱幻忆存储元件](../tools/storage_cells.md) 中。

## 计量单位
和流体很像：**1,000 单位 = 1 U**。

## 全部 12 种特殊材料总览
| 名称 | 主要生存获取方式 | 核心用途 |
| :--- | :--- | :--- |
| **繁樱幻忆** | [繁樱幻梦仙境](../multiblocks/sakura_wonderland.md) 运作副产物（每完成 `64` 次合成自动注入 `1,000`） | 繁樱织梦仪预设配方、奇迹圣冕与创世灵萃 |
| **天霆电弧** | [星界聚能塔](../multiblocks/astral_convergence_spire.md) 运作副产物（每累计发电 `16M AE` 自动注入 `1,000`） | `ae2lt` HV/EHV 闪电、奇迹圣冕、闪电坍缩矩阵单元与创世灵萃 |
| **星河残梦** | [织梦星盘](../multiblocks/somnium_planisphere.md) 运作副产物（每发配 `64` 组样板自动注入 `1,000`） | 奇迹圣冕、倍增单元与创世灵萃 |
| **众生愿力** | [永冻圣殿](../multiblocks/permafrost_pantheon.md) 运作副产物（每完成 `32` 次加工自动注入 `1,000`） | 奇迹圣冕、倍增单元与创世灵萃 |
| **岁月残响** | **常驻**织梦仪转化附魔之瓶（`1 → 10`）、ME 破坏面板液态经验或 F&A 经验（`1:1`） | 经验类与赫菲斯托斯锻炉模块、创世灵萃 |
| **缥缈薄霭** | ME 破坏面板（高山群系对空气，`128 < Y < 世界顶层 - 1`） | [永冻圣殿](../multiblocks/permafrost_pantheon.md)（<ItemLink id="sakuramemorial:fathomless_sigil" />、创世灵萃） |
| **泣霜结晶** | ME 破坏面板（寒冷群系 消耗冷却液／冰雪／霜华灵髓块） | 永冻圣殿（创世灵萃、**[繁樱幻梦仙境](../multiblocks/sakura_wonderland.md) 溟瀚阶单元每件 `2.048M`**）与仙境泣雪催化（`100`/次） |
| **冥渊梦魇** | ME 破坏面板（深暗之域／灵魂沙谷对空气）或 F&A 灵魂（`1:10`） | 赫菲斯托斯锻炉模块、溟瀚铭印、创世灵萃 |
| **生机原质** | ME 破坏面板（繁花森林消耗花朵／树苗／树叶，**不含原木**）或 F&A 鲜血（`1:1`） | 赫菲斯托斯锻炉模块、创世灵萃 |
| **腐蚀瘴髓** | ME 破坏面板（沼泽群系 对空气，`海平面 < Y < 世界顶层 - 1`） | 永冻圣殿（<ItemLink id="sakuramemorial:fathomless_sigil" />、创世灵萃） |
| **圣辉流光** | ME 破坏面板（任意群系消耗**非本模组**发光方块）或 F&A 辉光（`1:1`） | 赫菲斯托斯锻炉模块、创世灵萃 |
| **创世灵萃** | 新生魔艺魔源（`1:1` 直抽／转化）或 **永冻圣殿批量合成（`×1,024,000`）** | 新生魔艺模块与 **<ItemLink id="sakuramemorial:genesis_codex" />** 终局合成 |

---

## ME 破坏面板采集全规则

### 1. 对空气采集（每 10 秒一次）
将联网的 **ME 破坏面板** 面向目标群系的**空气**，每 **10 秒**自动产出对应 AE 键直入 ME 网络：

| AE 键 | 生物群系条件 | 高度（`Y`）条件 | 单次产量（每 10 秒） |
| :--- | :--- | :--- | :---: |
| **缥缈薄霭** | 山地生物群系 | `128 < Y < 世界顶层 - 1` | `250` |
| **冥渊梦魇** | `minecraft:deep_dark` / `minecraft:soul_sand_valley` | 任意 | `400` / `100` |
| **腐蚀瘴髓** | 沼泽／红树林沼泽生物群系 | `海平面 < Y < 世界顶层 - 1` | `250` |

### 2. 对目标方块／流体采集
> 小提醒：以上所有方块与流体采集也都能在 [繁樱碎星仪](../machines/sakura_starbreaker.md) 里完成（放入 **ME 破坏面板** 与 **AE 输出卡** 即可，不用在世界里摆放方块）。如果你游玩的整合包或服务器为了保留破坏面板原本的挖矿用途而关闭了世界内直接转化，改用 **繁樱碎星仪** 就能照常生产！

- **岁月残响** *（液态经验源 `1,000 mB`）* → **`50`**
- **泣霜结晶** *（寒冷群系）*：水 `20` ｜ 霜华灵液 `200` ｜ 永冻星霜 `1,000` ｜ 雪块 `25` ｜ 冰 `50` ｜ 浮冰 `100` ｜ 蓝冰 `250` ｜ 霜华灵髓块 `1,600`
- **生机原质** *（繁花森林）*：花朵 `100` ｜ 树苗 `80` ｜ 树叶 `40`（不含原木）
- **圣辉流光** *（任意非本模组发光方块）*：`亮度 × 10 × 稀有度倍率`（`1 / 4 / 16 / 64`）

---

## 织梦仪与跨模组转化
- **原版附魔之瓶常驻转化**：空白模块织梦仪中，`1 × 附魔之瓶 → 10 岁月残响`。
- **禁忌与奥秘（选配）**：空白模块织梦仪转化精华物品／容器（空容器返还）。
- **新生魔艺魔源 → 创世灵萃**：`1:1` 直抽或转换。

---

## 永冻圣殿终局专属配方

<Row gap="6">
  <ItemImage id="sakuramemorial:fathomless_sigil" scale="2" />
  <ItemImage id="sakuramemorial:genesis_codex" scale="2" />
  <ItemImage id="sakuramemorial:permafrost_pantheon_core" scale="2" />
</Row>

于 [永冻圣殿](../multiblocks/permafrost_pantheon.md) 专属合成：

1. **<ItemLink id="sakuramemorial:fathomless_sigil" /> × 1**：
   - 输入：`缥缈薄霭 ×8,000` + `冥渊梦魇 ×8,000` + `腐蚀瘴髓 ×8,000` + <ItemLink id="sakuramemorial:miracle_relic" /> `×2` + `奇迹物质 ×16` + **溟瀚硬币以外的全部 9 种硬币各 ×64** + **3 种粒各 ×36** + `水 256,000 mB`
   - 用于锻造 **溟瀚阶** 终局单元与装备。
2. **<ItemLink id="sakuramemorial:genesis_codex" /> × 1** *（创世级终极遗物材料，属于特例产物，**不触发创世速度 ×4 倍率**）*：
   - **严格结构要求**（以下条件缺一不可）：
     1. 控制器正上方的**速度、并行、线程单元**必须全数为 **溟瀚阶或创世级**。
     2. 整座永冻圣殿内**不可包含任何空白单元占位**。
     3. 两侧双层神龛功能墙全部 **288 个槽位**必须**塞满样板单元、模块单元或催化剂单元**。
     4. 整座圣殿**不可包含任何物品或流体输入／输出单元**（前排 4 个接口槽位请改放**永冻圣殿外壳**，纯靠 ME 网络运作）。
   - **所需材料**（依数量由大到小排列）：
     - 创世灵萃 × `9,223,372,036,854,775,807`
     - 繁樱水晶 × `1,073,741,824`
     - 霜华灵髓 × `16,777,216`
     - 辉光星宇锭 × `262,144`
     - 奇迹物质 × `65,536`
     - 溟瀚铭印 × `8,192`
     - <ItemLink id="sakuramemorial:the_community" /> × `1` *（集齐所有[角色玩偶](../fumo/index.md)于幻忆级永冻圣殿合成）*
     - <ItemLink id="sakuramemorial:yuzakura_ingot" /> × `1` *（以 <ItemLink id="sakuramemorial:hizakura_ingot" /> + <ItemLink id="sakuramemorial:dream_ashes" /> + <ItemLink id="sakuramemorial:exo_prism" /> 于幻忆级永冻圣殿合铸）*
     - <ItemLink id="sakuramemorial:shinra_essence" /> × `1` *（以 <ItemLink id="sakuramemorial:myriad_feast" /> + <ItemLink id="sakuramemorial:hyakka_crown" /> + <ItemLink id="sakuramemorial:banboku_heart" /> + <ItemLink id="sakuramemorial:bountiful_sheaf" /> + <ItemLink id="sakuramemorial:evergrowing_soil" /> + <ItemLink id="sakuramemorial:celestial_wood" /> + <ItemLink id="sakuramemorial:calabash_vine" /> + <ItemLink id="sakuramemorial:elemental_core" /> 于幻忆级永冻圣殿合铸）*
   - 完整合成需求、全系列创世级单元、**[创造繁樱幻忆磁盘](../tools/creative_cell.md)** 与 **ME 创造能量单元** 请见 **[创世原典](genesis.md)**。
3. **创世灵萃 × 1,024,000**：
   - 输入：**其余 11 种 AE 键各 ×1,000** + `水 64,000 mB` + `岩浆 64,000 mB` + `奇迹物质 ×16` + `溟瀚铭印 ×4` + `辉光星宇块 ×16`

## 空白模块预设用途
- `1 × 繁樱锭` + `1,000 繁樱幻忆` → `1 × 繁樱幻忆合金`
- `1 × 繁樱块` + `8,000 繁樱幻忆` → `1 × 繁樱幻忆块`
- `1 × 附魔之瓶` → `10 岁月残响`
