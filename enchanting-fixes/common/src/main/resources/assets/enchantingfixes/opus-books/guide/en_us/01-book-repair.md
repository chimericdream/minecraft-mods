---
title: Book repair
icon: item:minecraft:anvil
tags: [commands]
summary: Make enchanted books with the same enchantment stack again.
---
```item
minecraft:enchanted_book
```

An anvil or a grindstone can add a repair cost to an enchanted book. Two books with the same enchantment and level
but a different repair cost do not stack.

## How to use

Type `/enchfix fixbooks`. The command removes the repair cost from the books in your inventory that have one
enchantment. Then books with the same enchantment and level stack again. All players can use the command.

## Books that do not change

Books with more than one enchantment keep their repair cost.

The command changes only plain books. A plain book stores a known enchantment and has no other changes, such as a
name, lore, or custom data. Mods and data packs can use enchanted books for other purposes, so the command does not
change those books.
