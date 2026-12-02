package com.example.rainbowmod;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Паутина в руке: ЛКМ не ломает блоки (ЛКМ нужен для смены режима). */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID)
public class WebEvents {

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getItemStack().getItem() instanceof SpiderWebItem) {
            event.setCanceled(true);
        }
    }
}
