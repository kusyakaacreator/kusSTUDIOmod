package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Shift в крыльях — взлёт и включение полёта. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class AngelWingsClient {
    private static boolean wasSneaking;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            wasSneaking = false;
            return;
        }
        boolean sneaking = Minecraft.getInstance().options.keyShift.isDown();
        boolean wearing = player.getItemBySlot(EquipmentSlot.CHEST).is(RainbowMod.ANGEL_WINGS.get());
        if (wearing && sneaking && !wasSneaking && !player.getAbilities().flying
                && !player.isFallFlying() && !player.isInWater() && !player.isPassenger()) {
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            if (player.onGround()) {
                player.setOnGround(false);
                player.setPos(player.getX(), player.getY() + 0.15, player.getZ());
                player.setDeltaMovement(player.getDeltaMovement().x, 0.45, player.getDeltaMovement().z);
            }
            player.fallDistance = 0.0f;
        }
        wasSneaking = sneaking;
    }
}
