---
navigation:
  title: Custom Infinite Cells & Units
  icon: sakuramemorial:custom_infinite_cell
  parent: sakuramemorial/kubejs/index.md
  position: 9
---
# Custom Infinite Cells & Units (`SakuraInfinite`)

Sakura Memorial provides two blank, DataComponent-driven infinite templates specifically for modpack authors:
- <ItemLink id="sakuramemorial:custom_infinite_cell" /> (`sakuramemorial:custom_infinite_cell`) — works inside any ME Drive, Sakura Memorial Drive, or ME Chest.
- <ItemLink id="sakuramemorial:mnemosyne_athenaeum_infinite_custom" /> (`sakuramemorial:mnemosyne_athenaeum_infinite_custom`) — mounts directly inside the 128 Storage Wall slots of the [Mnemosyne Athenaeum](../multiblocks/mnemosyne_athenaeum.md).

Both templates support **unlimited mixed resources inside a single cell or unit**: you can freely combine **items, fluids, Mekanism chemicals, Sakura Memorial Aspects, and AppliedFlux FE** all in one!

---

## Global Helper: `SakuraInfinite`

Inside any KubeJS server script (`kubejs/server_scripts/*.js`), the global `SakuraInfinite` object is automatically available:

- `SakuraInfinite.cell(entries, title?, color?)`：Parameters：`entries`: string or string array; `title`: optional display name; `color`: optional hex RGB (`'#66E8FF'` or `0x66E8FF`) for the cell LED glow ｜ Returns：Configured `ItemStack` of `sakuramemorial:custom_infinite_cell`
- `SakuraInfinite.unit(entries, title?, color?)`：Parameters：Same as above ｜ Returns：Configured `ItemStack` of `sakuramemorial:mnemosyne_athenaeum_infinite_custom`


---

## Supported Entry Prefixes

You can mix any combination of the following strings in `entries`:

- **Item**：Prefix / Format：`item:<id>` or bare `<id>` ｜ Example：`'minecraft:diamond'`, `'item:ae2:certus_quartz_crystal'`
- **Fluid**：Prefix / Format：`fluid:<id>` ｜ Example：`'fluid:minecraft:water'`, `'fluid:mekanism:brine'`
- **Mekanism Chemical** *(optional)*：Prefix / Format：`chemical:<id>` or `gas:<id>` ｜ Example：`'chemical:mekanism:oxygen'`, `'gas:mekanism:fissile_fuel'`
- **Sakura Memorial Aspect**：Prefix / Format：`sakura:<name>` or `aspect:<name>` ｜ Example：`'sakura:weeping_rime'`, `'sakura:chrono_echo'`
- **AppliedFlux FE** *(optional)*：Prefix / Format：`'fe'` or `'flux:fe'` ｜ Example：`'fe'`


> 💡 Unknown IDs or optional mods that are not installed are safely ignored without crashing the game.

---

## Complete Example Script

> `// kubejs/server_scripts/custom_infinite.js`  
> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 1. Custom Infinite Cell mixing Items + Fluids + Chemicals + Sakura Aspects`  
> `  const starlightCell = SakuraInfinite.cell([`  
> `    'minecraft:glowstone_dust',`  
> `    'minecraft:redstone',`  
> `    'fluid:minecraft:water',`  
> `    'chemical:mekanism:oxygen',`  
> `    'sakura:radiant_gleam'`  
> `  ], 'Starlight Starter Infinite Cell', '#66E8FF')`  
> `  event.shaped(starlightCell, [`  
> `    'GRG',`  
> `    'RCR',`  
> `    'GRG'`  
> `  ], {`  
> `    G: 'minecraft:glowstone',`  
> `    R: 'minecraft:redstone_block',`  
> `    C: 'sakuramemorial:sakura_memorial_cell_housing'`  
> `  })`  
> `  // 2. Custom Mnemosyne Athenaeum Infinite Unit crafted in the Permafrost Pantheon`  
> `  const packUnit = SakuraInfinite.unit([`  
> `    'minecraft:nether_star',`  
> `    'fluid:mekanism:brine',`  
> `    'chemical:mekanism:hydrogen',`  
> `    'fe'`  
> `  ], 'Modpack Endgame Infinite Unit', '#FF8CE0')`  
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


> 💡 **JEI Compatibility**: Sakura Memorial registers a dedicated JEI subtype interpreter for both `custom_infinite_cell` and `mnemosyne_athenaeum_infinite_custom`, so every distinct KubeJS custom cell and custom unit appears cleanly with its own recipes and tooltip!
