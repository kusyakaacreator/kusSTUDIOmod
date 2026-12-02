package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class IceEntityRender {
    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        if (!event.getEntity().hasEffect(RainbowMod.ICE_FREEZE.get())) return;
        var pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-event.getEntity().getBbWidth() * 0.5, 0, -event.getEntity().getBbWidth() * 0.5);
        pose.scale(event.getEntity().getBbWidth(), event.getEntity().getBbHeight(), event.getEntity().getBbWidth());
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                Blocks.ICE.defaultBlockState(), pose, event.getMultiBufferSource(),
                event.getPackedLight(), OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
