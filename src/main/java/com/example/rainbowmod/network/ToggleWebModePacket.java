package com.example.rainbowmod.network;

import com.example.rainbowmod.SpiderWebItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: игрок нажал ЛКМ с паутиной (сменить режим). */
public class ToggleWebModePacket {
    public ToggleWebModePacket() {}

    public void encode(FriendlyByteBuf buf) {}

    public static ToggleWebModePacket decode(FriendlyByteBuf buf) {
        return new ToggleWebModePacket();
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer player = c.getSender();
            if (player == null) return;
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof SpiderWebItem)) return;
            SpiderWebItem.toggleMode(stack);
            player.displayClientMessage(Component.translatable(SpiderWebItem.getMode(stack) == 1
                    ? "message.rainbowmod.web_swing" : "message.rainbowmod.web_shoot"), true);
        });
        c.setPacketHandled(true);
    }
}
