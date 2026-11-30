package com.chimericdream.pillagertweaks.fabric;

import net.fabricmc.api.ModInitializer;

import com.chimericdream.pillagertweaks.PillagerTweaksMod;

public final class PillagerTweaksFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PillagerTweaksMod.init();
    }
}
