---
navigation:
  title: 繁樱织梦仪
  icon: sakuramemorial:sakura_dreamweaver
  parent: sakuramemorial/index.md
  position: 22
item_ids:
  - sakuramemorial:sakura_dreamweaver
  - sakuramemorial:lightning_assembly_module
  - sakuramemorial:lightning_simulation_module
  - sakuramemorial:overload_processing_module
  - sakuramemorial:data_reassembler_module
  - sakuramemorial:data_integrated_charger_module
  - sakuramemorial:gravity_factory_module
  - sakuramemorial:create_compacting_module
  - sakuramemorial:create_compacting_heated_module
  - sakuramemorial:create_compacting_superheated_module
  - sakuramemorial:create_mixing_module
  - sakuramemorial:create_mixing_heated_module
  - sakuramemorial:create_mixing_superheated_module
  - sakuramemorial:create_sequenced_assembly_module
---

# 繁樱织梦仪（Sakura Dreamweaver）

**繁樱织梦仪**是本模组专为多形态 AE 键与跨模组高阶合成打造的旗舰级多功机器，能同时处理物品、流体与各类非物品／非流体 AE 键。

## 槽位配置与专属扩展槽
- **双输入／双输出流体槽**：两侧各提供 2 个独立流体储罐，不可存入相同流体。
- **2×4 专属 AE 键槽（输入与输出各 8 格）**：仅接受非物品、非流体的 AE 键（[特殊材料](../ae_keys.md)、化学品、闪电、数据能源 AE 键、引力子等），保留化学品储罐交互与 AE 输出卡回流。
- **4×4 物品输入／输出槽**：对称配置，支持容量卡扩容与并行处理。
- **倍增卡槽（进度箭头上方）**：放入数据能源的**倍增卡**（`data_energistics:multiplication_card`），所有数据能源配方自动享受 **2× 产出**（物品、流体、AE 键同步翻倍）与 **1.5× 能耗**。
- **闪电坍缩矩阵槽（进度箭头下方）**：放入闪电科技的**闪电坍缩矩阵**（`ae2lt:lightning_collapse_matrix`），在 AE2LT 配方中允许以 **8× 高压闪电**等量替代 **1× 超高压闪电**。

## 默认配方（空白模块）
在功能槽放入 <ItemLink id="sakuramemorial:blank_module" /> 时：
- `1× 繁樱锭` + `1,000 繁樱幻忆` → `1× 繁樱幻忆合金`
- `1× 繁樱块` + `8,000 繁樱幻忆` → `1× 繁樱幻忆块`

## 跨模组适配模块
- **闪电科技（AE2LT）**：闪电装配室模块、闪电模拟室模块、过载处理工厂模块
- **数据能源（Data Energistics）**：数据重组器模块、整合数据充能器模块
- **引力科技（AE2 GVT）**：引力加工厂模块
- **Mekanism（双化学品配方）**：化学灌注机模块、电解分离器模块、颜料混合机模块
- **机械动力（Create）**：
  - **动力塑形与动力搅拌**（常温 / 加热 / 超热 3 档严格不降级模块；塑形自动排除 2×2/3×3 打包重复配方并展示于织梦仪 JEI 页；搅拌注册为原 JEI 页催化剂）。
  - **序列组装**（`create_sequenced_assembly_module`）：支持 ≤2 种流体的序列组装配方，合并循环步骤并保留概率输出池，展示于织梦仪 JEI 页。

## 合成配方

<RecipeFor id="sakuramemorial:sakura_dreamweaver" />
