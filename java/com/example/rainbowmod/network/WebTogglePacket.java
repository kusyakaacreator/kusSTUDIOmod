package com.example.rainbowmod.network;

import com.example.rainbowmod.WebItem;
import com.example.rainbowmod.WebManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: ЛКМ с паутиной переключает режим «выстрел / полёт». */
public class WebTogglePacket {
    public WebTogglePacket() {}

    public void encode(FriendlyByteBuf buf) {}

    public static WebTogglePacket decode(FriendlyByteBuf buf) {
        return new WebTogglePacket();
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer player = c.getSender();
            if (player == null) return;
            ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (!(stack.getItem() instanceof WebItem)) return;
            int mode = WebItem.getMode(stack) == 0 ? 1 : 0;
            stack.getOrCreateTag().putInt(WebItem.MODE, mode);
            WebManager.stopSwing(player);
            player.displayClientMessage(Component.translatable(
                    mode == 0 ? "gui.rainbowmod.web.shoot" : "gui.rainbowmod.web.swing"), true);
        });
        c.setPacketHandled(true);
    }
}
