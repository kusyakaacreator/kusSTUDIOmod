package com.example.rainbowmod.client;

import com.example.rainbowmod.PhoneItem;
import com.example.rainbowmod.RainbowMod;
import com.example.rainbowmod.WebItem;
import com.example.rainbowmod.network.ModNetwork;
import com.example.rainbowmod.network.WebTogglePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** ЛКМ: переключение режима паутины, настройка телефона, запуск колеса фортуны. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class InteractEvents {

    @SubscribeEvent
    public static void onInteract(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null) return;

        Item held = player.getMainHandItem().getItem();
        if (held instanceof WebItem) {
            ModNetwork.CHANNEL.sendToServer(new WebTogglePacket());
            cancel(event);
            return;
        }
        if (held instanceof PhoneItem) {
            ClientProxy.openPhoneSetup();
            cancel(event);
            return;
        }
        // Колесо фортуны: ЛКМ крутит, Shift + ЛКМ ломает как обычно
        if (!player.isShiftKeyDown() && mc.level != null
                && mc.hitResult instanceof BlockHitResult bhr
                && bhr.getType() == HitResult.Type.BLOCK
                && mc.level.getBlockState(bhr.getBlockPos()).is(RainbowMod.FORTUNE_WHEEL.get())) {
            ClientProxy.openWheelSpin(bhr.getBlockPos());
            cancel(event);
        }
    }

    private static void cancel(InputEvent.InteractionKeyMappingTriggered event) {
        event.setCanceled(true);
        event.setSwingHand(false);
    }
}
