package com.chimericdream.pillagertweaks.tag;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    /**
     * Items that tempt a pacified pillager. The ominous banner is not in this tag. A tag cannot tell an ominous banner
     * from a plain white banner, so the code checks for it.
     */
    public static final TagKey<Item> TEMPTATION_ITEMS = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("pillagertweaks", "pillager_temptation_items"));
}
