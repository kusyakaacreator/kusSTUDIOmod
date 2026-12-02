package com.example.rainbowmod.network;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "5";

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
        CHANNEL.registerMessage(id++, ToggleWebModePacket.class,
                ToggleWebModePacket::encode, ToggleWebModePacket::decode, ToggleWebModePacket::handle);
        CHANNEL.registerMessage(id++, SyncSizePacket.class,
                SyncSizePacket::encode, SyncSizePacket::decode, SyncSizePacket::handle);
        CHANNEL.registerMessage(id++, ToyMessagePacket.class,
                ToyMessagePacket::encode, ToyMessagePacket::decode, ToyMessagePacket::handle);
        CHANNEL.registerMessage(id++, ChangePunchRangePacket.class,
                ChangePunchRangePacket::encode, ChangePunchRangePacket::decode, ChangePunchRangePacket::handle);
        CHANNEL.registerMessage(id++, ChangeSnowModePacket.class,
                ChangeSnowModePacket::encode, ChangeSnowModePacket::decode, ChangeSnowModePacket::handle);
        CHANNEL.registerMessage(id++, SnowCoverPacket.class,
                SnowCoverPacket::encode, SnowCoverPacket::decode, SnowCoverPacket::handle);
        CHANNEL.registerMessage(id++, ClearSnowCoverPacket.class,
                ClearSnowCoverPacket::encode, ClearSnowCoverPacket::decode, ClearSnowCoverPacket::handle);
        CHANNEL.registerMessage(id++, LockpickAttemptPacket.class,
                LockpickAttemptPacket::encode, LockpickAttemptPacket::decode, LockpickAttemptPacket::handle);
        CHANNEL.registerMessage(id++, LockpickStatePacket.class,
                LockpickStatePacket::encode, LockpickStatePacket::decode, LockpickStatePacket::handle);
        CHANNEL.registerMessage(id++, SetModePacket.class,
                SetModePacket::encode, SetModePacket::decode, SetModePacket::handle);
        CHANNEL.registerMessage(id++, LeftClickPacket.class,
                LeftClickPacket::encode, LeftClickPacket::decode, LeftClickPacket::handle);
        CHANNEL.registerMessage(id++, JesterLaughPacket.class,
                JesterLaughPacket::encode, JesterLaughPacket::decode, JesterLaughPacket::handle);
    }
}
