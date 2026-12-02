package com.example.rainbowmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Отложенные способности посоха Джестера: накопление залпа и «Смертельная шутка». */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID)
public class JesterEvents {
    public static final int CONFETTI = 1;
    public static final int JOKE = 2;

    private static class Task {
        final int kind;
        int left;
        final List<Integer> jokes;

        Task(int kind, int left) {
            this.kind = kind;
            this.left = left;
            this.jokes = kind == JOKE ? JesterStaffItem.randomJokes() : List.of();
        }
    }

    private static final Map<UUID, Task> TASKS = new HashMap<>();

    public static boolean isBusy(ServerPlayer player) {
        return TASKS.containsKey(player.getUUID());
    }

    public static void start(ServerPlayer player, int kind, int ticks) {
        TASKS.put(player.getUUID(), new Task(kind, ticks));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Task task = TASKS.get(player.getUUID());
        if (task == null) return;
        if (!player.isAlive() || player.isSpectator()) {
            TASKS.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        task.left--;
        Vec3 tip = player.getEyePosition().add(player.getLookAngle().scale(1.2)).add(0, -0.3, 0);
        if (task.kind == CONFETTI) {
            level.sendParticles(ParticleTypes.FIREWORK, tip.x, tip.y, tip.z, 2, 0.15, 0.15, 0.15, 0.02);
            if (task.left <= 0) {
                fireConfetti(player);
                TASKS.remove(player.getUUID());
            }
        } else {
            int elapsed = JesterStaffItem.JOKE_TOTAL - task.left;
            if (elapsed % 4 == 0 && elapsed / 4 < 10) {
                JesterStaffItem.sendJoke(player, task.jokes, elapsed / 4);
            }
            if (task.left == 60) JesterStaffItem.laugh(player);
            if (task.left <= 0) {
                JesterBlastProjectile head = new JesterBlastProjectile(level, player, JesterBlastProjectile.Kind.HEAD);
                head.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 1.3f, 0.0f);
                level.addFreshEntity(head);
                level.playSound(null, player.blockPosition(), SoundEvents.WITCH_CELEBRATE,
                        SoundSource.PLAYERS, 1.5f, 0.5f);
                TASKS.remove(player.getUUID());
            }
        }
    }

    private static void fireConfetti(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < 5; i++) {
            JesterBlastProjectile shot = new JesterBlastProjectile(level, player, JesterBlastProjectile.Kind.CONFETTI);
            shot.shootFromRotation(player, player.getXRot(), player.getYRot() + (i - 2) * 4.0f, 0.0f, 1.6f, 1.5f);
            level.addFreshEntity(shot);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.2f, 1.0f);
    }
}
