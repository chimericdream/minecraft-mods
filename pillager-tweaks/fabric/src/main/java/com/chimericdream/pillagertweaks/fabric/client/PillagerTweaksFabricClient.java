package com.chimericdream.pillagertweaks.fabric.client;

import com.chimericdream.pillagertweaks.client.PillagerTweaksClient;
import net.fabricmc.api.ClientModInitializer;

public final class PillagerTweaksFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PillagerTweaksClient.registerModelLayers();
    }
}
