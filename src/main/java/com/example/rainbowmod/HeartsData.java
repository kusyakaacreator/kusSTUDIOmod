package com.example.rainbowmod;

import com.example.rainbowmod.network.ModNetwork;
import com.example.rainbowmod.network.SyncHeartsPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;

/** Серверная логика предмета «Сердца». */
public final class HeartsData {
    public static final int NORMAL = 0, RAINBOW = 1, HALF = 2, MANY = 3;
    public static final int MIN_COUNT = 1, MAX_COUNT = 50;

    /** Если false — «Сердца» меняют только внешний вид полоски, но не максимальное здоровье. */
    public static final boolean CHANGE_MAX_HEALTH = true;

    public static final String TAG = "rainbowmod_hearts";
    private static final UUID MODIFIER_ID = UUID.fromString("5d1b8e0c-6c1f-4f0a-9a37-0e6f7a2b4c11");

    private HeartsData() {}

    public static int clampVariant(int v) { return Math.max(0, Math.min(3, v)); }
    public static int clampCount(int c) { return Math.max(MIN_COUNT, Math.min(MAX_COUNT, c)); }

    /** У варианта «Полсердца» количество всегда 1 (одно полсердца). */
    public static int normalizeCount(int variant, int c) { return variant == HALF ? 1 : clampCount(c); }

    /** Максимальное здоровье: обычные сердца = 2 HP каждое, «полсердца» = 1 HP каждое. */
    public static float targetMaxHealth(int variant, int count) {
        return variant == HALF ? 1f : count * 2f;
    }

    public static void apply(ServerPlayer player, int variant, int count) {
        variant = clampVariant(variant);
        count = normalizeCount(variant, count);
        CompoundTag tag = new CompoundTag();
        tag.putInt("Variant", variant);
        tag.putInt("Count", count);
        player.getPersistentData().put(TAG, tag);
        applyMaxHealth(player, variant, count, true);
        sync(player);
    }

    /** Вызывается при входе, респауне и смене измерения. */
    public static void reapply(ServerPlayer player, boolean heal) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(TAG, 10)) return;
        CompoundTag tag = data.getCompound(TAG);
        int variant = clampVariant(tag.getInt("Variant"));
        int count = normalizeCount(variant, tag.getInt("Count"));
        applyMaxHealth(player, variant, count, heal);
        sync(player);
    }

    private static void applyMaxHealth(ServerPlayer player, int variant, int count, boolean heal) {
        if (!CHANGE_MAX_HEALTH) return;
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) return;
        float before = player.getMaxHealth();
        attr.removeModifier(MODIFIER_ID);
        double amount = targetMaxHealth(variant, count) - attr.getBaseValue();
        attr.addPermanentModifier(new AttributeModifier(MODIFIER_ID, "Rainbow hearts", amount,
                AttributeModifier.Operation.ADDITION));
        float after = player.getMaxHealth();
        if (heal && after > before) {
            player.setHealth(after);
        } else if (player.getHealth() > after) {
            player.setHealth(after);
        }
    }

    public static void sync(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        SyncHeartsPacket pkt;
        if (data.contains(TAG, 10)) {
            CompoundTag tag = data.getCompound(TAG);
            pkt = new SyncHeartsPacket(true, clampVariant(tag.getInt("Variant")),
                    normalizeCount(clampVariant(tag.getInt("Variant")), tag.getInt("Count")));
        } else {
            pkt = new SyncHeartsPacket(false, 0, 10);
        }
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), pkt);
    }
}
