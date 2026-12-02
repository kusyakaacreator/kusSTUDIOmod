package com.example.rainbowmod;

import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RainbowMod.MODID)
public class IceFreezeEvents {
    private static final String CAPTURED_AI = "rainbowmod_ice_captured_ai";
    private static final String PREVIOUS_AI = "rainbowmod_ice_previous_ai";

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        var entity = event.getEntity();
        boolean frozen = entity.hasEffect(RainbowMod.ICE_FREEZE.get());
        if (entity instanceof Mob mob) {
            var data = mob.getPersistentData();
            if (frozen) {
                if (!data.getBoolean(CAPTURED_AI)) {
                    data.putBoolean(PREVIOUS_AI, mob.isNoAi());
                    data.putBoolean(CAPTURED_AI, true);
                }
                mob.setNoAi(true);
            } else if (data.getBoolean(CAPTURED_AI)) {
                mob.setNoAi(data.getBoolean(PREVIOUS_AI));
                data.remove(CAPTURED_AI);
                data.remove(PREVIOUS_AI);
            }
        }
        if (frozen) {
            entity.setDeltaMovement(0, 0, 0);
            entity.hurtMarked = true;
        }
    }
}
