---
navigation:
  title: 自訂無限磁盤與單元
  icon: sakuramemorial:custom_infinite_cell
  parent: sakuramemorial/kubejs/index.md
  position: 9
---
# 自訂無限磁盤與單元（`SakuraInfinite`）

繁櫻幻憶專為整合包作者預留了兩個完全由 DataComponent 驅動的空白無限範本：
- <ItemLink id="sakuramemorial:custom_infinite_cell" />（`sakuramemorial:custom_infinite_cell`）——可放入任意 ME 驅動器、繁櫻幻憶驅動器或 ME 箱子。
- <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_custom" />（`sakuramemorial:mnemosyne_athenaeum_infinite_custom`）——可直接安裝在 [幻憶秘閣](../multiblocks/mnemosyne_athenaeum.md) 的 128 個書牆存儲槽位中。

兩者皆支援**在單個磁盤或單個單元內寫入多項資源，且允許自由混用物品、流體、Mekanism 化學品、繁櫻概念鍵與 AppliedFlux 能量（FE）**！

---

## 全域助手：`SakuraInfinite`

在任意 KubeJS 伺服器端腳本（`kubejs/server_scripts/*.js`）中均可直接呼叫全域物件 `SakuraInfinite`：

- `SakuraInfinite.cell(entries, title?, color?)`：參數說明：`entries`：資源字串或字串陣列；`title`：可選自訂名稱；`color`：可選十六進位 RGB（如 `'#66E8FF'` 或 `0x66E8FF`），控制磁盤指示燈顏色 ｜ 回傳值：配置完成的 `sakuramemorial:custom_infinite_cell` 物品堆
- `SakuraInfinite.unit(entries, title?, color?)`：參數說明：同上 ｜ 回傳值：配置完成的 `sakuramemorial:mnemosyne_athenaeum_infinite_custom` 物品堆


---

## 支援的資源條目格式

可以在 `entries` 陣列中任意混寫以下格式：

- **物品**：前綴／格式：`item:<id>` 或直接寫 `<id>` ｜ 範例：`'minecraft:diamond'`、 `'item:ae2:certus_quartz_crystal'`
- **流體**：前綴／格式：`fluid:<id>` ｜ 範例：`'fluid:minecraft:water'`、 `'fluid:mekanism:brine'`
- **Mekanism 化學品** *（可選）*：前綴／格式：`chemical:<id>` 或 `gas:<id>` ｜ 範例：`'chemical:mekanism:oxygen'`、 `'gas:mekanism:fissile_fuel'`
- **繁櫻幻憶概念鍵**：前綴／格式：`sakura:<名稱>` 或 `aspect:<名稱>` ｜ 範例：`'sakura:weeping_rime'`、 `'sakura:chrono_echo'`
- **AppliedFlux FE 能量** *（可選）*：前綴／格式：`'fe'` 或 `'flux:fe'` ｜ 範例：`'fe'`


> 💡 填寫了不存在的 ID 或尚未安裝的可選模組資源時會自動安全略過，不會導致遊戲崩潰。

---

## 完整範例腳本

> `// kubejs/server_scripts/custom_infinite.js`  
> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 1. 混寫物品 + 流體 + 化學品 + 繁櫻概念鍵的自訂無限磁盤`  
> `  const starlightCell = SakuraInfinite.cell([`  
> `    'minecraft:glowstone_dust',`  
> `    'minecraft:redstone',`  
> `    'fluid:minecraft:water',`  
> `    'chemical:mekanism:oxygen',`  
> `    'sakura:radiant_gleam'`  
> `  ], '星光補給無限磁盤', '#66E8FF')`  
> `  event.shaped(starlightCell, [`  
> `    'GRG',`  
> `    'RCR',`  
> `    'GRG'`  
> `  ], {`  
> `    G: 'minecraft:glowstone',`  
> `    R: 'minecraft:redstone_block',`  
> `    C: 'sakuramemorial:sakura_memorial_cell_housing'`  
> `  })`  
> `  // 2. 在永凍聖殿合成的自訂幻憶秘閣無限單元`  
> `  const packUnit = SakuraInfinite.unit([`  
> `    'minecraft:nether_star',`  
> `    'fluid:mekanism:brine',`  
> `    'chemical:mekanism:hydrogen',`  
> `    'fe'`  
> `  ], '整合包終局無限單元', '#FF8CE0')`  
> `  sm.permafrost_pantheon(`  
> `    [packUnit],`  
> `    [`  
> `      '64x minecraft:nether_star',`  
> `      'sakuramemorial:mnemosyne_athenaeum_blank_unit',`  
> `      'sakuramemorial:fathomless_sigil'`  
> `    ]`  
> `  )`  
> `    .minTier('fathomless')`  
> `    .energy(16777216)`  
> `})`  


> 💡 **JEI 自動區分**：本模組已為 `custom_infinite_cell` 與 `mnemosyne_athenaeum_infinite_custom` 註冊專屬 JEI 子類型解析器，你建立的每一款不同配置的自訂無限磁盤與單元都能在 JEI 中獨立區分配方與提示。
