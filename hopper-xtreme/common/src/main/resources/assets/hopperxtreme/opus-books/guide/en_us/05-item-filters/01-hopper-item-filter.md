---
title: Hopper Item Filter
icon: item:hopperxtreme:hopper_item_filter
tags: [filters]
---
The Hopper Item Filter gives you up to five slots to define blocks or items for a hopper to accept (or not accept).

```recipe
pattern: ["#W#", "#C#", "###"]
key:
  "#": stick
  W: cobweb
  C: iron_chain
result: hopperxtreme:hopper_item_filter
```

## Setting it up

Right-click with the filter in your hand to open it, then place the items you want to match in its slots. The slots
only hold a "ghost" copy of each item, so nothing is used up.

![An empty filter](texture:hopperxtreme:gui/guide/filter_empty){width=200}
![A filter with items defined](texture:hopperxtreme:gui/guide/filter_defined){width=200}

The filter's look changes slightly once it has items defined, so you can tell at a glance.

## Filter modes

A filter has four modes:

* **Include (ignore NBT)**: the filter accepts only the items in the filter. A new filter starts in this mode.
* **Include (match NBT)**: the filter accepts only the items in the filter that have the same NBT.
* **Exclude (ignore NBT)**: the filter accepts all items *except* the items in the filter.
* **Exclude (match NBT)**: the filter accepts all items *except* the items in the filter that have the same NBT.

Hold the filter, then sneak and right-click (in the air) to go to the next mode. The modes change in the order above.
A message shows the new mode. The item's tooltip shows the current mode.

## What counts as a match

In the "ignore NBT" modes, a filter matches by item type only. It ignores extra data, for example custom names,
enchantments, and damage.

In the "match NBT" modes, the item must also have the same extra data as the item in the filter. For example, a
filter that holds an enchanted book with only Mending matches only books with only Mending. A filter that holds an undamaged
sword does not match a damaged sword. The filter always ignores the stack size.

## Copying a filter

Setting up a lot of hoppers the same way? Copy the filter instead of filling in each one.

In a crafting grid, put a configured filter and a blank filter of the same kind (a standard filter with a standard
one, a diamond filter with a diamond one) side by side, and nothing else. You get a second filter with the same items
and mode, and the original stays in the grid. A filter with nothing in it counts as blank.

To copy a filter straight from a hopper, use the [Hopper Wrench](../06-wrench.md#copying-filters).
