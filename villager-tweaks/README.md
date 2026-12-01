# Villager Tweaks (Fabric/NeoForge)

![Version: 6.5.0-beta.0](https://img.shields.io/badge/version-6.5.0--beta.0-blueviolet?style=flat-square) ![Modloader: Fabric](https://img.shields.io/badge/modloader-Fabric-1976d2?style=flat-square) ![Modloader: NeoForge](https://img.shields.io/badge/modloader-NeoForge-1976d2?style=flat-square) ![Client: required](https://img.shields.io/badge/client-required-4caf50?style=flat-square) ![Server: required](https://img.shields.io/badge/server-required-4caf50?style=flat-square)

_Some minor adjustments to villager interactions to ease a few headaches._

## Introduction

Trading halls, villager breeders, and reputation systems all involve fiddly vanilla behavior. Villager Tweaks bundles
a set of small, configurable quality-of-life changes to smooth out the most common villager frustrations — plus a
handy item for relocating villagers.

### Minecraft Versions

* 26.2: Supported
* 26.1.2: Bug fixes only

## Current Features

### Bagged Villager

**Shift-right-click a villager while holding a Bundle** to "bag" it, storing the villager (and its trades) inside a
**Bagged Villager** item. Use the item on the ground to place the villager back into the world; the item turns back
into a plain Bundle. This makes moving villagers around your base far less painful than pushing them into boats or
minecarts.

### Trading tweaks

* **Override max trades** — optionally change how many times a villager will trade a given offer before it needs to
  restock. Set to `-1` for unlimited trades. Villagers and wandering traders have separate settings.
  *(Default: off, unlimited when enabled.)*
* **Demand modifier** — toggle vanilla's price-increase-on-heavy-trading behavior. *(Default: on.)*
* **Cap max discount** — limit how far reputation (mainly from curing zombie villagers) can discount a trade's
  price, as a percentage of the original price. *(Default: off; default cap 99% when enabled.)*
* **Trade preview** — see a villager's trades for levels it hasn't reached yet, greyed out and unselectable, with a
  tooltip line naming the level that unlocks each. Future trades are decided up front, so they differ from vanilla.
  *(Default: on.)*

### Reputation tweaks

* **Global reputation** — when enabled, all players share a single reputation with each villager instead of
  tracking it per-player. *(Default: off.)*
* **Negative reputation** — toggle whether hitting or killing villagers can lower your reputation. *(Default: on.)*

### Zombie conversion tweaks

* **Zombies always convert villagers** — force zombie-on-villager kills to convert rather than kill, regardless of
  difficulty. *(Default: off.)*
* **Override cure time** — set a fixed cure time (in ticks) for zombie villagers instead of the random vanilla
  timer. *(Default: off; default fixed time 3600 ticks when enabled.)*
* **Display cure time** — show the remaining time until a zombie villager is cured. *(Default: off.)*

### Villager growth tweaks

* **Override grow up time** — set a fixed grow-up time (in ticks) for baby villagers instead of the vanilla timer.
  *(Default: off; default fixed time 24000 ticks when enabled — same as vanilla.)*
* **Display grow up time** — show the remaining time until a baby villager grows up. *(Default: off.)*

### Misc.

* **Lure villagers** — villagers will follow you while you hold an emerald block, emerald ore, or deepslate emerald
  ore. *(Default: off.)*
* **Leash nitwits** — allows leads to be attached to nitwit villagers. *(Default: off.)*

### Guide book

An in-game guide book (optional; needs the Opus mod 1.2.0 or newer) explains the Bagged
Villager and every setting. Craft one from a book and an emerald, or use `/opus give villagertweaks:guide`.

### Configuration

Villager Tweaks uses [YACL](https://github.com/isXander/YetAnotherConfigLib) for its config screen (accessible via
Mod Menu on Fabric), grouped into **Trading**, **Zombie Conversion**, **Villager Growth**, and **Misc.** sections.

## Notes for Documentation

The most documentation-worthy feature is the **Bagged Villager**, since it is a discoverable item with a specific
interaction. The remaining tweaks are configuration toggles rather than in-game content.

## Issues & Suggestions

Please use the [GitHub issue tracker](https://github.com/chimericdream/minecraft-mods/issues) to report any bugs you
find.

## Credits

Obviously this mod would not be possible if not for the people at Mojang making an awesome game. Thanks also go to
the developers of the Fabric and NeoForge mod loaders and the Architectury API.

## License

This mod is released under the MIT license. [The full text of the license can be found here.](./LICENSE)
