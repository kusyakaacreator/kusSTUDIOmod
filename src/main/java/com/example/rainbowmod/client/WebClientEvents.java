package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import com.example.rainbowmod.SpiderWebItem;
import com.example.rainbowmod.network.ModNetwork;
import com.example.rainbowmod.network.ToggleWebModePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** ЛКМ с паутиной в руке переключает режим (а не бьёт и не ломает). */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class WebClientEvents {

    @SubscribeEvent
    public static void onKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack() || event.getHand() != InteractionHand.MAIN_HAND) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.player.getMainHandItem().getItem() instanceof SpiderWebItem) {
            event.setCanceled(true);
            event.setSwingHand(false);
            ModNetwork.CHANNEL.sendToServer(new ToggleWebModePacket());
        }
    }
}
