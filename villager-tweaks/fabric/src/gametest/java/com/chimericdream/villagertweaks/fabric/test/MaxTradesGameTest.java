package com.chimericdream.villagertweaks.fabric.test;

import com.chimericdream.villagertweaks.config.VillagerTweaksConfig;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

/**
 * Coverage for the max trade override, which has separate settings for villagers and wandering traders.
 * The override is applied when a merchant's offers are read, so each test adds an offer and then reads the
 * offers again.
 */
@SuppressWarnings("unused")
public class MaxTradesGameTest {
    private static final BlockPos VILLAGER_POS = new BlockPos(1, 2, 1);
    private static final BlockPos TRADER_POS = new BlockPos(3, 2, 3);
    private static final int VANILLA_MAX_USES = 5;

    /** Sets the four override options, runs {@code body}, then restores them. GameTests share one config. */
    private static void withConfig(
        boolean villagerEnabled,
        int villagerAmount,
        boolean traderEnabled,
        int traderAmount,
        Runnable body
    ) {
        VillagerTweaksConfig config = VillagerTweaksConfig.CONFIG.instance();
        boolean previousVillagerEnabled = config.enableMaxTradeOverride;
        int previousVillagerAmount = config.maxTradesOverrideAmount;
        boolean previousTraderEnabled = config.enableWanderingTraderMaxTradeOverride;
        int previousTraderAmount = config.wanderingTraderMaxTradesOverrideAmount;

        config.enableMaxTradeOverride = villagerEnabled;
        config.maxTradesOverrideAmount = villagerAmount;
        config.enableWanderingTraderMaxTradeOverride = traderEnabled;
        config.wanderingTraderMaxTradesOverrideAmount = traderAmount;

        try {
            body.run();
        } finally {
            config.enableMaxTradeOverride = previousVillagerEnabled;
            config.maxTradesOverrideAmount = previousVillagerAmount;
            config.enableWanderingTraderMaxTradeOverride = previousTraderEnabled;
            config.wanderingTraderMaxTradesOverrideAmount = previousTraderAmount;
        }
    }

    /** Adds a plain offer to the merchant and reads the offers again, which applies the override. */
    private static MerchantOffer addOffer(AbstractVillager merchant) {
        MerchantOffer offer = new MerchantOffer(new ItemCost(Items.EMERALD, 1), new ItemStack(Items.BREAD), VANILLA_MAX_USES, 1, 0.05f);
        merchant.getOffers().add(offer);
        merchant.getOffers();

        return offer;
    }

    private static void assertMaxUses(GameTestHelper context, String who, MerchantOffer offer, int expected) {
        if (offer.getMaxUses() != expected) {
            context.fail(who + " offer should have max uses " + expected + ", got " + offer.getMaxUses());
        }
    }

    @GameTest
    public void villagerOverrideDoesNotAffectWanderingTraders(GameTestHelper context) {
        withConfig(true, 2, false, 9, () -> {
            MerchantOffer villagerOffer = addOffer(context.spawnWithNoFreeWill(EntityTypes.VILLAGER, VILLAGER_POS));
            MerchantOffer traderOffer = addOffer(context.spawnWithNoFreeWill(EntityTypes.WANDERING_TRADER, TRADER_POS));

            assertMaxUses(context, "villager", villagerOffer, 2);
            assertMaxUses(context, "wandering trader", traderOffer, VANILLA_MAX_USES);
        });

        context.succeed();
    }

    @GameTest
    public void wanderingTraderOverrideDoesNotAffectVillagers(GameTestHelper context) {
        withConfig(false, 9, true, 3, () -> {
            MerchantOffer villagerOffer = addOffer(context.spawnWithNoFreeWill(EntityTypes.VILLAGER, VILLAGER_POS));
            MerchantOffer traderOffer = addOffer(context.spawnWithNoFreeWill(EntityTypes.WANDERING_TRADER, TRADER_POS));

            assertMaxUses(context, "villager", villagerOffer, VANILLA_MAX_USES);
            assertMaxUses(context, "wandering trader", traderOffer, 3);
        });

        context.succeed();
    }

    @GameTest
    public void unlimitedTradesOnlyApplyToTheirMerchantKind(GameTestHelper context) {
        withConfig(true, -1, false, -1, () -> {
            MerchantOffer villagerOffer = addOffer(context.spawnWithNoFreeWill(EntityTypes.VILLAGER, VILLAGER_POS));
            MerchantOffer traderOffer = addOffer(context.spawnWithNoFreeWill(EntityTypes.WANDERING_TRADER, TRADER_POS));

            for (int i = 0; i < VANILLA_MAX_USES * 4; i++) {
                villagerOffer.increaseUses();
                traderOffer.increaseUses();
            }

            if (villagerOffer.isOutOfStock()) {
                context.fail("villager offer should never run out with its override at -1");
            }

            if (!traderOffer.isOutOfStock()) {
                context.fail("wandering trader offer should run out with its override off");
            }
        });

        context.succeed();
    }
}
