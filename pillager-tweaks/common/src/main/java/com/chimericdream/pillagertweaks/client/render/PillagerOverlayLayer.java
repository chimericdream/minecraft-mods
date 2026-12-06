package com.chimericdream.pillagertweaks.client.render;

import com.chimericdream.pillagertweaks.merchant.PillagerProfession;
import com.chimericdream.pillagertweaks.merchant.PillagerRenderStateAccess;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;

import java.util.EnumMap;
import java.util.Map;

/**
 * Draws the outer layer of a pillager merchant over its skin. A pillager without a profession gets no outer layer.
 */
public class PillagerOverlayLayer extends RenderLayer<IllagerRenderState, IllagerModel<IllagerRenderState>> {
    // The layer of the villager profession uses the draw orders 1 to 3. This layer draws after the skin, so it
    // uses the next number.
    private static final int ORDER = 1;

    private final Map<PillagerProfession, PillagerOverlayModel> models = new EnumMap<>(PillagerProfession.class);

    public PillagerOverlayLayer(
        RenderLayerParent<IllagerRenderState, IllagerModel<IllagerRenderState>> renderer,
        EntityRendererProvider.Context context
    ) {
        super(renderer);

        for (PillagerProfession profession : PillagerProfession.values()) {
            this.models.put(profession, new PillagerOverlayModel(context.bakeLayer(PillagerOverlayModel.layer(profession))));
        }
    }

    @Override
    public void submit(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        IllagerRenderState state,
        float yRot,
        float xRot
    ) {
        if (state.isInvisible) {
            return;
        }

        PillagerProfession profession = ((PillagerRenderStateAccess) state).pillagertweaks$getProfession();
        if (profession == null) {
            return;
        }

        renderColoredCutoutModel(
            this.models.get(profession),
            profession.overlayTexture(),
            poseStack,
            submitNodeCollector,
            lightCoords,
            state,
            -1,
            ORDER
        );
    }
}
