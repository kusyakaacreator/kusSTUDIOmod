package com.example.rainbowmod.network;

import com.example.rainbowmod.client.ClientSizeHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Сервер -> клиент: размер игрока с таким id. */
public class SyncSizePacket {
    private final int entityId;
    private final float scale;

    public SyncSizePacket(int entityId, float scale) {
        this.entityId = entityId;
        this.scale = scale;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeFloat(scale);
    }

    public static SyncSizePacket decode(FriendlyByteBuf buf) {
        return new SyncSizePacket(buf.readVarInt(), buf.readFloat());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientSizeHandler.apply(entityId, scale)));
        c.setPacketHandled(true);
    }
}
