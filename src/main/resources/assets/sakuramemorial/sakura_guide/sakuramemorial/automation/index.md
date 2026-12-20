---
navigation:
  title: Automation & Machine UI
  icon: minecraft:hopper
  max_depth: 2
  position: 50
---
# Automation & Machine UI

Every Sakura machine has built-in automation features, so most of the time **you won't need any extra pipe mods at all**.

| Page | Contents |
| :--- | :--- |
| [Side IO & Auto-Import/Export](io_configuration.md) | Set which sides accept or send items and let machines pull/push automatically |
| [Redstone, Whitelist & Auto-Balance](whitelist_redstone.md) | Control machines with redstone, lock outputs, and split ingredients evenly |
| [Fluid & Chemical Tank Interaction](tank_interaction.md) | Click tanks directly with buckets and other containers |

## 3 Most Common Automation Setups
1. **Simplest**: install an [AE Output Card](../upgrades/ae_output.md), then feed ingredients with an AE2 **ME Interface** or **Pattern Provider**. Outputs flow straight back into your network.
2. **Pure pipes / chests**: set one side to "Input" next to a chest, another side to "Output" next to another chest, and turn on "Auto-Import / Auto-Export".
3. **One-click copy**: use a [Sakura Memorial Card](../tools/memory_card.md) to paste one machine's settings across an entire row of matching machines.
