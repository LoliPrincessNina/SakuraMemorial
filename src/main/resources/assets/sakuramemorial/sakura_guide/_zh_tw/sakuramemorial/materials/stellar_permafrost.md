---
navigation:
  title: 永凍星霜
  icon: sakuramemorial:stellar_permafrost_bucket
  parent: sakuramemorial/materials/index.md
  position: 9
item_ids:
  - sakuramemorial:stellar_permafrost_bucket
---
# 永凍星霜

<ItemImage id="sakuramemorial:stellar_permafrost_bucket" scale="3" />

**永凍星霜**（<ItemLink id="sakuramemorial:stellar_permafrost_bucket" />）是繁櫻幻憶的終局 **T3 冷卻液**——深邃星藍與極寒冰白交織的微發光超低溫流體，內部懸浮著細碎的星塵與冰晶。

## 合成方式
在 [繁櫻織夢儀](../machines/sakura_dreamweaver.md) 的功能槽放入 <ItemLink id="sakuramemorial:blank_module" />：
- **流體輸入**：**4,000 mB** <ItemLink id="sakuramemorial:glacial_aether_bucket" />（霜華靈液）+ **1,000 mB** <ItemLink id="sakuramemorial:powder_snow_bucket" />（細雪流體，純流體輸入、無需額外消耗鐵桶）
- **物品輸入**：**1×** <ItemLink id="sakuramemorial:miracle_matter" />（奇蹟物質）+ **1×** <ItemLink id="sakuramemorial:sakura_dye" />（繁櫻染料）
- **流體輸出**：**1,000 mB 永凍星霜**

## 用途與專屬限制
- **星界聚能塔專屬 T3 冷卻液**：輸入至 [星界聚能塔](../multiblocks/astral_convergence_spire.md) 背牆的 <ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" /> 中使用。
  - **發電效能倍率**：**`×64`**（最高消耗優先級：`T3 → T2 → T1`，耗盡後自動無縫降級）
  - **消耗速率**：**`125 mB / 秒`**（每 **20 ticks** 扣除一次）
- **終局合成流體**：用於製作 <ItemLink id="sakuramemorial:miracle_wafer" />、<ItemLink id="sakuramemorial:astral_convergence_spire_coolant_unit" /> 以及各類 **溟瀚階** 多方塊單元。
- **禁止用於普通繁櫻聚能儀**：永凍星霜的超低溫能級遠超小型單方塊設備承受極限，**無法輸入普通 [繁櫻聚能儀](../machines/sakura_generator.md)**（普通發電機僅支援水與霜華靈液）。
- **世界內特性**：倒出後擁有 **15 級亮度**，且會對站在其中的生物持續施加如同細雪般的極寒凍傷效果。
