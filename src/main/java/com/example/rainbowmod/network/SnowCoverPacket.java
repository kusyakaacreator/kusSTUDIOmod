package com.example.rainbowmod.network;

import com.example.rainbowmod.client.SnowCoverClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SnowCoverPacket {
    private final int ticks;

    public SnowCoverPacket(int ticks) {
        this.ticks = ticks;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(ticks);
    }

    public static SnowCoverPacket decode(FriendlyByteBuf buffer) {
        return new SnowCoverPacket(buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> SnowCoverClient.setTicks(ticks)));
        packet.setPacketHandled(true);
    }
}
