---
title: Pillager merchants
icon: item:minecraft:tripwire_hook
tags: [pillagers, trading]
---
A pacified pillager can become a merchant by taking a job when you give it a conversion item. This setting is in the
**Pillagers** section and needs **Pacified pillagers** to be on.

| Setting | What it does | Default |
|:--------|:-------------|:--------|
| Pillager merchants | A pacified pillager takes a conversion item and becomes a merchant. | Off |

## Make a merchant

1. Pacify a pillager. Break its crossbow, or take it away.
2. Use a conversion item on the pillager. The pillager keeps the item.
3. The pillager gets a new skin. To trade, use it with an empty hand or with any item that isn't a conversion item.

The profession can't change, so a second conversion item does nothing. A merchant doesn't despawn, and it no longer
takes part in raids or patrols.

A merchant that holds a crossbow is armed and won't trade. It trades again once it's pacified.

## Professions

Each profession has its own conversion item and trades. Merchants pay and sell in emeralds, and each trade has a limited
number of uses. Trades restock once each day, the first time you open the trade screen on a new day.

### Quarrelwright

Crossbows and arrows.

```item
id: tripwire_hook
label: Tripwire Hook
```

The Quarrelwright buys string and iron ingots. It sells arrows, spectral arrows, crossbows, and firework rockets. For a
high price, it also sells a crossbow with Quick Charge, Multishot, or Piercing, and a book of Quick Charge III or
Piercing IV.

### Venommonger

Poisons.

```item
id: poisonous_potato
label: Poisonous Potato
```

The Venommonger buys spider eyes, poisonous potatoes, and pufferfish. It sells arrows of Poison, splash potions of
Weakness, suspicious stew with Blindness or Nausea, and potions of Invisibility. For a high price, it sells arrows of
Decay, which give the Wither effect.

### Fence

Raid goods.

```item
id: goat_horn
label: Goat Horn
```

The Fence buys gold ingots. It sells ominous banners, goat horns, ominous bottles (level I and level III), woodland
mansion maps, and the Sentry and Vex armor trim templates.

The map trade is missing if no woodland mansion is near the pillager when it gets its job.

> [!NOTE] For pack makers
> The trades are in the trade sets `pillagertweaks:quarrelwright`, `pillagertweaks:venommonger`, and
> `pillagertweaks:fence`, and a data pack can change them. The conversion items are in the item tags
> `pillagertweaks:conversion_items/quarrelwright`, `pillagertweaks:conversion_items/venommonger`, and
> `pillagertweaks:conversion_items/fence`. The skins are `textures/entity/pillager/<profession>.png` in the
> `pillagertweaks` namespace.
