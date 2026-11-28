package com.chimericdream.lib.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

/**
 * A goal that makes a mob walk toward the nearest player who holds a matching item.
 *
 * <p>This goal is like vanilla's {@code TemptGoal}, with three differences:
 * <ul>
 *   <li>It works for any {@link Mob}. It does not need the {@code TEMPT_RANGE} attribute.</li>
 *   <li>The range is a constructor argument.</li>
 *   <li>It has an {@code active} switch. The goal does nothing while the switch is off. A mod can use the switch for
 *       a config option or for a mob state, such as "the mob holds no weapon".</li>
 * </ul>
 *
 * <p>The mob does not get scared when the player moves. Add the goal in a mixin on the mob's {@code registerGoals}.
 */
public class TemptByItemsGoal extends Goal {
    private final Mob mob;
    private final double speedModifier;
    private final double range;
    private final double stopDistanceSqr;
    private final BooleanSupplier active;
    private final Predicate<ItemStack> items;

    @Nullable
    private Player player;

    /**
     * @param mob           the mob that follows the player
     * @param speedModifier the walk speed, as a multiplier of the mob's movement speed
     * @param range         how far away the mob notices a player, in blocks
     * @param stopDistance  how close the mob gets to the player before it stops, in blocks
     * @param active        a switch that is checked each time the goal could start or continue
     * @param items         which held items tempt the mob
     */
    public TemptByItemsGoal(
        Mob mob,
        double speedModifier,
        double range,
        double stopDistance,
        BooleanSupplier active,
        Predicate<ItemStack> items
    ) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.range = range;
        this.stopDistanceSqr = stopDistance * stopDistance;
        this.active = active;
        this.items = items;

        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.active.getAsBoolean()) {
            return false;
        }

        this.player = TemptHelper.findTemptingPlayer(this.mob, this.range, this.items);

        return this.player != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void stop() {
        this.player = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.player == null) {
            return;
        }

        this.mob.getLookControl().setLookAt(this.player, this.mob.getMaxHeadYRot() + 20, this.mob.getMaxHeadXRot());

        if (this.mob.distanceToSqr(this.player) < this.stopDistanceSqr) {
            this.mob.getNavigation().stop();
        } else {
            this.mob.getNavigation().moveTo(this.player, this.speedModifier);
        }
    }
}
