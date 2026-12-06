package com.chimericdream.pillagertweaks.client;

import com.chimericdream.pillagertweaks.client.render.PillagerOverlayModel;
import com.chimericdream.pillagertweaks.merchant.PillagerProfession;
import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;

public final class PillagerTweaksClient {
    private PillagerTweaksClient() {
    }

    // NeoForge must call this while the mod is under construction (see PillagerTweaksNeoForge). A lifecycle event is
    // too late, because Architectury listens to it before this mod does.
    public static void registerModelLayers() {
        for (PillagerProfession profession : PillagerProfession.values()) {
            EntityModelLayerRegistry.register(
                PillagerOverlayModel.layer(profession),
                () -> PillagerOverlayModel.createBodyLayer(profession)
            );
        }
    }
}
