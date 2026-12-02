package com.chimericdream.pillagertweaks.merchant;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.Merchant;

import java.util.EnumSet;

/**
 * Makes a merchant pillager stand still and look at the player while the trade screen is open. Vanilla has
 * {@code TradeWithPlayerGoal} for this, but that goal takes a villager, not a pillager.
 */
public class PillagerTradeGoal extends Goal {
    private final Mob mob;
    private final Merchant merchant;

    public PillagerTradeGoal(Mob mob) {
        this.mob = mob;
        this.merchant = (Merchant) mob;
        this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.mob.isAlive() || this.mob.isInWater() || !this.mob.onGround() || this.mob.hurtMarked) {
            return false;
        }

        Player player = this.merchant.getTradingPlayer();

        return player != null && this.mob.distanceToSqr(player) <= 16.0;
    }

    @Override
    public void start() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.merchant.setTradingPlayer(null);
    }

    @Override
    public void tick() {
        Player player = this.merchant.getTradingPlayer();
        if (player != null) {
            this.mob.getLookControl().setLookAt(player, 30.0F, 30.0F);
        }
    }
}
