package com.example.rainbowmod.client;

import net.minecraft.client.gui.GuiGraphics;

/** Обои телефона, нарисованные кодом: 0 — кукурузное поле, 1 — ночь, 2 — закат, 3 — океан, 4 — мята. */
public final class PhoneThemes {
    private PhoneThemes() {}

    public static void draw(GuiGraphics g, int theme, int x, int y, int w, int h) {
        switch (theme) {
            case 0 -> cornfield(g, x, y, w, h);
            case 1 -> night(g, x, y, w, h);
            case 2 -> {
                g.fillGradient(x, y, x + w, y + h, 0xFFFF7A3D, 0xFF5B2A86);
                g.fill(x + w / 2 - 12, y + h / 2, x + w / 2 + 12, y + h / 2 + 24, 0xFFFFD27A);
                g.fill(x, y + h * 2 / 3, x + w, y + h, 0xFF2A1240);
            }
            case 3 -> {
                g.fillGradient(x, y, x + w, y + h, 0xFF2AA5D8, 0xFF0A2E6B);
                for (int i = 0; i < 9; i++) {
                    int wy = y + 30 + i * (h / 10);
                    for (int k = 0; k < w; k += 10) g.fill(x + k + (i % 2) * 5, wy, x + k + 6 + (i % 2) * 5, wy + 2, 0x66FFFFFF);
                }
            }
            default -> {
                g.fillGradient(x, y, x + w, y + h, 0xFF9AF0C8, 0xFF2C8F7A);
                for (int i = 0; i < 14; i++) {
                    int cx = x + Math.floorMod(i * 37, Math.max(w - 12, 1));
                    int cy = y + 30 + Math.floorMod(i * 61, Math.max(h - 60, 1));
                    g.fill(cx, cy, cx + 10, cy + 10, 0x33FFFFFF);
                }
            }
        }
    }

    private static void night(GuiGraphics g, int x, int y, int w, int h) {
        g.fillGradient(x, y, x + w, y + h, 0xFF0A0F2E, 0xFF2A2060);
        for (int i = 0; i < 40; i++) {
            int sx = x + Math.floorMod(i * 53 + i * i, w);
            int sy = y + Math.floorMod(i * 29 + i * i * 3, h * 2 / 3);
            g.fill(sx, sy, sx + 1, sy + 1, i % 5 == 0 ? 0xFFFFFFFF : 0xAAFFFFFF);
        }
        g.fill(x + w - 34, y + 24, x + w - 18, y + 40, 0xFFF5F1D0);
        g.fill(x + w - 30, y + 24, x + w - 24, y + 40, 0xFF1A1E48);
    }

    private static void cornfield(GuiGraphics g, int x, int y, int w, int h) {
        int horizon = y + h * 38 / 100;
        g.fillGradient(x, y, x + w, horizon, 0xFF6EC1F0, 0xFFF9E7B0);
        g.fill(x + w * 3 / 4 - 8, y + 36, x + w * 3 / 4 + 8, y + 52, 0xFFFFF0A0);
        g.fill(x + w / 5, y + 28, x + w / 5 + 30, y + 34, 0xDDFFFFFF);
        g.fill(x + w / 5 + 8, y + 24, x + w / 5 + 24, y + 28, 0xDDFFFFFF);
        // далёкая полоса леса
        g.fill(x, horizon - 8, x + w, horizon, 0xFF3F6B34);
        // поле: ряды стеблей, чем ближе, тем крупнее
        g.fill(x, horizon, x + w, y + h, 0xFF8A6A2C);
        int rows = 9;
        for (int r = 0; r < rows; r++) {
            float t = (r + 1) / (float) rows;
            int ry = horizon + (int) ((y + h - horizon) * t * t);
            int stalkH = 6 + (int) (46 * t * t);
            int step = Math.max(4, (int) (4 + 14 * t));
            for (int sx = x + (r % 2) * (step / 2); sx < x + w; sx += step) {
                int sw = Math.max(2, step / 4);
                g.fill(sx, ry - stalkH, sx + sw, ry, 0xFF4F8A2C);
                g.fill(sx - sw, ry - stalkH * 2 / 3, sx, ry - stalkH * 2 / 3 + sw, 0xFF6BAA3A);
                g.fill(sx + sw, ry - stalkH / 2, sx + 2 * sw, ry - stalkH / 2 + sw, 0xFF6BAA3A);
                // початок
                g.fill(sx - 1, ry - stalkH * 3 / 4, sx + sw + 1, ry - stalkH * 3 / 4 + Math.max(3, stalkH / 4), 0xFFF2C230);
            }
        }
    }
}
