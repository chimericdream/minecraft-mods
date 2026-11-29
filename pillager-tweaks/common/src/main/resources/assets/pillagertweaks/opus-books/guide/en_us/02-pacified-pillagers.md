---
title: Pacified pillagers
icon: item:minecraft:crossbow
tags: [pillagers]
---
A pillager attacks with a crossbow only. When the crossbow breaks, the pillager cannot hurt anyone. This setting is in
the **Pillagers** section.

| Setting | What it does | Default |
|:--------|:-------------|:--------|
| Pacified pillagers | A pillager that holds no crossbow counts as a passive mob. | Off |
| Lure pacified pillagers | A pacified pillager follows you while you hold a lure item. | Off |

## What changes

A pacified pillager counts as a passive mob:

* Iron golems and snow golems do not attack it. A golem that is already fighting it stops.
* Villagers do not run from it, and they do not panic when it comes near.
* It does not stop you from sleeping in a bed.
* It does not pick up banners from the ground.

## Luring

**Lure pacified pillagers** needs **Pacified pillagers** to be on. When you hold one of these items in either hand, each
pacified pillager within 12 blocks walks toward you:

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

An armed pillager ignores the lure. When you put the item away, the pillagers stop following.

> [!NOTE] For pack makers
> A data pack can change the lure items with the item tag `pillagertweaks:pillager_temptation_items`. The ominous banner
> is always a lure item, because a tag cannot tell it from a plain white banner.

## Banners

To put a banner on the head of a pacified pillager, use the banner on the pillager. The pillager must not have an
item on its head.

To remove the banner, use shears on the pillager. The banner drops on the ground. When the pillager dies, it always
drops the banner.

After you put a banner on a pillager or remove one, that pillager does not despawn.

## What stays the same

* You can still hit and kill the pillager.
* A pacified pillager still counts as part of its raid. A raid ends only when all of its raiders are dead.
* The pillager is not pacified forever. When it picks up a crossbow, it is a threat again.

> [!TIP]
> The setting checks the pillager's hands, not the weapon's damage. A pillager that has a crossbow in either hand is not
> pacified.
