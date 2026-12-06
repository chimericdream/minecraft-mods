package com.chimericdream.pillagertweaks.merchant;

import org.jspecify.annotations.Nullable;

/**
 * The profession that a client mixin adds to the illager render state. The renderer copies the profession of the
 * pillager into the state, and the texture code reads it from there.
 */
public interface PillagerRenderStateAccess {
    @Nullable
    PillagerProfession pillagertweaks$getProfession();

    void pillagertweaks$setProfession(@Nullable PillagerProfession profession);
}
