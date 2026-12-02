package com.chimericdream.pillagertweaks.fabric.test;

import com.chimericdream.pillagertweaks.config.PillagerTweaksConfig;
import com.chimericdream.pillagertweaks.merchant.PillagerMerchantAccess;
import com.chimericdream.pillagertweaks.merchant.PillagerMerchants;
import com.chimericdream.pillagertweaks.merchant.PillagerProfession;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/**
 * Coverage for pillager merchants: conversion with an item, the offers, restocking, and saving.
 *
 * <p>Each test sends the interaction through {@link Player#interactOn}, the same path that a real click takes. No test
 * opens the trade screen, because the mock player has no network connection. The tests check the merchant state
 * instead.
 */
@SuppressWarnings("unused")
public class PillagerMerchantGameTest {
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

    private static ItemStack conversionItem(PillagerProfession profession, int count) {
        return switch (profession) {
            case QUARRELWRIGHT -> new ItemStack(Items.TRIPWIRE_HOOK, count);
            case VENOMMONGER -> new ItemStack(Items.POISONOUS_POTATO, count);
            case FENCE -> new ItemStack(Items.GOAT_HORN, count);
        };
    }

    private static PillagerProfession professionOf(Pillager pillager) {
        return ((PillagerMerchantAccess) pillager).pillagertweaks$getProfession();
    }

    private static MerchantOffers offersOf(Pillager pillager) {
        return ((Merchant) pillager).getOffers();
    }

    /**
     * Runs {@code body} with the two settings forced on or off. The settings are restored when the body ends, so one
     * test does not change another.
     */
    private static void withSettings(boolean pacified, boolean merchants, Runnable body) {
        PillagerTweaksConfig config = PillagerTweaksConfig.CONFIG.instance();
        boolean previousPacified = config.enablePacifiedPillagers;
        boolean previousMerchants = config.enablePillagerMerchants;

        config.enablePacifiedPillagers = pacified;
        config.enablePillagerMerchants = merchants;

        try {
            body.run();
        } finally {
            config.enablePacifiedPillagers = previousPacified;
            config.enablePillagerMerchants = previousMerchants;
        }
    }

    /**
     * The Fence's map trade drops out when no woodland mansion is near, as it is in the empty test world. So the Fence
     * has 7 or 8 offers and the other professions have exactly 8.
     */
    private static boolean hasExpectedOfferCount(PillagerProfession profession, int count) {
        return profession == PillagerProfession.FENCE ? count == 7 || count == 8 : count == 8;
    }

    @GameTest
    public void conversionItemMakesPacifiedPillagerAMerchant(GameTestHelper context) {
        withSettings(true, true, () -> {
            for (PillagerProfession profession : PillagerProfession.values()) {
                Pillager pillager = spawnPillager(context, false);
                Player player = survivalPlayerHolding(context, conversionItem(profession, 3));

                if (!useOn(player, pillager).consumesAction()) {
                    context.fail("using the " + profession.id() + " conversion item should succeed");
                }

                if (professionOf(pillager) != profession) {
                    context.fail("the pillager should be a " + profession.id() + ", but it is " + professionOf(pillager));
                }

                int left = player.getItemInHand(InteractionHand.MAIN_HAND).getCount();
                if (left != 2) {
                    context.fail("the player should have 2 conversion items left, but has " + left);
                }

                if (!pillager.isPersistenceRequired()) {
                    context.fail("a merchant should not despawn");
                }

                int offers = offersOf(pillager).size();
                if (!hasExpectedOfferCount(profession, offers)) {
                    context.fail("the " + profession.id() + " should have its full list of offers, but has " + offers);
                }

                pillager.discard();
            }
        });

        context.succeed();
    }

    @GameTest
    public void conversionDoesNothingWhenSettingIsOff(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, conversionItem(PillagerProfession.QUARRELWRIGHT, 1));

        withSettings(true, false, () -> useOn(player, pillager));

        if (professionOf(pillager) != null) {
            context.fail("with the setting off, a pillager should not get a profession");
        }

        if (player.getItemInHand(InteractionHand.MAIN_HAND).getCount() != 1) {
            context.fail("with the setting off, the conversion item should not be used up");
        }

        context.succeed();
    }

    @GameTest
    public void conversionNeedsPacifiedPillagers(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, conversionItem(PillagerProfession.VENOMMONGER, 1));

        withSettings(false, true, () -> useOn(player, pillager));

        if (professionOf(pillager) != null) {
            context.fail("without Pacified pillagers, a pillager should not get a profession");
        }

        context.succeed();
    }

    @GameTest
    public void armedPillagerIsNotConverted(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, true);
        Player player = survivalPlayerHolding(context, conversionItem(PillagerProfession.QUARRELWRIGHT, 1));

        withSettings(true, true, () -> useOn(player, pillager));

        if (professionOf(pillager) != null) {
            context.fail("an armed pillager should not get a profession");
        }

        if (player.getItemInHand(InteractionHand.MAIN_HAND).getCount() != 1) {
            context.fail("the conversion item should not be used up on an armed pillager");
        }

        context.succeed();
    }

    @GameTest
    public void armedMerchantDoesNotTrade(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, ItemStack.EMPTY);

        withSettings(true, true, () -> {
            useOn(survivalPlayerHolding(context, conversionItem(PillagerProfession.QUARRELWRIGHT, 1)), pillager);
            pillager.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));

            if (PillagerMerchants.interact(pillager, player, InteractionHand.MAIN_HAND) != null) {
                context.fail("an armed merchant should not trade");
            }

            if (((Merchant) pillager).getTradingPlayer() != null) {
                context.fail("an armed merchant should not have a trading player");
            }
        });

        context.succeed();
    }

    @GameTest
    public void merchantBusyWithOnePlayerIgnoresAnother(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player first = survivalPlayerHolding(context, conversionItem(PillagerProfession.QUARRELWRIGHT, 1));
        Player second = survivalPlayerHolding(context, ItemStack.EMPTY);

        withSettings(true, true, () -> {
            useOn(first, pillager);
            ((Merchant) pillager).setTradingPlayer(first);

            InteractionResult result = PillagerMerchants.interact(pillager, second, InteractionHand.MAIN_HAND);
            if (result != InteractionResult.CONSUME || ((Merchant) pillager).getTradingPlayer() != first) {
                context.fail("a merchant that trades with one player should not start a second trade, but the result was " + result);
            }
        });

        context.succeed();
    }

    @GameTest
    public void merchantRestocksOncePerDay(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, conversionItem(PillagerProfession.QUARRELWRIGHT, 1));

        withSettings(true, true, () -> {
            useOn(player, pillager);

            MerchantOffer offer = offersOf(pillager).getFirst();
            offer.increaseUses();
            offer.increaseUses();

            PillagerMerchants.restockIfNewDay(context.getLevel(), pillager);
            if (offer.getUses() != 2) {
                context.fail("a merchant should not restock twice on one day, but the offer has " + offer.getUses() + " uses");
            }

            PillagerMerchantAccess access = (PillagerMerchantAccess) pillager;
            access.pillagertweaks$setLastRestockDay(PillagerMerchants.currentDay(context.getLevel()) - 1);
            PillagerMerchants.restockIfNewDay(context.getLevel(), pillager);
            if (offer.getUses() != 0) {
                context.fail("a merchant should restock on a new day, but the offer has " + offer.getUses() + " uses");
            }
        });

        context.succeed();
    }

    @GameTest
    public void merchantKeepsProfessionAndOffersWhenSaved(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, conversionItem(PillagerProfession.VENOMMONGER, 1));

        withSettings(true, true, () -> useOn(player, pillager));

        offersOf(pillager).getFirst().increaseUses();
        int offerCount = offersOf(pillager).size();

        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, context.getLevel().registryAccess());
        pillager.saveWithoutId(output);
        CompoundTag saved = output.buildResult();

        Pillager loaded = EntityTypes.PILLAGER.create(context.getLevel(), EntitySpawnReason.LOAD);
        loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, context.getLevel().registryAccess(), saved));

        if (professionOf(loaded) != PillagerProfession.VENOMMONGER) {
            context.fail("the loaded pillager should be a venommonger, but it is " + professionOf(loaded));
        }

        if (offersOf(loaded).size() != offerCount) {
            context.fail("the loaded merchant should have " + offerCount + " offers, but has " + offersOf(loaded).size());
        }

        if (offersOf(loaded).getFirst().getUses() != 1) {
            context.fail("the loaded merchant should keep the uses of its offers, but the first has " + offersOf(loaded).getFirst().getUses());
        }

        context.succeed();
    }

    @GameTest
    public void plainPillagerSavesNoMerchantData(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);

        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, context.getLevel().registryAccess());
        pillager.saveWithoutId(output);

        if (output.buildResult().contains("pillagertweaks_profession")) {
            context.fail("a pillager without a profession should not save merchant data");
        }

        context.succeed();
    }

    /**
     * The Fence sells the ominous banner as a trade with data components in JSON. This test makes sure that the JSON
     * gives the same item as the one that vanilla gives to raid captains, because the lure and the head banner feature
     * compare with the vanilla item.
     */
    @GameTest
    public void fenceSellsTheVanillaOminousBanner(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);
        Player player = survivalPlayerHolding(context, conversionItem(PillagerProfession.FENCE, 1));

        withSettings(true, true, () -> useOn(player, pillager));

        ItemStack expected = Raid.getOminousBannerInstance(context.getLevel().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN));
        boolean found = offersOf(pillager).stream()
            .anyMatch(offer -> ItemStack.isSameItemSameComponents(offer.getResult(), expected));
        if (!found) {
            context.fail("the Fence should sell the vanilla ominous banner");
        }

        context.succeed();
    }
}
