package com.example.rainbowmod.client;

import com.example.rainbowmod.HeartsData;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Весь клиентский код, который открывает экраны, живёт здесь (чтобы сервер его не загружал). */
public final class ClientProxy {
    private ClientProxy() {}

    public static void openHeartsScreen(InteractionHand hand, ItemStack stack) {
        int variant = 0;
        int count = ClientHeartsData.active ? ClientHeartsData.count : 10;
        if (stack.hasTag() && stack.getTag().contains("Variant")) {
            variant = HeartsData.clampVariant(stack.getTag().getInt("Variant"));
            count = HeartsData.clampCount(stack.getTag().getInt("Count"));
        } else if (ClientHeartsData.active) {
            variant = ClientHeartsData.variant;
        }
        Minecraft.getInstance().setScreen(new HeartsScreen(hand, variant, count));
    }
}
