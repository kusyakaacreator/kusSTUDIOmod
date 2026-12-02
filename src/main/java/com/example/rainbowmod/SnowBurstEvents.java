package com.example.rainbowmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Очередь снежков: третий режим снежкомёта выпускает их один за другим. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID)
public class SnowBurstEvents {
    private static final int SHOTS = 10;
    private static final int INTERVAL = 2;
    private static final Map<UUID, Integer> REMAINING = new HashMap<>();

    public static void start(ServerPlayer player) {
        REMAINING.put(player.getUUID(), SHOTS);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Integer left = REMAINING.get(player.getUUID());
        if (left == null) return;
        if (!player.isAlive() || player.isSpectator()) {
            REMAINING.remove(player.getUUID());
            return;
        }
        if (player.tickCount % INTERVAL != 0) return;
        SnowShooterItem.fire(player, false, true);
        if (left <= 1) REMAINING.remove(player.getUUID());
        else REMAINING.put(player.getUUID(), left - 1);
    }
}
