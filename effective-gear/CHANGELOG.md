### Unreleased changes

#### New Features

* **Guide advancement**: a new advancement for getting the in-game guide. (Requires Opus)

### 26.2 - 1.6.0

#### New Features

* Make more blocks mineable with axes, hoes, pickaxes, shovels, and shears.

### 26.2 - 1.5.1

#### Bug Fixes

* Fixed the Fabric version failing to load its access widener, which could cause a crash or a black screen on startup. Only the 26.2 release was affected.

### 26.2 - 1.5.0

#### New Features

* Added the Effective Gear Guide, an in-game book covering trim bonuses, trim abilities, Preserving shears, and wandering trader templates. Craft one from a book and an iron helmet, or use `/opus give effectivegear:guide`. Needs the optional Opus mod (1.2.0 or newer).

### 26.2 - 1.4.0

#### New Features

* Armored Elytra from the Armored Elytra mod now count as the chestplate for trim and full-set bonuses.

#### Changes

* Preserving now shows a description in the enchanting tooltip.

#### Bug Fixes

* Fixed the "Use Trim Ability" key not appearing in the Controls screen on NeoForge.

### 26.2 - 1.3.0

#### New Features

* Wandering traders have a 20% chance of selling a random smithing template.


### 26.2 - 1.2.0

#### New Features

* Added a **Preserving** enchantment for shears (applied via anvil, since shears can't be enchanted at
  a table). Leaves mined with Preserving-enchanted shears keep their original color forever, even when
  placed somewhere with a very different biome color — handy for building with a consistent leaf color
  regardless of where you place it. Works on Oak, Jungle, Acacia, Dark Oak, and Mangrove leaves (the
  only leaves whose color actually changes by biome). Crafting a preserved leaf block by itself turns
  it back into an ordinary one.
* Added an advancement, **Colors that Pop**, earned the first time you break a leaf block with shears
  enchanted with Preserving.

### 26.2 - 1.1.0

#### New Features

* Added a new armor trim material: Prismarine shard.
* Wearing a full set of armor trimmed with the same *pattern* (regardless of material) now grants its
  own bonus, as long as it's worn. Patterns marked ⚡ have an active ability triggered with the new
  "Use Trim Ability" key (set it in Controls) — a shared key, since you can only be wearing one such
  pattern's full set at a time:
  * Bolt ⚡ — while sprinting, press the ability key to burst forward, then wait out a short cooldown
    before dashing again
  * Coast — swim and mine underwater as though you have Aqua Affinity; if your helmet already has
    real Aqua Affinity, you also stop losing mining speed while off the ground
  * Dune — melee attacks also weaken your target
  * Eye — deal extra damage to endermen
  * Flow ⚡ — while airborne, press the ability key to get a boost upward, once per jump, with a short
    cooldown
  * Host — a discount when trading with villagers, stacking with the emerald material bonus
  * Raiser — deal extra damage to undead mobs
  * Rib — immune to the wither effect
  * Sentry — deal extra damage to pillagers, whether in melee or at range
  * Shaper — reach a little farther, for both blocks and entities
  * Silence — breaking a block while sneaking won't alert nearby sculk sensors
  * Snout — hoglins and piglin brutes leave you alone
  * Spire — immune to levitation
  * Tide — immune to mining fatigue
  * Vex — partial resistance to Evoker Fangs and Vex attacks
  * Ward — extra partial resistance to a warden's sonic boom, stacking with the echo shard material
    bonus
  * Wayfinder — any mount you're riding gets a small speed boost, stacking with potion effects
  * Wild — immune to poison
* Wearing a full set of armor trimmed with prismarine shard grants partial resistance to a guardian's
  or elder guardian's laser attack.

#### Changes

* The full copper armor trim bonus no longer grants immunity to lightning strikes. Instead, a
  channeling trident can summon lightning even when it isn't storming.
* Rebalanced sonic boom resistance: the full echo shard material bonus alone is now a 25% reduction
  (down from 75%), and the new full Ward pattern bonus alone is a 50% reduction. Wearing both stacks
  to the same 75% reduction echo shard used to grant by itself.

### 26.2 - 1.0.0

#### New Features

* Added new armor trim materials:
  * Blaze powder
  * Echo shard
  * Enchanted golden apple
  * Ender pearl
  * Honeycomb
  * Nether star
  * Slimeball
  * Turtle scute
* Wearing a full set of armor trimmed with the same material grants a bonus as long as it's worn:
  * Amethyst — a small bonus to the experience dropped by blocks and mobs
  * Blaze powder — melee attacks set your target on fire
  * Copper — immune to lightning strikes
  * Diamond — your tools mine as if their Efficiency enchantment were one level higher
  * Echo shard — partial resistance to a warden's sonic boom attack
  * Emerald — a small discount when trading with villagers
  * Enchanted golden apple — regeneration II and resistance
  * Ender pearl — endermen ignore your gaze
  * Gold — piglins are pacified, just like wearing a piece of gold armor
  * Honeycomb — harvest bee nests without a campfire and without angering the bees
  * Iron — iron golems won't attack you
  * Lapis lazuli — a small chance for an enchantment to come out one level higher than rolled
  * Nether star — regeneration
  * Netherite — fire resistance
  * Quartz — move more freely across terrain that would normally slow you down
  * Redstone — right-click a block with an empty hand to send it a quick redstone pulse, anywhere a button could be placed
  * Resin — creakings ignore you
  * Slimeball — knockback resistance
  * Turtle scute — water breathing
* Wearing a full set of netherite armor grants fire resistance, as long as it's worn

#### Bug Fixes

* Fixed the new trim materials not showing up on armor icons in the inventory on Fabric — they still
  showed correctly on the worn armor itself.