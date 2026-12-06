package com.chimericdream.pillagertweaks.mixin;

import com.chimericdream.pillagertweaks.merchant.PillagerMerchants;
import com.chimericdream.pillagertweaks.pillager.PacifiedPillagers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Banner and shears interactions on pacified pillagers.
 * <p>
 * This hooks the entity side ({@link Mob#mobInteract}), not {@code Item#interactLivingEntity}. NeoForge patches
 * {@code ShearsItem} to override {@code interactLivingEntity} without a call to {@code super}, so an injection
 * into {@code Item} does not run for shears on NeoForge. {@code Player#interactOn} calls the entity before the
 * item, so this works on both loaders.
 */
@Mixin(Mob.class)
abstract public class PTMobMixin {
    @Unique
    private boolean pt$isBanner(ItemStack item) {
        AtomicBoolean isBanner = new AtomicBoolean(false);
        Items.BANNER.forEach(banner -> {
            if (item.is(banner)) {
                isBanner.set(true);
            }
        });
        return isBanner.get();
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void pt$bannerInteractions(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Mob target = (Mob) (Object) this;
        if (!PacifiedPillagers.isPacified(target)) {
            return;
        }

        ItemStack itemStack = player.getItemInHand(hand);
        boolean hasHeadItem = !target.getItemBySlot(EquipmentSlot.HEAD).isEmpty();

        if (pt$isBanner(itemStack) && !hasHeadItem) {
            ItemStack singleBanner = itemStack.copy();
            singleBanner.setCount(1);

            // The banner belongs to the player, so it always drops when the pillager dies, as a picked-up item does.
            target.setItemSlot(EquipmentSlot.HEAD, singleBanner);
            target.setGuaranteedDrop(EquipmentSlot.HEAD);
            // A pillager that a player has changed does not despawn.
            target.setPersistenceRequired();
            if (!player.isCreative()) {
                itemStack.shrink(1);
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
        } else if (itemStack.is(Items.SHEARS) && hasHeadItem) {
            pt$shearBanner(itemStack, player, target, hand);
            cir.setReturnValue(InteractionResult.SUCCESS);
        } else if (target instanceof Pillager pillager) {
            // The banner and shears uses come first. A conversion item or an empty hand is a merchant use.
            InteractionResult merchantResult = PillagerMerchants.interact(pillager, player, hand);
            if (merchantResult != null) {
                cir.setReturnValue(merchantResult);
            }
        }
    }

    @Unique
    private void pt$shearBanner(ItemStack itemStack, Player player, Mob target, InteractionHand hand) {
        ItemStack banner = target.getItemBySlot(EquipmentSlot.HEAD).copy();
        target.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);

        Level level = target.level();

        if (level instanceof ServerLevel serverLevel) {
            target.spawnAtLocation(serverLevel, banner, target.getEyeHeight());
        }

        target.gameEvent(GameEvent.SHEAR, player);
        target.setPersistenceRequired();
        if (!level.isClientSide()) {
            itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
        }
    }
}
