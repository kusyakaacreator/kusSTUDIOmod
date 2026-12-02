package com.example.rainbowmod;

import com.example.rainbowmod.network.LockpickStatePacket;
import com.example.rainbowmod.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.PacketDistributor;

public final class PrisonManager {
    private static final String TRAPPED = "rainbowmod_cage_trapped";
    private static final String X = "rainbowmod_cage_x";
    private static final String Y = "rainbowmod_cage_y";
    private static final String Z = "rainbowmod_cage_z";
    private static final String ATTEMPTS = "rainbowmod_cage_attempts";
    private static final String PHASE = "rainbowmod_cage_phase";
    private static final String START = "rainbowmod_cage_start";
    private static final String RELEASE = "rainbowmod_cage_release";

    private PrisonManager() {}

    public static boolean isTrapped(ServerPlayer player) {
        return player.getPersistentData().getBoolean(TRAPPED);
    }

    public static boolean capture(ServerPlayer player, BlockPos source) {
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        if (!canBuildCage(level, center, source)) return false;
        level.destroyBlock(source, false);
        buildCage(level, center);
        var data = player.getPersistentData();
        data.putBoolean(TRAPPED, true);
        data.putInt(X, center.getX());
        data.putInt(Y, center.getY());
        data.putInt(Z, center.getZ());
        data.putInt(ATTEMPTS, 3);
        data.putInt(PHASE, level.random.nextInt(80));
        data.putLong(START, level.getGameTime());
        data.putLong(RELEASE, 0);
        player.teleportTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
        sendState(player, true, 3, 0);
        return true;
    }

    private static boolean canBuildCage(ServerLevel level, BlockPos center) {
        return canBuildCage(level, center, null);
    }

    private static boolean canBuildCage(ServerLevel level, BlockPos center, BlockPos replacing) {
        if (center.getY() + 2 >= level.getMaxBuildHeight()) return false;
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(dx) != 1 && Math.abs(dz) != 1 && dy != 2) continue;
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (pos.equals(replacing)) continue;
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && !state.canBeReplaced()) return false;
                }
            }
        }
        return true;
    }

    private static void buildCage(ServerLevel level, BlockPos center) {
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(dx) != 1 && Math.abs(dz) != 1 && dy != 2) continue;
                    BlockPos pos = center.offset(dx, dy, dz);
                    level.setBlock(pos, RainbowMod.CAGE_BAR.get().defaultBlockState(), 3);
                }
            }
        }
    }

    public static void onPlayerTick(ServerPlayer player) {
        var data = player.getPersistentData();
        if (!data.getBoolean(TRAPPED)) return;
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        BlockPos center = new BlockPos(data.getInt(X), data.getInt(Y), data.getInt(Z));
        if (now % 40 == 0) ensureCage(level, center);
        player.teleportTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
        player.setDeltaMovement(0, 0, 0);
        player.hurtMarked = true;

        long releaseAt = data.getLong(RELEASE);
        if (releaseAt > 0) {
            if (now >= releaseAt) release(player, true);
            else if (now % 20 == 0) sendState(player, false, 0, (int) (releaseAt - now));
        }
    }

    private static void ensureCage(ServerLevel level, BlockPos center) {
        if (level.getBlockState(center.offset(1, 0, 0)).is(RainbowMod.CAGE_BAR.get())) return;
        if (canBuildCage(level, center)) buildCage(level, center);
    }

    public static void tryLockpick(ServerPlayer player) {
        var data = player.getPersistentData();
        if (!data.getBoolean(TRAPPED) || data.getLong(RELEASE) > 0) return;
        long elapsed = player.serverLevel().getGameTime() - data.getLong(START);
        int phase = Math.floorMod((int) elapsed + data.getInt(PHASE), 80);
        int attempts = data.getInt(ATTEMPTS);
        if (phase >= 60 && phase <= 69) {
            release(player, false);
            return;
        }

        attempts--;
        data.putInt(ATTEMPTS, attempts);
        if (attempts <= 0) {
            data.putLong(RELEASE, player.serverLevel().getGameTime() + 20L * 150);
            sendState(player, false, 0, 20 * 150);
        } else {
            data.putLong(START, player.serverLevel().getGameTime());
            sendState(player, true, attempts, 0);
        }
    }

    private static void release(ServerPlayer player, boolean timedOut) {
        var data = player.getPersistentData();
        BlockPos center = new BlockPos(data.getInt(X), data.getInt(Y), data.getInt(Z));
        removeCage(player.serverLevel(), center);
        data.remove(TRAPPED);
        data.remove(ATTEMPTS);
        data.remove(PHASE);
        data.remove(START);
        data.remove(RELEASE);
        sendState(player, false, 0, -1);
        if (!timedOut) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.rainbowmod.cage_escaped"), true);
        }
    }

    private static void removeCage(ServerLevel level, BlockPos center) {
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (level.getBlockState(pos).is(RainbowMod.CAGE_BAR.get())) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    private static void sendState(ServerPlayer player, boolean open, int attempts, int jailTicks) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new LockpickStatePacket(open, player.getPersistentData().getInt(PHASE), attempts, jailTicks));
    }
}
