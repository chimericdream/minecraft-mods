package com.chimericdream.pillagertweaks.mixin.client;

import com.chimericdream.pillagertweaks.merchant.PillagerProfession;
import com.chimericdream.pillagertweaks.merchant.PillagerRenderStateAccess;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A pillager with a profession wears the skin of that profession. The skin does not depend on the setting, so a
 * merchant keeps its look when a player turns the setting off.
 */
@Mixin(PillagerRenderer.class)
public abstract class PTPillagerRendererMixin {
    @Inject(
        method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/IllagerRenderState;)Lnet/minecraft/resources/Identifier;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void pillagertweaks$professionSkin(IllagerRenderState state, CallbackInfoReturnable<Identifier> cir) {
        PillagerProfession profession = ((PillagerRenderStateAccess) state).pillagertweaks$getProfession();
        if (profession != null) {
            cir.setReturnValue(profession.texture());
        }
    }
}
