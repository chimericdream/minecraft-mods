---
title: Book repair
icon: item:minecraft:anvil
tags: [commands]
summary: Make enchanted books with the same enchantment stack again.
---
```item
minecraft:enchanted_book
```

An anvil or a grindstone can add a repair cost to an enchanted book. Two books with the same enchantment and level but
a different repair cost don't stack, so they take up more room in your inventory.

## How to use

Run `/enchfix fixbooks`. It resets the repair cost of the enchanted books in your inventory to 0, so books with the same
enchantment and level stack again. All players can use the command.

## Books that don't change

Books with more than one enchantment keep their repair cost.

The command only changes plain books. A plain book stores a known enchantment and nothing else, such as a name, lore, or
custom data. Mods and data packs can use enchanted books for other purposes, so the command leaves those alone.
