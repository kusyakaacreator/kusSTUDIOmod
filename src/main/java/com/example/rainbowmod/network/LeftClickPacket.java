package com.example.rainbowmod.network;

import com.example.rainbowmod.LeftClickItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: ЛКМ с предметом, у которого основное действие на левой кнопке. */
public class LeftClickPacket {
    public void encode(FriendlyByteBuf buffer) {}

    public static LeftClickPacket decode(FriendlyByteBuf buffer) {
        return new LeftClickPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> {
            ServerPlayer player = packet.getSender();
            if (player == null || player.isSpectator()) return;
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof LeftClickItem item) {
                item.onLeftClick(player, stack);
            }
        });
        packet.setPacketHandled(true);
    }
}
