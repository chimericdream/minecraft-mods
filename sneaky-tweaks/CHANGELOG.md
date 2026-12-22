### Unreleased changes

#### New Features

* **Guide advancement**: a new advancement for getting the in-game guide. (Requires Opus)

### 26.2 - 1.2.1

#### Bug Fixes

* Fixed the Fabric version failing to load its access widener, which could cause a crash or a black screen on startup. Only the 26.2 release was affected.

### 26.2 - 1.2.0

#### New Features

* Added the Sneaky Tweaks Guide, an in-game book that explains each feature and its settings. Craft one
  from a book and a pair of leather boots, or use `/opus give sneakytweaks:guide`.
  Install the optional Opus mod (1.2.0 or newer) to get it.

#### Changes

* The config screen is now provided through Chimeric Lib, which must be updated to 6.6.0 or newer. The
  settings themselves are unchanged.

### 26.2 - 1.1.0

#### New Features

* Crouch bridging. Sneak off a ledge without looking down and you'll walk across a gap of up to a
  few blocks as though it were solid ground, until you either look down or run out of gap, at which
  point you fall. Gap size, the look-down angle that breaks it, and an on/off toggle are all
  configurable.
* Added advancements: crossing a gap by crouch bridging, and a hidden advancement for falling because
  you looked down mid-crossing.

### 26.2 - 1.0.0

#### Initial release!

* Sneaking through a sweet berry bush no longer damages you.
* Sneaking on a lit campfire or soul campfire grants temporary damage immunity via a depleting grace
  meter, shown as a row of flame icons next to the air-bubble meter. It runs out after a few seconds
  of continuous sneaking and refills once you step off. Duration and an on/off toggle are
  configurable.
* Added advancements: sneaking through a berry bush unscathed, sneaking on a campfire, and a hidden
  advancement for outlasting the campfire grace meter.
