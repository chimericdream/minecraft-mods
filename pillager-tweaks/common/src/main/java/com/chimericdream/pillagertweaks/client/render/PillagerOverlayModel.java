package com.chimericdream.pillagertweaks.client.render;

import com.chimericdream.pillagertweaks.ModInfo;
import com.chimericdream.pillagertweaks.merchant.PillagerProfession;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;

/**
 * The outer layer of a pillager merchant. It draws a hat, sleeves, trousers, and a jacket on top of the normal
 * pillager model, and it can add extra parts (a quiver, for example) for one profession.
 *
 * <p>This model extends {@link IllagerModel} and uses the same part names. {@code IllagerModel#setupAnim} then moves
 * the parts in the same way as it moves the parts of the normal pillager. The parts here hold only the outer
 * boxes. The skin of the pillager itself does not change.
 *
 * <p>Each profession has its own model layer and its own texture ({@link PillagerProfession#overlayTexture()}).
 * The texture is 64 by 64 pixels. Its layout is below, and {@code design/pillager-overlay-template.png} shows it.
 * <pre>
 *   x:   0        32       60  64
 *   y:0  +--------+--------+
 *        | hat    | jacket |
 *     18 +----+----+----+----+
 *        |R   |L   |R   |L   |   sleeves, then trousers
 *        |arm |arm |leg |leg |
 *     34 +----+----+----+----+
 *        | free space for extra parts (64 x 30)
 *     64 +-------------------+
 * </pre>
 * Quarrelwright quiver: the tube is at (0, 34) and the arrows are at (16, 34).
 */
public class PillagerOverlayModel extends IllagerModel<IllagerRenderState> {
    public static final int TEXTURE_SIZE = 64;

    // Vanilla bakes the pillager model at this scale (see LayerDefinitions). The overlay must use the same scale, or
    // it is too large and too high.
    private static final MeshTransformer PILLAGER_SCALE = MeshTransformer.scaling(0.9375F);

    // Inflate values, in model pixels. They set the space between the skin and the overlay. A large value shows a
    // gap at the edges of the paint. The long coat of the base model covers the body with an inflate of 0.5, so the
    // jacket must be larger than that to show.
    private static final CubeDeformation HAT_GROW = new CubeDeformation(0.3F);
    private static final CubeDeformation LIMB_GROW = new CubeDeformation(0.1F);
    private static final CubeDeformation JACKET_GROW = new CubeDeformation(0.6F);

    public PillagerOverlayModel(ModelPart root) {
        super(root);

        // IllagerModel hides the hat, because the normal pillager has no hat. The overlay uses it.
        this.getHat().visible = true;
    }

    /**
     * @return the model layer of the overlay of this profession
     */
    public static ModelLayerLocation layer(PillagerProfession profession) {
        return new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "pillager_overlay/" + profession.id()),
            "main"
        );
    }

    public static LayerDefinition createBodyLayer(PillagerProfession profession) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // The head has no box of its own. Only the hat is here.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild(
            "hat",
            CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, HAT_GROW),
            PartPose.ZERO
        );

        // The jacket and the extra parts. Extra parts go into this part, so they stay on the body.
        PartDefinition body = root.addOrReplaceChild(
            "body",
            CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F, JACKET_GROW),
            PartPose.ZERO
        );
        addExtraParts(body, profession);

        // IllagerModel needs this part for the pose with crossed arms. A pillager does not use that pose.
        root.addOrReplaceChild("arms", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, -0.75F, 0.0F, 0.0F));

        root.addOrReplaceChild(
            "right_leg",
            CubeListBuilder.create().texOffs(32, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, LIMB_GROW),
            PartPose.offset(-2.0F, 12.0F, 0.0F)
        );
        root.addOrReplaceChild(
            "left_leg",
            CubeListBuilder.create().texOffs(48, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, LIMB_GROW),
            PartPose.offset(2.0F, 12.0F, 0.0F)
        );
        root.addOrReplaceChild(
            "right_arm",
            CubeListBuilder.create().texOffs(0, 18).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, LIMB_GROW),
            PartPose.offset(-5.0F, 2.0F, 0.0F)
        );
        root.addOrReplaceChild(
            "left_arm",
            CubeListBuilder.create().texOffs(16, 18).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, LIMB_GROW),
            PartPose.offset(5.0F, 2.0F, 0.0F)
        );

        return LayerDefinition.create(mesh, TEXTURE_SIZE, TEXTURE_SIZE).apply(PILLAGER_SCALE);
    }

    /**
     * Adds the parts that only one profession has. To add a part for another profession, add a case here, make a
     * method like {@link #addQuiver}, and paint the part in the free space of the overlay texture of that profession.
     * The part belongs to the body, so its position is relative to the body (x to the left, y down, z to the back).
     */
    private static void addExtraParts(PartDefinition body, PillagerProfession profession) {
        switch (profession) {
            case QUARRELWRIGHT -> addQuiver(body);
            case VENOMMONGER, FENCE -> {
                // No extra parts yet.
            }
        }
    }

    /**
     * A quiver on the back, a little to the right, with two arrows that stand out of the top.
     */
    private static void addQuiver(PartDefinition body) {
        PartDefinition quiver = body.addOrReplaceChild(
            "quiver",
            CubeListBuilder.create().texOffs(0, 34).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 10.0F, 3.0F),
            PartPose.offsetAndRotation(-1.0F, 2.0F, 3.5F, 0.0F, 0.0F, -0.35F)
        );

        quiver.addOrReplaceChild(
            "arrows",
            CubeListBuilder.create().texOffs(16, 34).addBox(-1.5F, -6.0F, 1.0F, 3.0F, 6.0F, 1.0F),
            PartPose.ZERO
        );
    }
}
