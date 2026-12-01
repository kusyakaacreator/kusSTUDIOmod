package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Рисование иконок сердец (общее для HUD и экрана выбора). */
public final class HeartRender {
    public static final ResourceLocation WHITE_HEARTS =
            new ResourceLocation(RainbowMod.MODID, "textures/gui/hearts.png");

    /** Стандартная текстура интерфейса игры (там лежат ванильные сердца). */
    public static final ResourceLocation ICONS =
            new ResourceLocation("minecraft", "textures/gui/icons.png");

    private HeartRender() {}

    public static void container(GuiGraphics g, int x, int y) {
        RenderSystem.enableBlend();
        g.blit(ICONS, x, y, 16, 0, 9, 9);
    }

    /** Обычное красное сердце из стандартной текстуры игры. */
    public static void red(GuiGraphics g, int x, int y, boolean half) {
        RenderSystem.enableBlend();
        g.blit(ICONS, x, y, half ? 61 : 52, 0, 9, 9);
    }

    /** Золотое «поглощающее» сердце. */
    public static void absorption(GuiGraphics g, int x, int y, boolean half) {
        RenderSystem.enableBlend();
        g.blit(ICONS, x, y, half ? 169 : 160, 0, 9, 9);
    }

    /** Белое сердце, окрашенное в нужный цвет. */
    public static void tinted(GuiGraphics g, int x, int y, boolean half, int rgb) {
        float r = ((rgb >> 16) & 255) / 255f;
        float gr = ((rgb >> 8) & 255) / 255f;
        float b = (rgb & 255) / 255f;
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(r, gr, b, 1f);
        g.blit(WHITE_HEARTS, x, y, half ? 9f : 0f, 0f, 9, 9, 18, 9);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    /** Цвет радуги, меняющийся со временем. */
    public static int rainbow(float offset) {
        float t = (System.currentTimeMillis() % 4000L) / 4000f;
        return Mth.hsvToRgb((t + offset) % 1f, 0.85f, 1f);
    }
}
