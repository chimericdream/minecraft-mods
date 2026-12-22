---
title: Conditional content
tags: [basics, reference]
summary: Show or hide pages, depending on which mods are installed.
---
Sometimes a page only makes sense with another mod around, or without it. For example, if your mod hands a block
over to another mod when that one is installed, your book shouldn't keep showing a recipe that no longer works. So
you can tie a page, a chapter or part of a page to a mod id.

## Pages and chapters

Add `if_mod` or `unless_mod` to the page's frontmatter. Both take one mod id or a list of them.

`````markdown
---
title: Basalt bricks
unless_mod: cobblicious
---
`````

| Key | The page shows when | With a list |
|:----|:--------------------|:------------|
| `if_mod` | the mod is loaded | all of them are loaded |
| `unless_mod` | the mod is not loaded | none of them is loaded |

A page with both keys has to pass both. Put a condition on a chapter's `index.md` to hide the whole folder. The home
page is always shown, so conditions on it are ignored.

A hidden page is gone from the contents, search, tags and the **<** and **>** buttons.

## Part of a page

Put `:::if_mod` or `:::unless_mod` above the part, and `:::` below it. A fence can hold anything, including recipes,
callouts and other fences.

`````markdown
:::if_mod cobblicious
Basalt bricks come from Cobblicious now.
:::

:::unless_mod cobblicious, forwardingaddress
This paragraph shows when neither mod is installed.
:::
`````

A fence works on whole lines, so you can put one around a single item in a list. It can't go inside a table, a quote
or a callout. Put it around the whole thing instead.

## Links to hidden pages

You don't need to fence off your links. When a page is hidden:

* a list item that **starts** with a link to it is removed, so a chapter's list of pages looks after itself;
* any other link to it turns into plain text.

So this list loses its first line when the basalt page is hidden:

`````markdown
* [Basalt bricks](06-basalt-bricks.md)
* [Dyed blocks](05-dyed-blocks.md)
`````

If you have a replacement page, give both pages the same `aliases` entry. Links to that alias will reach whichever one
is shown.

> [!NOTE]
> A mod id that is spelled wrong counts as not installed. Check the id in the other mod's page or jar if a page
> doesn't show up.
