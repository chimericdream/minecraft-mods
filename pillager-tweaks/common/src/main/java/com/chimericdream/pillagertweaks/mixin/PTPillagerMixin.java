package com.chimericdream.pillagertweaks.mixin;

import com.chimericdream.lib.ai.TemptByItemsGoal;
import com.chimericdream.pillagertweaks.pillager.PacifiedPillagers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    /**
     * Vanilla shows the zombie arm pose for a pillager that has no crossbow and its aggressive flag set. A pacified
     * pillager has no crossbow, and a raid or patrol goal can leave the flag on. The pillager then holds its arms up
     * and looks hostile, so a pacified pillager always uses the neutral pose.
     */
    @Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true)
    private void pillagertweaks$pacifiedPillagersLowerTheirArms(CallbackInfoReturnable<IllagerArmPose> cir) {
        if (PacifiedPillagers.isPacified(this)) {
            cir.setReturnValue(IllagerArmPose.NEUTRAL);
        }
    }

    /**
     * Vanilla makes a pillager pick up any banner on the ground. A pacified pillager does not, so a banner that a
     * player shears off stays on the ground.
     */
    @Inject(method = "pickUpItem", at = @At("HEAD"), cancellable = true)
    private void pillagertweaks$pacifiedPillagersIgnoreBanners(ServerLevel level, ItemEntity entity, CallbackInfo ci) {
        if (entity.getItem().getItem() instanceof BannerItem && PacifiedPillagers.isPacified(this)) {
            ci.cancel();
        }
    }
}
