package com.example.rainbowmod.network;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ClearSnowCoverPacket {
    public void encode(FriendlyByteBuf buffer) {}

    public static ClearSnowCoverPacket decode(FriendlyByteBuf buffer) {
        return new ClearSnowCoverPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> {
            ServerPlayer player = packet.getSender();
            if (player == null) return;
            long coveredUntil = player.getPersistentData().getLong("rainbowmod_snow_cover_until");
            if (player.serverLevel().getGameTime() < coveredUntil) return;
            player.getPersistentData().remove("rainbowmod_snow_cover_until");
            player.removeEffect(RainbowMod.SNOW_COVER.get());
            ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                    new SnowCoverPacket(0));
        });
        packet.setPacketHandled(true);
    }
}
