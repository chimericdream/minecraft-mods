package com.chimericdream.villagertweaks.mixin;

import com.chimericdream.villagertweaks.config.VillagerTweaksConfig;
import com.chimericdream.villagertweaks.entity.VT$VillagerAccessor;
import com.chimericdream.villagertweaks.trade.MerchantKind;
import com.chimericdream.villagertweaks.trade.OwnedOffer;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractVillager.class)
public abstract class VTAbstractVillagerMixin implements VT$VillagerAccessor {
    @Inject(method = "canBeLeashed", at = @At("HEAD"), cancellable = true)
    private void vt$allowNitwitLeashing(CallbackInfoReturnable<Boolean> cir) {
        VillagerTweaksConfig config = VillagerTweaksConfig.CONFIG.instance();
        VillagerData data = this.getVillagerData();

        if (config.enableNitwitLeashing && data != null && data.profession().is(VillagerProfession.NITWIT)) {
            cir.setReturnValue(true);
        }
    }

    /**
     * Tags each offer with this merchant's kind and applies the matching max uses override. Doing it every
     * time the offers are read covers new offers, offers loaded from a save or a Bagged Villager, and
     * changes to the config while the game runs.
     */
    @Inject(method = "getOffers", at = @At("RETURN"))
    private void vt$tagOffers(CallbackInfoReturnable<MerchantOffers> cir) {
        MerchantKind kind = MerchantKind.of((AbstractVillager) (Object) this);

        for (MerchantOffer offer : cir.getReturnValue()) {
            OwnedOffer owned = (OwnedOffer) offer;
            owned.vt$setMerchantKind(kind);
            owned.vt$applyMaxUsesOverride();
        }
    }
}
