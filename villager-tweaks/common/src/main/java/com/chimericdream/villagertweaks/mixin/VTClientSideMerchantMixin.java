package com.chimericdream.villagertweaks.mixin;

import com.chimericdream.villagertweaks.trade.MerchantKind;
import com.chimericdream.villagertweaks.trade.OwnedOffer;
import net.minecraft.world.entity.npc.ClientSideMerchant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The client counts a trade's uses itself until the server sends the offers again. Offers that arrive from
 * the server have no merchant kind, so this tags the offer before its uses go up. Without it, an unlimited
 * trade would look out of stock on the client after the vanilla number of uses.
 */
@Mixin(ClientSideMerchant.class)
public class VTClientSideMerchantMixin {
    @Shadow
    @Final
    private Player source;

    @Inject(method = "notifyTrade", at = @At("HEAD"))
    private void vt$tagOfferBeforeTrade(MerchantOffer offer, CallbackInfo ci) {
        if (this.source.containerMenu instanceof MerchantMenu menu) {
            ((OwnedOffer) offer).vt$setMerchantKind(MerchantKind.of(menu));
        }
    }
}
