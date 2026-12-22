### Unreleased changes

#### New Features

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
  whose level is at or above the vanilla limit can increase the current level by 1. For example, combining a
  Fortune X book with a Fortune III book results in a Fortune XI book.
* **Fixed XP costs**: XP costs are calculated in terms of XP "points" instead of levels. So a player with 100 XP levels
  doesn't pay drastically more than a player with 30 XP levels when something costs "3 levels". The costs are calculated
  based on how much XP is needed to go from level 0 to level N, where N is the cost.
* **Remove enchantment incompatibilities**: allow enchantments that normally conflict with each other to stack. For
  example, Mending and Infinity on a bow, all Protection enchants on armor, etc. Enchantments whose effects are mutually
  exclusive, such as Fortune and Silk Touch, are still incompatible.
* **In-game guide**: craft with a book and any enchanted book, or run `/opus give enchantingfixes:guide`.
  (Requires [Opus](https://www.curseforge.com/minecraft/mc-mods/opus) v1.2.0 or newer)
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
* **Guide advancement**: an advancement for getting the in-game guide. (Requires Opus)
