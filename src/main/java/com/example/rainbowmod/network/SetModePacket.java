package com.example.rainbowmod.network;

import com.example.rainbowmod.BoxingGloveItem;
import com.example.rainbowmod.FallenKingSwordItem;
import com.example.rainbowmod.JesterStaffItem;
import com.example.rainbowmod.SnowShooterItem;
import com.example.rainbowmod.SpiderWebItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: выбор варианта действия в окне режимов. */
public class SetModePacket {
    public static final int WEB = 0;
    public static final int GLOVE = 1;
    public static final int SNOW = 2;
    public static final int FALLEN = 3;
    public static final int JESTER = 4;

    private final int kind;
    private final int value;

    public SetModePacket(int kind, int value) {
        this.kind = kind;
        this.value = value;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(kind);
        buffer.writeVarInt(value);
    }

    public static SetModePacket decode(FriendlyByteBuf buffer) {
        return new SetModePacket(buffer.readVarInt(), buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context packet = context.get();
        packet.enqueueWork(() -> {
            ServerPlayer player = packet.getSender();
            if (player == null) return;
            ItemStack stack = player.getMainHandItem();
            if (kind == WEB && stack.getItem() instanceof SpiderWebItem) {
                int mode = Mth.clamp(value, 0, 1);
                stack.getOrCreateTag().putInt(SpiderWebItem.MODE_TAG, mode);
                player.displayClientMessage(Component.translatable(mode == 1
                        ? "message.rainbowmod.web_swing" : "message.rainbowmod.web_shoot"), true);
            } else if (kind == GLOVE && stack.getItem() instanceof BoxingGloveItem) {
                int range = Mth.clamp(value, 1, 30);
                stack.getOrCreateTag().putInt(BoxingGloveItem.RANGE_TAG, range);
                player.displayClientMessage(Component.translatable("message.rainbowmod.punch_range", range), true);
            } else if (kind == SNOW && stack.getItem() instanceof SnowShooterItem) {
                int mode = Mth.clamp(value, 0, 2);
                stack.getOrCreateTag().putInt(SnowShooterItem.MODE_TAG, mode);
                player.displayClientMessage(Component.translatable("message.rainbowmod.snow_mode_" + mode), true);
            } else if (kind == FALLEN && stack.getItem() instanceof FallenKingSwordItem) {
                int mode = Mth.clamp(value, 0, 1);
                stack.getOrCreateTag().putInt(FallenKingSwordItem.MODE_TAG, mode);
                player.displayClientMessage(Component.translatable("mode.rainbowmod.fallen_"
                        + (mode == 0 ? "summon" : "infect")), true);
            } else if (kind == JESTER && stack.getItem() instanceof JesterStaffItem) {
                int mode = Mth.clamp(value, 0, 2);
                stack.getOrCreateTag().putInt(JesterStaffItem.MODE_TAG, mode);
                player.displayClientMessage(Component.translatable("mode.rainbowmod.jester_" + mode), true);
            }
        });
        packet.setPacketHandled(true);
    }
}
