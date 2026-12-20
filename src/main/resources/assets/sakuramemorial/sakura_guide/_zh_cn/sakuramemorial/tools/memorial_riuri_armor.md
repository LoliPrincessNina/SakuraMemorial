---
navigation:
  title: 幻忆琉璃套装
  icon: sakuramemorial:memorial_riuri_veil
  icon_components:
    sakuramemorial:stored_energy: 419430400000.0
  parent: sakuramemorial/tools/index.md
  position: 6
item_ids:
  - sakuramemorial:memorial_riuri_veil
  - sakuramemorial:memorial_riuri_plume
  - sakuramemorial:memorial_riuri_silks
  - sakuramemorial:memorial_riuri_chimes
---
# 幻忆琉璃套装

<Row gap="8">
  <ChargedItemImage id="sakuramemorial:memorial_riuri_veil" scale="2.5" />
  <ChargedItemImage id="sakuramemorial:memorial_riuri_plume" scale="2.5" />
  <ChargedItemImage id="sakuramemorial:memorial_riuri_silks" scale="2.5" />
  <ChargedItemImage id="sakuramemorial:memorial_riuri_chimes" scale="2.5" />
</Row>

由 **幻忆琉璃纱**（头盔）、**幻忆琉璃羽衣**（胸甲）、**幻忆琉璃轻裳**（护腿）与 **幻忆琉璃铃**（靴子）组成的毕业级全透明 AE 能量盔甲！让你 **100% 展示精美皮肤** 的同时，一次拥有**创造飞行、环境免疫、AE 能量护盾与不死保底**。

### 颜值与外观亮点
- **穿戴完全透明**：穿在身上看不到任何盔甲模型，**100% 展示你的皮肤**，绝不遮挡颜值！
- **极简流光框线**：物品栏内呈现精致的琉璃框线图标——**有电时会散发流动流光**，没电时变为静止框线，一眼就能辨认状态。
- **随身樱花雨**：穿戴且有电时，每 **3 秒** 会在你身边降下浪漫的**樱花花瓣**（穿得越多，花瓣越密！）。

## 使用前准备（如何充能）
幻忆琉璃套装**没有耐久度**，永远不会损坏。单件最大储电量高达 **419,430,400,000 AE**（等同于 1 个 <ItemLink id="sakuramemorial:supreme_sakura_memorial_energy_cell" />）。刚做好时是 0 AE，穿之前记得先充电！

- **无线自动补电（最推荐）**：将四件盔甲分别放进 **AE2 无线访问点** 绑定你的 ME 网络（操作方式同 <ItemLink id="sakuramemorial:sakura_memorial_card" />）。只要网络在线有电，穿在身上就能**自动持续回电**！
- **机器快速充电**：放进 <ItemLink id="sakuramemorial:sakura_galvanizer" /> 即可四件同时高速充电（凝能仪界面支持直接 **Shift + 点击** 身上穿的盔甲快速放入充电，充满后再 Shift + 点击穿回去），也可使用 **AE2 充能器**。

## 核心功能与三档状态一览

| 当前状态 | 防御与附魔 | 套装特效 |
| :--- | :--- | :--- |
| **无电（0 AE）** | 视作白板下界合金盔甲，**附魔暂时失效**（不会丢失） | 无 |
| **有电（未穿齐 4 件）** | 附魔正常生效 | 樱花花瓣飘落特效 |
| **有电（穿齐 4 件）** | 附魔正常生效 + **AE 能量护盾抵伤** | **创造飞行**、免疫冰/火/击退/窒息/溺水/摔落/着火、激活「**往昔幻影**」 |

### AE 能量护盾如何抵伤？
穿齐四件且均有电时，除了**创造飞行**与**免疫冰冻、火焰、着火、击退、窒息、溺水、摔落**完全免费（**0 耗电**）之外，受到的其他伤害都会优先用四件盔甲的电量**平均分摊**抵消（某件电量不足时，其余有电部位会自动补齐差额）：
- **普通伤害**（近战、箭矢、爆炸等）：每抵消 1 点消耗 **16,000 AE**。
- **魔法伤害与监守者音波**：每抵消 1 点消耗 **256,000 AE**。
- **电量不够全额抵消时**：会扣干剩余电量尽力替你减伤，你只承受**溢出的那一点伤害**。

## 保命绝技与萌新小贴士

> ✨ **保命绝技「往昔幻影」**：
> 穿齐全套 4 件且**四件均有电**时自动激活（缺少任意一件或任意一件没电，装备提示都会显示「**未激活**」）。
> 当你即将受到致命伤时，会自动触发 **不死图腾效果 + 5 秒无敌**（清除负面状态并获得再生、伤害吸收与抗火），消耗单件最大电量的一半（约 **209.7G AE**，由四件平均分摊）——**即使总电量不够，也会扣干剩余电量并照常救你一命！** 触发后冷却 **45 秒**。

> ⚠️ **注意强制致死伤害**：**虚空掉落**和 **`/kill` 指令** 等强制致死伤害**无法**被能量护盾抵消，也**无法**触发「往昔幻影」救命。探索末地时依然要小心脚下哦！

> 💡 **附魔突然失效怎么办？**：如果发现盔甲附魔没效果了，别担心！附魔**并没有丢失**，只是那一件盔甲没电了——只要重新充上一点电，全部附魔就会立刻恢复生效。

## 获取方式（合成配方）
四件套均在 <ItemLink id="sakuramemorial:sakura_refluentor" /> 中放入 <ItemLink id="sakuramemorial:blank_module" /> 合成（因为配方中融入了 <ItemLink id="sakuramemorial:supreme_sakura_memorial_energy_cell" />，所以单件电量也与它完全相同！）。每件所需材料：
- **64,000 mB** <ItemLink id="sakuramemorial:glacial_aether_bucket" /> + 对应部位的**下界合金盔甲** × 1
- 16× <ItemLink id="sakuramemorial:sakura_memorial_riuri" />、4× <ItemLink id="sakuramemorial:enlightened_astral_block" />、4× <ItemLink id="sakuramemorial:sakura_memorial_block" />
- 64× <ItemLink id="sakuramemorial:glacial_prism" />、16× <ItemLink id="sakuramemorial:sakura_memorial_processor" />、1× <ItemLink id="sakuramemorial:supreme_sakura_memorial_energy_cell" />

<RecipeFor id="sakuramemorial:memorial_riuri_veil" />

<RecipeFor id="sakuramemorial:memorial_riuri_plume" />

<RecipeFor id="sakuramemorial:memorial_riuri_silks" />

<RecipeFor id="sakuramemorial:memorial_riuri_chimes" />
