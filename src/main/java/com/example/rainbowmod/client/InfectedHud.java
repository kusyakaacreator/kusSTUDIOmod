package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** При заражении половина сердец окрашивается в зелёно-гнилой цвет. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class InfectedHud {
    private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/icons.png");

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer()
                || !player.hasEffect(RainbowMod.INFECTED.get())) return;
        GuiGraphics g = event.getGuiGraphics();
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        int hearts = (int) Math.ceil(player.getMaxHealth() / 2.0f);
        int rows = (int) Math.ceil(hearts / 10.0f);
        int rowStep = Math.max(10 - (rows - 2), 3);
        int shown = (int) Math.ceil(player.getHealth() / 2.0f);
        for (int i = hearts - 1; i >= hearts / 2; i--) {
            int x = w / 2 - 91 + (i % 10) * 8;
            int y = h - 39 - (i / 10) * rowStep;
            // Рамка пустого сердца + болезненно-зелёная заливка
            g.blit(ICONS, x, y, 16, 0, 9, 9);
            g.fill(x + 2, y + 2, x + 7, y + 6, i < shown ? 0xFF6E9B12 : 0x806E9B12);
        }
    }
}
