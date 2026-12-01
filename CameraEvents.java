package com.example.rainbowmod.client;

import com.example.rainbowmod.CameraItem;
import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Режим камеры: затемнение -> видоискатель, колесо мыши = зум. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CameraEvents {

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !CameraClient.active) return;
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || !(p.getMainHandItem().getItem() instanceof CameraItem
                || p.getOffhandItem().getItem() instanceof CameraItem)) {
            CameraClient.off();
            return;
        }
        CameraClient.zoom += (CameraClient.zoomTarget - CameraClient.zoom) * 0.25;
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (!CameraClient.active) return;
        double delta = event.getScrollDelta();
        if (delta != 0) {
            double factor = delta > 0 ? 1.2 : 1.0 / 1.2;
            CameraClient.zoomTarget = Mth.clamp(CameraClient.zoomTarget * factor, 1.0, 12.0);
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (CameraClient.active) {
            event.setFOV(event.getFOV() / CameraClient.zoom);
        }
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        if (CameraClient.active) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre event) {
        if (CameraClient.active) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onGui(RenderGuiEvent.Post event) {
        if (!CameraClient.active) return;
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        GuiGraphics g = event.getGuiGraphics();
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();

        float t = (System.currentTimeMillis() - CameraClient.startMs) / 1000f;
        float dark = t < 0.4f ? 1f : Math.max(0f, 1f - (t - 0.4f) / 1.1f);
        float ui = 1f - dark;
        int a = Mth.clamp((int) (ui * 255), 0, 255);
        int white = (a << 24) | 0xFFFFFF;

        // уголки видоискателя
        int m = 14, len = 22, th = 2;
        g.fill(m, m, m + len, m + th, white);
        g.fill(m, m, m + th, m + len, white);
        g.fill(w - m - len, m, w - m, m + th, white);
        g.fill(w - m - th, m, w - m, m + len, white);
        g.fill(m, h - m - th, m + len, h - m, white);
        g.fill(m, h - m - len, m + th, h - m, white);
        g.fill(w - m - len, h - m - th, w - m, h - m, white);
        g.fill(w - m - th, h - m - len, w - m, h - m, white);

        // сетка третей и центр
        int faint = (Mth.clamp((int) (ui * 70), 0, 255) << 24) | 0xFFFFFF;
        g.fill(w / 3, m + len, w / 3 + 1, h - m - len, faint);
        g.fill(2 * w / 3, m + len, 2 * w / 3 + 1, h - m - len, faint);
        g.fill(m + len, h / 3, w - m - len, h / 3 + 1, faint);
        g.fill(m + len, 2 * h / 3, w - m - len, 2 * h / 3 + 1, faint);
        g.fill(w / 2 - 6, h / 2, w / 2 + 7, h / 2 + 1, white);
        g.fill(w / 2, h / 2 - 6, w / 2 + 1, h / 2 + 7, white);

        // REC и зум
        boolean blink = (System.currentTimeMillis() / 500L) % 2L == 0L;
        if (blink) {
            int red = (a << 24) | 0xE53935;
            g.fill(m + 8, m + 8, m + 14, m + 14, red);
        }
        g.drawString(font, "REC", m + 18, m + 7, white, false);
        String zoomText = String.format(java.util.Locale.ROOT, "x%.1f", CameraClient.zoom);
        g.drawString(font, zoomText, w - m - 8 - font.width(zoomText), h - m - 16, white, false);

        // затемнение в начале
        if (dark > 0f) {
            g.fill(0, 0, w, h, (Mth.clamp((int) (dark * 255), 0, 255) << 24));
        }
    }
}
