# Pillager Tweaks (Fabric/NeoForge)

![Version: 1.0.0-beta.0](https://img.shields.io/badge/version-1.0.0--beta.0-blueviolet?style=flat-square) ![Modloader: Fabric](https://img.shields.io/badge/modloader-Fabric-1976d2?style=flat-square) ![Modloader: NeoForge](https://img.shields.io/badge/modloader-NeoForge-1976d2?style=flat-square) ![Client: required](https://img.shields.io/badge/client-required-4caf50?style=flat-square) ![Server: required](https://img.shields.io/badge/server-required-4caf50?style=flat-square)

_Small, configurable tweaks for pillagers, illagers, and raids._

## Introduction

### Minecraft Versions

* 26.2: supported

### Current Features

* **Pacified pillagers**: a pillager that holds no crossbow counts as a passive mob. Iron golems do not attack it, villagers do not run from it, and it does not stop you from sleeping. It does not pick up banners. Off by default.
* **Lure pacified pillagers**: a pacified pillager follows you while you hold an emerald, an emerald block, or an ominous banner. Needs Pacified pillagers. Off by default.
* **Banners on pacified pillagers**: use a banner on a pacified pillager to put it on the pillager's head. Use shears on the pillager to remove the banner. Needs Pacified pillagers.
* **Pillager merchants**: use a conversion item on a pacified pillager to give it a profession. Use a tripwire hook for a Quarrelwright (crossbows and arrows). Use a poisonous potato for a Venommonger (poisons). Use a goat horn for a Fence (raid goods). Trade with the merchant for emeralds. Each profession has its own skin. Needs Pacified pillagers. Off by default.
* **Settings**: each feature has its own switch in the config screen. On Fabric, open the screen with Mod Menu.
* **In-game guide**: craft a book and a crossbow to get a guide to each feature and setting. You can also use `/opus give pillagertweaks:guide`. The guide is optional and needs the [Opus](../opus) mod, version 1.2.0 or newer.

## Notes for Documentation

## Issues & Suggestions

Please use the [GitHub issue tracker](https://github.com/chimericdream/minecraft-mods/issues) to report any bugs you find or suggest new features.

## Credits

Obviously this mod would not be possible if not for the people at Mojang making an awesome game. Thanks also go to the developers of the Fabric and NeoForge mod loaders and the Architectury API.

The pillager merchant skins were adapted from skins and texture packs published on planetminecraft.com. Each source is listed [here](./docs/skin-credits.txt).

## License

This mod is released under the MIT license. [The full text of the license can be found here.](./LICENSE)
