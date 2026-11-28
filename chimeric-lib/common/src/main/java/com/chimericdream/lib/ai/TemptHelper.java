package com.chimericdream.lib.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Helpers for mobs that follow a player who holds a certain item.
 *
 * <p>Vanilla's {@code TemptGoal} needs the {@code TEMPT_RANGE} attribute, which only animals have. These helpers work
 * for any {@link Mob}. Use {@link TemptByItemsGoal} for mobs that use goals. A mob that uses a brain, such as a
 * villager, can call {@link #findTemptingPlayer} from its own behavior.
 */
public final class TemptHelper {
    private TemptHelper() {
    }

    /**
     * @return {@code true} when {@code holder} has a matching item in the main hand or the off hand
     */
    public static boolean isHolding(LivingEntity holder, Predicate<ItemStack> items) {
        return items.test(holder.getMainHandItem()) || items.test(holder.getOffhandItem());
    }

    /**
     * @return {@code true} when {@code holder} has an item from {@code tag} in the main hand or the off hand
     */
    public static boolean isHolding(LivingEntity holder, TagKey<Item> tag) {
        return isHolding(holder, stack -> stack.is(tag));
    }

    /**
     * Finds the nearest player who holds a matching item and is within {@code range} blocks of the mob. The player
     * does not need a line of sight to the mob. Spectators and dead players do not count.
     *
     * <p>Call this on the server only. On the client it always returns {@code null}.
     */
    @Nullable
    public static Player findTemptingPlayer(Mob mob, double range, Predicate<ItemStack> items) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return null;
        }

        TargetingConditions conditions = TargetingConditions.forNonCombat()
            .ignoreLineOfSight()
            .range(range)
            .selector((target, targetLevel) -> isHolding(target, items));

        return level.getNearestPlayer(conditions, mob);
    }
}
