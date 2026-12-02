package com.example.rainbowmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RainbowMod.MODID)
public class WebBindEvents {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || event.player.level().isClientSide()) return;
        Player player = event.player;
        if (player.hasEffect(RainbowMod.WEB_BIND.get())
                || player.hasEffect(RainbowMod.BOXING_STUN.get())
                || player.hasEffect(RainbowMod.ICE_FREEZE.get())) {
            Vec3 movement = player.getDeltaMovement();
            player.setDeltaMovement(0, movement.y, 0);
            player.hurtMarked = true;
            if (player.hasEffect(RainbowMod.BOXING_STUN.get()) && player.tickCount % 5 == 0
                    && player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CRIT,
                        player.getX(), player.getEyeY() + 0.35, player.getZ(),
                        2, 0.25, 0.15, 0.25, 0.08);
            }
        }

        if (player instanceof ServerPlayer serverPlayer) {
            int flightTicks = serverPlayer.getPersistentData().getInt("rainbowmod_web_flight");
            if (flightTicks > 0) {
                serverPlayer.startFallFlying();
                serverPlayer.getPersistentData().putInt("rainbowmod_web_flight", flightTicks - 1);
                if (flightTicks == 1) serverPlayer.stopFallFlying();
            }
        }
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (isStunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (isStunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (isStunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (isStunned(event.getEntity())) event.setCanceled(true);
    }

    private static boolean isStunned(Player player) {
        return player.hasEffect(RainbowMod.WEB_BIND.get())
                || player.hasEffect(RainbowMod.BOXING_STUN.get())
                || player.hasEffect(RainbowMod.ICE_FREEZE.get());
    }
}
