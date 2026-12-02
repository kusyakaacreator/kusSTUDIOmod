package com.example.rainbowmod.network;

import com.example.rainbowmod.PrisonManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class LockpickAttemptPacket {
    public void encode(FriendlyByteBuf buffer) {}

    public static LockpickAttemptPacket decode(FriendlyByteBuf buffer) {
        return new LockpickAttemptPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> {
            ServerPlayer player = packet.getSender();
            if (player != null) PrisonManager.tryLockpick(player);
        });
        packet.setPacketHandled(true);
    }
}
