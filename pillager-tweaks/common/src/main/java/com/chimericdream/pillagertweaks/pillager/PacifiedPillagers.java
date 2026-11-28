package com.chimericdream.pillagertweaks.pillager;

import com.chimericdream.pillagertweaks.config.PillagerTweaksConfig;
import com.chimericdream.pillagertweaks.tag.ModTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Decides when a pillager counts as pacified, and what tempts a pacified pillager.
 *
 * <p>A pillager attacks only with a crossbow. Vanilla's own attack goal stops when the pillager holds no crossbow, so
 * this check uses the same test. The result is not stored: a pillager that picks up a new crossbow is armed again at
 * once.
 */
public final class PacifiedPillagers {
    private PacifiedPillagers() {
    }

    /**
     * @return {@code true} when the setting is on and the entity is a pillager that holds no crossbow
     */
    public static boolean isPacified(Entity entity) {
        return entity instanceof Pillager pillager
            && PillagerTweaksConfig.CONFIG.instance().enablePacifiedPillagers
            && !pillager.isHolding(Items.CROSSBOW);
    }

    /**
     * @return {@code true} when the mob is a pacified pillager and the temptation setting is on
     */
    public static boolean canBeTempted(Mob mob) {
        return PillagerTweaksConfig.CONFIG.instance().enablePillagerTemptation && isPacified(mob);
    }

    /**
     * @return {@code true} when the item is in the {@code pillagertweaks:pillager_temptation_items} tag, or when it is
     * an ominous banner
     */
    public static boolean isTemptingItem(Mob mob, ItemStack stack) {
        if (stack.is(ModTags.TEMPTATION_ITEMS)) {
            return true;
        }

        // The cheap check comes first. Building the ominous banner for comparison is more work.
        return stack.is(Items.BANNER.white())
            && ItemStack.isSameItemSameComponents(
                stack,
                Raid.getOminousBannerInstance(mob.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN))
            );
    }
}
