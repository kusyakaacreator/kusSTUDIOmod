package com.example.rainbowmod.network;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ToyMessagePacket {
    public void encode(FriendlyByteBuf buffer) {}

    public static ToyMessagePacket decode(FriendlyByteBuf buffer) {
        return new ToyMessagePacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> {
            ServerPlayer player = packet.getSender();
            if (player != null && player.getMainHandItem().is(RainbowMod.TOY_ITEM.get())) {
                player.displayClientMessage(Component.translatable("message.rainbowmod.toy"), true);
            }
        });
        packet.setPacketHandled(true);
    }
}
