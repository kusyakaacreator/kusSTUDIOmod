package com.example.rainbowmod;

import java.util.HashMap;
import java.util.Map;

/** Размеры игроков, которые клиент получил от сервера (по id сущности). */
public final class ClientSizeData {
    private static final Map<Integer, Float> SCALES = new HashMap<>();

    private ClientSizeData() {}

    public static float get(int entityId) {
        return SCALES.getOrDefault(entityId, 1.0f);
    }

    public static void set(int entityId, float scale) {
        if (scale == 1.0f) SCALES.remove(entityId);
        else SCALES.put(entityId, scale);
    }

    public static void clear() {
        SCALES.clear();
    }
}
