### Unreleased changes

#### New Features

* **Guide advancement**: a new Shulker Stuff advancement tab, with an advancement for getting the in-game guide.
  (Requires Opus)

#### Bug Fixes

* Fix the Refill enchantment refilling your hand when you move the held stack in the inventory screen.
  Refill still refills when you drop or use the last item.
* Fix the Refill enchantment deleting items from stacked shulker boxes. Refill skips
  stacked shulker boxes and shows a notice above the hotbar.
* Fix the Void enchantment duplicating items in stacked shulker boxes. Void skips stacked shulker boxes, so
  it does not destroy or store the items you pick up. A notice shows above the hotbar.
* Fix item loss when you use stacked shulker boxes to drop their first stack. Stacked shulker boxes no
  longer drop items, and a notice shows above the hotbar.
* Fix a shulker box dropping its first stack when you use it in the air without sneaking. You must now sneak
  to drop the stack.

### 26.2 - 4.1.1

#### Bug Fixes

* Fixed the Fabric version failing to load its access widener, which could cause a crash or a black screen on startup. Only the 26.2 release was affected.

### 26.2 - 4.1.0

#### New Features

* Added the Shulker Stuff Guide, an in-game book covering the enchantments, the Shulker Dyeing Station, and
  Netherite Plating. Craft one from a book and a shulker shell, or use `/opus give shulkerstuff:guide`.
  Install the optional Opus mod (1.2.0 or newer) to get it.

#### Bug Fixes

* Fix a duplication bug with the Vacuum enchantment when shulker boxes are stackable (e.g. using Carpet
  Mod). Vacuum now skips stacked shulker boxes and shows a notice above the hotbar (at most once every
  5 seconds).
* Fix the Refill enchantment stopping after you open any container or menu. It now works again without
  needing to relog.
* Fix the Refill enchantment not refilling the offhand.

#### Changes

* Deep Storage, Refill, Vacuum, and Void now show descriptions in the enchanting tooltip.
* Deep Storage is labeled "[Not Yet Implemented]" since it does not do anything yet.
* The config screen is now provided through Chimeric Lib, which must be updated to 6.6.0 or newer. The
  settings themselves are unchanged.

### 26.2 - 4.0.2

#### Bug Fixes

* The config screen no longer shows unrelated settings left over from another mod's config. It now
  only has the one option that actually applies here: how often the Plated Shulker Upgrade Smithing
  Template drops in bastion treasure chests.


### 26.2 - 4.0.1

#### Bug Fixes

* Fix duplication bug that can happen when shulker boxes are stackable (e.g. using Carpet Mod) 

### 26.2 - 4.0.0

#### BREAKING CHANGES

* This release targets Minecraft 26.2 and requires Java 25. It is not compatible with 26.1.x or
  1.21.x.
* **The Hardened Shulker Upgrade Smithing Template is gone**, removed in the 26.1.2 release below. If
  you are upgrading from the 1.21.x line you are seeing this for the first time.

#### Changes

* Updated to Minecraft 26.2, Architectury 21.0.4, Fabric API 0.154.2+26.2 and NeoForge
  26.2.0.15-beta.
* No gameplay changes of its own. Everything listed under the 26.1.2 release below is included —
  the two are the same mod built for different Minecraft versions.


### 26.1.2 - 3.0.0

#### BREAKING CHANGES

* This release targets Minecraft 26.1.2 and requires Java 25. It is not compatible with 1.21.x.
* The **Hardened Shulker Upgrade Smithing Template** has been removed for now, along with its recipe,
  its loot-table entries and its texture.

#### Bug Fixes

* The Dye Station now counts its viewers. Its opener counter tested `player.containerMenu instanceof
  ChestMenu`, copy-pasted from the barrel — but the station opens a `DyeStationScreenHandler`, so it
  never counted a single legitimate viewer.
* The Dye Station now issues `stopOpen` when its menu closes. The constructor issued `startOpen` and
  nothing balanced it, so the opener counter never saw a viewer leave.
* **Shift-clicking the crafted shulker box out of the Dye Station now works.** `quickMoveStack` used the
  station's inventory size as the station/player boundary, but the result slot sits after the station's
  slots and is backed by a different container — so the result index fell into the player-slot branch,
  found no legal target, and did nothing at all. The result also now recomputes from the current inputs
  through an explicit callback rather than an off-by-one slot index.
* `DyeStationBlockEntity.setItems` now copies in place instead of `clear()` + `addAll` on a fixed-size
  list, which could throw and let the slot count drift.

#### Changes

* Updated to Minecraft 26.1.2 / Architectury 20.0.7, built against official Mojang mappings.
* The Dye Station's hand-rolled opener counter was replaced with ChimericLib's `ContainerOpenersCounters`
  factory, which requires the menu class up front so the bug above cannot be reintroduced by copy-paste.
* The NeoForge loot-modifier registry now uses ChimericLib's `LootModifierHelper`.
* Added `DyeStationGameTest` — 5 GameTests covering viewer counting, open/close balance and shift-click
  routing.
