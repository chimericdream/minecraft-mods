# Enchanting Fixes (Fabric/NeoForge)

![Version: 1.0.0-beta.0](https://img.shields.io/badge/version-1.0.0--beta.0-blueviolet?style=flat-square) ![Modloader: Fabric](https://img.shields.io/badge/modloader-Fabric-1976d2?style=flat-square) ![Modloader: NeoForge](https://img.shields.io/badge/modloader-NeoForge-1976d2?style=flat-square) ![Client: required](https://img.shields.io/badge/client-required-4caf50?style=flat-square) ![Server: required](https://img.shields.io/badge/server-required-4caf50?style=flat-square)

_Fixes for enchanting and enchanted books._

## Minecraft Versions

* 26.2: supported

## Current Features

* **Higher max enchantment levels**: configurable max levels (up to 255) on a per-enchantment basis. By default, vanilla
  enchantments have a max level of 10, or that enchantment's hard cap, whichever is lower. Refer to the in-game Opus
  guide for more details.
* **Enchantments as loot**: configurable max level to apply when an enchantment is acquired as loot from a mob, loot
  chest, enchanting table, villager trade, or piglin bartering.
    * **Off**: enchantments acquired this way cannot go beyond their vanilla max level
    * **Balanced (default)**: random enchantments can be up to 2 levels above their vanilla maximum
    * **Insane**: random enchantments can be any level from 1 to the configured max level, though the
      enchanting table is more limited
* **Removed anvil limit**: no more "Too Expensive!" when repairing or enchanting items in an anvil.
* **Linear upgrades**: instead of requiring an exponential number of books to reach high enchantment levels, any book
  whose level is at or above the vanilla limit can increase the current level by 1. For example, combining a Fortune X
  book with a Fortune III book results in a Fortune XI book.
* **Fixed XP costs**: XP costs are calculated in terms of XP "points" instead of levels. So a player with 100 XP levels
  doesn't pay drastically more than a player with 30 XP levels when something costs "3 levels". The costs are calculated
  based on how much XP is needed to go from level 0 to level N, where N is the cost.
* **Remove enchantment incompatibilities**: allow enchantments that normally conflict with each other to stack. For
  example, Mending and Infinity on a bow, all Protection enchants on armor, etc. Enchantments whose effects are mutually
  exclusive, such as Fortune and Silk Touch, are still incompatible.
* **In-game guide**: craft with a book and any enchanted book, or run `/opus give enchantingfixes:guide`.
  (Requires [Opus](https://www.curseforge.com/minecraft/mc-mods/opus) v1.2.0 or newer)
* **Guide advancement**: an advancement for getting the in-game guide. (Requires Opus)
* **`/enchfix fixbooks` command**: resets the current repair cost of any enchanted book in your inventory to 0. Only
  applies to books with a single enchantment.
* **Scaling enchantments (optional data pack)**: modifies the calculation of some enchants which otherwise have a hard
  cap. For example, above level 3, Quick Charge reduces the time to load a crossbow, reaching "immediate" at level 30.
* **Advanced Silk Touch (optional data pack)**: max level 30. It's like silk touch, but advanced! Master librarians have
  a small chance to sell a high-level (10-15) Advanced Silk Touch book.
    * Level 1: dirt paths and farmland
    * Level 3: suspicious blocks
    * Level 5: budding amethyst
    * Level 7: infested blocks
    * Level 10: mob spawners
    * Level 15: reinforced deepslate
    * Level 30: bedrock

## Maximum levels

These settings allow granular control over the maximum level of every enchantment, up to a hard cap of 255. Notably,
they affect the following gameplay elements:

* The anvil: when combining items or books in an anvil below the vanilla maximum level, everything works as normal.
  At or above it, two items with the same level for a given enchantment give a result one level higher. For example,
  two Fortune II books produce a Fortune III book as normal, and two Fortune III books produce a Fortune IV book. The
  Linear Upgrades setting (see below) lets items with different levels combine the same way.
* `/enchant`: the command accepts levels up to the new maximum for a given enchantment.
* Enchanted items as loot: randomly generated enchantments can go beyond their vanilla maximum. Just how far beyond is
  controlled by the setting below.

### Random enchantment levels

Random enchantments come from chest loot, villager trades, piglin bartering, the enchanting table, and mob equipment.
The Random Enchantment Levels setting sets their maximum level:

| Mode               | Maximum level of random enchantments                                                                                                 |
|--------------------|--------------------------------------------------------------------------------------------------------------------------------------|
| Off                | The vanilla maximum level, for example Sharpness V.                                                                                  |
| Balanced (default) | 2 levels above the vanilla maximum level, for example Sharpness VII.                                                                 |
| Insane             | The maximum level from the config. Each level has the same chance. If Looting has a maximum of L, a chest can have a Looting L book. |

The maximum level from the config applies in all modes. The enchanting table and some loot pick the level from the
enchanting power. At the table, this means at most 4 levels above the vanilla maximum, even in Insane mode, for example
Projectile Protection VIII. Single-level enchantments are the exception: if you raise the maximum of one, such as Silk
Touch, the table can offer that full level in Insane mode.

> [!CAUTION]
> Depending on the maximum level for a given enchantment, the "Insane" mode may result in extremely difficult
> mobs or absurdly powerful chest loot. For example, if Sharpness and Protection are capped at their absolute maximum,
> you may find yourself facing an armored zombie immune to most attacks who can kill you with a single hit.

### Hard caps

Some enchantments have a hard cap, above which a higher level gives no further benefit or breaks the enchantment. These
caps are built into the mod and cannot be overridden by config. Configuring a value above these will result in the
effective maximum being set to the number in the table below.

| Enchantment                                              | Cap   | Reason                                                                                               |
|----------------------------------------------------------|-------|------------------------------------------------------------------------------------------------------|
| Protection                                               | XX    | All protection enchantments share a limit of 20 points.                                              |
| Fire Protection, Blast Protection, Projectile Protection | X     | The same limit of 20 points.                                                                         |
| Feather Falling                                          | VII   | The same limit of 20 points.                                                                         |
| Depth Strider                                            | III   | At III, you already move in water at the same speed as on land.                                      |
| Swift Sneak                                              | V     | At V, you already sneak at the same speed as you walk.                                               |
| Quick Charge                                             | V     | At V, the crossbow loads immediately.                                                                |
| Breach                                                   | VI    | At VI, armor gives no protection.                                                                    |
| Knockback                                                | L     | At L, a hit sends the target about 200 blocks. Above L, the target goes so far that it stops moving. |
| Thorns                                                   | VII   | At VII, Thorns activates on each hit.                                                                |
| Frost Walker                                             | XIV   | At XIV, the radius is at its limit of 16 blocks.                                                     |
| Efficiency                                               | XXXII | At XXXII, the mining speed is at its limit.                                                          |
| Aqua Affinity                                            | XXV   | At XXV, the mining speed in water is at its limit.                                                   |
| Luck of the Sea                                          | LXXXV | At LXXXV, all catches are treasure.                                                                  |
| Lure                                                     | V     | At VI and higher, no fish bites.                                                                     |

**Exceptions**: because enchantments are data-driven, a data pack can set a higher maximum level for one of these
enchantments. In such cases, the data pack takes precedence.

**Removing the caps**: the mod has a built-in data pack that can be enabled on a per-world basis. See "Scaling
Enchantments" below.

### Single-level enchantments

Most single-level enchantments have the same effect at all levels, but not all of them. At higher levels, Aqua Affinity
and Multishot get stronger.

## Linear anvil upgrades (default: off)

In vanilla, the mechanics of anvils are complicated and difficult to remember. The Linear Upgrades setting changes this
in two ways:

* Repair costs cap at 31 levels.
* When combining items with the same enchantment at or above its vanilla maximum level, the result is one level above
  the higher of the two levels. For example, Sharpness 40 and a Sharpness V book give Sharpness 41.

Below the vanilla maximum, the anvil behavior is unchanged.

| Sharpness | Sharpness V books after Sharpness V | Vanilla cost of the last step | Linear cost of each step |
|-----------|-------------------------------------|-------------------------------|--------------------------|
| X         | 32 (vanilla), 5 (linear)            | about 40 levels               | about 41 levels          |
| XV        | 1,024 (vanilla), 10 (linear)        | about 1,000 levels            | about 46 levels          |
| 100       | too many (vanilla), 95 (linear)     | not possible                  | about 131 levels         |

## Fixed XP costs (default: on)

In vanilla, a cost of N levels removes your top N levels. Each level needs more XP than the level before it. The same
cost takes more XP at a higher level.

Fixed XP Costs makes a cost of N levels take the XP from level 0 to level N. This applies to the anvil and the
enchanting table. The screens still show the cost in levels. You must still have that number of levels.

| Cost      | Vanilla, at level 30 | Vanilla, at level 100 | Fixed XP Costs, at each level |
|-----------|----------------------|-----------------------|-------------------------------|
| 3 levels  | 306 XP               | 2,172 XP              | 27 XP                         |
| 40 levels | not possible         | 22,300 XP             | 2,920 XP                      |

## Compatible enchantments (default: off)

Turn on Remove Incompatibilities to combine these enchantments on the same item:

| Enchantments                                                         | Item      |
|----------------------------------------------------------------------|-----------|
| Protection, Fire Protection, Blast Protection, Projectile Protection | Armor     |
| Depth Strider, Frost Walker                                          | Boots     |
| Sharpness, Smite, Bane of Arthropods                                 | Weapons   |
| Smite, Bane of Arthropods, Density, Breach                           | Maces     |
| Infinity, Mending                                                    | Bows      |
| Multishot, Piercing                                                  | Crossbows |

A few enchantments stay incompatible, because they have conflicting effects:

* Silk Touch and Fortune: with Silk Touch, the block drops itself, so Fortune has no effect.
* Riptide with Loyalty or Channeling: you cannot throw a trident that has Riptide.

## Advanced Silk Touch data pack

The mod includes the "Enchanting Fixes: Advanced Silk Touch" data pack. You can enable it on a per-world basis in the
same way as the Scaling Enchantments data pack (see below).

Advanced Silk Touch has a maximum level of 30 and works on pickaxes, shovels, axes, and hoes. Each level unlocks the
ability to mine a previously unobtainable block:

| Level | Blocks (higher levels include the blocks of all lower levels)                                 |
|-------|-----------------------------------------------------------------------------------------------|
| I     | Dirt paths and farmland. With Silk Touch, they drop dirt.                                     |
| III   | Suspicious sand and suspicious gravel. The block keeps its loot.                              |
| V     | Budding amethyst                                                                              |
| VII   | Infested blocks. The block keeps its silverfish. With Silk Touch, they drop the normal block. |
| X     | Spawners. The spawner keeps its mob.                                                          |
| XV    | Reinforced deepslate                                                                          |
| XXX   | Bedrock (~80 seconds)                                                                         |

Note that Advanced Silk Touch is designed to enhance the vanilla Silk Touch enchantment, so it does not provide the same
benefit. You need to put both enchantments on a tool to collect all possible block types. Like Silk Touch, Advanced Silk
Touch is incompatible with Fortune.

Randomly generated enchantments treat Advanced Silk Touch as having a "vanilla" maximum of 3 levels for the purpose of
the Random Enchantment Levels setting. For example, in Balanced mode, random Advanced Silk Touch is at most level V. A
master librarian also has a 5% chance to sell an Advanced Silk Touch book at a level from X to XV. The book costs 64
emeralds and a book.

> [!WARNING]
> Bedrock is the floor of the Overworld and the Nether. Below that floor is the void. If you fall into the void, you die
> and lose your items. Don't say we didn't warn you. Mine carefully.

## Scaling Enchantments data pack

The mod includes the "Enchanting Fixes: Scaling Enchantments" data pack. You can enable it on a per-world basis via the
Data Packs screen when you create a world, or with `/datapack enable` for existing worlds. Because of the way
vanilla loads enchantments, you need to close the world and re-open it (or restart the server, if applicable).

From level I to the usual maximum level, each enchantment works as in vanilla. Above that level, the pack changes the
formula:

| Enchantment                                                                           | With the pack                                                                                                                                                                                                                                                                                                             | Cap  |
|---------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------|
| Protection, Fire Protection, Blast Protection, Projectile Protection, Feather Falling | Up to 20 points (80% less damage), the same as vanilla. Above 20 points, each point decreases damage less than the point before it. The decrease gets closer to the Protection Limit % setting (default 95%), but does not reach it. For example, 40 points give 87.5% less damage and 80 points give 91.25% less damage. | none |
| Lure                                                                                  | I to V are the same as vanilla. Above V, the wait gets closer to 29 seconds less than normal, but does not reach it. Fish always bite.                                                                                                                                                                                    | none |
| Quick Charge                                                                          | Above III, the charge time is 1.5 seconds divided by the level. At XXX, the crossbow loads immediately.                                                                                                                                                                                                                   | XXX  |
| Breach                                                                                | Above IV, the part of the armor that Breach ignores gets closer to 100% of full armor, but does not reach it.                                                                                                                                                                                                             | none |
| Thorns                                                                                | Above III, the activation chance gets closer to 100%, but does not reach it. The damage increases with each level and has no limit. Each activation costs 1 durability, not 2.                                                                                                                                            | none |
| Unbreaking (armor only)                                                               | Above III, the chance to prevent durability damage gets closer to 100%, the same as on tools. In vanilla, it stops near 40%. For example, X gives 63%.                                                                                                                                                                    | none |

The other hard caps described above do not change.

## Issues & Suggestions

Please use the [GitHub issue tracker](https://github.com/chimericdream/minecraft-mods/issues) to report any bugs you
find or suggest new features.

## Credits

Obviously this mod would not be possible if not for the people at Mojang making an awesome game. Thanks also go to the
developers of the Fabric and NeoForge mod loaders and the Architectury API.

## License

This mod is released under the MIT license. [The full text of the license can be found here.](./LICENSE)
