package com.chimericdream.pillagertweaks.merchant;

import org.jspecify.annotations.Nullable;

/**
 * The merchant data that a mixin adds to {@code Pillager}. A pillager is cast to this interface to read or change it.
 *
 * <p>The method names have the {@code pillagertweaks$} prefix so that they cannot clash with another mod.
 */
public interface PillagerMerchantAccess {
    /**
     * @return the profession of this pillager, or {@code null} when it has none. This works on the client too, because
     * the profession is synced entity data.
     */
    @Nullable
    PillagerProfession pillagertweaks$getProfession();

    void pillagertweaks$setProfession(@Nullable PillagerProfession profession);

    /**
     * @return the day number (in overworld clock time) of the last restock
     */
    long pillagertweaks$getLastRestockDay();

    void pillagertweaks$setLastRestockDay(long day);
}
