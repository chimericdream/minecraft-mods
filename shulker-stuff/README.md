# Shulker Stuff (Fabric/NeoForge)

![Version: 4.2.0-beta.0](https://img.shields.io/badge/version-4.2.0--beta.0-blueviolet?style=flat-square) ![Modloader: Fabric](https://img.shields.io/badge/modloader-Fabric-1976d2?style=flat-square) ![Modloader: NeoForge](https://img.shields.io/badge/modloader-NeoForge-1976d2?style=flat-square) ![Client: required](https://img.shields.io/badge/client-required-4caf50?style=flat-square) ![Server: required](https://img.shields.io/badge/server-required-4caf50?style=flat-square)

_Quality of life tweaks, enhancements, and other changes for shulker boxes._

## Introduction

Shulker boxes are one of the best storage tools in the game, but they're a little bare-bones. Shulker Stuff adds
enchantments, an upgrade, a dyeing station, and rendering tweaks to make them more powerful and more pleasant to
use.

### Minecraft Versions

* 26.2: Supported
* 26.1.2: Bug fixes only

## Current Features

### Shulker box enchantments

New enchantments that apply to shulker boxes (found in the enchanting table and as treasure/tradeable
enchantments):

* **Refill** *(max level I)* — helps keep a stack topped up from the box's contents.
* **Vacuum** *(max level II)* — pulls in nearby items.
* **Void** *(max level I)* — discards unwanted items.

> **Deep Storage** appears in the mod's assets as a planned enchantment but is not currently registered.

### Shulker Dyeing Station

A dedicated block for **recoloring shulker boxes** without wasting dye on a crafting-grid re-dye. Comes with its own
GUI.

### Netherite Plating

A **Plated Shulker Upgrade** smithing template (found in bastion treasure chests) lets you combine a shulker box
with a netherite ingot to give it **Netherite Plating**, marked in the tooltip as *"Netherite Plated."* A plated
box is protected from explosions and fire both as an item and when placed.

### Rendering & QoL tweaks

* Custom rendering so upgraded and dyed shulker boxes display their state correctly, both as items and as placed
  blocks.
* Inventory and player-interaction tweaks supporting the enchantment behaviors above.

### In-game guide

The Shulker Stuff Guide is an in-game book (optional; provided by Opus) that covers the enchantments, the Dyeing Station, and
Netherite Plating. Craft one from a book and a shulker shell, or use `/opus give shulkerstuff:guide`. Needs
[Opus](../opus/README.md) 1.2.0 or newer (optional).

## Issues & Suggestions

Please use the GitHub issue tracker to report any bugs you find.

## Credits

Obviously this mod would not be possible if not for the people at Mojang making an awesome game. Thanks also go to
the developers of the Fabric and NeoForge mod loaders and the Architectury API.

## License

This mod is released under the MIT license. [The full text of the license can be found here.](./LICENSE)
