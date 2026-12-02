package com.example.rainbowmod.network;

import com.example.rainbowmod.client.JokeOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Сервер -> клиент: показать на экране смеющуюся улыбку Джестера. */
public class JesterLaughPacket {
    private final int ticks;

    public JesterLaughPacket(int ticks) {
        this.ticks = ticks;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(ticks);
    }

    public static JesterLaughPacket decode(FriendlyByteBuf buffer) {
        return new JesterLaughPacket(buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> JokeOverlay.start(ticks)));
        packet.setPacketHandled(true);
    }
}
