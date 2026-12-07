package com.chimericdream.shulkerstuff.fabric.test;

import com.chimericdream.shulkerstuff.enchantment.ModEnchantments;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

/**
 * All shulker boxes in a stack share one container component. Void, and the "use the box to drop its
 * first stack" action, must not write to that component when the stack holds more than one box.
 */
@SuppressWarnings("unused")
public class StackedShulkerBoxGameTest {
    private static ItemStack boxOfCobblestone(int boxes, int cobblestone) {
        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        box.set(DataComponents.MAX_STACK_SIZE, 16);
        box.setCount(boxes);
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.COBBLESTONE, cobblestone))));

        return box;
    }

    private static ItemStack voidBox(GameTestHelper context, int boxes, int cobblestone) {
        Holder<Enchantment> voidEnchantment = context.getLevel()
            .registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(ModEnchantments.VOID);

        ItemStack box = boxOfCobblestone(boxes, cobblestone);
        box.enchant(voidEnchantment, 1);

        return box;
    }

    private static int itemsInBox(ItemStack box) {
        return box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
            .nonEmptyItemCopyStream()
            .mapToInt(ItemStack::getCount)
            .sum();
    }

    private static int cobblestoneInInventory(ServerPlayer player) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(Items.COBBLESTONE)) {
                total += stack.getCount();
            }
        }

        return total;
    }

    /** A lone Void box still destroys matching items after it fills its partial stack. */
    @GameTest
    public void singleVoidBoxDestroysMatchingItems(GameTestHelper context) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        ItemStack box = voidBox(context, 1, 60);
        player.getInventory().setItem(0, box);

        player.getInventory().add(new ItemStack(Items.COBBLESTONE, 10));

        if (itemsInBox(box) != 64 || cobblestoneInInventory(player) != 0) {
            context.fail("Expected 64 in the box and 0 in the inventory, got " + itemsInBox(box) + " and " + cobblestoneInInventory(player));
        }

        context.succeed();
    }

    /** A stack of Void boxes neither stores nor destroys picked-up items. */
    @GameTest
    public void stackedVoidBoxesAreSkipped(GameTestHelper context) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        ItemStack boxes = voidBox(context, 2, 60);
        player.getInventory().setItem(0, boxes);

        player.getInventory().add(new ItemStack(Items.COBBLESTONE, 10));

        if (itemsInBox(boxes) != 60) {
            context.fail("The stacked box should be untouched, but it holds " + itemsInBox(boxes) + " item(s)");
        }
        if (cobblestoneInInventory(player) != 10) {
            context.fail("Expected all 10 cobblestone in the inventory, found " + cobblestoneInInventory(player));
        }

        context.succeed();
    }

    /** The drop is a sneak action. A normal use in the air must leave the box alone. */
    @GameTest
    public void usingABoxWithoutSneakingKeepsItsContents(GameTestHelper context) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        ItemStack box = boxOfCobblestone(1, 60);
        player.setItemInHand(InteractionHand.MAIN_HAND, box);

        box.use(context.getLevel(), player, InteractionHand.MAIN_HAND);

        if (itemsInBox(box) != 60) {
            context.fail("Expected the box to keep 60 items, but it holds " + itemsInBox(box));
        }

        context.succeed();
    }

    /** Using a lone box while sneaking drops its first stack. */
    @GameTest
    public void usingASingleBoxDropsItsFirstStack(GameTestHelper context) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        ItemStack box = boxOfCobblestone(1, 60);
        player.setItemInHand(InteractionHand.MAIN_HAND, box);
        player.setShiftKeyDown(true);

        box.use(context.getLevel(), player, InteractionHand.MAIN_HAND);

        if (itemsInBox(box) != 0) {
            context.fail("Expected the box to be empty, but it holds " + itemsInBox(box) + " item(s)");
        }

        context.succeed();
    }

    @GameTest
    public void usingStackedBoxesKeepsTheirContents(GameTestHelper context) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        ItemStack boxes = boxOfCobblestone(2, 60);
        player.setItemInHand(InteractionHand.MAIN_HAND, boxes);
        player.setShiftKeyDown(true);

        boxes.use(context.getLevel(), player, InteractionHand.MAIN_HAND);

        if (itemsInBox(boxes) != 60) {
            context.fail("The stacked box should be untouched, but it holds " + itemsInBox(boxes) + " item(s)");
        }

        context.succeed();
    }
}
