package com.chimericdream.villagertweaks.trade;

import com.chimericdream.villagertweaks.config.VillagerTweaksConfig;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;

/**
 * The kind of merchant that owns an offer. The max trade override has separate settings for villagers and
 * wandering traders, and an offer does not know its merchant, so the merchant tags its offers with this.
 */
public enum MerchantKind {
    VILLAGER,
    WANDERING_TRADER;

    /** Any merchant that is not a wandering trader uses the villager settings. */
    public static MerchantKind of(Merchant merchant) {
        return merchant instanceof WanderingTrader ? WANDERING_TRADER : VILLAGER;
    }

    /**
     * The client does not know which entity it trades with. Villagers restock and wandering traders don't,
     * and the server sends that flag with the offers, so the open menu tells the two apart.
     */
    public static MerchantKind of(MerchantMenu menu) {
        return menu.canRestock() ? VILLAGER : WANDERING_TRADER;
    }

    public boolean isOverrideEnabled(VillagerTweaksConfig config) {
        return switch (this) {
            case VILLAGER -> config.enableMaxTradeOverride;
            case WANDERING_TRADER -> config.enableWanderingTraderMaxTradeOverride;
        };
    }

    public int getOverrideAmount(VillagerTweaksConfig config) {
        return switch (this) {
            case VILLAGER -> config.maxTradesOverrideAmount;
            case WANDERING_TRADER -> config.wanderingTraderMaxTradesOverrideAmount;
        };
    }

    /** True when trades for this kind of merchant never run out. */
    public boolean hasInfiniteTrades(VillagerTweaksConfig config) {
        return this.isOverrideEnabled(config) && this.getOverrideAmount(config) == -1;
    }
}
