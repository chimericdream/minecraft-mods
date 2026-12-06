package com.chimericdream.pillagertweaks.mixin.client;

import com.chimericdream.pillagertweaks.client.render.PillagerOverlayLayer;
import com.chimericdream.pillagertweaks.merchant.PillagerProfession;
import com.chimericdream.pillagertweaks.merchant.PillagerRenderStateAccess;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.illager.Pillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A pillager with a profession wears the skin of that profession. The skin does not depend on the setting, so a
 * merchant keeps its look when a player turns the setting off. The renderer also draws the outer layer of the skin
 * (see {@link PillagerOverlayLayer}).
 *
 * <p>The mixin extends the superclass of the renderer, so that it can call {@code addLayer}.
 */
@Mixin(PillagerRenderer.class)
public abstract class PTPillagerRendererMixin extends IllagerRenderer<Pillager, IllagerRenderState> {
    // This constructor only lets the class compile. Mixin does not copy it into the renderer.
    private PTPillagerRendererMixin(EntityRendererProvider.Context context, IllagerModel<IllagerRenderState> model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void pillagertweaks$addOverlayLayer(EntityRendererProvider.Context context, CallbackInfo ci) {
        this.addLayer(new PillagerOverlayLayer(this, context));
    }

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
