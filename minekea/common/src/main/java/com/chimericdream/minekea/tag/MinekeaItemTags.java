package com.chimericdream.minekea.tag;

import com.chimericdream.minekea.ModInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class MinekeaItemTags {
    /**
     * A common tag. Recipe viewers (REI and others) hide the items in it. It is not a Minekea tag.
     */
    public static final TagKey<Item> HIDDEN_FROM_RECIPE_VIEWERS = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("c", "hidden_from_recipe_viewers"));
    public static final TagKey<Item> BAGGED_ITEMS = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "bagged_items"));
    public static final TagKey<Item> GLASS_JAR_STORABLE = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "glass_jar_storable"));
    public static final TagKey<Item> VOTIVE_CANDLES = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "votive_candles"));
}
