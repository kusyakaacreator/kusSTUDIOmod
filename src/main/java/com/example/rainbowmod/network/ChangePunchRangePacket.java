package com.example.rainbowmod.network;

import com.example.rainbowmod.BoxingGloveItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ChangePunchRangePacket {
    public void encode(FriendlyByteBuf buffer) {}

    public static ChangePunchRangePacket decode(FriendlyByteBuf buffer) {
        return new ChangePunchRangePacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> {
            ServerPlayer player = packet.getSender();
            if (player == null || !(player.getMainHandItem().getItem() instanceof BoxingGloveItem)) return;
            BoxingGloveItem.increaseRange(player.getMainHandItem());
            player.displayClientMessage(Component.translatable(
                    "message.rainbowmod.punch_range", BoxingGloveItem.getRange(player.getMainHandItem())), true);
        });
        packet.setPacketHandled(true);
    }
}
