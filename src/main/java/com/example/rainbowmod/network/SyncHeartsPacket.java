package com.example.rainbowmod.network;

import com.example.rainbowmod.client.ClientHeartsData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Сервер -> клиент: какие сердца рисовать в HUD. */
public class SyncHeartsPacket {
    private final boolean active;
    private final int variant;
    private final int count;

    public SyncHeartsPacket(boolean active, int variant, int count) {
        this.active = active;
        this.variant = variant;
        this.count = count;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(active);
        buf.writeVarInt(variant);
        buf.writeVarInt(count);
    }

    public static SyncHeartsPacket decode(FriendlyByteBuf buf) {
        return new SyncHeartsPacket(buf.readBoolean(), buf.readVarInt(), buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientHeartsData.set(active, variant, count)));
        c.setPacketHandled(true);
    }
}
