package com.chimericdream.villagertweaks.mixin;

import com.chimericdream.villagertweaks.config.VillagerTweaksConfig;
import com.chimericdream.villagertweaks.tag.ModTags;
import com.chimericdream.villagertweaks.trade.LockableOffer;
import com.chimericdream.villagertweaks.trade.MerchantKind;
import com.chimericdream.villagertweaks.trade.OwnedOffer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MerchantOffer.class)
public class VTTradeOfferMixin implements LockableOffer, OwnedOffer {
    @Unique
    private int vt$unlockLevel = 0;

    @Unique
    private @Nullable MerchantKind vt$merchantKind = null;

    @Shadow
    private @Final
    @Mutable int maxUses;
    @Shadow
    private @Mutable int uses;
    @Shadow
    private int demand;
    @Shadow
    private @Final ItemStack result;

    // The max uses override is not applied here: an offer does not know its merchant, and the override is
    // different for villagers and wandering traders. See vt$applyMaxUsesOverride.
    @Inject(method = "<init>*", at = @At("RETURN"))
    public void resetDemandOnCreate(CallbackInfo ci) {
        if (this.result.is(ModTags.IGNORED_ITEMS)) {
            return;
        }

        VillagerTweaksConfig config = VillagerTweaksConfig.CONFIG.instance();

        if (!config.enableDemandBonus) {
            this.demand = 0;
        }
    }

    @Inject(method = "updateDemand", at = @At("RETURN"))
    public void resetDemandBonus(CallbackInfo ci) {
        if (this.result.is(ModTags.IGNORED_ITEMS)) {
            return;
        }

        VillagerTweaksConfig config = VillagerTweaksConfig.CONFIG.instance();

        if (!config.enableDemandBonus) {
            this.demand = 0;
        }
    }

    @Inject(method = "increaseUses", at = @At("TAIL"))
    public void checkInfiniteUses(CallbackInfo ci) {
        if (this.vt$merchantKind == null || this.result.is(ModTags.IGNORED_ITEMS)) {
            return;
        }

        if (this.vt$merchantKind.hasInfiniteTrades(VillagerTweaksConfig.CONFIG.instance())) {
            --this.uses;
        }
    }

    // Bounds how far reputation-driven discounts (dominated by cure reputation, since curing a
    // zombie villager grants far more reputation than any other action) can push a trade's price
    // below its original cost.
    @Inject(method = "getModifiedCostCount", at = @At("RETURN"), cancellable = true)
    private void vt$capMaxDiscount(ItemCost cost, CallbackInfoReturnable<Integer> cir) {
        VillagerTweaksConfig config = VillagerTweaksConfig.CONFIG.instance();

        if (!config.enableMaxDiscountCap) {
            return;
        }

        int basePrice = cost.count();
        int maxReduction = (int) Math.floor(basePrice * (config.maxDiscountPercent / 100.0));
        int minPrice = Math.max(1, basePrice - maxReduction);

        if (cir.getReturnValue() < minPrice) {
            cir.setReturnValue(minPrice);
        }
    }

    @Override
    public int vt$getUnlockLevel() {
        return this.vt$unlockLevel;
    }

    @Override
    public void vt$setUnlockLevel(int level) {
        this.vt$unlockLevel = level;
    }

    @Override
    public @Nullable MerchantKind vt$getMerchantKind() {
        return this.vt$merchantKind;
    }

    @Override
    public void vt$setMerchantKind(MerchantKind kind) {
        this.vt$merchantKind = kind;
    }

    @Override
    public void vt$applyMaxUsesOverride() {
        if (this.vt$merchantKind == null || this.result.is(ModTags.IGNORED_ITEMS)) {
            return;
        }

        VillagerTweaksConfig config = VillagerTweaksConfig.CONFIG.instance();
        int amount = this.vt$merchantKind.getOverrideAmount(config);

        if (this.vt$merchantKind.isOverrideEnabled(config) && amount > -1) {
            this.maxUses = amount;
        }
    }

    // A locked offer is only a preview. Without this, the client would fill the result slot for a locked
    // trade whenever the payment items happened to match it.
    @Inject(method = "satisfiedBy", at = @At("HEAD"), cancellable = true)
    private void vt$lockedOffersCannotBeTraded(ItemStack buyA, ItemStack buyB, CallbackInfoReturnable<Boolean> cir) {
        if (this.vt$unlockLevel > 0) {
            cir.setReturnValue(false);
        }
    }
}
