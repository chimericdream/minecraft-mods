package com.chimericdream.pillagertweaks.mixin;

import com.chimericdream.pillagertweaks.pillager.PacifiedPillagers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Monster.class)
public abstract class PTMonsterMixin {
    /**
     * Nearby monsters stop a player from sleeping. A pacified pillager is harmless, so it does not.
     */
    @Inject(method = "isPreventingPlayerRest", at = @At("HEAD"), cancellable = true)
    private void pillagertweaks$pacifiedPillagersAllowRest(ServerLevel level, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (PacifiedPillagers.isPacified((Monster) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
