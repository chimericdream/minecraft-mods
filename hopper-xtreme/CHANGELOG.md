### Unreleased changes

#### New Features

* Hopper Item Filters have two new modes: **Include (match NBT)** and **Exclude (match NBT)**. These modes also
  compare the item's data, for example enchantments, custom names, and damage. Use them to filter for "only Mending
  books" or to keep damaged tools out. The old modes are now **Include (ignore NBT)** and **Exclude (ignore NBT)**.
  Existing filters keep their mode. Sneak-use the filter to go through the four modes.
* **Guide advancement**: a new Hopper X-Treme advancement tab, with an advancement for getting the in-game guide.
  (Requires Opus)

#### Changes

* New players no longer get the Hopper X-Treme Guide for free when they first join a world. Craft one from a book and a
  hopper.

### 26.2 - 4.2.2

#### Bug Fixes

* Fixed several textures on huppers (upward-facing hoppers): the plain hupper was missing its top rim when facing into a block, and the outer funnel texture was wrong on the honeyed hupper and the straight-up copper, golden, diamond, netherite, and nether star huppers.

### 26.2 - 4.2.1

#### Bug Fixes

* Fixed the Fabric version failing to load its access widener, which could cause a crash or a black screen on startup. Only the 26.2 release was affected.

### 26.2 - 4.2.0

#### New Features

* Added the Hopper X-Treme Guide, an in-game book covering every hopper, multi-hopper, hupper, glazed hopper, and
  item filter, with recipes and screenshots. Craft one from a book and a hopper, or use
  `/opus give hopperxtreme:guide`. Needs the optional Opus mod (1.2.0 or newer). New players still get a copy the first time they join a world.
* Added **filter copying**. Put a configured filter and a blank one of the same kind in a crafting grid to get a
  second identical filter, keeping the original. Or press **M** (rebindable) to switch the wrench to Copy / Paste mode,
  right-click a hopper to copy its filter, and right-click other hoppers to paste it. Pasting uses up a blank
  filter, and sneak-clicking replaces a filter a hopper already has.

#### Bug Fixes

* Upgrading a Hopper Item Filter to a Diamond Hopper Item Filter with a diamond now keeps the filter's items and
  its Include/Exclude setting instead of resetting them.

#### Other Changes

* The wrench is now called the **Hopper Wrench**, and it is always added, even when Minekea is installed. Minekea's wrench
  still works on hoppers too.
* The guide moved from Patchouli to Opus, and Patchouli is no longer used. Your old Hopper X-Treme Manual (the
  Patchouli book) stops working, and its recipe is gone. Craft a new guide from a book and a hopper. Players who
  already received a book on joining will not get a second one automatically.

### 26.2 - 4.1.0

#### New Features

* Added the **Nether Star Hopper** tier — the ultimate upgrade beyond netherite. It has the same 1-tick cooldown
  as a Netherite Hopper, but moves up to 16 items in a single transfer instead of 1 (still never more than a
  full stack at a time), for up to 320 items per second. Crafted from a Netherite Hopper and a Nether Star.
  Available as a Hopper, Glazed Hopper, Multi-Hopper, Glazed Multi-Hopper, Hupper, and Multi-Hupper, just like
  the other tiers.
* Added the **Diamond Hopper Item Filter** — works just like the standard Hopper Item Filter, but with ten
  filter slots instead of five. Crafted by upgrading a Hopper Item Filter with a diamond.


### 26.2 - 4.0.2

#### Bug Fixes

* Breaking a filtered hopper or multi-hopper that had a filter installed no longer deletes the filter.
  It now drops along with the rest of the hopper's contents, like it should.


### 26.2 - 4.0.1

#### Bug Fixes

* Fixed an item duplication exploit in the Hopper Item Filter's editor: setting a filter entry could,
  through a specific sequence of clicks, be swapped back out for a full, spendable copy of the item at
  no cost. The filter's slots now only ever hold "ghost" copies of an item to represent the filter
  entry — setting one never consumes the item you clicked in, and clearing one never hands anything
  back, so there's no longer any way to net-gain real items through the filter editor.


### 26.2 - 4.0.0

#### BREAKING CHANGES

* This release targets Minecraft 26.2 and requires Java 25. It is not compatible with 26.1.x or
  1.21.x.
* **The separate "Filtered" hopper blocks are deprecated**, as of the 26.1.2 release below. If you are
  upgrading from the 1.21.x line you are seeing this for the first time: filtering is now built into
  every upgraded hopper, the filtered variants' recipes are gone, and any you still have convert to
  their filter-capable equivalent when placed. See the 3.0.0 entry for the details.

#### Changes

* Updated to Minecraft 26.2, Architectury 21.0.4, Fabric API 0.154.2+26.2 and NeoForge
  26.2.0.15-beta.
* No gameplay changes of its own. Everything listed under the 26.1.2 release below is included —
  the two are the same mod built for different Minecraft versions.


### 26.1.2 - 3.0.0

#### BREAKING CHANGES

* This release targets Minecraft 26.1.2 and requires Java 25. It is not compatible with 1.21.x.
* **The separate "Filtered" hopper blocks are deprecated.** Filtering is now built into every upgraded
  hopper, hupper and multi-hopper, so the filtered variants no longer have a reason to exist. Their
  crafting recipes have been removed. Any deprecated filtered hopper you still have will automatically
  convert to its filter-capable equivalent when placed, preserving its contents, custom name, cooldown
  and filter settings. Do not craft new ones.

#### Bug Fixes

* Fixed the filtered-hopper menu geometry, which disagreed between client and server. The filter slot is
  the last container slot, but the server block entity hides it from the `Container` API while the client
  builds the menu over a dummy container that does not. Two consequences: an ordinary item placed in the
  last storage slot was treated as the filter and the GUI rejected every insert, and shift-click routing
  desynced because the hopper/player boundary was 6 server-side and 7 client-side.
* Fixed a `ClassCastException` when a foreign hopper — a hopper minecart, for example — pulled from an
  X-Treme hopper. `canExtract` cast its argument straight to this mod's block entity, but the public
  entry point accepts any vanilla `Hopper`. Foreign hoppers now fall back to vanilla pull-from-above
  semantics.
* `isFull()` no longer counts the filter slot as storage, so a hopper with a filter set is no longer
  reported as one item fuller than it is.
* A non-filtered multi-hupper no longer refuses to pull items. It was the only variant gating extraction
  on `isFilter == (slot == 5)` — dead code from an older filter design — so it would only pull the filter
  item, and only out of a source's sixth slot.
* The multi-hopper round-robin cursor now survives a chunk unload/reload. It was memory-only, so after a
  reload a hopper repeated the side it had just handed off to instead of continuing the rotation.
* Fixed the Hopper Item Filter's crafting recipe.
* Hopper menus now issue `stopOpen` when closed, so viewer counts stay balanced.

#### Changes

* Updated to Minecraft 26.1.2 / Architectury 20.0.7, built against official Mojang mappings.
* The six block-entity classes — roughly 3,700 lines of ~80% identical copies of a vanilla-hopper fork —
  were collapsed into a shared base-class hierarchy, a net reduction of about 3,250 lines. Behavior is
  unchanged; the hupper and multi-hupper `UP` pull geometry is preserved verbatim.
* The Wrench is now a thin subclass of ChimericLib's `AbstractWrenchItem`. Its recipe, tooltip and
  behavior are unchanged.
* Simplified `HopperItemFilterItem.use` and `FilterSlot.mayPlace`, which carried redundant nested
  client-side checks.
* Test coverage is now 20 GameTests, including new tests for foreign-hopper extraction, filter-slot
  geometry, and multi-hopper cursor persistence.
