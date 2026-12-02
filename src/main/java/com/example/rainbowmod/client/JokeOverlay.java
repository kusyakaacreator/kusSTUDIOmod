package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Большая смеющаяся улыбка: красные губы и крупные зубы на весь экран. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class JokeOverlay {
    private static int total;
    private static int ticks;

    public static void start(int duration) {
        total = duration;
        ticks = duration;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ticks <= 0) return;
        ticks--;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && ticks % 7 == 0) {
            mc.player.playSound(SoundEvents.WITCH_CELEBRATE, 1.0f, 0.7f + (ticks % 14 == 0 ? 0.25f : 0.0f));
        }
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        if (ticks <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = event.getGuiGraphics();
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        float age = total - ticks + event.getPartialTick();
        float fade = Math.min(1.0f, Math.min(age / 8.0f, ticks / 10.0f));
        int alpha = (int) (fade * 255);
        g.fill(0, 0, w, h, ((int) (fade * 190) << 24) | 0x080005);

        // Смех: рот трясётся и приоткрывается
        float shake = (float) Math.sin(age * 1.7f);
        int cx = w / 2 + (int) (shake * 3);
        int cy = h / 2 + (int) (Math.abs(shake) * 2);
        int half = Math.min(w, h * 2) / 3;
        int open = (int) (half * (0.38f + 0.1f * Math.abs(shake)));

        int lip = (alpha << 24) | 0xC0141E;
        int lipDark = (alpha << 24) | 0x7A0A12;
        int mouth = (alpha << 24) | 0x1A0305;
        int tooth = (alpha << 24) | 0xF4F1E6;

        // Дуга улыбки: полосы по горизонтали, нижняя граница — парабола
        int step = Math.max(2, half / 40);
        for (int x = -half; x <= half; x += step) {
            float t = x / (float) half;
            int curve = (int) (t * t * half * 0.28f);
            int top = cy - open / 2 + curve - (int) (half * 0.14f);
            int bottom = top + open - (int) (t * t * open * 0.55f);
            int lipH = Math.max(3, half / 11);
            g.fill(cx + x, top - lipH, cx + x + step, bottom + lipH, lip);
            g.fill(cx + x, top, cx + x + step, bottom, mouth);
            g.fill(cx + x, top - lipH, cx + x + step, top - lipH + 2, lipDark);
            // Зубы: верхний ряд
            int toothW = Math.max(6, half / 9);
            if (Math.floorMod(x / toothW, 1) == 0 && Math.abs(t) < 0.9f) {
                boolean gap = Math.floorMod((x + half) / toothW, 1) == 0 && Math.floorMod((x + half) % toothW, toothW) < 2;
                if (!gap) g.fill(cx + x, top, cx + x + step, Math.min(bottom, top + open / 2 - 2), tooth);
            }
        }
        // Щели между зубами
        int toothW = Math.max(6, half / 9);
        for (int x = -half + toothW; x < half - toothW; x += toothW) {
            float t = x / (float) half;
            int curve = (int) (t * t * half * 0.28f);
            int top = cy - open / 2 + curve - (int) (half * 0.14f);
            g.fill(cx + x, top, cx + x + 2, top + open / 2 - 2, lipDark);
        }
        g.drawCenteredString(mc.font, "HA HA HA!", w / 2, h / 2 + half / 2 + 20, 0xFFFFFF | (alpha << 24));
    }
}
