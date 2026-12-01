package com.example.rainbowmod.client;

import com.example.rainbowmod.HeartsData;
import com.example.rainbowmod.RainbowMod;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Анимация смерти для варианта «полсердца»: затемнение, появляется сердце,
 * трескается, и появляется надпись «Гейм овер».
 */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class DeathAnimation {
    private static final float TOTAL = 7.0f;
    private static long startMs = -1L;
    private static boolean crackPlayed = false;

    private static boolean applies() {
        return ClientHeartsData.active && ClientHeartsData.variant == HeartsData.HALF;
    }

    private static boolean running() {
        return startMs >= 0 && (System.currentTimeMillis() - startMs) / 1000f < TOTAL;
    }

    @SubscribeEvent
    public static void onOpen(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof DeathScreen) {
            if (applies() && startMs < 0) {
                startMs = System.currentTimeMillis();
                crackPlayed = false;
            }
        } else {
            startMs = -1L;
        }
    }

    @SubscribeEvent
    public static void onClick(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getScreen() instanceof DeathScreen && running()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post event) {
        if (startMs < 0 || !(event.getScreen() instanceof DeathScreen)) return;
        float t = (System.currentTimeMillis() - startMs) / 1000f;
        if (t >= TOTAL) return;

        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = event.getGuiGraphics();
        int w = event.getScreen().width;
        int h = event.getScreen().height;

        // затемнение
        float dark;
        if (t < 1.2f) dark = t / 1.2f;
        else if (t < 6.0f) dark = 1f;
        else dark = 1f - (t - 6.0f) / (TOTAL - 6.0f);
        g.fill(0, 0, w, h, (Mth.clamp((int) (dark * 255), 0, 255) << 24));

        float fade = dark; // всё остальное тоже растворяется в конце
        int cx = w / 2;
        int cy = h / 2 - 10;
        float s = 10f;
        int size = (int) (9 * s);
        int x0 = cx - size / 2;
        int y0 = cy - size / 2;

        // сердце появляется
        if (t >= 1.2f && t < 3.3f) {
            float k = Mth.clamp((t - 1.2f) / 0.8f, 0f, 1f);
            float pulse = 1f + 0.06f * (float) Math.sin(t * 8f);
            drawHeart(g, cx, cy, s * (0.6f + 0.4f * k) * pulse, k * fade);
        }
        // трескается
        if (t >= 3.3f) {
            if (!crackPlayed) {
                crackPlayed = true;
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GLASS_BREAK, 0.8f));
            }
            float k = Mth.clamp((t - 3.3f) / 1.4f, 0f, 1f);
            int off = (int) (k * 26);
            int drop = (int) (k * k * 30);
            float alpha = (1f - k * 0.7f) * fade;
            // левая половина
            g.enableScissor(x0 - off, y0 - 10, cx - off, y0 + size + 60);
            drawHeartAt(g, x0 - off, y0 + drop, s, alpha);
            g.disableScissor();
            // правая половина
            g.enableScissor(cx + off, y0 - 10, x0 + size + off + 4, y0 + size + 60);
            drawHeartAt(g, x0 + off, y0 + drop / 2, s, alpha);
            g.disableScissor();
            // трещина (зигзаг по центру)
            if (k < 0.5f) {
                int ca = (int) ((1f - k * 2f) * 255 * fade);
                int cc = (Mth.clamp(ca, 0, 255) << 24);
                int zx = cx;
                for (int y = y0; y < y0 + size; y += 6) {
                    zx = cx + (((y - y0) / 6) % 2 == 0 ? -3 : 3);
                    g.fill(zx, y, zx + 2, y + 7, cc);
                }
            }
        }
        // надпись
        if (t >= 4.4f) {
            float k = Mth.clamp((t - 4.4f) / 0.8f, 0f, 1f);
            Component text = Component.translatable("gui.rainbowmod.gameover")
                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
            float scale = 4f;
            int a = Mth.clamp((int) (k * fade * 255), 0, 255);
            g.pose().pushPose();
            g.pose().translate(cx, cy + size / 2 + 30, 0);
            g.pose().scale(scale, scale, 1f);
            g.drawCenteredString(mc.font, text, 0, 0, (a << 24) | 0xFF5555);
            g.pose().popPose();
        }
    }

    private static void drawHeart(GuiGraphics g, int cx, int cy, float s, float alpha) {
        int size = (int) (9 * s);
        drawHeartAt(g, cx - size / 2, cy - size / 2, s, alpha);
    }

    private static void drawHeartAt(GuiGraphics g, int x, int y, float s, float alpha) {
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, Mth.clamp(alpha, 0f, 1f));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(s, s, 1f);
        g.blit(HeartRender.ICONS, 0, 0, 52, 0, 9, 9);
        g.pose().popPose();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }
}
