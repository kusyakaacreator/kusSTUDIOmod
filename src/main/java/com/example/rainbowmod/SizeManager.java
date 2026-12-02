package com.example.rainbowmod;

import com.example.rainbowmod.network.ModNetwork;
import com.example.rainbowmod.network.SyncSizePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

/** Размер игрока. Ступень -3..+4, 0 = обычный рост. Хранится на сервере в данных игрока. */
public final class SizeManager {
    public static final String TAG = "rainbowmod_size";
    public static final int MIN_STAGE = -3;
    public static final int MAX_STAGE = 4;
    // индекс = ступень + 3
    private static final float[] SCALES = {0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f};

    private SizeManager() {}

    public static float scaleForStage(int stage) {
        return SCALES[Mth.clamp(stage, MIN_STAGE, MAX_STAGE) - MIN_STAGE];
    }

    public static int getStage(Player player) {
        return player.getPersistentData().getInt(TAG);
    }

    /** На сервере читает сохранённую ступень, на клиенте — то, что прислал сервер. */
    public static float scaleOf(Player player) {
        if (player.level().isClientSide()) {
            return ClientSizeData.get(player.getId());
        }
        return scaleForStage(getStage(player));
    }

    public static boolean step(ServerPlayer player, int delta) {
        int current = getStage(player);
        int next = Mth.clamp(current + delta, MIN_STAGE, MAX_STAGE);
        if (next == current) return false;
        player.getPersistentData().putInt(TAG, next);
        player.refreshDimensions();
        syncToAll(player);
        return true;
    }

    public static void syncToAll(ServerPlayer player) {
        ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new SyncSizePacket(player.getId(), scaleOf(player)));
    }

    public static void syncTo(ServerPlayer target, ServerPlayer viewer) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                new SyncSizePacket(target.getId(), scaleOf(target)));
    }
}
