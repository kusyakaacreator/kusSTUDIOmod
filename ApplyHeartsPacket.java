package com.example.rainbowmod.network;

import com.example.rainbowmod.HeartsData;
import com.example.rainbowmod.HeartsItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: игрок нажал «Применить» в экране сердец. */
public class ApplyHeartsPacket {
    private final int variant;
    private final int count;
    private final boolean offhand;

    public ApplyHeartsPacket(int variant, int count, boolean offhand) {
        this.variant = variant;
        this.count = count;
        this.offhand = offhand;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(variant);
        buf.writeVarInt(count);
        buf.writeBoolean(offhand);
    }

    public static ApplyHeartsPacket decode(FriendlyByteBuf buf) {
        return new ApplyHeartsPacket(buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer player = c.getSender();
            if (player == null) return;
            ItemStack stack = player.getItemInHand(offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (!(stack.getItem() instanceof HeartsItem)) return;
            int v = HeartsData.clampVariant(variant);
            int n = HeartsData.normalizeCount(v, count);
            stack.getOrCreateTag().putInt("Variant", v);
            stack.getOrCreateTag().putInt("Count", n);
            HeartsData.apply(player, v, n);
        });
        c.setPacketHandled(true);
    }
}
