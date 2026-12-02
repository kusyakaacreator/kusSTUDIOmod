package com.example.rainbowmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Pose;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Меняет размер хитбокса игрока и рассылает размер всем, кто его видит. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID)
public class SizeEvents {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Player player = event.player;
        if (SizeManager.scaleOf(player) <= 0.5f && player.getPose() == Pose.SWIMMING
                && !player.isInWater() && !player.isFallFlying()) {
            player.setPose(player.isShiftKeyDown() ? Pose.CROUCHING : Pose.STANDING);
        }
    }

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player player)) return;
        float s = SizeManager.scaleOf(player);
        if (s == 1.0f) return;
        event.setNewSize(event.getNewSize().scale(s));
        event.setNewEyeHeight(event.getNewEyeHeight() * s);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            p.refreshDimensions();
            SizeManager.syncToAll(p);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            p.refreshDimensions();
            SizeManager.syncToAll(p);
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            p.refreshDimensions();
            SizeManager.syncToAll(p);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            if (SizeManager.getStage(target) != 0) {
                SizeManager.syncTo(target, viewer);
            }
        }
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() && event.getEntity() instanceof Player p
                && ClientSizeData.get(p.getId()) != 1.0f) {
            p.refreshDimensions();
        }
    }
}
