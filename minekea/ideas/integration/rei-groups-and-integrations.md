# REI groups and integrations

> Source: user request, 2026-11-28 · Status: **Exploring**

## Description

Minekea supports Roughly Enough Items (REI). This file records what is built now, then lists more
groups and integrations. The candidate sections are proposals. The user decides which
ones to build.

### What is built now

- REI hides the open shutter halves. Minekea adds each open shutter item to the
  `c:hidden_from_recipe_viewers` item tag. REI reads that tag by itself. No Java code is involved.
- REI collapses 30 groups of items into one entry each. The code is `MinekeaReiPlugin`, and the
  groups are in `MinekeaEntryGroup`. A group owns a folder of item ids, so a new block in the folder
  joins the group with no code change.

| Group | Item id folder | Items |
|---|---|---|
| Compressed blocks | `building/compressed/` | 1440 |
| Stairs | `building/stairs/` | 53 |
| Vertical stairs | `building/stairs/vertical/` | 117 |
| Bookshelf stairs | `building/stairs/bookshelves/` | 43 |
| Vertical bookshelf stairs | `building/stairs/bookshelves/vertical/` | 43 |
| Slabs | `building/slabs/` | 53 |
| Vertical slabs | `building/slabs/vertical/` | 121 |
| Bookshelf slabs | `building/slabs/bookshelves/` | 43 |
| Vertical bookshelf slabs | `building/slabs/bookshelves/vertical/` | 43 |
| Covers | `building/covers/` | 155 |
| Beams | `building/beams/` | 155 |
| Framed planks | `building/general/framed_planks/` | 24 |
| Dyed blocks | `building/dyed/` | 192 |
| Wax | `ingredients/wax/` | 17 |
| Wax blocks | `building/general/wax/` | 17 |
| Compressed dyes | `storage/dyes/` | 16 |
| Barrels | `containers/barrels/` | 11 |
| Crates | `containers/crates/` | 24 (with the trapped crates) |
| Bookshelves | `furniture/bookshelves/` | 43 |
| Bookshelf doors | `furniture/doors/bookshelves/` | 12 |
| Bookshelf trapdoors | `furniture/trapdoors/bookshelves/` | 12 |
| Armoires | `furniture/armoires/` | 12 |
| Display cases | `furniture/display_cases/` | 24 (with the stripped display cases) |
| Shelves | `furniture/shelves/` | 24 (floating and supported) |
| Tables | `furniture/tables/` | 24 |
| Chairs | `furniture/seating/chairs/` | 24 |
| Stools | `furniture/seating/stools/` | 24 |
| Pillows | `furniture/pillows/` | 16 |
| Shutters | `furniture/shutters/` | 24 (REI hides the 24 open halves) |
| Votive candles | `decorations/candles/` | 17 |

Some folders are inside other folders. An item belongs to the group of the innermost folder. For
example, `building/stairs/bookshelves/vertical/oak` is a vertical bookshelf stair, not a stair.

Minekea cannot set the order of the groups in the REI item list. REI puts each group where its first
item is in the list (see `EntryListSearchManager.collapse` in the REI runtime). The list order comes
from the item registry, or from the item names when the player sorts by name. The order of the
constants in `MinekeaEntryGroup` has no effect. To change the order, change the order in which
Minekea registers its items.

### Where REI loads the plugin

- Fabric: the `rei_client` entrypoint in `fabric.mod.json`.
- NeoForge: the `@REIPluginClient` annotation on `MinekeaReiNeoForgePlugin`.
- Minekea compiles against the REI API only. REI is optional at run time.

### Verification status

- The code compiles on Fabric and NeoForge. The unit tests for `MinekeaEntryGroup` pass.
- On Fabric, a game run with REI 26.2.821 showed both features. REI registered the plugin. A search for
  `@minekea beams` showed one collapsed entry, not 155. A search for `@minekea shutters` showed 24
  entries, not 48.
- Nobody has run the NeoForge build with REI. One REI listing shows its NeoForge 26.2 build as a beta. The test plan
  has a manual check for it.
- `CollapsibleEntryRegistry` is marked `@ApiStatus.Experimental` in REI. It can change in a REI update.

### Other recipe viewers

- **JEI**: JEI 26.2 has no API to collapse items. The `c:hidden_from_recipe_viewers` tag does not hide
  items in JEI. The JEI source has no code that reads it. The third-party mod Collapsible Groups adds
  collapsing to JEI. Its 2.0 beta can read group files from a resource pack. Its 26.1.2 branch accepts
  only Minecraft 26.1.2. It does not load on 26.2.
- **EMI**: not checked.

## Candidate groups

Each row names one more group. The counts come from the generated item models.

| Candidate | Item id folder | Items | Notes |
|---|---|---|---|
| Bagged item storage | `storage/compressed/` | 34 | The `minekea:bagged_items` tag already lists some of them. The compressed dyes in `storage/dyes/` have their own group. |

### Ways to split an existing group

| Change | Result |
|---|---|
| Compressed blocks, one group for each base block | 160 groups of 9 items. Each group holds the 1x to 9x levels. |
| Dyed blocks, one group for each base block | 12 groups of 16. A player looks for a base block first. |
| Compressed blocks, one group for each kind of block | For example wood, stone, metal, dye, and organic. The kinds need a hand-made list. |
| Beams and covers, split the log variants | The log variants have a `_log` suffix. They look different from the plain ones. |

### Advice

- Group a family only when it has a clear name and many near-identical items. A group of 12 saves
  little space.
- Use "Minekea" as the first word of each group name. The name then shows which mod owns the group.
- Before you add groups, check the REI search box. Does REI show the items inside a collapsed group?
  If it does not, groups hide items from a search. In that case, keep the number of groups low.

## Candidate integrations

| Integration | REI API | Effort | Notes |
|---|---|---|---|
| Information pages for tools and special blocks | `DefaultInformationDisplay.createFromEntry` | S | A short page for the Block Painter, the Wrench, the Hammer, the glass jar, and the secret doors. It tells the player what the item does. Link the page text to the Opus guide. |
| Compression tooltip | `EntryRendererRegistry.transformTooltip` | S | A compressed block of level n holds 9 to the power n base blocks. The 9x level holds 387,420,489. Show that number in the tooltip. |
| Compression level badge | `EntryRendererRegistry.register` | M | Draw the level (1 to 9) on the icon in the list. The API is experimental. |
| Glass jar page | `CategoryRegistry`, `DisplayRegistry` | M | A category that lists what a glass jar can hold. The data is the `minekea:glass_jar_storable` tag. |
| Hide more items | `c:hidden_from_recipe_viewers` tag | S | Audit the registry for items that a player cannot get. Add each one to the tag. |
| Check the crate screens | `ExclusionZones` | S | Make sure the REI item list does not cover the wide double crate screen. Add an exclusion zone only if it does. |
| One Block Painter for each color | `EntryRegistry.addEntries` | M | The painter stores a color in its data. The list shows one painter now. A painter for each of the 16 colors makes the colors easy to find. This one is speculative. |

Do not use `SubsetsRegistry`. REI marks it `@Deprecated(forRemoval = true)`. The collapsible groups
replace it.

## Decisions

- 2026-11-28 — Hide the open shutter halves in the recipe viewer.
- 2026-11-28 — Collapse these groups in REI: compressed blocks, stairs and vertical stairs, slabs and
  vertical slabs, covers, and beams. The user wrote this list and said it is not complete.
- 2026-11-29 — Give the vertical blocks their own groups. Do the same for the bookshelf versions.
  Stairs and slabs now have four groups each: plain, vertical, bookshelf, and vertical bookshelf.
- 2026-11-28 — The target recipe viewer is REI, not JEI.
- 2026-11-29 — Add 19 more groups: framed planks, dyed blocks (one group), wax, wax blocks,
  compressed dyes, barrels, crates, bookshelves, bookshelf doors, bookshelf trapdoors, armoires,
  display cases, shelves, tables, chairs, stools, pillows, shutters, and votive candles. The trapped
  crates, the stripped display cases, and both kinds of shelves join the group of their parent folder.

## Related

- [Furniture catalog](../documentation/furniture-catalog.md) — The Opus guide that the information
  pages can link to.
- [Vertical stairs and slabs for new blocks](../block-families/vertical-stairs-and-slabs.md) — New
  vertical blocks join the vertical stairs and vertical slabs groups with no code change.
- [Recipe viewer integration (Opus)](../../../opus/ideas/integration/recipe-viewer-integration.md) —
  The same REI work for the Opus guide book.

## Open questions

- Should compressed blocks stay as one group of 1440, or split into groups for each base block?
- Minekea may move its stairs and slabs to But What About...? (see the identity section of
  [`README.md`](../README.md)). The groups match the `minekea` namespace and the folder name. Moved
  blocks leave the groups. Matching an item tag instead would keep them, and it would also group the
  vanilla stairs. Which does the user want? This can wait until the move happens.
- Does the REI search show the items inside a collapsed group? (Decide during implementation.)
