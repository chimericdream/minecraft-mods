---
title: Pacified pillagers
icon: item:minecraft:crossbow
tags: [pillagers]
---
A pillager only attacks with a crossbow, so when the crossbow breaks, the pillager can't hurt anyone. This setting is in
the **Pillagers** section.

| Setting | What it does | Default |
|:--------|:-------------|:--------|
| Pacified pillagers | A pillager without a crossbow is treated as a passive mob. | Off |
| Lure pacified pillagers | A pacified pillager follows you while you hold a lure item. | Off |

## What changes

A pacified pillager is treated as a passive mob:

* Iron golems and snow golems won't attack it, and a golem that's already fighting it stops.
* Villagers aren't afraid of it, and they don't panic when it comes near.
* It doesn't stop you from sleeping in a bed.
* It doesn't pick up banners from the ground.

## Luring

**Lure pacified pillagers** needs **Pacified pillagers** to be on. When you hold one of these items in either hand,
every pacified pillager within 12 blocks walks toward you:

```item
id: emerald
label: Emerald
```

```item
id: emerald_block
label: Emerald Block
```

```item
id: white_banner
label: Ominous Banner
```

An armed pillager ignores the lure, and when you put the item away, the pillagers stop following.

> [!NOTE] For pack makers
> A data pack can change the lure items with the item tag `pillagertweaks:pillager_temptation_items`. The ominous banner
> is always a lure item, because a tag can't tell it from a plain white banner.

## Banners

To put a banner on a pacified pillager's head, use the banner on the pillager. Its head slot must be empty. This part
has no switch of its own, so it works whenever **Pacified pillagers** is on.

To remove the banner, use shears on the pillager. The banner drops on the ground. If the pillager dies while it wears a
banner, it always drops the banner.

After you put a banner on a pillager or take one off, that pillager no longer despawns.

## What stays the same

* You can still hit and kill the pillager.
* A pacified pillager still counts as part of its raid, and a raid only ends when all of its raiders are dead.
* The pillager isn't pacified forever. When it picks up a crossbow, it's a threat again.

> [!TIP]
> The setting checks the pillager's hands, not the weapon's damage, so a pillager with a crossbow in either hand isn't
> pacified.
