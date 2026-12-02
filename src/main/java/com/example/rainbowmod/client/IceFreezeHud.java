package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class IceFreezeHud {
    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui
                || !minecraft.player.hasEffect(RainbowMod.ICE_FREEZE.get())) return;
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        var graphics = event.getGuiGraphics();
        graphics.fill(0, 0, width, height, 0x223AA8D5);
        graphics.fill(0, 0, width, 6, 0xBBACEEFF);
        graphics.fill(0, height - 6, width, height, 0xBBACEEFF);
        graphics.fill(0, 0, 6, height, 0xBBACEEFF);
        graphics.fill(width - 6, 0, width, height, 0xBBACEEFF);
        for (int i = 0; i < 7; i++) {
            int x = 14 + i * Math.max(1, (width - 28) / 7);
            graphics.fill(x, 6, x + 2, 36, 0x7787DAF5);
            graphics.fill(x, height - 36, x + 2, height - 6, 0x7787DAF5);
        }
        graphics.drawCenteredString(minecraft.font, Component.translatable("message.rainbowmod.ice_frozen"),
                width / 2, 16, 0xFFFFFFFF);
    }
}
