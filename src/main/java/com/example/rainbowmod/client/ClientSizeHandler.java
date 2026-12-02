package com.example.rainbowmod.client;

import com.example.rainbowmod.ClientSizeData;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** Клиентская часть смены размера (отдельный класс, чтобы сервер его не загружал). */
public final class ClientSizeHandler {
    private ClientSizeHandler() {}

    public static void apply(int entityId, float scale) {
        ClientSizeData.set(entityId, scale);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            Entity entity = mc.level.getEntity(entityId);
            if (entity != null) entity.refreshDimensions();
        }
    }
}
