---
navigation:
  title: 星空展示台与氛围塔柱
  icon: sakuramemorial:astral_pedestal
  parent: sakuramemorial/materials/index.md
  position: 14
item_ids:
  - sakuramemorial:astral_pedestal
  - sakuramemorial:sakura_monolith
  - sakuramemorial:frost_monolith
  - sakuramemorial:stardust_monolith
---
# 星空展示台与氛围塔柱

想让自己的基地既精致又有梦幻氛围？这里介绍两类完全 **不消耗任何电量（AE / FE）** 的高颜值装饰与展示设施！

---

## 星空展示台（Astral Pedestal）

<ItemImage id="sakuramemorial:astral_pedestal" scale="2" />

由辉光星宇底座与繁樱幻忆琉璃托盘打造的精致单格展示台，可以把你最珍贵的藏品漂浮展示在半空中。

### 怎么操作？
| 操作 | 效果 |
| :--- | :--- |
| **手持物品右键** | 将手里的 **1 个物品** 放到展示台上（仅在空置时可放入） |
| **空手右键** | 把展示台上的物品取回手中 |
| **潜行（Shift）+ 空手右键** | **开启／暂停** 上方展示物的旋转（暂停时会稳稳停在当前角度！） |
| **破坏展示台** | 里面的物品会安全掉落，绝不吞物品 |

### ✨ 隐藏特效：微缩发光流体块 & 化学品块！
展示台可不只是放宝剑和宝石那么简单——它会按以下顺序自动识别你放上去的容器：
1. **装有液体的桶或储罐**（如熔融繁樱桶、霜华灵液桶、原版水桶／熔岩桶，或任意模组的流体罐）：
   展示台会 **隐藏桶或罐子本身**，直接提取里面的液体颜色与纹理，在托盘上方悬浮展示一颗 **0.45 格大小的微缩发光流体方块**！
2. **Mekanism 化学品储罐**（有安装通用机械 Mekanism 时）：
   如果放入装有气体／化学品的化学品罐，同样会 **隐藏储罐本体**，直接化作一颗对应化学品配色的 **0.45 格微缩发光方块**！
3. **空桶、空罐或普通物品**：
   照常悬浮展示物品本身，同样可以用 **潜行 + 空手右键** 自由开关旋转。

> 💡 **红石小贴士**：在星空展示台旁边放一个 **红石比较器**，放有物品时会输出满格信号 **`15`**，空置时输出 **`0`**，非常适合做密室机关或展示柜联动灯！

<RecipeFor id="sakuramemorial:astral_pedestal" />

---

## 三格高氛围塔柱（Monolith）

<Row>
<ItemImage id="sakuramemorial:sakura_monolith" scale="2" />
<ItemImage id="sakuramemorial:frost_monolith" scale="2" />
<ItemImage id="sakuramemorial:stardust_monolith" scale="2" />
</Row>

能够让整片基地飘满花瓣、雪花或星尘的 **3 格高** 景观柱！**纯装饰、零耗电**，一共有 3 款：

| 塔柱 | 外观材质 | 飘散的粒子特效 |
| :--- | :--- | :--- |
| <ItemLink id="sakuramemorial:sakura_monolith" /> | 繁樱水晶柱风格 | 漫天飘落的粉嫩 **樱花花瓣** |
| <ItemLink id="sakuramemorial:frost_monolith" /> | 霜华灵髓柱风格 | 轻柔飘落的 **雪花与冰晶微粒** |
| <ItemLink id="sakuramemorial:stardust_monolith" /> | 星宇柱风格 | 缓缓升腾飘浮的金色与星蓝 **星尘光点** |

### 放置与使用指南（萌新必看！）
1. **上方留空 2 格**：塔柱足足有 **3 格高**，放置前请确认头顶上方两格没有方块挡住；拆掉上、中、下任意一格都会整根完整掉落。
2. **红石点亮（仅最底部接收信号！）**：
   塔柱刚放下时 **默认关闭**（不冒粒子）。只要给 **最底部的那一格底座** 通上红石信号，顶端的能量核心就会亮起并开始漫天飘散粒子！
   - *建筑师秘诀*：在塔柱正下方的地板底下藏一根 **红石火把** 或 **拉杆**，地面上看不到任何红石线，就能让塔柱一直优雅运转！（注意：把红石信号接到第 2、3 格是不会触发的哦。）
3. **右键切换飘散范围**：
   直接 **右键点击塔柱**，就能在 **`8 格 → 16 格 → 32 格`** 三档扩散半径之间循环切换，快捷栏上方会实时提示当前的粒子范围。小庭院用 8 格，大广场开 32 格！

### 合成配方
<RecipeFor id="sakuramemorial:sakura_monolith" />

<RecipeFor id="sakuramemorial:frost_monolith" />

<RecipeFor id="sakuramemorial:stardust_monolith" />
