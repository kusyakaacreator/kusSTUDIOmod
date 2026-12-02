package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import com.example.rainbowmod.SpellItem;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Полоска зарядки заклинания под прицелом. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class SpellHud {
    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !mc.player.isUsingItem()
                || !mc.player.getUseItem().is(RainbowMod.SPELL.get())) return;
        float progress = Math.min(1.0f, mc.player.getTicksUsingItem() / (float) SpellItem.CHARGE_TICKS);
        var graphics = event.getGuiGraphics();
        int cx = mc.getWindow().getGuiScaledWidth() / 2;
        int y = mc.getWindow().getGuiScaledHeight() / 2 + 18;
        int w = 80;
        graphics.fill(cx - w / 2 - 1, y - 1, cx + w / 2 + 1, y + 7, 0xCC1A0A2E);
        int filled = (int) (w * progress);
        for (int i = 0; i < filled; i++) {
            float t = i / (float) w;
            int r = (int) (130 + 110 * t);
            int b = (int) (240 - 60 * t);
            graphics.fill(cx - w / 2 + i, y, cx - w / 2 + i + 1, y + 6, 0xFF000000 | (r << 16) | (40 << 8) | b);
        }
        Component label = Component.translatable(progress >= 1.0f
                ? "message.rainbowmod.spell_ready" : "message.rainbowmod.spell_charging");
        graphics.drawCenteredString(mc.font, label, cx, y + 10, progress >= 1.0f ? 0xFF8CFF : 0xD9B8FF);
    }
}
