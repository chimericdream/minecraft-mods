package com.chimericdream.pillagertweaks.mixin;

import com.chimericdream.pillagertweaks.pillager.PacifiedPillagers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerHostilesSensor.class)
public abstract class PTVillagerHostilesSensorMixin {
    /**
     * Villagers run from the mobs that this sensor finds. A pacified pillager is not on the list, so villagers do not
     * panic. The sensor runs again every few ticks, so villagers calm down soon after the weapon breaks.
     */
    @Inject(method = "isMatchingEntity", at = @At("HEAD"), cancellable = true)
    private void pillagertweaks$ignorePacifiedPillagers(ServerLevel level, LivingEntity body, LivingEntity mob, CallbackInfoReturnable<Boolean> cir) {
        if (PacifiedPillagers.isPacified(mob)) {
            cir.setReturnValue(false);
        }
    }
}
