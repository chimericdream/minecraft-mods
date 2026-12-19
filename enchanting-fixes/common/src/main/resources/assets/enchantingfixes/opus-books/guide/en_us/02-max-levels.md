---
title: Maximum levels
icon: item:minecraft:enchanting_table
tags: [features, settings]
summary: Set the maximum level of each enchantment.
---
Use the [settings](04-settings.md) to set the maximum level of every enchantment, from 1 to 255. By default, each
vanilla enchantment with more than one level can go up to level X, or its hard cap if that's lower. Enchantments that
aren't in the list, such as ones from other mods, keep their usual maximum, but you can set a default maximum for them
too. The list also sets [Advanced Silk Touch](07-silk-touch.md) to level XXX.

## What changes

* **Anvil:** below the vanilla maximum, everything works as normal. At or above it, two items with the same level give a
  result one level higher, so two Sharpness V books make Sharpness VI. The anvil has no 40-level limit either, so you
  can make high levels in survival as long as you can pay the cost. The Linear Upgrades [setting](04-settings.md) makes
  high levels cheaper.
* **Commands:** `/enchant` accepts levels up to the new maximum.
* **Creative inventory:** it shows an enchanted book for each level, up to the new maximum.
* **Random enchantments:** they can go above the vanilla maximum. The Random Enchantment Levels setting controls how
  far.

## Random enchantments

Random enchantments come from chest loot, villager trades, piglin bartering, the enchanting table, and mob equipment.
The Random Enchantment Levels [setting](04-settings.md) sets their maximum level:

| Mode | Maximum level |
| --- | --- |
| Off | The vanilla maximum, for example Sharpness V. |
| Balanced (default) | 2 levels above the vanilla maximum, for example Sharpness VII. |
| Insane | The maximum level from the config. If Looting has a maximum of L, a chest can have a Looting L book. |

The enchanting table picks the level from the enchanting power, so even in Insane mode, it gives at most 4 levels above
the vanilla maximum, for example Projectile Protection VIII. Single-level enchantments are the exception: if you raise
the maximum of one, such as Silk Touch, the table can offer that full level in Insane mode.

> [!CAUTION]
> Depending on the maximum level for a given enchantment, the "Insane" mode may result in extremely difficult mobs or
> absurdly powerful chest loot. For example, if Sharpness and Protection are capped at their absolute maximum, you may
> find yourself facing an armored zombie immune to most attacks who can kill you with a single hit.

## Single-level enchantments

Silk Touch, Mending, and other single-level enchantments aren't in the default list, so they stay at level 1 unless you
add them or turn on the related setting. Most do the same thing at every level, but Aqua Affinity and Multishot get
stronger at higher levels.

## Hard caps

Some enchantments have a hard cap, above which a higher level gives no more benefit or breaks the enchantment. The caps
are built into the mod, so the settings can't go above them. If you set a higher value, the cap becomes the maximum.

| Enchantment | Cap | Reason |
| --- | --- | --- |
| Protection | XX | All protection enchantments share a limit of 20 points. |
| Fire, Blast, and Projectile Protection | X | The same limit of 20 points. |
| Feather Falling | VII | The same limit of 20 points. |
| Depth Strider | III | At III, you already move in water at the same speed as on land. |
| Swift Sneak | V | At V, you already sneak at the same speed as you walk. |
| Quick Charge | V | The crossbow loads immediately. |
| Breach | VI | Armor gives no protection. |
| Knockback | L | A hit sends the target about 200 blocks. |
| Thorns | VII | Thorns activates on each hit. |
| Frost Walker | XIV | The radius is at its limit of 16 blocks. |
| Efficiency | XXXII | The mining speed is at its limit. |
| Aqua Affinity | XXV | The mining speed in water is at its limit. |
| Luck of the Sea | LXXXV | All catches are treasure. |
| Lure | V | At VI and higher, no fish bites. |

**Exceptions:** because enchantments are data-driven, a data pack can set a higher maximum level for one of these
enchantments. In that case, the data pack takes precedence.

**Removing the caps:** the [Scaling Enchantments](03-scaling-enchantments.md) data pack removes some of them.

> [!NOTE]
> Minecraft only shows level numerals up to X. Higher levels show as a text key, such as `enchantment.level.11`. The
> Enchantment Numbers Fix mod shows them correctly.
