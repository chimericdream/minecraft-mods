package com.chimericdream.pillagertweaks.fabric.test;

import com.chimericdream.pillagertweaks.config.PillagerTweaksConfig;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import java.util.List;

/**
 * Coverage for putting a banner on a pacified pillager's head and removing it with shears.
 *
 * <p>Each test sends the interaction through {@link Player#interactOn}, the same path a real click takes. The player is
 * in survival mode, so the tests can see the banner count and the shears damage change.
 */
@SuppressWarnings("unused")
public class PillagerBannerGameTest {
    private static final BlockPos PILLAGER_POS = new BlockPos(4, 2, 4);

    private static Pillager spawnPillager(GameTestHelper context, boolean armed) {
        Pillager pillager = context.spawnWithNoFreeWill(EntityTypes.PILLAGER, PILLAGER_POS);
        pillager.setItemSlot(EquipmentSlot.MAINHAND, armed ? new ItemStack(Items.CROSSBOW) : ItemStack.EMPTY);
        pillager.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        pillager.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);

        return pillager;
    }

    private static Player survivalPlayerHolding(GameTestHelper context, ItemStack held) {
        Player player = context.makeMockServerPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);

        return player;
    }

    private static InteractionResult useOn(Player player, Pillager pillager) {
        return player.interactOn(pillager, InteractionHand.MAIN_HAND, pillager.position());
    }

    private static ItemStack ominousBanner(GameTestHelper context) {
        return Raid.getOminousBannerInstance(context.getLevel().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN));
    }

    /**
     * Puts a banner on the ground at the pillager's feet, then runs one step of the pillager's item pickup. Pickup
     * happens in {@code aiStep}, so this test does not wait for ticks, and the setting does not change while it waits.
     */
    private static ItemEntity offerBanner(GameTestHelper context, Pillager pillager, ItemStack banner) {
        pillager.setCanPickUpLoot(true);
        ItemEntity item = new ItemEntity(context.getLevel(), pillager.getX(), pillager.getY(), pillager.getZ(), banner);
        item.setNoPickUpDelay();
        context.getLevel().addFreshEntity(item);
        pillager.aiStep();

        return item;
    }

    private static List<ItemEntity> droppedItemsNear(GameTestHelper context, Pillager pillager) {
        return context.getLevel().getEntitiesOfClass(ItemEntity.class, pillager.getBoundingBox().inflate(2.0));
    }

    /**
     * Runs {@code body} with Pacified pillagers forced on or off. The setting is restored when the body ends, so one
     * test does not change another.
     */
    private static void withPacifiedPillagers(boolean enabled, Runnable body) {
        PillagerTweaksConfig config = PillagerTweaksConfig.CONFIG.instance();
        boolean previous = config.enablePacifiedPillagers;

        config.enablePacifiedPillagers = enabled;

        try {
            body.run();
        } finally {
            config.enablePacifiedPillagers = previous;
        }
    }

    @GameTest
    public void bannerGoesOnPacifiedPillagersHead(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, new ItemStack(Items.BANNER.red(), 3));

        withPacifiedPillagers(true, () -> {
            if (!useOn(player, pillager).consumesAction()) {
                context.fail("using a banner on a pacified pillager should succeed");
            }

            ItemStack head = pillager.getItemBySlot(EquipmentSlot.HEAD);
            if (!head.is(Items.BANNER.red()) || head.getCount() != 1) {
                context.fail("the pillager should wear one red banner, but it wears " + head);
            }

            int left = player.getItemInHand(InteractionHand.MAIN_HAND).getCount();
            if (left != 2) {
                context.fail("the player should have 2 banners left, but has " + left);
            }

            if (!pillager.isPersistenceRequired()) {
                context.fail("a pillager that a player gives a banner should not despawn");
            }
        });

        context.succeed();
    }

    @GameTest
    public void ominousBannerKeepsItsPatternOnPillagersHead(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        ItemStack banner = ominousBanner(context);
        Player player = survivalPlayerHolding(context, banner.copy());

        withPacifiedPillagers(true, () -> {
            useOn(player, pillager);

            if (!ItemStack.isSameItemSameComponents(pillager.getItemBySlot(EquipmentSlot.HEAD), banner)) {
                context.fail("the pillager should wear the ominous banner, but it wears " + pillager.getItemBySlot(EquipmentSlot.HEAD));
            }
        });

        context.succeed();
    }

    @GameTest
    public void pillagerAlwaysDropsItsBannerWhenItDies(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, new ItemStack(Items.BANNER.red()));

        withPacifiedPillagers(true, () -> useOn(player, pillager));

        // A normal head item drops only by chance. A guaranteed drop makes this result the same on every run.
        pillager.kill(context.getLevel());

        boolean dropped = droppedItemsNear(context, pillager).stream()
            .anyMatch(item -> item.getItem().is(Items.BANNER.red()));
        if (!dropped) {
            context.fail("the pillager should drop the banner that a player put on its head when it dies");
        }

        context.succeed();
    }

    @GameTest
    public void pacifiedPillagerDoesNotPickUpBanner(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);

        withPacifiedPillagers(true, () -> {
            ItemEntity item = offerBanner(context, pillager, new ItemStack(Items.BANNER.red()));

            if (item.isRemoved() || !pillager.getMainHandItem().isEmpty() || !pillager.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                context.fail("a pacified pillager should not pick up a banner, but it holds " + pillager.getMainHandItem()
                    + " and wears " + pillager.getItemBySlot(EquipmentSlot.HEAD));
            }
        });

        context.succeed();
    }

    /**
     * Control for {@link #pacifiedPillagerDoesNotPickUpBanner}. It makes sure that a pillager picks up a banner in this
     * setup, so the other test does not pass only because no pickup happened. A banner has no equipment slot, so
     * vanilla puts it in the main hand. An armed pillager does not swap its crossbow for a banner, so this test uses an
     * unarmed pillager with the setting off.
     */
    @GameTest
    public void pillagerPicksUpBannerWhenSettingIsOff(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);

        withPacifiedPillagers(false, () -> {
            offerBanner(context, pillager, new ItemStack(Items.BANNER.red()));

            if (!pillager.getMainHandItem().is(Items.BANNER.red())) {
                context.fail("with the setting off, an unarmed pillager should pick up a banner, but it holds " + pillager.getMainHandItem());
            }
        });

        context.succeed();
    }

    @GameTest
    public void bannerDoesNotReplaceItemOnPillagersHead(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        pillager.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.BANNER.blue()));
        Player player = survivalPlayerHolding(context, new ItemStack(Items.BANNER.red(), 3));

        withPacifiedPillagers(true, () -> {
            useOn(player, pillager);

            if (!pillager.getItemBySlot(EquipmentSlot.HEAD).is(Items.BANNER.blue())) {
                context.fail("the pillager should still wear its blue banner, but it wears " + pillager.getItemBySlot(EquipmentSlot.HEAD));
            }

            if (player.getItemInHand(InteractionHand.MAIN_HAND).getCount() != 3) {
                context.fail("the player should keep all 3 banners");
            }
        });

        context.succeed();
    }

    @GameTest
    public void bannerDoesNotGoOnArmedPillager(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, true);
        Player player = survivalPlayerHolding(context, new ItemStack(Items.BANNER.red(), 3));

        withPacifiedPillagers(true, () -> {
            useOn(player, pillager);

            if (!pillager.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                context.fail("an armed pillager should not take a banner");
            }

            if (player.getItemInHand(InteractionHand.MAIN_HAND).getCount() != 3) {
                context.fail("the player should keep all 3 banners");
            }
        });

        context.succeed();
    }

    @GameTest
    public void bannerDoesNotGoOnPillagerWhenSettingIsOff(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, new ItemStack(Items.BANNER.red(), 3));

        withPacifiedPillagers(false, () -> {
            useOn(player, pillager);

            if (!pillager.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                context.fail("with Pacified pillagers off, an unarmed pillager should not take a banner");
            }
        });

        context.succeed();
    }

    @GameTest
    public void shearsRemoveBannerFromPacifiedPillager(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        ItemStack banner = ominousBanner(context);
        pillager.setItemSlot(EquipmentSlot.HEAD, banner.copy());
        Player player = survivalPlayerHolding(context, new ItemStack(Items.SHEARS));

        withPacifiedPillagers(true, () -> {
            if (!useOn(player, pillager).consumesAction()) {
                context.fail("using shears on a pacified pillager that wears a banner should succeed");
            }

            if (!pillager.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                context.fail("the shears should remove the banner, but the pillager wears " + pillager.getItemBySlot(EquipmentSlot.HEAD));
            }

            boolean dropped = droppedItemsNear(context, pillager).stream()
                .anyMatch(item -> ItemStack.isSameItemSameComponents(item.getItem(), banner));
            if (!dropped) {
                context.fail("the removed ominous banner should drop as an item");
            }

            int damage = player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue();
            if (damage != 1) {
                context.fail("the shears should take 1 damage, but took " + damage);
            }

            if (!pillager.isPersistenceRequired()) {
                context.fail("a pillager that a player shears should not despawn");
            }
        });

        context.succeed();
    }

    @GameTest
    public void shearsDoNotRemoveBannerFromArmedPillager(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, true);
        pillager.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.BANNER.red()));
        Player player = survivalPlayerHolding(context, new ItemStack(Items.SHEARS));

        withPacifiedPillagers(true, () -> {
            useOn(player, pillager);

            if (!pillager.getItemBySlot(EquipmentSlot.HEAD).is(Items.BANNER.red())) {
                context.fail("an armed pillager should keep its banner");
            }

            if (player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue() != 0) {
                context.fail("the shears should not take damage");
            }
        });

        context.succeed();
    }

    @GameTest
    public void shearsDoNothingToPillagerWithoutBanner(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, new ItemStack(Items.SHEARS));

        withPacifiedPillagers(true, () -> {
            useOn(player, pillager);

            if (!droppedItemsNear(context, pillager).isEmpty()) {
                context.fail("shears on a pillager with an empty head should not drop anything");
            }

            if (player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue() != 0) {
                context.fail("the shears should not take damage");
            }
        });

        context.succeed();
    }
}
