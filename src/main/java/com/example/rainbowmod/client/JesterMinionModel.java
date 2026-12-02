package com.example.rainbowmod.client;

import com.example.rainbowmod.JesterMinion;
import com.example.rainbowmod.RainbowMod;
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
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Маленькие антропоморфные приспешники Джестера: свинка, жаба, ящерица (одна модель, три текстуры). */
public class JesterMinionModel extends EntityModel<JesterMinion> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(RainbowMod.MODID, "jester_minion"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart snout;
    private final ModelPart earL;
    private final ModelPart earR;
    private final ModelPart eyeL;
    private final ModelPart eyeR;
    private final ModelPart tail;

    public JesterMinionModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.snout = head.getChild("snout");
        this.earL = head.getChild("ear_l");
        this.earR = head.getChild("ear_r");
        this.eyeL = head.getChild("eye_l");
        this.eyeR = head.getChild("eye_r");
        this.tail = root.getChild("body").getChild("tail");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offset(0.0f, 15.0f, 0.0f));
        // Шутовской колпак
        head.addOrReplaceChild("hat_band",
                CubeListBuilder.create().texOffs(0, 40).addBox(-4.5f, -9.0f, -4.5f, 9.0f, 2.0f, 9.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("hat_peak",
                CubeListBuilder.create().texOffs(40, 54).addBox(-1.0f, -12.0f, -1.0f, 2.0f, 3.0f, 2.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("horn_l",
                CubeListBuilder.create().texOffs(40, 48).addBox(4.0f, -11.0f, -1.0f, 4.0f, 2.0f, 2.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("horn_r",
                CubeListBuilder.create().texOffs(40, 54).addBox(-8.0f, -11.0f, -1.0f, 4.0f, 2.0f, 2.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("bell_l",
                CubeListBuilder.create().texOffs(40, 40).addBox(7.5f, -10.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("bell_r",
                CubeListBuilder.create().texOffs(40, 40).addBox(-9.5f, -10.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("bell_top",
                CubeListBuilder.create().texOffs(40, 40).addBox(-1.0f, -14.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.ZERO);

        head.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(40, 59).addBox(-2.0f, -3.0f, -6.0f, 4.0f, 2.0f, 2.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("ear_l",
                CubeListBuilder.create().texOffs(40, 59).addBox(4.0f, -7.0f, -1.0f, 1.0f, 3.0f, 2.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("ear_r",
                CubeListBuilder.create().texOffs(40, 59).addBox(-5.0f, -7.0f, -1.0f, 1.0f, 3.0f, 2.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("eye_l",
                CubeListBuilder.create().texOffs(40, 40).addBox(1.0f, -9.5f, -5.0f, 3.0f, 3.0f, 3.0f),
                PartPose.ZERO);
        head.addOrReplaceChild("eye_r",
                CubeListBuilder.create().texOffs(40, 40).addBox(-4.0f, -9.5f, -5.0f, 3.0f, 3.0f, 3.0f),
                PartPose.ZERO);

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 16).addBox(-3.0f, 0.0f, -2.0f, 6.0f, 4.0f, 4.0f),
                PartPose.offset(0.0f, 15.0f, 0.0f));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(40, 59).addBox(-1.0f, 2.0f, 2.0f, 2.0f, 1.0f, 4.0f),
                PartPose.ZERO);
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(24, 16).addBox(-2.0f, -0.5f, -1.0f, 2.0f, 5.0f, 2.0f),
                PartPose.offset(-3.0f, 15.5f, 0.0f));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(40, 16).addBox(0.0f, -0.5f, -1.0f, 2.0f, 5.0f, 2.0f),
                PartPose.offset(3.0f, 15.5f, 0.0f));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 28).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 5.0f, 2.0f),
                PartPose.offset(-1.5f, 19.0f, 0.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(16, 28).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 5.0f, 2.0f),
                PartPose.offset(1.5f, 19.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(JesterMinion entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        int variant = entity.getVariant();
        snout.visible = variant != 1;
        earL.visible = variant == 0;
        earR.visible = variant == 0;
        eyeL.visible = variant == 1;
        eyeR.visible = variant == 1;
        tail.visible = variant == 2;

        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        float swing = limbSwing * 0.9f;
        rightLeg.xRot = Mth.cos(swing) * 1.3f * limbSwingAmount;
        leftLeg.xRot = Mth.cos(swing + Mth.PI) * 1.3f * limbSwingAmount;
        rightArm.xRot = Mth.cos(swing + Mth.PI) * 1.1f * limbSwingAmount;
        leftArm.xRot = Mth.cos(swing) * 1.1f * limbSwingAmount;
        rightArm.zRot = 0.08f + Mth.cos(ageInTicks * 0.1f) * 0.03f;
        leftArm.zRot = -0.08f - Mth.cos(ageInTicks * 0.1f) * 0.03f;
        if (entity.isAggressive()) {
            rightArm.xRot = -1.6f + Mth.sin(ageInTicks * 0.6f) * 0.3f;
            leftArm.xRot = -1.6f - Mth.sin(ageInTicks * 0.6f) * 0.3f;
        }
        tail.yRot = Mth.sin(ageInTicks * 0.2f + limbSwing) * 0.4f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
                               float r, float g, float b, float a) {
        root.render(pose, buffer, light, overlay, r, g, b, a);
    }

    public static class Renderer extends MobRenderer<JesterMinion, JesterMinionModel> {
        private static final ResourceLocation[] TEXTURES = {
                new ResourceLocation(RainbowMod.MODID, "textures/entity/jester_minion_pig.png"),
                new ResourceLocation(RainbowMod.MODID, "textures/entity/jester_minion_frog.png"),
                new ResourceLocation(RainbowMod.MODID, "textures/entity/jester_minion_lizard.png")};

        public Renderer(EntityRendererProvider.Context context) {
            super(context, new JesterMinionModel(context.bakeLayer(LAYER)), 0.3f);
        }

        @Override
        protected void scale(JesterMinion entity, PoseStack pose, float partialTick) {
            pose.scale(0.88f, 0.88f, 0.88f);
        }

        @Override
        public ResourceLocation getTextureLocation(JesterMinion entity) {
            return TEXTURES[Mth.clamp(entity.getVariant(), 0, 2)];
        }

        @Override
        public void render(JesterMinion entity, float yaw, float partialTick, PoseStack pose,
                           MultiBufferSource buffer, int light) {
            super.render(entity, yaw, partialTick, pose, buffer, light);
        }
    }
}
