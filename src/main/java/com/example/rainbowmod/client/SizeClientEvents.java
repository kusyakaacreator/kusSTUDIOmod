package com.example.rainbowmod.client;

import com.example.rainbowmod.ClientSizeData;
import com.example.rainbowmod.RainbowMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Рисует игрока в нужном масштабе. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class SizeClientEvents {

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        float s = ClientSizeData.get(event.getEntity().getId());
        if (s != 1.0f) {
            event.getPoseStack().scale(s, s, s);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientSizeData.clear();
    }
}
