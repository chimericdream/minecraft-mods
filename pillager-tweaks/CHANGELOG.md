### Unreleased changes

#### New Features

* Added the **Pacified pillagers** setting. When the setting is on, a pillager that holds no crossbow counts as a passive mob. Iron golems do not attack it, villagers do not run from it, and it does not stop you from sleeping. It does not pick up banners. The setting is off by default.
* Added the **Lure pacified pillagers** setting. When the setting is on, a pacified pillager follows you while you hold an emerald, an emerald block, or an ominous banner. It needs **Pacified pillagers**. It is off by default. A data pack can change the lure items with the `pillagertweaks:pillager_temptation_items` item tag.
* Added banners for pacified pillagers. Use a banner on a pacified pillager to put the banner on its head. Use shears on the pillager to remove the banner. This needs **Pacified pillagers**.
* Added the **Pillager merchants** setting. When the setting is on, a conversion item gives a pacified pillager a profession. The pillager gets a new skin. You can trade with it for emeralds. The setting needs **Pacified pillagers**. It is off by default.
  * **Quarrelwright**: use a tripwire hook. It trades string, iron ingots, arrows, spectral arrows, crossbows, firework rockets, and enchanted crossbows and books.
  * **Venommonger**: use a poisonous potato. It trades spider eyes, poisonous potatoes, pufferfish, poison arrows, weakness splash potions, suspicious stew, invisibility potions, and arrows of Decay.
  * **Fence**: use a goat horn. It trades gold ingots, ominous banners, goat horns, ominous bottles, woodland mansion maps, and the Sentry and Vex armor trim templates.
  * Trades restock once each day. A data pack can change the trades (trade sets `pillagertweaks:quarrelwright`, `pillagertweaks:venommonger`, and `pillagertweaks:fence`) and the conversion items (item tags `pillagertweaks:conversion_items/<profession>`).
  * Each merchant skin has an outer layer. Its hat, sleeves, trousers, and jacket stand out from the model. A profession can also add extra parts. The Quarrelwright carries a quiver with arrows on its back. A resource pack can change the layer with the texture `textures/entity/pillager/<profession>_overlay.png`.
  * The Venommonger and Fence skins are placeholders for now.
* Added the Pillager Tweaks Guide, an in-game book that explains each setting. Craft one from a book and a crossbow, or use `/opus give pillagertweaks:guide`. Install the optional Opus mod (1.2.0 or newer) to get it.
* Added a config screen. Each feature will have its own switch.
