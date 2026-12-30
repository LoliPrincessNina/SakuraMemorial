---
navigation:
  title: Write Your First Recipe
  icon: minecraft:writable_book
  parent: sakuramemorial/kubejs/index.md
  position: 1
---
# Write Your First Recipe

Let's start with something simple: **make the Sakura Refluentor (Dyeing Module) dye 1 Cobblestone into 1 Pink Wool.**

## Step 1: Install KubeJS
Install **KubeJS** for Minecraft 1.21.1 NeoForge (along with Rhino, which it requires). Launch the game once and a `kubejs` folder will appear inside your `.minecraft` (or modpack) folder.

## Step 2: Create a Script File
Create a new file in the location below (name it whatever you like, as long as it ends in `.js`):

> `kubejs/`  
> `└─ server_scripts/`  
> `   └─ sakura_recipes.js   ← Create this file`  


> 💡 Recipe scripts **must go inside `server_scripts`**. Putting them in the wrong folder means they won't run.

## Step 3: Paste the Code
Open the file in any text editor (VS Code is great) and paste:

> `// All recipes must be placed inside ServerEvents.recipes`  
> `ServerEvents.recipes(event => {`  
> `  // Sakura Refluentor recipe`  
> `  event.recipes.sakuramemorial.sakura_refluentor(`  
> `    ['minecraft:pink_wool'],     // 1st argument: outputs (array)`  
> `    ['minecraft:cobblestone']    // 2nd argument: inputs (array)`  
> `  )`  
> `    .recipeGroup('sakuramemorial:dyeing') // Put the Dyeing Module in the Function Slot`  
> `    .energy(1000)                         // Total energy: 1000 AE`  
> `    .time(40)                             // 40 ticks = 2 seconds`  
> `})`  


## Step 4: Reload
- Run `/reload` in-game, or
- Rejoin your world.

If anything goes wrong, red error text will show up in chat; you can also check `logs/kubejs/server.log`.

## Step 5: Test It
1. Search for "Pink Wool" in JEI and press **`R`**—you should see your new Sakura Refluentor recipe.
2. Put a **Dyeing Module** and Cobblestone into a Sakura Refluentor with power... success! 🎉

## Line-by-Line Breakdown
- `ServerEvents.recipes(event => { ... })`："When the server loads recipes, run the code inside the curly braces." `event` is your toolbox for adding and removing recipes.
- `event.recipes.sakuramemorial`：Accesses this mod's recipe helpers
- `.sakura_refluentor(outputs, inputs)`：Adds a Sakura Refluentor recipe. Swap the name for any other machine ID to target that machine.
- `['minecraft:pink_wool']`：Output list. Wrap it in `[ ]` and separate multiple outputs with commas.
- `.recipeGroup('...')`：Sets what must go in the Function Slot ([full details](function_slot.md))
- `.energy(1000)`：Total AE consumed to finish **one** craft (not per tick)
- `.time(40)`：Duration in ticks (20 ticks = 1 second)


> 💡 `.recipeGroup()`, `.energy()`, and `.time()` are all **optional**. If omitted, defaults are: Blank Module, 16,000 AE, and 200 ticks.

Next step: [Full Recipe Syntax](syntax.md)
