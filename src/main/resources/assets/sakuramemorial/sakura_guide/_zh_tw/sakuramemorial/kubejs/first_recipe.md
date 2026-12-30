---
navigation:
  title: 寫出你的第一個配方
  icon: minecraft:writable_book
  parent: sakuramemorial/kubejs/index.md
  position: 1
---
# 寫出你的第一個配方

我們要做一件很簡單的事：**讓繁櫻迴流儀（染色模塊）把 1 個圓石染成 1 個粉紅色羊毛。**

## 步驟 1：安裝 KubeJS
安裝對應 Minecraft 1.21.1 NeoForge 的 **KubeJS**（以及它需要的 Rhino）。啟動一次遊戲後，`.minecraft` 資料夾（或整合包資料夾）會出現一個 `kubejs` 資料夾。

## 步驟 2：建立腳本檔案
在下面的位置建立一個新檔案（名字可以自己取，副檔名必須是 `.js`）：

> `kubejs/`  
> `└─ server_scripts/`  
> `   └─ sakura_recipes.js   ← 建立這個檔案`  


> 💡 配方腳本 **一定要放在 `server_scripts`**，放錯資料夾不會生效。

## 步驟 3：貼上程式碼
用任何文字編輯器（推薦 VS Code）打開檔案，貼上：

> `// 所有配方都要寫在 ServerEvents.recipes 裡面`  
> `ServerEvents.recipes(event => {`  
> `  // 繁櫻迴流儀的配方`  
> `  event.recipes.sakuramemorial.sakura_refluentor(`  
> `    ['minecraft:pink_wool'],     // 第 1 個參數：產物（陣列）`  
> `    ['minecraft:cobblestone']    // 第 2 個參數：原料（陣列）`  
> `  )`  
> `    .recipeGroup('sakuramemorial:dyeing') // 功能槽要放「染色」模塊`  
> `    .energy(1000)                         // 總耗能 1000 AE`  
> `    .time(40)                             // 40 tick = 2 秒`  
> `})`  


## 步驟 4：重新載入
- 在遊戲中輸入指令 `/reload`，或
- 重新進入世界。

如果有錯誤，聊天欄會出現紅字提示；也可以查看 `logs/kubejs/server.log`。

## 步驟 5：測試
1. 在 JEI 中搜尋「粉紅色羊毛」，按 **`R`**，應該會看到繁櫻迴流儀的新配方。
2. 在繁櫻迴流儀放入 **染色模塊**、圓石、接上電……成功！🎉

## 逐行解說
- `ServerEvents.recipes(event => { ... })`：「當伺服器載入配方時，執行大括號裡的內容」。`event` 是一個工具箱，裡面有新增／刪除配方的功能。
- `event.recipes.sakuramemorial`：取得本模組的配方工具
- `.sakura_refluentor(產物, 原料)`：新增一個「繁櫻迴流儀」配方。把名稱換成其他機器 ID 就能做其他機器的配方。
- `['minecraft:pink_wool']`：產物清單。用 `[ ]` 包起來，多個產物用逗號分開。
- `.recipeGroup('...')`：指定功能槽要放什麼（[詳細說明](function_slot.md)）
- `.energy(1000)`：完成 **一次** 配方總共消耗的 AE（不是每 tick）
- `.time(40)`：完成一次需要的 tick 數（20 tick = 1 秒）


> 💡 `.recipeGroup()`、`.energy()`、`.time()` 都是 **可以省略** 的。省略時：功能槽 = 空白模塊、耗能 = 16000 AE、時間 = 200 tick。

下一步：[配方語法完整說明](syntax.md)
