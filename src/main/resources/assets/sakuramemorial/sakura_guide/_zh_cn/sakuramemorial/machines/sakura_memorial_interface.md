---
navigation:
  title: 繁樱幻忆接口
  icon: sakuramemorial:sakura_memorial_interface
  parent: sakuramemorial/machines/index.md
  position: 24
item_ids:
  - sakuramemorial:sakura_memorial_interface
---
# 繁樱幻忆接口

<ItemImage id="sakuramemorial:sakura_memorial_interface" scale="3" />

拥有 **36 个设定过滤槽 + 36 个内部缓存槽（9×4）** 的超大容量 ME 接口，单槽可安心设定极高的库存上限。

## 规格一览
| 项目 | 说明 |
| :--- | :--- |
| 设定 / 缓存槽 | 各 36 格（9×4，支持通过界面长度分页或全展开） |
| 频道需求 | **1 频道** |
| 待机耗电 | 2 AE/t |
| 支持类型 | 物品、流体、繁樱幻忆特殊材料，以及 Mekanism 化学品（需安装 Applied Mekanistics） |
| 扳手操作 | 潜行 + 扳手右键拆除 |

## 核心功能
- **CPU 优先回流**：外部机器或管道推入产物时，会优先送往等待中的 AE2 合成 CPU 与梦境星盘子 CPU，剩余数量再存入 ME 网络或本地缓存。
- **多余物品自动回存**：定期将缓存槽与设定目标对齐，自动把超出设定量的物品／流体送回 CPU 或 ME 存储。
- **槽位操作**：
  - 手持物品或流体容器点击设定槽（或直接从 JEI 拖入）即可设定目标；空手点击清空。
  - 点击已填充设定槽上方的 **齿轮按钮**（或中键点击槽位）可打开精确数量弹窗（支持 `K/M/G/T/P/E` 后缀），也可用鼠标滚轮微调（`Shift` ±64、`Ctrl` ±1000）。
- **左侧翼页按钮**：
  - **?** — 打开本说明页面
  - **界面长度** — 切换短（1 行 / 4 页）、中（2 行 / 2 页）、长（3 行 / 2 页）或全展开（4 行同屏）
  - **CPU 优先回流** — 开关产物优先返还至合成 CPU
  - **多余自动回存** — 开关超出设定量的自动回存
  - **优先级** — 打开优先级面板（`±1 / ±10 / ±100 / ±1000` 或直接输入）

## 合成
<RecipeFor id="sakuramemorial:sakura_memorial_interface" />
