---
title: Basalt bricks
icon: item:cobblicious:basalt_bricks
tags: [building]
summary: Bricks made from smooth basalt, with mossy, cracked, crimson and warped versions.
---
Too much basalt? Craft it into bricks. Each kind except chiseled also comes with stairs, a slab and a wall.

```recipe
pattern: ["##", "##"]
key:
  "#": smooth_basalt
result: cobblicious:basalt_bricks
count: 4
```

## Variants

Chiseled basalt bricks are made from four basalt bricks.

```recipe
pattern: ["##", "##"]
key:
  "#": cobblicious:basalt_bricks
result: cobblicious:chiseled_basalt_bricks
count: 4
```

Add a vine to a basalt brick for the other versions: vines for mossy, weeping vines for crimson, twisting vines for
warped.

```recipe
type: crafting_shapeless
ingredients: [cobblicious:basalt_bricks, vine]
result: cobblicious:mossy_basalt_bricks
```

```recipe
type: crafting_shapeless
ingredients: [cobblicious:basalt_bricks, weeping_vines]
result: cobblicious:crimson_basalt_bricks
```

```recipe
type: crafting_shapeless
ingredients: [cobblicious:basalt_bricks, twisting_vines]
result: cobblicious:warped_basalt_bricks
```

Smelt basalt bricks to crack them.

```recipe
type: smelting
ingredient: cobblicious:basalt_bricks
result: cobblicious:cracked_basalt_bricks
cooking_time: 200
experience: 0.1
```

A stonecutter also turns smooth basalt straight into basalt bricks.

## Stairs, slabs and walls

These use the usual shapes, for example:

```recipe
pattern: ["###", "###"]
key:
  "#": cobblicious:warped_basalt_bricks
result: cobblicious:warped_basalt_bricks_wall
count: 6
```
