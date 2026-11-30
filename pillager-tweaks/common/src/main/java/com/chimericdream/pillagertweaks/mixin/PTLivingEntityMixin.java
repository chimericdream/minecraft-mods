package com.chimericdream.pillagertweaks.mixin;

import com.chimericdream.pillagertweaks.pillager.PacifiedPillagers;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class PTLivingEntityMixin {
    /**
     * Mobs ask this question before they choose a target. When it is false, iron golems, snow golems, and other
     * mobs ignore the pillager, and mobs that already target it drop the target.
     */
    @Inject(method = "canBeSeenAsEnemy", at = @At("HEAD"), cancellable = true)
    private void pillagertweaks$pacifiedPillagersAreNotEnemies(CallbackInfoReturnable<Boolean> cir) {
        if (PacifiedPillagers.isPacified((LivingEntity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
