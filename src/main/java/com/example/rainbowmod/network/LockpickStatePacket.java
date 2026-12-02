package com.example.rainbowmod.network;

import com.example.rainbowmod.client.ClientPrisonData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class LockpickStatePacket {
    private final boolean open;
    private final int phase;
    private final int attempts;
    private final int jailTicks;

    public LockpickStatePacket(boolean open, int phase, int attempts, int jailTicks) {
        this.open = open;
        this.phase = phase;
        this.attempts = attempts;
        this.jailTicks = jailTicks;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(open);
        buffer.writeVarInt(phase);
        buffer.writeVarInt(attempts);
        buffer.writeVarInt(jailTicks);
    }

    public static LockpickStatePacket decode(FriendlyByteBuf buffer) {
        return new LockpickStatePacket(buffer.readBoolean(), buffer.readVarInt(),
                buffer.readVarInt(), buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPrisonData.setLockState(open, phase, attempts, jailTicks)));
        packet.setPacketHandled(true);
    }
}
