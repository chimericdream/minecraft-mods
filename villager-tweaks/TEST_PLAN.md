# Test Plan — Villager Tweaks

Villager Tweaks bundles configurable villager QoL changes: the **Bagged Villager** item
(`BaggedVillagerItem` — bundle + shift-right-click stores a villager with full NBT; using the item
re-spawns the villager and returns a plain bundle), trading tweaks (`VTTradeOfferMixin`: max-trade
override, demand modifier toggle, max-discount cap), reputation tweaks (`VTVillagerEntityMixin`: global reputation,
negative-reputation toggle), zombie-conversion tweaks (`VTZombieEntityMixin`,
`VTZombieVillagerEntityMixin`: always-convert, fixed cure time, cure-time display), villager-growth
tweaks (`VTAgeableMobMixin`: fixed grow-up time for naturally/egg-spawned babies via
`getBabyStartAge()`; `VTVillagerMakeLoveMixin`: fixed grow-up time for bred babies, which vanilla
sets with a hardcoded `-24000` in `VillagerMakeLove#breed` instead of going through
`getBabyStartAge()`; `VTVillagerEntityMixin`: grow-up-time display — the baby-villager sibling of
the cure-time override), and the lure feature (follow players holding emerald blocks/ore — see
`ModTags`). Everything is driven by
`VillagerTweaksConfig` (YACL). There is also a `WorkstationCheckerItem` in the code that the README
doesn't mention — verify its status and either document or exclude it.

## Test conventions

Follow the Hopper X-Treme pattern: GameTest classes in
`fabric/src/main/java/com/chimericdream/villagertweaks/fabric/test/`, registered under the
`fabric-gametest` entrypoint, structures under
`common/src/main/resources/data/villagertweaks/gametest/structure/`. Villager tests need entities,
not structures: spawn villagers programmatically with controlled profession/trades so assertions are
deterministic. All config-gated features must set config in-test and restore afterward.

## Manual test plan

Setup: creative world; villagers (some employed, a baby), bundle, emerald blocks, zombie, weakness
potions + golden apples. Fabric full pass, NeoForge smoke pass.

1. **Bagging** — shift-right-click an employed villager with a bundle: villager despawns, you hold a
   Bagged Villager item. Check the item keeps the villager's custom name (named with a name tag
   beforehand).
2. **Un-bagging on a block** — use the item on the top face of a block with 2 air blocks above:
   villager reappears with same profession, level, trades, and name; the item becomes a plain
   bundle. Try invalid targets: side/bottom faces, a spot with only 1 air block above — placement
   must fail and the item must remain a Bagged Villager (no villager loss!).
2a. **Bagged tooltip** — hover a bagged librarian: gray line "<Type> <Profession> · Level N (Rank)" and a
   "Hold Shift to see trades" hint. Hold Shift: up to 5 bullets of trade results (enchanted books show the
   enchantment, stacks show "N × Item"), then "…and N more". Set **Bagged villager tooltip trades** to 0: no
   hint or list. Bag a nitwit/unemployed villager: summary line only.
3. **Un-bagging in place** — right-click air while on the ground: villager spawns at your feet.
   While airborne (elytra/jumping): nothing happens (the code PASSes when not on ground).
4. **Bagging edge cases** — baby villager, zombie villager, wandering trader, and a villager
   currently trading with another player (multiplayer): define and verify which are baggable.
   A bundle *with items inside* used on a villager: does bagging eat the contents? (The un-bag
   returns `Items.BUNDLE.getDefaultInstance()` — contents would be lost; likely needs a guard.)
   Bagged Villager item destroyed (lava/despawn): villager is gone — acceptable? Document.
5. **Max trades override** — enable, set a value (e.g. 2): each offer locks after 2 uses; set −1:
   trade an offer 30+ times without lockout, and confirm restocking still works for other offers.
6. **Demand modifier** — with the toggle off, spam-trade one offer and verify prices do NOT inflate;
   with it on (default), vanilla inflation returns.
6a. **Cap max discount** — enable with a low cap (e.g. 20%); cure several zombie villagers to build up
   reputation, then check a villager's trades: no offer should drop below 80% of its original price.
   With the toggle off (default), confirm heavily-discounted trades can still reach the vanilla
   1-item floor.
7. **Global reputation** — enable; player A heals reputation (cure a zombie villager), player B
   checks prices on the same villager: B should see A's discount. Requires two accounts/LAN.
8. **Negative reputation off** — hit a villager; verify no gossip penalty (prices/iron golem
   aggression unchanged).
9. **Zombie conversion** — "always convert": on Easy difficulty, let a zombie kill a villager —
   must convert 100% (vanilla Easy is 0%). Fixed cure time: cure a zombie villager with the
   override enabled and time the conversion (set 200 ticks for a fast check). Cure-time display:
   verify where/how remaining time renders.
10. **Lure** — enable; hold an emerald block: nearby villagers path toward you (like animals to
    food); swap to emerald ore and deepslate emerald ore; confirm villagers stop following when you
    swap away.
11. **Villager growth** — fixed grow-up time: test **both** spawn paths, since vanilla sets a baby's
    age two different ways. (a) A villager spawn egg's baby (or any naturally-spawned baby): confirm
    it grows up around the configured time. (b) A baby produced by **breeding** two villagers (bed +
    surplus food): confirm it *also* grows up around the configured time, not vanilla's ~20 minutes —
    this path bypasses the egg-spawn code entirely, so a config change that only fixes (a) is a
    regression. Grow-up-time display: verify the countdown renders as the villager's name and that
    the villager's original name (if any) is restored once it grows up. With the override off,
    confirm baby villagers grow up at the normal vanilla rate on both paths.
12. **Config screen** — all options appear in the Trading / Zombie Conversion / Villager Growth /
    Misc sections and persist.
13. **Guide book** — craft a book and an emerald: you get the Villager Tweaks Guide. `/opus give villagertweaks:guide`
    gives the same book. Open it: every page renders, links work, and the Bagged Villager item widgets show.
    Without Opus installed, the game starts normally, the mod works, and there is no guide recipe (no `opus:book` recipe parse error in the log). With Opus older than 1.2.0 installed, the game refuses to start.
14. **Trade preview** — (server logic is covered by `TradePreviewGameTest`; the screen needs a manual look.)
    Open a fresh employed villager's trades: its current trades are normal, and the higher levels' trades are
    listed below, greyed out. Clicking one does nothing (no selection change, no result item, even with the
    payment items in your inventory). Hover each of the three item areas of a locked row: every tooltip ends with
    "Available at <rank> level" and the rank matches the row's level. Scroll the list (a farmer has more than 7
    rows) and check the grey rows stay lined up. Keep the screen open and trade until the villager levels up (about
    2 seconds after the trade that fills its experience bar): the newly unlocked trades turn normal and selectable
    without reopening, they are exactly the ones that were previewed, prices include your reputation discount (and
    existing trades aren't discounted twice), and the remaining locked rows are still there. Restock mid-trade
    (sleep/work time passing with the screen open) keeps the locked rows. Master villager: no locked rows. Bag the villager and place it again: previews
    unchanged. A villager from a world saved before the mod (already level 3): only levels 4 and 5 appear, its
    current trades are unchanged. Turn **Trade preview** off: no locked rows. Join a server with the mod from a
    client without it: no errors, no locked rows.

## Recommended automated tests

### GameTests — Bagged Villager (highest value: data-loss risks)

* **`bagAndUnbagPreservesVillagerData`** — spawn a villager; set profession, level 3, custom trades,
  custom name; simulate the bagging interaction (call the interaction handler or construct the item
  with the villager's NBT the way the bagging path does); then invoke
  `BaggedVillagerItem#useOn` on a platform block via mock player; assert: a villager exists with
  identical profession/level/offers/name, and the held item is now a plain bundle.
* **`unbagFailsOnInvalidPlacement`** — use the item against a side face and under a 1-air-gap
  ceiling; assert FAIL result, no villager spawned, **item unchanged** (regression against villager
  loss).
* **`unbagAirborneIsNoop`** — mock player off the ground; assert PASS and no spawn.
* **`babyAndZombieVillagerRules`** — pin whichever bagging eligibility rules you decide in manual
  test 4.

### GameTests — trading

* **`maxTradesOverrideLocksAtN`** — spawn villager with one offer, config override = 2; call
  `offer.increaseUses()` via the trade path (or simulate trades through the merchant menu) twice;
  assert `isOutOfStock`; third attempt refused.
* **`maxTradesMinusOneNeverLocks`** — override = −1; 50 uses; assert never out of stock.
* **`maxTradesSplitByMerchantKind`** — villager override = 2, wandering trader override off; assert a
  villager's offers have max uses 2 and a wandering trader's offers keep vanilla max uses. Repeat with the
  settings swapped.
* **`demandModifierOff`** — trade repeatedly, then restock; assert `demand` stays 0 / price
  unchanged (compare `offer.getCostA()` before/after).
* **`maxDiscountCapClampsPrice`** — set a low cap (e.g. 20%); drive an offer's `specialPriceDiff`
  deeply negative (simulate accumulated reputation directly, or via repeated gossip adds); assert
  `offer.getCostA().getCount()` never drops below the capped floor. Negative control with the toggle
  off: assert the price can reach the vanilla 1-item floor.

### GameTests — reputation & zombies

* **`globalReputationShared`** — two mock players; apply +rep gossip from player A (villager
  gossip API); assert price discount visible in offers generated for player B only when the config
  is on.
* **`negativeReputationToggle`** — damage villager by mock player with toggle off; assert gossip
  contains no MINOR_NEGATIVE entry.
* **`zombieAlwaysConverts`** — set difficulty context appropriately; zombie kills villager (spawn
  both, set villager health to 1, make zombie attack); assert a zombie villager entity exists and
  no villager death drop. Run with config off as negative control (this one is randomness-tainted
  on Normal; force Easy where vanilla chance is 0 for a clean signal).
* **`fixedCureTime`** — override cure time to 100 ticks; start a cure (apply weakness + golden apple
  via code or set the converting state directly); assert conversion completes within 100+slack
  ticks and NOT before ~100.
* **`fixedGrowUpTime`** — override grow-up time to 100 ticks; spawn/set a villager as a baby
  (`setBaby(true)` picks up the overridden `getBabyStartAge()`); assert it grows up (age reaches 0,
  `isBaby()` false) within 100+slack ticks and NOT before ~100. Run with the override off as a
  negative control (age should be the vanilla `-24000`).
* **`fixedGrowUpTimeAppliesToBredBabies`** — override grow-up time; drive (or directly invoke) the
  breeding path so a child villager is produced, and assert its age is `-growUpTime`, not the vanilla
  `-24000`. This is the regression test for the bug where `VillagerMakeLove#breed`'s hardcoded
  `-24000` bypassed the `getBabyStartAge()` override.

### GameTests — lure

* **`villagerFollowsEmeraldHolder`** — mock player holding emerald block 8 blocks from a villager;
  after ~100 ticks assert the villager moved measurably closer; negative control with a stick.
  (Pathfinding tests are flaky — use a corridor structure to constrain movement and generous
  distance thresholds.)

### Unit tests

* None of substance; the logic is entity-coupled. Effort belongs in GameTests.

## ChimericLib helper opportunities

* **Villager fixture builder** — `spawnVillager(helper, pos).profession(X).level(3).offers(...)
  .named("Bob")` returning the entity; needed by every villager test here and throughout Miniblock
  Merchants. This is the single most shareable fixture between the two mods.
* **Mock-player interaction helpers** — shift-right-click an entity with item X; use item on block
  face F — shared with Artificial Heart, Archaeology Tweaks, Minekea.
* **Config override fixture** — as noted in the Banner Tweaks and Beacon & Conduit plans; this mod
  has the most config-gated branches in the suite, so it benefits most.
* **Gossip/reputation assertion helpers** — small wrappers over the gossip container API for
  readable assertions.

## Open questions

* `WorkstationCheckerItem` exists in code but not in the README — live feature, WIP, or dead code?
* Bagging a bundle-with-contents: intended to refuse, or acceptable to destroy contents? Test 4
  needs the answer; my recommendation is refuse unless empty.
* Which entity types are baggable (baby villagers, zombie villagers, wandering traders)?
