package com.example.rainbowmod.client;

import com.example.rainbowmod.HeartsData;
import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Заменяет стандартную полоску здоровья, если игрок выбрал сердца предметом «Сердца». */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class HeartsHud {

    @SubscribeEvent
    public static void onRender(RenderGuiOverlayEvent.Pre event) {
        if (!ClientHeartsData.active) return;
        if (event.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) return;

        Minecraft mc = Minecraft.getInstance();
        if (!(mc.gui instanceof ForgeGui gui)) return;
        if (mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        if (!(mc.getCameraEntity() instanceof Player player)) return;

        event.setCanceled(true);
        GuiGraphics g = event.getGuiGraphics();
        int variant = ClientHeartsData.variant;
        boolean half = variant == HeartsData.HALF;

        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        int left = width / 2 - 91;
        int top = height - gui.leftHeight;

        float maxHealth = player.getMaxHealth();
        int health = Mth.ceil(player.getHealth());
        int absorb = half ? 0 : Mth.ceil(player.getAbsorptionAmount());

        int heartUnits = half ? Mth.ceil(maxHealth) : Mth.ceil(maxHealth / 2f);
        int absUnits = Mth.ceil(absorb / 2f);
        int total = heartUnits + absUnits;

        int rows = Mth.ceil(total / 10f);
        int rowHeight = Math.max(10 - (rows - 2), 3);

        for (int i = total - 1; i >= 0; i--) {
            int row = i / 10;
            int x = left + (i % 10) * 8;
            int y = top - row * rowHeight;
            if (health <= 4) y += mc.level != null ? mc.level.random.nextInt(2) : 0;

            HeartRender.container(g, x, y);
            if (i >= heartUnits) {
                int j = i - heartUnits;
                if (absorb >= 2 * j + 2) HeartRender.absorption(g, x, y, false);
                else if (absorb == 2 * j + 1) HeartRender.absorption(g, x, y, true);
                continue;
            }
            if (half) {
                if (health > i) HeartRender.red(g, x, y, true);
            } else {
                boolean full = health >= 2 * i + 2;
                boolean part = health == 2 * i + 1;
                if (!full && !part) continue;
                if (variant == HeartsData.RAINBOW) {
                    HeartRender.tinted(g, x, y, part, HeartRender.rainbow(i * 0.06f));
                } else {
                    HeartRender.red(g, x, y, part);
                }
            }
        }

        gui.leftHeight += rows * rowHeight;
        if (rowHeight != 10) gui.leftHeight += 10 - rowHeight;
    }
}
