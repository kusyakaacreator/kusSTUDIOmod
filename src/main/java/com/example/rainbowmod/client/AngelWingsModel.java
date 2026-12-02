package com.example.rainbowmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.example.rainbowmod.RainbowMod;

/** Ангельские крылья: два веера из перьев за спиной, машут в воздухе. */
public class AngelWingsModel extends EntityModel<AbstractClientPlayer> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(RainbowMod.MODID, "angel_wings"), "main");
    private static final float[] LENGTHS = {20f, 19f, 17f, 14f, 11f};
    private static final float[] ANGLES = {-1.15f, -0.8f, -0.45f, -0.1f, 0.25f};

    private final ModelPart root;
    private final ModelPart left;
    private final ModelPart right;

    public AngelWingsModel(ModelPart root) {
        this.root = root;
        this.left = root.getChild("left_wing");
        this.right = root.getChild("right_wing");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition l = rootDef.addOrReplaceChild("left_wing", CubeListBuilder.create(),
                PartPose.offset(1.5f, 2.0f, 2.2f));
        PartDefinition r = rootDef.addOrReplaceChild("right_wing", CubeListBuilder.create(),
                PartPose.offset(-1.5f, 2.0f, 2.2f));
        for (int i = 0; i < LENGTHS.length; i++) {
            float len = LENGTHS[i];
            l.addOrReplaceChild("f" + i, CubeListBuilder.create().texOffs(0, i * 5)
                    .addBox(0f, -1.6f, 0f, len, 3.2f, 1f), PartPose.rotation(0f, 0f, ANGLES[i]));
            r.addOrReplaceChild("f" + i, CubeListBuilder.create().texOffs(0, i * 5)
                    .addBox(-len, -1.6f, 0f, len, 3.2f, 1f), PartPose.rotation(0f, 0f, -ANGLES[i]));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        boolean airborne = !player.onGround() && !player.isInWater() && !player.isPassenger();
        float zRot;
        float yRot;
        if (player.isFallFlying()) {
            zRot = -0.05f;
            yRot = -0.2f;
        } else if (airborne) {
            zRot = -0.05f + Mth.sin(ageInTicks * 0.4f) * 0.55f;
            yRot = -0.45f + Mth.sin(ageInTicks * 0.4f + 0.8f) * 0.12f;
        } else {
            zRot = 0.5f + Mth.sin(ageInTicks * 0.08f) * 0.03f;
            yRot = -0.5f;
        }
        left.zRot = zRot;
        left.yRot = yRot;
        right.zRot = -zRot;
        right.yRot = -yRot;
        root.xRot = player.isCrouching() ? 0.5f : 0f;
        root.y = player.isCrouching() ? 3.0f : 0f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
                               float r, float g, float b, float a) {
        root.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
