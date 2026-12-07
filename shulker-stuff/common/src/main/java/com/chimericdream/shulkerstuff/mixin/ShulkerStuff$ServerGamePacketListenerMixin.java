package com.chimericdream.shulkerstuff.mixin;

import com.chimericdream.shulkerstuff.enchantment.RefillTracker;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The server cannot tell that a player has their own inventory screen open, so Refill must be told
 * when a screen action (and not item use) empties a hand.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public class ShulkerStuff$ServerGamePacketListenerMixin {
    @Shadow
    public ServerPlayer player;

    @WrapOperation(
        method = "handleContainerClick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;clicked(IILnet/minecraft/world/inventory/ContainerInput;Lnet/minecraft/world/entity/player/Player;)V")
    )
    private void ss$clickWithoutRefill(AbstractContainerMenu menu, int slotIndex, int buttonNum, ContainerInput input, Player clicker, Operation<Void> original) {
        // The drop key on a hovered slot still counts as dropping the item.
        if (input == ContainerInput.THROW) {
            original.call(menu, slotIndex, buttonNum, input, clicker);
            return;
        }

        ((RefillTracker) this.player).ss$changeWithoutRefill(() -> original.call(menu, slotIndex, buttonNum, input, clicker));
    }

    @WrapOperation(
        method = "handlePlaceRecipe",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/RecipeBookMenu;handlePlacement(ZZLnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Inventory;)Lnet/minecraft/world/inventory/RecipeBookMenu$PostPlaceAction;")
    )
    private RecipeBookMenu.PostPlaceAction ss$placeRecipeWithoutRefill(RecipeBookMenu menu, boolean useMaxItems, boolean allowDroppingItemsToClear, RecipeHolder<?> recipe, ServerLevel level, Inventory inventory, Operation<RecipeBookMenu.PostPlaceAction> original) {
        RecipeBookMenu.PostPlaceAction[] result = new RecipeBookMenu.PostPlaceAction[1];
        ((RefillTracker) this.player).ss$changeWithoutRefill(() -> result[0] = original.call(menu, useMaxItems, allowDroppingItemsToClear, recipe, level, inventory));

        return result[0];
    }
}
