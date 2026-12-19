---
navigation:
  title: 繁樱幻忆卡（记忆卡）
  icon: sakuramemorial:sakura_memory_card
  parent: sakuramemorial/tools/index.md
  position: 1
item_ids:
  - sakuramemorial:sakura_memory_card
---
# 繁樱幻忆卡（记忆卡）

<ItemImage id="sakuramemorial:sakura_memory_card" scale="2" />

一张专门给繁樱机器用的“设置复制卡”。设置好一台机器，就能把同样的设置 **贴到其他机器上**，甚至一次贴一整排！

> 💡 不要和升级卡用的 <ItemLink id="sakuramemorial:sakura_memorial_card" /> 搞混喔，它们中文名称相同但用途完全不同。

## 可以复制哪些设置？
- **六面 IO**（含自动输入／输出、AE 输出优先顺序）
- **配方白名单**
- **红石模式**
- **自动平均分配**

每一项都可以单独开关。**不会** 复制物品、升级卡或模块。

## 操作方式
| 操作 | 效果 |
| :--- | :--- |
| **Shift + 右键空气** | 打开设置画面：选择要同步哪些项目、是否默认连锁粘贴、连锁上限（1～1024 台，默认 64） |
| **Shift + 右键机器** | 把这台机器的设置 **存进卡片** |
| **右键机器** | 把卡片的设置 **贴到这台机器**（如果开启了默认连锁，会连锁粘贴） |
| **Ctrl + 右键机器** | 强制 **连锁粘贴**：从这台机器开始，贴到所有相邻、相连的 **同种机器** |

> 💡 连锁粘贴只会作用在 **已加载的区块** 内，不会强制加载区块。

## 合成
8 个繁樱水晶围绕 1 张 AE2 **记忆卡**。

<RecipeFor id="sakuramemorial:sakura_memory_card" />
