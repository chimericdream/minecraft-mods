package com.chimericdream.hopperxtreme.fabric.test;

import com.chimericdream.hopperxtreme.component.HopperXtremeComponentTypes;
import com.chimericdream.hopperxtreme.component.HopperXtremeFilterModeComponent;
import com.chimericdream.hopperxtreme.item.HopperItemFilterItem;
import com.chimericdream.hopperxtreme.item.HopperItemFilterItem.FilterMode;
import com.chimericdream.hopperxtreme.item.ModItems;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The four filter modes: Include and Exclude, each in an "ignore NBT" form (match on item type only) and a
 * "match NBT" form (the item's data components must also be the same as the filter entry).
 */
@SuppressWarnings("unused")
public class FilterModeTest {
    private static ItemStack filter(FilterMode mode, ItemStack... contents) {
        ItemStack filter = new ItemStack(ModItems.HOPPER_ITEM_FILTER_ITEM.get());

        filter.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(contents)));
        filter.set(HopperXtremeComponentTypes.HOPPER_XTREME_FILTER_MODE_COMPONENT.get(), new HopperXtremeFilterModeComponent(mode.toString()));

        return filter;
    }

    private static ItemStack named(String name) {
        ItemStack stack = new ItemStack(Items.DIAMOND_SWORD);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));

        return stack;
    }

    private static void expect(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    @GameTest
    public void ignoreNbtModesMatchOnItemTypeOnly(GameTestHelper context) {
        ItemStack include = filter(FilterMode.INCLUDE, named("Excalibur"));
        ItemStack exclude = filter(FilterMode.EXCLUDE, named("Excalibur"));

        expect(HopperItemFilterItem.matchesFilter(include, named("Excalibur")), "Include (ignore NBT) should accept the same item");
        expect(HopperItemFilterItem.matchesFilter(include, named("Other")), "Include (ignore NBT) should accept the item with different NBT");
        expect(HopperItemFilterItem.matchesFilter(include, new ItemStack(Items.DIAMOND_SWORD)), "Include (ignore NBT) should accept the item with no NBT");
        expect(!HopperItemFilterItem.matchesFilter(include, new ItemStack(Items.IRON_SWORD)), "Include (ignore NBT) should reject a different item");

        expect(!HopperItemFilterItem.matchesFilter(exclude, named("Other")), "Exclude (ignore NBT) should block the item with different NBT");
        expect(HopperItemFilterItem.matchesFilter(exclude, new ItemStack(Items.IRON_SWORD)), "Exclude (ignore NBT) should accept a different item");

        context.succeed();
    }

    @GameTest
    public void matchNbtModesCompareComponents(GameTestHelper context) {
        ItemStack include = filter(FilterMode.INCLUDE_NBT, named("Excalibur"));
        ItemStack exclude = filter(FilterMode.EXCLUDE_NBT, named("Excalibur"));

        expect(HopperItemFilterItem.matchesFilter(include, named("Excalibur")), "Include (match NBT) should accept the same item with the same NBT");
        expect(!HopperItemFilterItem.matchesFilter(include, named("Other")), "Include (match NBT) should reject the item with different NBT");
        expect(!HopperItemFilterItem.matchesFilter(include, new ItemStack(Items.DIAMOND_SWORD)), "Include (match NBT) should reject the item with no NBT");

        ItemStack plainFilter = filter(FilterMode.INCLUDE_NBT, new ItemStack(Items.COBBLESTONE));
        expect(HopperItemFilterItem.matchesFilter(plainFilter, new ItemStack(Items.COBBLESTONE, 64)), "Include (match NBT) should ignore the stack size");

        expect(!HopperItemFilterItem.matchesFilter(exclude, named("Excalibur")), "Exclude (match NBT) should block the same item with the same NBT");
        expect(HopperItemFilterItem.matchesFilter(exclude, named("Other")), "Exclude (match NBT) should accept the item with different NBT");
        expect(HopperItemFilterItem.matchesFilter(exclude, new ItemStack(Items.DIAMOND_SWORD)), "Exclude (match NBT) should accept the item with no NBT");

        context.succeed();
    }

    @GameTest
    public void modesCycleInOrderAndOldIdsStillLoad(GameTestHelper context) {
        expect(FilterMode.INCLUDE.next() == FilterMode.INCLUDE_NBT, "Include (ignore NBT) should cycle to Include (match NBT)");
        expect(FilterMode.INCLUDE_NBT.next() == FilterMode.EXCLUDE, "Include (match NBT) should cycle to Exclude (ignore NBT)");
        expect(FilterMode.EXCLUDE.next() == FilterMode.EXCLUDE_NBT, "Exclude (ignore NBT) should cycle to Exclude (match NBT)");
        expect(FilterMode.EXCLUDE_NBT.next() == FilterMode.INCLUDE, "Exclude (match NBT) should cycle back to Include (ignore NBT)");

        expect(FilterMode.fromString("include") == FilterMode.INCLUDE, "Old 'include' filters should keep the ignore-NBT behavior");
        expect(FilterMode.fromString("exclude") == FilterMode.EXCLUDE, "Old 'exclude' filters should keep the ignore-NBT behavior");
        expect(FilterMode.fromString("exclude_nbt") == FilterMode.EXCLUDE_NBT, "The new mode ids should round-trip");
        expect(FilterMode.fromString("bogus") == FilterMode.INCLUDE, "An unknown mode should fall back to Include (ignore NBT)");
        expect(FilterMode.fromString(null) == FilterMode.INCLUDE, "A missing mode should fall back to Include (ignore NBT)");

        for (FilterMode mode : FilterMode.values()) {
            expect(HopperItemFilterItem.TOOLTIP_KEYS.containsKey(mode), "Every mode needs a tooltip key: " + mode);
        }

        context.succeed();
    }
}
