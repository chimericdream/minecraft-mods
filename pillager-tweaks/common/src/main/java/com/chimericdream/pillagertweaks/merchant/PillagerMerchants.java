package com.chimericdream.pillagertweaks.merchant;

import com.chimericdream.pillagertweaks.PillagerTweaksMod;
import com.chimericdream.pillagertweaks.config.PillagerTweaksConfig;
import com.chimericdream.pillagertweaks.pillager.PacifiedPillagers;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Turns a pacified pillager into a merchant, and opens its trade screen.
 *
 * <p>A player uses a conversion item on a pacified pillager. The pillager takes the item, gets a profession, and
 * builds its offers from the trade set of that profession. After that, a use with any other item opens the vanilla
 * trade screen. The trades are data, so a data pack can change them.
 *
 * <p>The state is in {@link PillagerMerchantAccess}, which a mixin adds to {@link Pillager}.
 */
public final class PillagerMerchants {
    /**
     * One Minecraft day, in ticks.
     */
    private static final long DAY_TICKS = 24000L;

    private PillagerMerchants() {
    }

    /**
     * @return {@code true} when the setting is on. The feature also needs Pacified pillagers.
     */
    public static boolean isEnabled() {
        PillagerTweaksConfig config = PillagerTweaksConfig.CONFIG.instance();

        return config.enablePillagerMerchants && config.enablePacifiedPillagers;
    }

    /**
     * @return the profession of this pillager. It is {@code null} for a plain pillager. It does not depend on the
     * setting, so a merchant keeps its profession and its skin when a player turns the setting off.
     */
    @Nullable
    public static PillagerProfession professionOf(Pillager pillager) {
        return ((PillagerMerchantAccess) pillager).pillagertweaks$getProfession();
    }

    /**
     * Handles a player's use of an item on a pillager. A conversion item makes a pillager into a merchant. Any
     * other use on a merchant opens the trade screen.
     *
     * @return the result of the use, or {@code null} when this feature does not handle it (the caller then goes on with
     * other interactions)
     */
    @Nullable
    public static InteractionResult interact(Pillager pillager, Player player, InteractionHand hand) {
        if (!isEnabled() || !pillager.isAlive() || !PacifiedPillagers.isPacified(pillager)) {
            return null;
        }

        PillagerProfession profession = professionOf(pillager);
        if (profession == null) {
            PillagerProfession newProfession = PillagerProfession.fromConversionItem(player.getItemInHand(hand));
            if (newProfession == null) {
                return null;
            }

            if (pillager.level() instanceof ServerLevel level) {
                convert(level, pillager, newProfession, player, player.getItemInHand(hand));
            }

            return InteractionResult.SUCCESS;
        }

        Merchant merchant = (Merchant) pillager;
        if (merchant.getTradingPlayer() != null) {
            return InteractionResult.CONSUME;
        }

        if (pillager.level() instanceof ServerLevel level) {
            restockIfNewDay(level, pillager);

            if (merchant.getOffers().isEmpty()) {
                return InteractionResult.CONSUME;
            }

            merchant.setTradingPlayer(player);
            merchant.openTradingScreen(player, profession.title(), 1);
        }

        return InteractionResult.SUCCESS;
    }

    /**
     * Gives the pillager a profession and builds its offers. The conversion item is used up, except in Creative mode.
     */
    static void convert(ServerLevel level, Pillager pillager, PillagerProfession profession, Player player, ItemStack held) {
        PillagerMerchantAccess access = (PillagerMerchantAccess) pillager;
        Merchant merchant = (Merchant) pillager;

        access.pillagertweaks$setProfession(profession);
        merchant.overrideOffers(null);
        merchant.getOffers();
        access.pillagertweaks$setLastRestockDay(currentDay(level));

        // A merchant does not despawn, and it does not take part in a raid or a patrol any more.
        pillager.setPersistenceRequired();
        leaveRaidAndPatrol(level, pillager);

        if (!player.isCreative()) {
            held.shrink(1);
        }

        pillager.playSound(SoundEvents.PILLAGER_CELEBRATE, 1.0F, pillager.getVoicePitch());
    }

    /**
     * Builds the offers of a profession, in the order that the trade set lists them. Vanilla picks and shuffles the
     * trades of a set. A merchant offers all of them, in order, so this does not use the vanilla method.
     *
     * <p>A trade can drop out. For example, the Fence's map trade drops out when there is no woodland mansion near.
     */
    public static MerchantOffers buildOffers(ServerLevel level, Pillager pillager, PillagerProfession profession) {
        MerchantOffers offers = new MerchantOffers();

        Optional<TradeSet> tradeSet = level.registryAccess().lookupOrThrow(Registries.TRADE_SET).getOptional(profession.tradeSet());
        if (tradeSet.isEmpty()) {
            PillagerTweaksMod.LOGGER.warn("Missing trade set {} for pillager profession {}", profession.tradeSet(), profession.id());

            return offers;
        }

        LootContext context = new LootContext.Builder(
            new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, pillager.position())
                .withParameter(LootContextParams.THIS_ENTITY, pillager)
                .withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
                .create(LootContextParamSets.VILLAGER_TRADE)
        ).create(tradeSet.get().randomSequence());

        for (Holder<VillagerTrade> trade : tradeSet.get().getTrades()) {
            MerchantOffer offer = trade.value().getOffer(context);
            if (offer != null) {
                offers.add(offer);
            }
        }

        return offers;
    }

    /**
     * Resets the uses of all trades, once for each day. A merchant has no workstation, so it does not use the villager
     * restock.
     */
    public static void restockIfNewDay(ServerLevel level, Pillager pillager) {
        PillagerMerchantAccess access = (PillagerMerchantAccess) pillager;
        long today = currentDay(level);
        if (access.pillagertweaks$getLastRestockDay() == today) {
            return;
        }

        for (MerchantOffer offer : ((Merchant) pillager).getOffers()) {
            offer.resetUses();
        }

        access.pillagertweaks$setLastRestockDay(today);
    }

    /**
     * @return the day number. It uses the overworld clock, which also moves when players sleep through the night.
     */
    public static long currentDay(Level level) {
        return Math.floorDiv(level.getOverworldClockTime(), DAY_TICKS);
    }

    private static void leaveRaidAndPatrol(ServerLevel level, Pillager pillager) {
        Raid raid = pillager.getCurrentRaid();
        if (raid != null) {
            if (pillager.isPatrolLeader()) {
                raid.removeLeader(pillager.getWave());
            }

            raid.removeFromRaid(level, pillager, true);
        }

        pillager.setCanJoinRaid(false);
        // Without a patrol target, the patrol goal does not run, so the merchant stays where the player found it.
        pillager.setPatrolLeader(false);
        pillager.setPatrolTarget(null);
    }
}
