package com.example.rainbowmod.network;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(RainbowMod.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ApplyHeartsPacket.class,
                ApplyHeartsPacket::encode, ApplyHeartsPacket::decode, ApplyHeartsPacket::handle);
        CHANNEL.registerMessage(id++, SyncHeartsPacket.class,
                SyncHeartsPacket::encode, SyncHeartsPacket::decode, SyncHeartsPacket::handle);
        CHANNEL.registerMessage(id++, WebTogglePacket.class,
                WebTogglePacket::encode, WebTogglePacket::decode, WebTogglePacket::handle);
    }
}
