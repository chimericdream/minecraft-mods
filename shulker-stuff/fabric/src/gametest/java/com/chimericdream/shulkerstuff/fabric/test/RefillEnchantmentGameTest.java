package com.chimericdream.shulkerstuff.fabric.test;

import com.chimericdream.shulkerstuff.enchantment.ModEnchantments;
import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelHandler;
import io.netty.channel.embedded.EmbeddedChannel;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.HashedStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Refill pulls a matching stack out of an enchanted shulker box when the held stack runs out. */
@SuppressWarnings("unused")
public class RefillEnchantmentGameTest {
    private static ItemStack refillBox(GameTestHelper context, int cobbleInside) {
        return refillBox(context, new ItemStack(Items.GRASS_BLOCK, cobbleInside));
    }

    private static ItemStack refillBox(GameTestHelper context, ItemStack inside) {
        Holder<Enchantment> refill = context.getLevel()
            .registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(ModEnchantments.REFILLING);

        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        box.enchant(refill, 1);
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(inside)));

        return box;
    }

    private static int itemsInBox(ItemStack box) {
        return box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
            .nonEmptyItemCopyStream()
            .mapToInt(ItemStack::getCount)
            .sum();
    }

    /**
     * Refill ignores creative players, and {@code makeMockServerPlayerInLevel} always builds one, so
     * this is the same helper with survival mode.
     */
    private static ServerPlayer survivalPlayer(GameTestHelper context) {
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-mock-player"), false);
        ServerPlayer player = new ServerPlayer(context.getLevel().getServer(), context.getLevel(), cookie.gameProfile(), cookie.clientInformation()) {
            @Override
            public GameType gameMode() {
                return GameType.SURVIVAL;
            }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(new ChannelHandler[]{connection});
        context.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);

        return player;
    }

    /** A survival player with a Refill box and a held stack, ticked once so Refill has seen the stack. */
    private static ServerPlayer playerHolding(GameTestHelper context, ItemStack held) {
        ServerPlayer player = survivalPlayer(context);
        player.getInventory().setItem(8, refillBox(context, 63));
        player.getInventory().setItem(0, held);
        player.getInventory().setSelectedSlot(0);
        player.doTick();

        return player;
    }

    /** Sends the same packet a client sends for a click on the first hotbar slot in the inventory screen. */
    private static void clickHeldSlot(ServerPlayer player, ContainerInput input) {
        player.connection.handleContainerClick(new ServerboundContainerClickPacket(
            player.containerMenu.containerId,
            player.containerMenu.getStateId(),
            (short) InventoryMenu.USE_ROW_SLOT_START,
            (byte) 0,
            input,
            Int2ObjectMaps.emptyMap(),
            HashedStack.EMPTY
        ));
    }

    @GameTest
    public void refillsTheHeldSlotFromTheBox(GameTestHelper context) {
        ServerPlayer player = survivalPlayer(context);
        player.getInventory().setItem(8, refillBox(context, 63));
        player.getInventory().setItem(0, new ItemStack(Items.GRASS_BLOCK, 1));
        player.getInventory().setSelectedSlot(0);

        player.doTick();

        // "Place" the last block.
        player.getInventory().setItem(0, ItemStack.EMPTY);
        player.doTick();

        ItemStack held = player.getInventory().getItem(0);
        if (!held.is(Items.GRASS_BLOCK) || held.getCount() != 63) {
            context.fail("Expected 63 grass blocks refilled into the held slot, got " + held);
        }

        context.succeed();
    }

    /**
     * A client closing a screen reaches the server as {@code doCloseContainer}, not
     * {@code closeContainer}. The open-screen flag used to reset only in the latter, so after the
     * first menu the player ever opened (like loading the box) Refill never fired again.
     */
    @GameTest
    public void stillRefillsAfterAClientClosedMenu(GameTestHelper context) {
        ServerPlayer player = survivalPlayer(context);
        player.getInventory().setItem(8, refillBox(context, 63));
        player.getInventory().setItem(0, new ItemStack(Items.GRASS_BLOCK, 1));
        player.getInventory().setSelectedSlot(0);

        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.threeRows(id, inventory), Component.empty()));
        player.doCloseContainer();

        player.doTick();
        player.getInventory().setItem(0, ItemStack.EMPTY);
        player.doTick();

        ItemStack held = player.getInventory().getItem(0);
        if (!held.is(Items.GRASS_BLOCK) || held.getCount() != 63) {
            context.fail("Expected 63 grass blocks refilled after a menu was closed, got " + held);
        }

        context.succeed();
    }

    /** All boxes in a stack share one container, so a refill from a stack would delete items. */
    @GameTest
    public void doesNotRefillFromStackedBoxes(GameTestHelper context) {
        ServerPlayer player = survivalPlayer(context);
        ItemStack boxes = refillBox(context, 63);
        boxes.setCount(2);
        player.getInventory().setItem(8, boxes);
        player.getInventory().setItem(0, new ItemStack(Items.GRASS_BLOCK, 1));
        player.getInventory().setSelectedSlot(0);

        player.doTick();
        player.getInventory().setItem(0, ItemStack.EMPTY);
        player.doTick();

        ItemStack held = player.getInventory().getItem(0);
        if (!held.isEmpty()) {
            context.fail("A stacked Refill box should be skipped, but the held slot got " + held);
        }

        if (itemsInBox(boxes) != 63) {
            context.fail("The stacked box should be untouched, but it holds " + itemsInBox(boxes) + " item(s)");
        }

        context.succeed();
    }

    /** A skipped stack must not block a later, unstacked Refill box. */
    @GameTest
    public void refillsFromAnUnstackedBoxAfterAStackedOne(GameTestHelper context) {
        ServerPlayer player = survivalPlayer(context);
        ItemStack stacked = refillBox(context, 63);
        stacked.setCount(2);
        player.getInventory().setItem(7, stacked);
        player.getInventory().setItem(8, refillBox(context, 32));
        player.getInventory().setItem(0, new ItemStack(Items.GRASS_BLOCK, 1));
        player.getInventory().setSelectedSlot(0);

        player.doTick();
        player.getInventory().setItem(0, ItemStack.EMPTY);
        player.doTick();

        ItemStack held = player.getInventory().getItem(0);
        if (!held.is(Items.GRASS_BLOCK) || held.getCount() != 32) {
            context.fail("Expected 32 grass blocks from the unstacked box, got " + held);
        }

        if (itemsInBox(stacked) != 63) {
            context.fail("The stacked box should be untouched, but it holds " + itemsInBox(stacked) + " item(s)");
        }

        context.succeed();
    }

    /** The offhand used to be refilled into the wrong slot index, from the main hand's last stack. */
    @GameTest
    public void refillsTheOffhandFromTheBox(GameTestHelper context) {
        ServerPlayer player = survivalPlayer(context);
        player.getInventory().setItem(8, refillBox(context, 63));
        player.getInventory().setItem(Inventory.SLOT_OFFHAND, new ItemStack(Items.GRASS_BLOCK, 1));
        player.getInventory().setSelectedSlot(0);

        player.doTick();
        player.getInventory().setItem(Inventory.SLOT_OFFHAND, ItemStack.EMPTY);
        player.doTick();

        ItemStack held = player.getOffhandItem();
        if (!held.is(Items.GRASS_BLOCK) || held.getCount() != 63) {
            context.fail("Expected 63 grass blocks refilled into the offhand, got " + held);
        }

        context.succeed();
    }

    /** The server cannot see that the inventory screen is open, so a click looked like a used stack. */
    @GameTest
    public void doesNotRefillWhenTheHeldStackIsPickedUp(GameTestHelper context) {
        ServerPlayer player = playerHolding(context, new ItemStack(Items.GRASS_BLOCK, 5));

        clickHeldSlot(player, ContainerInput.PICKUP);
        player.doTick();

        if (!player.inventoryMenu.getCarried().is(Items.GRASS_BLOCK)) {
            context.fail("The click should put the held stack on the cursor, got " + player.inventoryMenu.getCarried());
        }

        ItemStack held = player.getInventory().getItem(0);
        if (!held.isEmpty()) {
            context.fail("Picking up the held stack should not refill the slot, got " + held);
        }

        context.succeed();
    }

    @GameTest
    public void doesNotRefillWhenTheHeldStackIsShiftClickedAway(GameTestHelper context) {
        ServerPlayer player = playerHolding(context, new ItemStack(Items.GRASS_BLOCK, 5));

        clickHeldSlot(player, ContainerInput.QUICK_MOVE);
        player.doTick();

        ItemStack held = player.getInventory().getItem(0);
        if (!held.isEmpty()) {
            context.fail("Shift-clicking the held stack away should not refill the slot, got " + held);
        }

        context.succeed();
    }

    @GameTest
    public void refillsWhenTheHeldItemIsDroppedFromTheInventoryScreen(GameTestHelper context) {
        ServerPlayer player = playerHolding(context, new ItemStack(Items.GRASS_BLOCK, 1));

        clickHeldSlot(player, ContainerInput.THROW);
        player.doTick();

        ItemStack held = player.getInventory().getItem(0);
        if (!held.is(Items.GRASS_BLOCK) || held.getCount() != 63) {
            context.fail("Expected 63 grass blocks after the last item was dropped, got " + held);
        }

        context.succeed();
    }

    /** The recipe book moves ingredients out of the inventory, including the held stack. */
    @GameTest
    public void doesNotRefillWhenTheRecipeBookTakesTheHeldStack(GameTestHelper context) {
        ServerPlayer player = playerHolding(context, new ItemStack(Items.OAK_LOG, 1));
        player.getInventory().setItem(8, refillBox(context, new ItemStack(Items.OAK_LOG, 63)));

        ResourceKey<Recipe<?>> planks = ResourceKey.create(Registries.RECIPE, Identifier.withDefaultNamespace("oak_planks"));
        List<RecipeDisplayEntry> displays = new ArrayList<>();
        context.getLevel().getServer().getRecipeManager().listDisplaysForRecipe(planks, displays::add);
        player.getRecipeBook().add(planks);

        player.connection.handlePlaceRecipe(new ServerboundPlaceRecipePacket(player.containerMenu.containerId, displays.getFirst().id(), false));
        player.doTick();

        ItemStack held = player.getInventory().getItem(0);
        if (!held.isEmpty()) {
            context.fail("Placing a recipe should not refill the slot, got " + held);
        }

        context.succeed();
    }
}
