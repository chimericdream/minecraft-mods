package com.chimericdream.pillagertweaks.pillager;

import com.chimericdream.pillagertweaks.config.PillagerTweaksConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.item.Items;

/**
 * Decides when a pillager counts as pacified.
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
}
