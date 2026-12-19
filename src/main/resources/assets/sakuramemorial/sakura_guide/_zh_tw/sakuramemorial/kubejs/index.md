---
navigation:
  title: KubeJS 教學
  icon: sakuramemorial:filled_module
  max_depth: 2
  position: 90
---
# KubeJS 教學

這一章寫給 **想修改或新增本模組配方的整合包作者**，就算你從沒寫過程式也沒關係！

本模組內建 **KubeJS 7.2（Minecraft 1.21.1 NeoForge）** 的配方支援。你可以：
- 為任何繁櫻機器 **新增配方**；
- **刪除** 模組自帶的配方；
- 發明 **全新的模塊**，讓玩家在繁櫻匠作站製作。

## 建議閱讀順序
| 順序 | 頁面 | 內容 |
| :--- | :--- | :--- |
| 1 | [寫出你的第一個配方](first_recipe.md) | 從建立檔案到在遊戲中看到成果 |
| 2 | [配方語法完整說明](syntax.md) | 每個參數的意思、格式、預設值 |
| 3 | [功能槽與 recipeGroup](function_slot.md) | 最重要也最容易出錯的觀念 |
| 4 | [各機器支援表](machines.md) | 每台機器有幾格、能不能用流體 |
| 5 | [範例大全](examples.md) | 可以直接複製修改的完整範例 |
| 6 | [自訂模塊](custom_modules.md) | 發明自己的配方組與模塊 |
| 7 | [刪除與修改配方](removing.md) | 移除或替換既有配方 |
| 8 | [JSON 資料包寫法](json_datapack.md) | 不用 KubeJS 也能加配方 |
| 9 | [疑難排解](troubleshooting.md) | 配方沒出現？看這裡 |

## 30 秒快速預覽
```js
// 檔案位置：kubejs/server_scripts/sakura.js
ServerEvents.recipes(event => {
  event.recipes.sakuramemorial.sakura_calciner(
    ['2x minecraft:iron_ingot'],   // 產物
    ['minecraft:raw_iron']         // 原料
  )
    .recipeGroup('minecraft:smelting') // 功能槽要放「熔爐燒煉」模塊
    .energy(2000)                      // 總共消耗 2000 AE
    .time(80)                          // 80 tick = 4 秒
})
```
這段程式讓 **繁櫻鍛冶儀** 在裝上熔爐模塊時，把 1 個粗鐵燒成 **2 個** 鐵錠。
