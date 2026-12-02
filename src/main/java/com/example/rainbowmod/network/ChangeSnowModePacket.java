package com.example.rainbowmod.network;

import com.example.rainbowmod.SnowShooterItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ChangeSnowModePacket {
    public void encode(FriendlyByteBuf buffer) {}

    public static ChangeSnowModePacket decode(FriendlyByteBuf buffer) {
        return new ChangeSnowModePacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> {
            ServerPlayer player = packet.getSender();
            if (player != null && player.getMainHandItem().getItem() instanceof SnowShooterItem) {
                SnowShooterItem.cycleMode(player.serverLevel(), player);
            }
        });
        packet.setPacketHandled(true);
    }
}
