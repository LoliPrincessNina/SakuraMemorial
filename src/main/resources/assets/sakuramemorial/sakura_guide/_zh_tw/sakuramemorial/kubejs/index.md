---
navigation:
  title: KubeJS 教學
  icon: sakuramemorial:filled_module
  max_depth: 2
  position: 95
---
# KubeJS 教學

這一章寫給 **想修改或新增本模組配方的整合包作者**，就算你從沒寫過程式也沒關係！

本模組內建 **KubeJS 7.2（Minecraft 1.21.1 NeoForge）** 的配方支援，並採嚴格可選依賴隔離（未安裝 KubeJS 或 Mekanism 時模組皆可正常啟動）。你可以：
- 為任何繁櫻單方塊機器（包含 **繁櫻織夢儀**）與終局多方塊 **永凍聖殿** 新增配方；
- 使用 **AE2 Generic Keys**（`generic_key_inputs`／`generic_key_outputs`，支援本模組 12 種概念鍵、物品、流體與其他附屬模組 AEKey）及內建的 `SakuraKey` 工具；
- 安全地指定 **Mekanism 化學品**（`chemical_input(s)`／`chemical_output(s)`），即使未安裝 Mekanism 也不會崩潰；
- **刪除** 模組自帶的機器或永凍聖殿配方；
- 發明 **全新的模塊**，讓玩家在繁櫻匠作站製作；
- 使用 `SakuraInfinite.cell`／`SakuraInfinite.unit` 自由混寫 **自訂無限磁盤與幻憶秘閣自訂無限單元**（支援物品、流體、化學品、繁櫻概念鍵與 FE）。

## 建議閱讀順序
- **1**：頁面：[寫出你的第一個配方](first_recipe.md) ｜ 內容：從建立檔案到在遊戲中看到成果
- **2**：頁面：[配方語法完整說明](syntax.md) ｜ 內容：所有參數、AE2 Generic Key、化學品、`SakuraKey` 與永凍聖殿語法
- **3**：頁面：[功能槽與 recipeGroup](function_slot.md) ｜ 內容：最重要也最容易出錯的觀念
- **4**：頁面：[各機器支援表](machines.md) ｜ 內容：每台機器的格數、流體、AE 鍵、化學品與永凍聖殿支援
- **5**：頁面：[範例大全](examples.md) ｜ 內容：可直接複製修改的完整範例（含織夢儀、化學品、永凍聖殿）
- **6**：頁面：[自訂模塊](custom_modules.md) ｜ 內容：發明自己的配方組與模塊
- **7**：頁面：[刪除與修改配方](removing.md) ｜ 內容：移除或替換既有機器與永凍聖殿配方
- **8**：頁面：[JSON 資料包寫法](json_datapack.md) ｜ 內容：不用 KubeJS 也能寫機器、織夢儀與永凍聖殿配方
- **9**：頁面：[自訂無限磁盤與單元](custom_infinite.md) ｜ 內容：使用 `SakuraInfinite` 混寫自訂無限磁盤與秘閣自訂無限單元
- **10**：頁面：[疑難排解](troubleshooting.md) ｜ 內容：配方沒出現或機器不動？看這裡


## 30 秒快速預覽

> `// 檔案位置：kubejs/server_scripts/sakura.js`  
> `ServerEvents.recipes(event => {`  
> `  const sm = event.recipes.sakuramemorial`  
> `  // 單方塊機器配方`  
> `  sm.sakura_calciner(`  
> `    ['2x minecraft:iron_ingot'],   // 產物`  
> `    ['minecraft:raw_iron']         // 原料`  
> `  )`  
> `    .recipeGroup('minecraft:smelting') // 功能槽要放「熔爐燒煉」模塊`  
> `    .energy(2000)                      // 總共消耗 2000 AE`  
> `    .time(80)                          // 80 tick = 4 秒`  
> `  // 繁櫻織夢儀：使用 AE2 Generic Key`  
> `  sm.sakura_dreamweaver(`  
> `    ['sakuramemorial:sakura_memorial_alloy'],`  
> `    ['sakuramemorial:sakura_ingot']`  
> `  )`  
> `    .genericKeyInputs(['1000x sakuramemorial:sakura_memorial'])`  
> `    .energy(16000)`  
> `    .time(100)`  
> `})`  


這段腳本讓 **繁櫻鍛冶儀** 把 1 個粗鐵燒成 2 個鐵錠，並為 **繁櫻織夢儀** 新增一個消耗 1,000 **繁櫻幻憶** AE 鍵的配方。
