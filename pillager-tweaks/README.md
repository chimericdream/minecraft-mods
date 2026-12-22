# Pillager Tweaks (Fabric/NeoForge)

![Version: 1.0.0-beta.0](https://img.shields.io/badge/version-1.0.0--beta.0-blueviolet?style=flat-square) ![Modloader: Fabric](https://img.shields.io/badge/modloader-Fabric-1976d2?style=flat-square) ![Modloader: NeoForge](https://img.shields.io/badge/modloader-NeoForge-1976d2?style=flat-square) ![Client: required](https://img.shields.io/badge/client-required-4caf50?style=flat-square) ![Server: required](https://img.shields.io/badge/server-required-4caf50?style=flat-square)

_Small, configurable tweaks for pillagers, illagers, and raids._

## Minecraft Versions

* 26.2: supported

## Current Features

_Note:_ most features below can be turned on and off in the configuration, but many depend on the pacified pillagers
tweak to be enabled. All tweaks are disabled by default.

* **Pacified pillagers**: a pillager without a crossbow is treated as a passive mob. This means villagers aren't afraid
  of it, iron golems won't attack it, and it doesn't stop you from sleeping.
* **Lure pacified pillagers**: pacified pillagers will follow you if you're holding an emerald, emerald block, or
  ominous banner. (Requires pacified pillagers)
* **Banners on pacified pillagers**: right-click on a pacified pillager with a banner to put that banner on the
  pillager's head, and use shears on a pillager to remove their equipped banner. (Requires pacified pillagers)
* **Pillager merchants**: give pacified pillagers a job by right-clicking one with the relevant conversion item.
  (Requires pacified pillagers)
    * **Quarrelwright**: tripwire hook; trades string, iron ingots, arrows, crossbows, and more.
    * **Venommonger**: poisonous potato; trades poisonous potatoes, poison arrows, weakness splash potions, and more.
    * **Fence**: goat horn; trades ominous banners and bottles, goat horns, woodland mansion maps, and more.
* **In-game guide**: craft with a book and a crossbow, or run `/opus give pillagertweaks:guide`. (Requires
  [Opus](https://www.curseforge.com/minecraft/mc-mods/opus) v1.2.0 or newer)
* **Guide advancement**: a Pillager Tweaks advancement tab, with an advancement for getting the in-game guide.
  (Requires Opus)

## Issues & Suggestions

Please use the [GitHub issue tracker](https://github.com/chimericdream/minecraft-mods/issues) to report any bugs you
find or suggest new features.

## Credits

Obviously this mod would not be possible if not for the people at Mojang making an awesome game. Thanks also go to the
developers of the Fabric and NeoForge mod loaders and the Architectury API.

The pillager merchant skins were adapted from skins and texture packs published on planetminecraft.com. Each source is
listed [here](./docs/skin-credits.txt).

## License

This mod is released under the MIT license. [The full text of the license can be found here.](./LICENSE)
