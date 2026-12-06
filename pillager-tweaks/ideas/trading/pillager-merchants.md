# Pillager merchants

> Source: requested directly by the user, 2026-12-01 · Effort **L** · Value ★★★ · Status: **Building** on branch `pillager-merchants`

## Description

A pacified pillager can become a merchant. The player gives it a **conversion item**. The pillager takes
the item, gets a profession, and shows a new skin. After that, use on the pillager opens the vanilla
trade screen. There are three professions. Each one is a "back-alley" dealer, in the medieval fantasy
style of the game.

The feature is one setting, **Pillager merchants**. It is off by default. It needs **Pacified pillagers**.

### What the player sees and does

1. Disarm a pillager (break or remove its crossbow). With **Pacified pillagers** on, it is now passive.
2. Use the conversion item on it. The item is used up (not in Creative mode). The pillager makes the
   villager "yes" sound and shows the profession skin.
3. Use the empty hand (or any other item) on the merchant. The vanilla trade screen opens. The title is
   the profession name.
4. A merchant that holds a crossbow is armed again, so it does not trade. It trades again when it is
   pacified.

A merchant keeps its profession for life. A second conversion item does nothing. There is no way to
change a profession.

### The professions

Prices are first values. They can change after testing. "Uses" is how many times a player can make the
trade before the merchant restocks.

**Quarrelwright** — bolts and crossbows. Conversion item: **Tripwire Hook** (the crossbow's trigger).

| # | Trade | Uses |
|---|---|---|
| 1 | 24 String → 1 Emerald | 16 |
| 2 | 4 Iron Ingots → 1 Emerald | 16 |
| 3 | 2 Emeralds → 16 Arrows | 16 |
| 4 | 4 Emeralds → 8 Spectral Arrows | 12 |
| 5 | 3 Emeralds → Crossbow | 8 |
| 6 | 3 Emeralds → 4 Firework Rockets (Flight 2, each with a star) | 16 |
| 7 | 14 Emeralds → Crossbow with one of Quick Charge, Multishot or Piercing | 3 |
| 8 | 20 Emeralds → Enchanted Book: Quick Charge III or Piercing IV | 2 |

**Venommonger** — poisons and dirty tricks. Conversion item: **Poisonous Potato**.

| # | Trade | Uses |
|---|---|---|
| 1 | 8 Spider Eyes → 1 Emerald | 16 |
| 2 | 12 Poisonous Potatoes → 1 Emerald | 16 |
| 3 | 1 Pufferfish → 1 Emerald | 16 |
| 4 | 2 Emeralds + 8 Arrows → 8 Arrows of Poison | 12 |
| 5 | 3 Emeralds → Splash Potion of Weakness | 8 |
| 6 | 4 Emeralds → Suspicious Stew (Blindness or Nausea) | 8 |
| 7 | 6 Emeralds → Potion of Invisibility | 6 |
| 8 | 16 Emeralds + 8 Arrows → 8 Arrows of Decay (Wither) | 2 |

**Fence** — raid regalia and stolen goods. Conversion item: **Goat Horn**.

| # | Trade | Uses |
|---|---|---|
| 1 | 4 Gold Ingots → 1 Emerald | 16 |
| 2 | 1 Emerald → Ominous Banner | 16 |
| 3 | 6 Emeralds → Goat Horn (random variant) | 4 |
| 4 | 8 Emeralds → Ominous Bottle (level I) | 4 |
| 5 | 18 Emeralds → Ominous Bottle (level III) | 2 |
| 6 | 10 Emeralds + 1 Compass → Woodland Mansion Explorer Map | 2 |
| 7 | 14 Emeralds → Sentry Armor Trim Template | 2 |
| 8 | 32 Emeralds → Vex Armor Trim Template | 1 |

### Restocking

A merchant has no workstation, so it does not use villager restocking. All trades restock **once per
day**: the first time a player opens the trade screen on a new day, all uses reset. The merchant stores
the day number of its last restock.

### Skins

The skin is a property of the pillager, not a new mob. Each profession has one skin:
`pillagertweaks:textures/entity/pillager/<profession>.png` (`quarrelwright`, `venommonger`, `fence`).
Until the final art is ready, the mod uses placeholder skins.

### Out of scope

- A new entity type, a new model, or new animations. Only the skin changes.
- Merchant levels, trade XP, or a progress bar.
- A way to change or remove a profession.
- Random trade lists. Every merchant of one profession offers the same trades.
- Converting an armed pillager, or a pillager that already has a profession.

## How it is built

Pillager Tweaks already changes the vanilla pillager with mixins, so this does the same. No new entity.

- **Profession on the pillager.** A mixin on `Pillager` adds one synced entity data value (the profession,
  empty by default) and saves it in the entity NBT. Vanilla syncs it to the client.
- **Merchant.** The same mixin makes `Pillager` implement `Merchant`. Vanilla `MerchantMenu` and the trade
  screen work as they are, so there is no new UI and no custom network packet.
- **Trades are data.** Each profession has a trade set in `data/pillagertweaks/` (`trade_set` and
  `villager_trade`, the 26.2 data-driven trade format). Vanilla loot functions give the special results:
  random enchantments, potions, stew effects, ominous bottle level, goat horn variant, explorer map. A data
  pack can change any price or item. The offers are copied to the merchant when it is converted, and they
  are saved in its NBT.
- **Conversion.** `Mob#mobInteract` is already hooked for banners and shears. The conversion check goes in
  the same place, so that it works on Fabric and NeoForge. The conversion item for each profession is in
  an item tag, so that a data pack can change it. The pillager also stays in the world
  (`setPersistenceRequired`), and it leaves its raid.
- **Skin.** A client-side mixin reads the profession from the pillager and picks the texture. This is the
  first client-side code in this mod.
- **Setting.** `enablePillagerMerchants` (default off) in `PillagerTweaksConfig`, with the usual option,
  lang keys, and a row in the guide book. The guide also gets a new page for the three professions.

## Decisions

- 2026-12-01 — Build all three professions together (Quarrelwright, Venommonger, Fence).
- 2026-12-01 — Each profession has its own skin, set by a property on the pillager. A new mob type is not
  needed if a property works.
- 2026-12-01 — Trades restock once per day.
- 2026-12-01 — Every merchant offers the full, fixed list of trades for its profession.
- 2026-12-01 — Marked Ready. Build starts the same night.
- 2026-12-01 — The skin is a synced property of the pillager, not a new mob. Conversion is a separate item for each profession, handled in the `Mob#mobInteract` hook.

## Brainstorm variants

_This idea did not come from a brainstorm._ It came from a chat session on 2026-12-01.

## Related

- Pacified pillagers (shipped feature) — A merchant must be pacified, and the new setting depends on it.
- Banners on pacified pillagers (shipped feature) — The head slot holds a banner, so the profession must
  not use the head slot.

## Dependencies

- Setting **Pacified pillagers** (existing).
- New client-side mixin list in `pillagertweaks.mixins.json`. No new chimeric-lib helper is needed.
- No loader-specific code planned. Check Fabric and NeoForge both, because of the `Mob#mobInteract`
  hook order (the same reason as the banner feature).

## Verification

- JUnit: all trade set and trade JSON files load and name real items.
- GameTest (server): convert a pacified pillager, check the offers, trade once, move the clock one day,
  check the restock, save and load the entity.
- Visual smoke test: one screenshot for each skin.
- Manual steps go in the mod's `TEST_PLAN.md` (the file does not exist yet).

## Open questions

None that block the build. Choices made during implementation, to confirm:

- The prices and uses in the tables are first values. They need a play test. The two top trades (Arrows of
  Decay, Vex Armor Trim Template) sell items that vanilla survival does not let you buy. Cut or raise
  them if they feel too easy.
- A converted pillager leaves its raid, so a raid can end while the merchant lives. If this causes
  trouble, block conversion during a raid instead.
- Placeholder skins are generated, not copied from Mojang art.
