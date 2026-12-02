package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Экран смерти: затемнение -> появляется сердце -> оно трескается и раскалывается ->
 * надпись «Гейм овер» -> кнопки (возрождение / в меню).
 * Кнопки и их логика берутся у обычного DeathScreen.
 */
public class GameOverScreen extends DeathScreen {
    private static final ResourceLocation HEART = tex("heart");
    private static final ResourceLocation CRACK1 = tex("crack1");
    private static final ResourceLocation CRACK2 = tex("crack2");
    private static final ResourceLocation HALF_L = tex("half_l");
    private static final ResourceLocation HALF_R = tex("half_r");

    // Тайминг в тиках (20 тиков = 1 секунда)
    private static final float FADE = 20f;
    private static final float APPEAR = 35f;
    private static final float CRACK_1 = 55f;
    private static final float CRACK_2 = 68f;
    private static final float BREAK = 80f;
    private static final float TEXT = 86f;
    private static final float BUTTONS = 105f;

    private int ticks = 0;

    public GameOverScreen(@Nullable Component cause, boolean hardcore) {
        super(cause, hardcore);
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(RainbowMod.MODID, "textures/gui/gameover/" + name + ".png");
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (this.minecraft != null && (ticks == (int) CRACK_1 || ticks == (int) CRACK_2 || ticks == (int) BREAK)) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GLASS_BREAK, 1.0f));
        }
    }

    private void drawTex(GuiGraphics g, ResourceLocation tex, float x, float y, float scale, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
        g.pose().pushPose();
        g.pose().translate(x, y, 0f);
        g.pose().scale(scale, scale, 1f);
        g.blit(tex, -18, -18, 0f, 0f, 36, 36, 36, 36);
        g.pose().popPose();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float t = ticks + partialTick;
        int cx = this.width / 2;
        int cy = this.height * 2 / 5;

        // 1) затемнение
        int a = (int) (Mth.clamp(t / FADE, 0f, 1f) * 255f);
        g.fill(0, 0, this.width, this.height, a << 24);

        // 2) сердце
        if (t >= FADE) {
            float appear = Mth.clamp((t - FADE) / (APPEAR - FADE), 0f, 1f);
            float scale = 3.0f + appear;
            if (t < BREAK) {
                if (t > APPEAR) {
                    scale *= 1.0f + 0.06f * Mth.sin((t - APPEAR) * 0.8f);
                }
                ResourceLocation tex = t < CRACK_1 ? HEART : (t < CRACK_2 ? CRACK1 : CRACK2);
                drawTex(g, tex, cx, cy, scale, appear);
            } else {
                float dt = t - BREAK;
                float alpha = Mth.clamp(1f - dt / 22f, 0f, 1f);
                if (alpha > 0f) {
                    drawTex(g, HALF_L, cx - dt * 1.4f, cy + dt * dt * 0.07f, 4.0f, alpha);
                    drawTex(g, HALF_R, cx + dt * 1.4f, cy + dt * dt * 0.07f, 4.0f, alpha);
                }
            }
        }

        // 3) надпись «Гейм овер» шрифтом Minecraft
        if (t >= TEXT) {
            int ta = (int) (Mth.clamp((t - TEXT) / 12f, 0f, 1f) * 255f);
            if (ta > 8) {
                g.pose().pushPose();
                g.pose().translate(cx, cy, 0f);
                g.pose().scale(5f, 5f, 1f);
                g.drawCenteredString(this.font, Component.translatable("message.rainbowmod.gameover"),
                        0, -4, (ta << 24) | 0xFF5555);
                g.pose().popPose();
            }
        }

        // 4) кнопки обычного экрана смерти — только когда анимация закончилась
        if (t >= BUTTONS) {
            for (GuiEventListener listener : this.children()) {
                if (listener instanceof Renderable renderable) {
                    renderable.render(g, mouseX, mouseY, partialTick);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (ticks < (int) BUTTONS) return false;
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
