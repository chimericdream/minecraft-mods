### Unreleased changes

#### New Features

* **Guide advancement**: a new Beacon & Conduit Tweaks advancement tab, with an advancement for getting the in-game
  guide. (Requires Opus)

### 26.2 - 4.2.1

#### Bug Fixes

* Fixed the Fabric version failing to load its access widener, which could cause a crash or a black screen on startup. Only the 26.2 release was affected.

### 26.2 - 4.2.0

#### New Features

* Added the Beacon & Conduit Tweaks Guide, an in-game book covering beacon and conduit range, hiding the beam, and the settings. Install the optional Opus mod (1.2.0 or newer) to get it. Craft one from a book and a glass block, or use `/opus give beaconconduittweaks:guide`.

#### Changes

* Conduit range now has settings that match the beacon's: **Base Conduit Range**, **Conduit Frame Blocks / Step** (vanilla 7) and **Conduit Range / Step** (vanilla 16). The defaults are vanilla's range. **Conduit: Add Vanilla Range** is deprecated; existing configs keep working because it is still used for any of the new settings your config file hasn't set. The first launch with an older config logs a "Missing required config field" notice for the new settings and re-saves the file; nothing changes.
* The config screen now has **Beacon Range / Block** and **Conduit Range / Block** lists, one `block_id=range` entry per line. Previously these could only be changed by editing the config file. Entries for blocks that don't exist are ignored with a warning in the log, and the screen only removes unknown `minecraft:` blocks, so a config that uses another mod's block is left alone.
* The config screen is now provided through Chimeric Lib, which must be updated to 6.6.0 or newer. The
  settings themselves are unchanged.

### 26.2 - 4.1.0

#### Changes

* Added beacon beam visibility controls:
  * Place a carpet on top of a beacon to stop the beam from rendering entirely.
  * Place tinted glass in the beam's path to hide the beam from that point up; a second tinted glass
    higher up makes it visible again. Credit to
    [Discontinuous Beacon Beams by supersaiyansubtlety](https://www.curseforge.com/minecraft/mc-mods/discontinuous-beacon-beams)
    for the original idea.


### 26.2 - 4.0.0

#### BREAKING CHANGES

* This release targets Minecraft 26.2 and requires Java 25. It is not compatible with 26.1.x or
  1.21.x.

#### Changes

* Updated to Minecraft 26.2, Architectury 21.0.4, Fabric API 0.154.2+26.2 and NeoForge
  26.2.0.15-beta.
* No gameplay changes of its own. Everything listed under the 26.1.2 release below is included —
  the two are the same mod built for different Minecraft versions.


### 26.1.2 - 3.0.0

#### BREAKING CHANGES

* This release targets Minecraft 26.1.2 and requires Java 25. It is not compatible with 1.21.x.

#### Changes

* Updated to Minecraft 26.1.2 / Architectury 20.0.7, built against official Mojang mappings.
* Rewrote the README to document the mod's config surface and actual behavior; added `TEST_PLAN.md` and
  `POTENTIAL_FEATURES.md`.
