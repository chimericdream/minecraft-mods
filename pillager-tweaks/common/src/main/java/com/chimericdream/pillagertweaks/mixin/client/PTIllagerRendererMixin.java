package com.chimericdream.pillagertweaks.mixin.client;

import com.chimericdream.pillagertweaks.merchant.PillagerMerchants;
import com.chimericdream.pillagertweaks.merchant.PillagerRenderStateAccess;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Copies the profession of a pillager into the render state. {@code PillagerRenderer} has no
 * {@code extractRenderState} of its own, so this goes into the illager renderer that it extends.
 */
@Mixin(IllagerRenderer.class)
public abstract class PTIllagerRendererMixin {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/monster/illager/AbstractIllager;Lnet/minecraft/client/renderer/entity/state/IllagerRenderState;F)V",
        at = @At("TAIL")
    )
    private void pillagertweaks$extractProfession(AbstractIllager entity, IllagerRenderState state, float partialTicks, CallbackInfo ci) {
        ((PillagerRenderStateAccess) state).pillagertweaks$setProfession(
            entity instanceof Pillager pillager ? PillagerMerchants.professionOf(pillager) : null
        );
    }
}
