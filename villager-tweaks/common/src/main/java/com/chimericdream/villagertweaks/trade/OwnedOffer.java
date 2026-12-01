package com.chimericdream.villagertweaks.trade;

import org.jspecify.annotations.Nullable;

/**
 * Implemented onto {@code MerchantOffer} by {@code VTTradeOfferMixin}. Records which kind of merchant owns
 * the offer, so the max trade override can use the villager or the wandering trader settings.
 */
public interface OwnedOffer {
    /** The kind of merchant that owns this offer, or null if no merchant has tagged it yet. */
    @Nullable
    MerchantKind vt$getMerchantKind();

    void vt$setMerchantKind(MerchantKind kind);

    /**
     * Sets the offer's max uses from the override for its merchant kind. Call this only on the server: the
     * client gets the result with the offer.
     */
    void vt$applyMaxUsesOverride();
}
