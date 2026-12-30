---
navigation:
  title: 自定义无限磁盘与单元
  icon: sakuramemorial:custom_infinite_cell
  parent: sakuramemorial/kubejs/index.md
  position: 9
---
# 自定义无限磁盘与单元（`SakuraInfinite`）

繁樱幻忆专为整合包作者预留了两个完全由 DataComponent 驱动的空白无限模板：
- <ItemLink id="sakuramemorial:custom_infinite_cell" />（`sakuramemorial:custom_infinite_cell`）——可放入任意 ME 驱动器、繁樱幻忆驱动器或 ME 箱子。
- <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_custom" />（`sakuramemorial:mnemosyne_athenaeum_infinite_custom`）——可直接安装在 [幻忆秘阁](../multiblocks/mnemosyne_athenaeum.md) 的 128 个书墙存储槽位中。

两者均支持**在单个磁盘或单个单元内写入多项资源，且允许自由混用物品、流体、Mekanism 化学品、繁樱概念键与 AppliedFlux 能量（FE）**！

---

## 全局助手：`SakuraInfinite`

在任意 KubeJS 服务端脚本（`kubejs/server_scripts/*.js`）中均可直接调用全局对象 `SakuraInfinite`：

- `SakuraInfinite.cell(entries, title?, color?)`：参数说明：`entries`：资源字符串或字符串数组；`title`：可选自定义名称；`color`：可选十六进制 RGB（如 `'#66E8FF'` 或 `0x66E8FF`），控制磁盘指示灯颜色 ｜ 返回值：配置完成的 `sakuramemorial:custom_infinite_cell` 物品堆
- `SakuraInfinite.unit(entries, title?, color?)`：参数说明：同上 ｜ 返回值：配置完成的 `sakuramemorial:mnemosyne_athenaeum_infinite_custom` 物品堆


---

## 支持的资源条目格式

可以在 `entries` 数组中任意混写以下格式：

- **物品**：前缀／格式：`item:<id>` 或直接写 `<id>` ｜ 示例：`'minecraft:diamond'`、 `'item:ae2:certus_quartz_crystal'`
- **流体**：前缀／格式：`fluid:<id>` ｜ 示例：`'fluid:minecraft:water'`、 `'fluid:mekanism:brine'`
- **Mekanism 化学品** *（可选）*：前缀／格式：`chemical:<id>` 或 `gas:<id>` ｜ 示例：`'chemical:mekanism:oxygen'`、 `'gas:mekanism:fissile_fuel'`
- **繁樱幻忆概念键**：前缀／格式：`sakura:<名称>` 或 `aspect:<名称>` ｜ 示例：`'sakura:weeping_rime'`、 `'sakura:chrono_echo'`
- **AppliedFlux FE 能量** *（可选）*：前缀／格式：`'fe'` 或 `'flux:fe'` ｜ 示例：`'fe'`


> 💡 填写了不存在的 ID 或尚未安装的可选模组资源时会自动安全跳过，不会导致游戏崩溃。

---

## 完整示例脚本

> `// kubejs/server_scripts/custom_infinite.js`  
> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 1. 混写物品 + 流体 + 化学品 + 繁樱概念键的自定义无限磁盘`  
> `  const starlightCell = SakuraInfinite.cell([`  
> `    'minecraft:glowstone_dust',`  
> `    'minecraft:redstone',`  
> `    'fluid:minecraft:water',`  
> `    'chemical:mekanism:oxygen',`  
> `    'sakura:radiant_gleam'`  
> `  ], '星光补给无限磁盘', '#66E8FF')`  
> `  event.shaped(starlightCell, [`  
> `    'GRG',`  
> `    'RCR',`  
> `    'GRG'`  
> `  ], {`  
> `    G: 'minecraft:glowstone',`  
> `    R: 'minecraft:redstone_block',`  
> `    C: 'sakuramemorial:sakura_memorial_cell_housing'`  
> `  })`  
> `  // 2. 在永冻圣殿合成的自定义幻忆秘阁无限单元`  
> `  const packUnit = SakuraInfinite.unit([`  
> `    'minecraft:nether_star',`  
> `    'fluid:mekanism:brine',`  
> `    'chemical:mekanism:hydrogen',`  
> `    'fe'`  
> `  ], '整合包终局无限单元', '#FF8CE0')`  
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


> 💡 **JEI 自动区分**：本模组已为 `custom_infinite_cell` 与 `mnemosyne_athenaeum_infinite_custom` 注册专属 JEI 子类型解析器，你创建的每一款不同配置的自定义无限磁盘与单元都能在 JEI 中独立区分配方与提示。
