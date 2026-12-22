### Unreleased changes

#### New Features

* **Guide advancement**: a new advancement for getting the in-game guide. (Requires Opus)

### 26.2 - 7.1.2

#### Bug Fixes

* Fixed typo in Zombie Horticulturist head name

### 26.2 - 7.1.1

#### Bug Fixes

* Fixed the Fabric version failing to load its access widener, which could cause a crash or a black screen on startup. Only the 26.2 release was affected.

### 26.2 - 7.1.0

#### New Features

* Added the Miniblock Merchants Guide, an in-game book covering conversion items, every profession, trading, and the config. Craft one from a book and a painting, or use `/opus give miniblockmerchants:guide`. Install the optional Opus mod (1.2.0 or newer) to get it.

#### Changes

* The config screen is now provided through Chimeric Lib, which must be updated to 6.6.0 or newer. The
  settings themselves are unchanged.

### 26.2 - 7.0.0

#### BREAKING CHANGES

* This release targets Minecraft 26.2 and requires Java 25. It is not compatible with 26.1.x or
  1.21.x.

#### Changes

* Updated to Minecraft 26.2, Architectury 21.0.4, Fabric API 0.154.2+26.2 and NeoForge
  26.2.0.15-beta.
* No gameplay changes of its own. Everything listed under the 26.1.2 release below is included —
  the two are the same mod built for different Minecraft versions.


### 26.1.2 - 6.0.0

#### BREAKING CHANGES

* This release targets Minecraft 26.1.2 and requires Java 25. It is not compatible with 1.21.x.

#### Changes

* Updated to Minecraft 26.1.2 / Architectury 20.0.7, built against official Mojang mappings.
* The NeoForge loot-modifier registry now uses ChimericLib's `LootModifierHelper` instead of its own copy
  of the registration boilerplate. The villager-conversion loot modifier itself is unchanged.
* Added `TEST_PLAN.md` and `POTENTIAL_FEATURES.md`; updated the README.
