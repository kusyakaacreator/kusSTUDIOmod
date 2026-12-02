package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import com.example.rainbowmod.network.ClearSnowCoverPacket;
import com.example.rainbowmod.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class SnowCoverClient {
    private static int ticks;
    private static boolean visible;

    public static void setTicks(int value) {
        ticks = Math.max(0, value);
        visible = value > 0;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ticks > 0) ticks--;
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!visible || minecraft.options.hideGui) return;
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        var graphics = event.getGuiGraphics();
        graphics.fill(0, 0, width, height, 0xC8EAF4FC);
        for (int i = 0; i < 38; i++) {
            int x = Math.floorMod(i * 83 + i * i * 7, Math.max(width, 1));
            int y = Math.floorMod(i * 47 + i * i * 11, Math.max(height, 1));
            graphics.drawString(minecraft.font, "*", x, y, 0xFFFFFFFF, false);
        }
        if (ticks == 0) {
            int left = width / 2 - 86;
            int top = height / 2 + 42;
            graphics.fill(left, top, left + 172, top + 24, 0xFF3B718B);
            graphics.drawCenteredString(minecraft.font,
                    Component.translatable("gui.rainbowmod.snow_clear"), width / 2, top + 8, 0xFFFFFFFF);
        } else {
            graphics.drawCenteredString(minecraft.font,
                    Component.translatable("gui.rainbowmod.snow_wait", (ticks + 19) / 20),
                    width / 2, height / 2 + 52, 0xFF294757);
        }
    }

    @SubscribeEvent
    public static void onMouse(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || event.getAction() != GLFW.GLFW_PRESS || ticks > 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) return;
        double scaleX = (double) minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
        double scaleY = (double) minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
        int x = (int) (minecraft.mouseHandler.xpos() * scaleX);
        int y = (int) (minecraft.mouseHandler.ypos() * scaleY);
        int centerX = minecraft.getWindow().getGuiScaledWidth() / 2;
        int centerY = minecraft.getWindow().getGuiScaledHeight() / 2 + 42;
        if (x >= centerX - 86 && x <= centerX + 86 && y >= centerY && y <= centerY + 24) {
            event.setCanceled(true);
            ModNetwork.CHANNEL.sendToServer(new ClearSnowCoverPacket());
        }
    }
}
