package com.example.rainbowmod;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Бейсболка с вентилятором: подпрыгиваешь чуть выше и плавно опускаешься. */
@Mod.EventBusSubscriber(modid = RainbowMod.MODID)
public class CapEvents {

    private static boolean wearsCap(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(RainbowMod.PROPELLER_CAP.get());
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof Player player && wearsCap(player)) {
            Vec3 m = player.getDeltaMovement();
            player.setDeltaMovement(m.x, m.y + 0.15, m.z);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Player player = event.player;
        if (!wearsCap(player)) return;
        if (player.onGround() || player.isInWater() || player.isInLava()
                || player.getAbilities().flying || player.isFallFlying()) return;
        Vec3 m = player.getDeltaMovement();
        if (m.y < -0.13) {
            player.setDeltaMovement(m.x, -0.13, m.z);
            player.fallDistance = 0.0f;
        }
    }
}
