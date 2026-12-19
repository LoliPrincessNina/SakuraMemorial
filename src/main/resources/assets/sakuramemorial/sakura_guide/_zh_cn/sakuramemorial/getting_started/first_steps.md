---
navigation:
  title: 第一步：从樱花到第一台机器
  icon: minecraft:cherry_sapling
  parent: sakuramemorial/getting_started/index.md
  position: 2
---
# 第一步：从樱花到第一台机器

这一页会带你从“刚找到樱花树”一路走到“做出第一台繁樱机器并让它动起来”。跟著做就对了！

## 步骤 1：找到樱花树林 🌸
樱花树林（Cherry Grove）是原版生物群系，通常在山上。收集：
- **樱花树叶**（用剪刀剪）
- **粉红色花簇**
- **樱花树苗**

## 步骤 2：做出繁樱染料
4 片樱花树叶放四个角、4 份粉红色花簇放四个边、1 棵樱花树苗放中间，一次就能得到 **16 个** 染料！

<RecipeFor id="sakuramemorial:sakura_dye" />

## 步骤 3：做出繁樱锭
繁樱染料 + 4 铜锭 + 2 铁锭 + 1 金锭（无序合成）。

<RecipeFor id="sakuramemorial:sakura_ingot" />

## 步骤 4：做出繁樱琉璃与繁樱机器核心
繁樱琉璃需要 AE2 的 **石英玻璃**；机器核心需要 AE2 的 **石英块**。

<RecipeFor id="sakuramemorial:sakura_riuri" />

<RecipeFor id="sakuramemorial:sakura_machine_core" />

## 步骤 5：取得星宇锭
星宇锭是制作机器外壳的金属，有两条路：
- **合成**：1 颗下界之星 + 8 个 AE2 天空石粉 → **64 个** 星宇粉；再用 1 星宇粉 + 1 下界合金锭 → 1 星宇锭。
- **免费刷粉**：在 **下界** 的 **最高建筑高度**，放一个 **面朝上** 的 AE2 **ME 破坏面板**（接上 ME 网络），它会像在主世界产生天空石粉一样，持续产生 **星宇粉**！

<RecipeFor id="sakuramemorial:astral_dust" />

<RecipeFor id="sakuramemorial:astral_ingot" />

> 💡 **省钱技巧**：等你做出 [繁樱回流仪](../machines/sakura_refluentor.md) 后，可以用 **1000 mB 熔岩 + 1 星宇粉 + 1 铁锭** 制作星宇锭，不必再消耗下界合金锭！（功能槽放空白模块即可）

## 步骤 6：做出空白模块与繁樱匠作站
<ItemLink id="sakuramemorial:blank_module" /> 是所有模块的原料；<ItemLink id="sakuramemorial:sakura_forger" /> 则是把空白模块“写入”成各种功能模块的机器。

<RecipeFor id="sakuramemorial:blank_module" />

<RecipeFor id="sakuramemorial:sakura_forger" />

## 步骤 7：让机器通电 ⚡
任选一种方式：
1. **接上 ME 网络**（推荐）：用 ME 线缆把机器接到“有电”的 ME 网络即可，不占频道。
2. **接 FE 能源线**：任何一面都能输入 FE，**2 FE = 1 AE**。
3. **放电池**：在能量条下方的绿色闪电格放一颗充好电的 AE/FE 电池。

把鼠标移到机器界面左侧的能量条上，可以看到目前电量和 ME 网络是否连线。

## 步骤 8：做出你的第一个模块
1. 打开繁樱匠作站。
2. 放入 **1 个空白模块** + **16 个繁樱染料** + **64 个粉红色染料**。
3. 等进度条跑完，就得到 <ModuleLink group="sakuramemorial:dyeing" />！

> 💡 不知道某个模块要放什么？在 JEI 里查询那个模块（按 **`R`**）就能看到匠作站配方；大多数跨模组模块的配方是“空白模块 + 16 台原本那个模组的机器”。

## 下一步
- 想知道机器界面上每个格子的用途？→ [机器操作入门](machine_basics.md)
- 想知道接下来做什么？→ [进度路线图](progression.md)
