package com.example.rainbowmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RainbowMod.MODID)
public class AngelWingsEvents {
    private static final String ACTIVE_TAG = "rainbowmod_wings_active";
    private static final String RESTORE_TAG = "rainbowmod_wings_restore_flight";
    private static final String FALL_TAG = "rainbowmod_wings_no_fall";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.player instanceof ServerPlayer player)) return;
        boolean wearing = player.getItemBySlot(EquipmentSlot.CHEST).is(RainbowMod.ANGEL_WINGS.get());
        boolean active = player.getPersistentData().getBoolean(ACTIVE_TAG);
        if (wearing && !active) {
            player.getPersistentData().putBoolean(RESTORE_TAG, player.getAbilities().mayfly);
            player.getPersistentData().putBoolean(ACTIVE_TAG, true);
            player.getPersistentData().putBoolean(FALL_TAG, true);
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        } else if (wearing) {
            player.getPersistentData().putBoolean(FALL_TAG, true);
        } else if (active) {
            boolean restore = player.getPersistentData().getBoolean(RESTORE_TAG);
            if (!restore && !player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
            player.getPersistentData().remove(ACTIVE_TAG);
            player.getPersistentData().remove(RESTORE_TAG);
            player.getPersistentData().putBoolean(FALL_TAG, true);
        }

        if (player.onGround()) player.getPersistentData().remove(FALL_TAG);
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity().getItemBySlot(EquipmentSlot.CHEST).is(RainbowMod.ANGEL_WINGS.get())
                || event.getEntity().getPersistentData().getBoolean(FALL_TAG)) {
            event.setCanceled(true);
            event.setDamageMultiplier(0);
        }
    }
}
