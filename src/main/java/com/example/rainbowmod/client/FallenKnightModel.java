package com.example.rainbowmod.client;

import com.example.rainbowmod.FallenKnight;
import com.example.rainbowmod.RainbowMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Павший рыцарь: ходит как зомби, при смерти уходит под землю (или показывает «палец вверх»). */
public class FallenKnightModel extends ZombieModel<FallenKnight> {
    public FallenKnightModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(FallenKnight entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        if (entity.deathTime > 0 && entity.getDeathVariant() == 1) {
            rightArm.xRot = -Mth.HALF_PI - 0.3f;
            rightArm.yRot = 0.0f;
            rightArm.zRot = 0.0f;
            leftArm.xRot = 0.0f;
            leftArm.zRot = -0.1f;
        }
    }

    public static class Renderer extends HumanoidMobRenderer<FallenKnight, FallenKnightModel> {
        private static final ResourceLocation TEXTURE =
                new ResourceLocation(RainbowMod.MODID, "textures/entity/fallen_knight.png");

        public Renderer(EntityRendererProvider.Context context) {
            super(context, new FallenKnightModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
        }

        @Override
        protected void setupRotations(FallenKnight entity, PoseStack pose, float bob, float yBodyRot, float partialTick) {
            if (entity.deathTime > 0) {
                pose.mulPose(Axis.YP.rotationDegrees(180.0f - yBodyRot));
                float sink = Math.min(1.0f, (entity.deathTime + partialTick) / 20.0f);
                pose.translate(0.0f, -sink * 2.0f, 0.0f);
            } else {
                super.setupRotations(entity, pose, bob, yBodyRot, partialTick);
            }
        }

        @Override
        public ResourceLocation getTextureLocation(FallenKnight entity) {
            return TEXTURE;
        }
    }
}
