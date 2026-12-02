package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class WebBindHud {
    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;
        MobEffectInstance effect = minecraft.player.getEffect(RainbowMod.WEB_BIND.get());
        if (effect == null) return;

        var graphics = event.getGuiGraphics();
        int centerX = minecraft.getWindow().getGuiScaledWidth() / 2;
        int top = minecraft.getWindow().getGuiScaledHeight() / 2 - 48;
        graphics.fill(centerX - 94, top, centerX + 94, top + 38, 0xBB102020);
        graphics.drawCenteredString(minecraft.font, Component.literal("╳  ╱╲  ╳"), centerX, top + 4, 0xCFEFEF);
        int seconds = (effect.getDuration() + 19) / 20;
        graphics.drawCenteredString(minecraft.font,
                Component.translatable("message.rainbowmod.web_bound", seconds), centerX, top + 20, 0xFFFFFF);
    }
}
