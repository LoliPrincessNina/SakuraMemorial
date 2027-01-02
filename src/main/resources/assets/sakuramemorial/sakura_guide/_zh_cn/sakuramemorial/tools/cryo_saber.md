---
navigation:
  title: 霜华光剑
  icon: sakuramemorial:cryo_saber
  icon_components:
    sakuramemorial:stored_energy: 8192000.0
    sakuramemorial:stored_fluid: 256000
  parent: sakuramemorial/tools/index.md
  position: 4
item_ids:
  - sakuramemorial:cryo_saber
  - sakuramemorial:cryo_soul
---
# 霜华光剑

<Row gap="8">
  <ChargedItemImage id="sakuramemorial:cryo_saber" scale="3" />
</Row>

> *『冰的光芒划破黑暗、冰的温度冻结生命、冰的剑刃左右世界』*

一把由 **AE 电力** 与 **霜华灵液** 双重驱动的毕业级能源光剑！永不损坏、拥有 **5 格超长攻击距离**、待机即可**原路反弹**敌人射来的箭矢与火球，还能施展**居合斩**、**冰气爆发**，并召唤可爱的冰精灵伙伴「**冰儿**」并肩作战！

## 使用前准备（充能与灌注霜华灵液）
霜华光剑**没有耐久度**，永远不会坏。物品图标底部有两条进度条，刚做出来时都是空的，使用前请先同时补电与灌液：
- **上方浅蓝条**：<ItemLink id="sakuramemorial:glacial_aether_bucket" /> 储量（上限 **256,000 mB**）
- **下方樱粉条**：**AE 电力**储量（上限 **8,192,000 AE**）

### 3 种补电与灌液方法
1. **AE2 无线自动双补（最省心）**：把光剑放入 **AE2 无线访问点** 绑定你的 ME 网络（方法同 <ItemLink id="sakuramemorial:sakura_memorial_card" />）。只要网络在线有电，且 ME 网络中存有霜华灵液，光剑就会**自动同时补充 AE 电力和霜华灵液**！
2. **机器充能与灌液**：
   - **充能**：放入 <ItemLink id="sakuramemorial:sakura_galvanizer" /> 或 **AE2 充能器** 即可快速充满电。
   - **灌液**：放入存有霜华灵液的 <ItemLink id="sakuramemorial:sakura_bottling_station" />（或其他模组灌液机器）即可自动灌满。
3. **机器流体槽直接灌液**：打开任意存有霜华灵液的繁樱机器界面，用鼠标拿起光剑，**右键**流体槽即可抽取 **1,000 mB** 灌入光剑，**Shift + 右键** 一次尽量灌满（详见 [流体与化学品槽操作](../automation/tank_interaction.md)）；在世界中直接拿着光剑右键输出槽有霜华灵液的机器也能顺手吸液补充。

> 🛡️ **防呆安全提示**：拿着光剑右键机器，或在机器界面里用光剑左键点击流体槽，**绝对不会**不小心把里面的霜华灵液倒出去，请放心操作！

## 核心功能与技能操作一览

| 操作方式 | 技能名称 | 效果与消耗 | 备注 / 致敬 |
| :--- | :--- | :--- | :--- |
| **手持待机** | 投射物反制 | 手持且攻击蓄力条满时，自动将飞向你的箭矢、火球等**原路反弹**回去（每次耗 **1,000 AE**，不扣液但需存有灵液） | 冰剑经典特性 |
| **短按右键** | 居合斩 | 高速向前突进斩击路径上所有敌人并附带冰冻，对已冰冻或带负面效果的目标**伤害翻倍**（耗 **80,000 AE** + 每冰冻一目标耗 **50 mB**，需存液 ≥ 1,000 mB，冷却 **5 秒**） | 致敬天影十字军 |
| **潜行 + 右键** | 冰气爆发 | 向四周 7 格范围释放极寒冲击波，造成无视护甲的真实伤害、强力减速、深度冰冻并击退敌人（耗 **80,000 AE** + **1,000 mB**，冷却 **5 秒**） | 致敬皇家骑士团 |
| **蓄力右键** | 召唤 / 收回冰儿 | 长按右键约 **0.5 秒** 听到风铃提示音后松开，召唤冰儿并肩作战（耗 **100,000 AE**，需存液 ≥ 8,000 mB 且**不扣液**）；再次蓄力可收回并返还血量 | 致敬第三势力 |

### 光剑形态变化（有液 / 缺液 / 没电）

| 当前状态 | 形态与表现 |
| :--- | :--- |
| **有电 + 有霜华灵液（完整光剑）** | **24 点攻击力**、**5 格超长攻击距离**、支持横扫与攻击冰冻（普攻每次耗 1,000 AE，触发冰冻耗 50 mB）；可高效砍木头与挖树叶/干草块等（500 AE/格）；待机反弹与全部技能可用 |
| **有电但无液（退化短剑）** | 光刃缩短为短剑（16 点攻击力、普通距离）；**无法**反弹投射物、横扫、冰冻、放技能，也无法当作斧/锄高效挖掘 |
| **没电（退化短剑）** | 直接视作**空手**（仅 1 点伤害），不耗电，所有加成、反弹与技能均不可用 |

## 认识你的伙伴「冰儿 (Icy)」
长按右键蓄力召唤出来的可爱冰精灵，是你冒险路上最贴心的小护卫！
- **召唤条件**：光剑有 **AE 电力 > 100,000** + 霜华灵液至少 **8,000 mB**（仅检查不扣除）+ 当前没有存活的冰儿。
- **血量共享**：召唤时会平分你当前一半血量给冰儿（残血 ≤ 2 点时不扣血，她会以 1 点血坚强登场；创造模式直接满血召唤）。再次**蓄力右键**收回时，冰儿剩下的血会**全部还给你**！
- **战斗特性**：浮空跟随在你身旁，发射**追踪冰气弹**攻击靠近的敌人（16 格射程、14 点伤害，**绝不误伤主人**），还能帮你反弹飞向她的非冰属性投射物；被雪球或冰属性打中反而会**回血**，但**怕火（火伤 +50%）**，遇到烈焰人或岩浆要多照顾她哦！

> ❄️ **退场彩蛋与孤独提示**：
> - 如果冰儿不幸阵亡（或主人阵亡），她会在原地水平爆出一圈 **12 发冰气弹** 护主！
> - 如果把她落在未加载的区块（比如你直接去了下界），光剑提示会变成「*主人…你在哪…冰儿好孤独…*」，此时暂时无法收回——只要回到她附近加载区块，她就会自动传送回到你身边啦！

## 萌新小贴士

> 💡 **摔落免疫与全能附魔**：把霜华光剑拿在**主手或副手**即可完全**免疫摔落伤害**！附魔方面同时兼容**剑、斧、锄**三系附魔（锋利、横扫之刃、效率、精准采集、耐久等），而且右键方块**不会**误触发木头去皮或耕地，完全不耽误放技能。

## 获取方式（合成配方）
在 <ItemLink id="sakuramemorial:sakura_refluentor" /> 中放入 <ItemLink id="sakuramemorial:blank_module" />，输入 **16,000 mB** <ItemLink id="sakuramemorial:glacial_aether_bucket" /> 与以下物品合成：
- 1× 钻石剑、4× <ItemLink id="sakuramemorial:sakura_memorial_riuri" />、8× <ItemLink id="sakuramemorial:enlightened_astral_ingot" />、4× <ItemLink id="sakuramemorial:sakura_memorial_alloy" />、64× <ItemLink id="sakuramemorial:glacial_dust" />、64× <ItemLink id="sakuramemorial:galvanized_sakura_pearl" />、16× <ItemLink id="sakuramemorial:sakura_memorial_processor" />、1× <ItemLink id="sakuramemorial:energy_cell_astral" />

<RecipeFor id="sakuramemorial:cryo_saber" />

## Curios 专属强化饰品：仙剑冰魂 (Cryo-Soul)
<Row gap="8">
  <ChargedItemImage id="sakuramemorial:cryo_soul" scale="3" optional="true" />
</Row>

> *『凝极地之心，铸霜华之魂。』*

如果你安装了 **Curios** 饰品模组，还可以制作冰儿的专属伴生饰品——**仙剑冰魂**！
- **专属槽位要求**：必须佩戴在专属的 **`Cryo-Soul`** 饰品槽位中才能生效（默认 1 个槽位）；放入其他任何槽位（包括通用 `curio` 槽位）都**不会生效**。
- **充能方式**：电量上限 **8,192,000 AE**，支持放入 **AE2 无线访问点** 绑定 ME 网络自动无线充能。只要有电（> 0 AE）图标就会动态闪耀，没电（0 AE）则会变暗失效。
- **冰儿战斗强化效果（需佩戴在 `Cryo-Soul` 槽位且有电）**：
  1. **免疫主人误伤（0 AE）**：只要饰品有电（> 0 AE），你召唤的冰儿就会完全免疫来自你的一切伤害（近战、弓箭、范围技能等都不会误伤她），且**完全不耗电**！
  2. **冰弹两连发（每次耗电 5,000 AE）**：只要电量 **≥ 5,000 AE**，冰儿每次发射追踪冰弹后，会在 **0.3 秒（6 ticks）** 后朝同一目标追加发射第二发冰弹；如果原目标已阵亡，第二发仍会沿原方向直飞打出（不再追踪）。
  3. **冰儿一次性不死图腾（耗电 25% / 2,048,000 AE）**：当冰儿受到致命伤害时，只要本次图腾尚未用过且电量 **≥ 2,048,000 AE**，就会自动扣除 25% 电量取消死亡（不触发退场 12 发散射），触发原版不死图腾效果并附带 **3 秒无敌**！
- **图腾刷新小技巧**：同一只冰儿只能触发一次图腾；用完之后只要用霜华光剑**把冰儿召回再重新召唤**，图腾就会立刻刷新成可用状态啦！

### 仙剑冰魂合成配方
在 <ItemLink id="sakuramemorial:sakura_refluentor" /> 中放入 <ItemLink id="sakuramemorial:blank_module" />，输入 **16,000 mB** <ItemLink id="sakuramemorial:glacial_aether_bucket" /> 与以下物品合成：
- 1× 盾牌、1× 不死图腾、4× <ItemLink id="sakuramemorial:sakura_memorial_riuri" />、64× <ItemLink id="sakuramemorial:sakura_crystal_dust" />、64× <ItemLink id="sakuramemorial:sakura_pearl_dust" />、64× <ItemLink id="sakuramemorial:sakura_dust" />、16× <ItemLink id="sakuramemorial:sakura_memorial_dust" />、32× <ItemLink id="sakuramemorial:sakura_memorial_processor" />、1× <ItemLink id="sakuramemorial:energy_cell_astral" />

## 灵感来源与彩蛋
**霜华光剑**的灵感源自经典游戏《**光晕战记**》中的**冰剑**，而**仙剑冰魂**则致敬《**光晕战记**》中的**仙剑冰魂 (Immortal Ice Soul)**。光剑将原版待机原路反弹子弹的特色融入 MC 的投射物机制，并把三大阵营的冰剑技能齐聚一身：
- **短按右键「居合斩」**：致敬**天影十字军**
- **潜行右键「冰气爆发」**：致敬**皇家骑士团**
- **蓄力右键「召唤冰儿」**：致敬**第三势力**
- **Curios 饰品「仙剑冰魂」**：致敬《光晕战记》的**仙剑冰魂 (Immortal Ice Soul)**

以下附上原版冰剑与仙剑冰魂作参考：

![光晕战记原版冰剑](twilight_wars_ice_saber.png)

![光晕战记原版仙剑冰魂](twilight_wars_immortal_ice_soul.png)
