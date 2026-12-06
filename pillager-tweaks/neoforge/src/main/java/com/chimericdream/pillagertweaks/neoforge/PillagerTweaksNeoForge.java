package com.chimericdream.pillagertweaks.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

import com.chimericdream.pillagertweaks.PillagerTweaksMod;
import com.chimericdream.pillagertweaks.ModInfo;
import com.chimericdream.pillagertweaks.client.PillagerTweaksClient;

@Mod(ModInfo.MOD_ID)
public final class PillagerTweaksNeoForge {
    public PillagerTweaksNeoForge() {
        PillagerTweaksMod.init();

        // Must run before the constructor ends. Architectury listens to the layer event before this mod does,
        // so a lifecycle event here is too late.
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            PillagerTweaksClient.registerModelLayers();
        }
    }
}
