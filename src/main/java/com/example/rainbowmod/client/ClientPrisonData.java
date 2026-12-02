package com.example.rainbowmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.example.rainbowmod.RainbowMod;

public final class ClientPrisonData {
    private static int jailTicks;

    private ClientPrisonData() {}

    public static void setLockState(boolean open, int phase, int attempts, int remainingJailTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        if (open) {
            if (minecraft.screen instanceof LockpickScreen screen) screen.update(phase, attempts);
            else minecraft.setScreen(new LockpickScreen(phase, attempts));
            jailTicks = 0;
            return;
        }
        if (minecraft.screen instanceof LockpickScreen) minecraft.setScreen(null);
        jailTicks = Math.max(0, remainingJailTicks);
    }

    @Mod.EventBusSubscriber(modid = RainbowMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class Events {
        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END && jailTicks > 0) jailTicks--;
        }

        @SubscribeEvent
        public static void onRender(RenderGuiEvent.Post event) {
            if (jailTicks <= 0) return;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.options.hideGui) return;
            int center = minecraft.getWindow().getGuiScaledWidth() / 2;
            int top = minecraft.getWindow().getGuiScaledHeight() / 2 - 24;
            int seconds = (jailTicks + 19) / 20;
            event.getGuiGraphics().fill(center - 138, top, center + 138, top + 30, 0xCC101820);
            event.getGuiGraphics().drawCenteredString(minecraft.font,
                    Component.translatable("gui.rainbowmod.cage.timer", seconds), center, top + 10, 0xFFFFE6A6);
        }
    }
}
