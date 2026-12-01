package com.example.rainbowmod.client;

import com.example.rainbowmod.HeartsData;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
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
            count = HeartsData.normalizeCount(variant, stack.getTag().getInt("Count"));
        } else if (ClientHeartsData.active) {
            variant = ClientHeartsData.variant;
        }
        Minecraft.getInstance().setScreen(new HeartsScreen(hand, variant, count));
    }

    public static void openPhone() {
        Minecraft.getInstance().setScreen(new PhoneScreen());
    }

    public static void openPhoneSetup() {
        Minecraft.getInstance().setScreen(new PhoneSetupScreen());
    }

    public static void openWheelConfig(BlockPos pos) {
        Minecraft.getInstance().setScreen(new WheelConfigScreen(WheelData.keyFor(pos)));
    }

    public static void openWheelSpin(BlockPos pos) {
        Minecraft.getInstance().setScreen(new WheelSpinScreen(WheelData.keyFor(pos)));
    }
}
