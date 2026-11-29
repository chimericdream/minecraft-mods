package com.chimericdream.pillagertweaks.mixin;

import com.chimericdream.lib.ai.TemptByItemsGoal;
import com.chimericdream.pillagertweaks.pillager.PacifiedPillagers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Pillager.class)
public abstract class PTPillagerMixin extends AbstractIllager {
    private static final double TEMPT_SPEED = 0.75;
    private static final double TEMPT_RANGE = 12.0;
    private static final double TEMPT_STOP_DISTANCE = 2.5;

    protected PTPillagerMixin(EntityType<? extends AbstractIllager> type, Level level) {
        super(type, level);
    }

    /**
     * The goal is always added. It does nothing until the pillager is pacified and the temptation setting is on, so
     * the setting works at once, without a restart or a respawn.
     */
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void pillagertweaks$addTemptGoal(CallbackInfo ci) {
        // Priority 3 is above the raid movement goals, so a tempted pillager leaves its raid path to follow the player.
        this.goalSelector.addGoal(
            3,
            new TemptByItemsGoal(
                this,
                TEMPT_SPEED,
                TEMPT_RANGE,
                TEMPT_STOP_DISTANCE,
                () -> PacifiedPillagers.canBeTempted(this),
                stack -> PacifiedPillagers.isTemptingItem(this, stack)
            )
        );
    }
}
