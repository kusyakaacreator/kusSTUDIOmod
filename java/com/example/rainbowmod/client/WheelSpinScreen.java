package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Вращение колеса фортуны: победитель, корона над ним и конфетти на пару секунд. */
public class WheelSpinScreen extends Screen {
    private static final float SPIN_TIME = 4.5f;
    private static final float SHOW_TIME = 3.5f;
    private static final ResourceLocation CROWN =
            new ResourceLocation(RainbowMod.MODID, "textures/gui/crown.png");

    private static class Confetti {
        float x, y, vx, vy;
        int color;
    }

    private final WheelData.Entry entry;
    private final int winner;
    private final float finalAngle;
    private final long startMs = System.currentTimeMillis();
    private final List<Confetti> confetti = new ArrayList<>();
    private final Random rnd = new Random();
    private boolean confettiMade = false;
    private boolean soundPlayed = false;
    private long lastFrameMs = startMs;

    public WheelSpinScreen(String key) {
        super(Component.translatable("block.rainbowmod.fortune_wheel"));
        this.entry = WheelData.get(key);
        Random r = new Random();
        this.winner = r.nextInt(5);
        float jitter = (r.nextFloat() - 0.5f) * 50f;
        this.finalAngle = 360f * (5 + r.nextInt(3)) - 72f * winner + jitter;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        float t = (System.currentTimeMillis() - startMs) / 1000f;
        if (t > SPIN_TIME + 0.6f) {
            this.onClose();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    // ------------------------------------------------------------------ drawing helpers

    private static void fan(GuiGraphics g, float cx, float cy, float r, float a0, float a1, int color) {
        g.flush();
        Matrix4f m = g.pose().last().pose();
        float al = ((color >> 24) & 255) / 255f;
        float rr = ((color >> 16) & 255) / 255f;
        float gg = ((color >> 8) & 255) / 255f;
        float bb = (color & 255) / 255f;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        b.vertex(m, cx, cy, 0f).color(rr, gg, bb, al).endVertex();
        int steps = Math.max(2, (int) ((a1 - a0) / 4f) + 1);
        for (int i = 0; i <= steps; i++) {
            double a = Math.toRadians(a0 + (a1 - a0) * i / steps);
            b.vertex(m, (float) (cx + Math.sin(a) * r), (float) (cy - Math.cos(a) * r), 0f)
                    .color(rr, gg, bb, al).endVertex();
        }
        Tesselator.getInstance().end();
        RenderSystem.enableCull();
    }

    private static void triangle(GuiGraphics g, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        g.flush();
        Matrix4f m = g.pose().last().pose();
        float al = ((color >> 24) & 255) / 255f;
        float rr = ((color >> 16) & 255) / 255f;
        float gg = ((color >> 8) & 255) / 255f;
        float bb = (color & 255) / 255f;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        b.vertex(m, x1, y1, 0f).color(rr, gg, bb, al).endVertex();
        b.vertex(m, x2, y2, 0f).color(rr, gg, bb, al).endVertex();
        b.vertex(m, x3, y3, 0f).color(rr, gg, bb, al).endVertex();
        Tesselator.getInstance().end();
        RenderSystem.enableCull();
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0f, 1f);
        float k = 1f - x;
        return 1f - k * k * k;
    }

    // ------------------------------------------------------------------ render

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        long now = System.currentTimeMillis();
        float t = (now - startMs) / 1000f;
        float dt = Math.min(0.1f, (now - lastFrameMs) / 1000f);
        lastFrameMs = now;

        if (t > SPIN_TIME + SHOW_TIME) {
            this.onClose();
            return;
        }

        float angle = t < SPIN_TIME ? finalAngle * ease(t / SPIN_TIME) : finalAngle;
        int cx = this.width / 2;
        int cy = this.height / 2 + 18;
        float radius = Math.max(40f, Math.min(90f, Math.min(this.width, this.height) / 2f - 50f));

        // обод и сектора
        fan(g, cx, cy, radius + 6f, 0f, 360f, 0xFFC9961A);
        fan(g, cx, cy, radius + 2f, 0f, 360f, 0xFFFFFFFF);
        for (int i = 0; i < 5; i++) {
            float center = 72f * i + angle;
            fan(g, cx, cy, radius, center - 35.2f, center + 35.2f, WheelData.COLORS[i]);
        }
        // подсветка победителя после остановки
        if (t >= SPIN_TIME) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(t * 8f);
            int a = (int) (40 + 60 * pulse);
            float center = 72f * winner + angle;
            fan(g, cx, cy, radius, center - 35.2f, center + 35.2f, (a << 24) | 0xFFFFFF);
        }
        // ось
        fan(g, cx, cy, 9f, 0f, 360f, 0xFFC9961A);
        fan(g, cx, cy, 5f, 0f, 360f, 0xFFFFE082);

        // головы на секторах
        for (int i = 0; i < 5; i++) {
            double rad = Math.toRadians(72f * i + angle);
            float hx = (float) (cx + Math.sin(rad) * radius * 0.62f);
            float hy = (float) (cy - Math.cos(rad) * radius * 0.62f);
            String id = WheelData.optionId(entry, i);
            g.blit(WheelData.head(id), (int) hx - 12, (int) hy - 12, 24, 24, 0f, 0f, 16, 16, 16, 16);
        }

        // указатель сверху
        triangle(g, cx - 8, cy - radius - 14, cx + 8, cy - radius - 14, cx, cy - radius + 6, 0xFFD32F2F);

        if (t < SPIN_TIME) {
            g.drawCenteredString(this.font, Component.translatable("gui.rainbowmod.wheel.spin_hint"),
                    cx, cy + (int) radius + 16, 0xFFAAAAAA);
            return;
        }

        // ---- победитель ----
        String wid = WheelData.optionId(entry, winner);
        Component name = WheelData.name(wid).copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        float ts = 2.5f;
        int tw = (int) (this.font.width(name) * ts);
        int ty = Math.max(24, cy - (int) radius - 46);

        if (!soundPlayed) {
            soundPlayed = true;
            Minecraft.getInstance().getSoundManager().play(
                    SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.0f));
        }
        if (!confettiMade) {
            confettiMade = true;
            int bx0 = cx - tw / 2 - 12, bx1 = cx + tw / 2 + 12;
            int by0 = ty - 12, by1 = ty + 22;
            int[] cols = {0xFFE53935, 0xFFFDD835, 0xFF43A047, 0xFF2F6BFF, 0xFFFF80AB, 0xFF4FC3F7};
            for (int i = 0; i < 80; i++) {
                Confetti c = new Confetti();
                int edge = rnd.nextInt(4);
                if (edge == 0) { c.x = bx0 + rnd.nextFloat() * (bx1 - bx0); c.y = by0; }
                else if (edge == 1) { c.x = bx0 + rnd.nextFloat() * (bx1 - bx0); c.y = by1; }
                else if (edge == 2) { c.x = bx0; c.y = by0 + rnd.nextFloat() * (by1 - by0); }
                else { c.x = bx1; c.y = by0 + rnd.nextFloat() * (by1 - by0); }
                c.vx = (rnd.nextFloat() - 0.5f) * 90f;
                c.vy = -40f - rnd.nextFloat() * 60f;
                c.color = cols[rnd.nextInt(cols.length)];
                confetti.add(c);
            }
        }

        g.drawCenteredString(this.font, Component.translatable("gui.rainbowmod.wheel.winner"),
                cx, ty - 22, 0xFFFFFFFF);
        g.pose().pushPose();
        g.pose().translate(cx, ty, 0);
        g.pose().scale(ts, ts, 1f);
        g.drawCenteredString(this.font, name, 0, 0, 0xFFFFD83A);
        g.pose().popPose();

        // корона над победившим вариантом (сектор под указателем)
        double rad = Math.toRadians(72f * winner + angle);
        float hx = (float) (cx + Math.sin(rad) * radius * 0.62f);
        float hy = (float) (cy - Math.cos(rad) * radius * 0.62f);
        float bounce = (float) Math.sin((t - SPIN_TIME) * 6f) * 2f;
        g.blit(CROWN, (int) hx - 16, (int) (hy - 12 - 32 + bounce), 32, 32, 0f, 0f, 16, 16, 16, 16);

        // конфетти
        for (Confetti c : confetti) {
            c.vy += 140f * dt;
            c.x += c.vx * dt;
            c.y += c.vy * dt;
            g.fill((int) c.x, (int) c.y, (int) c.x + 3, (int) c.y + 5, c.color);
        }
    }
}
