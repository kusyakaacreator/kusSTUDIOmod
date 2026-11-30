package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Переключает 3D-модель сердца в зависимости от выбранной вариации (NBT "Variant")
        event.enqueueWork(() -> ItemProperties.register(
                RainbowMod.HEARTS.get(),
                new ResourceLocation(RainbowMod.MODID, "variant"),
                (stack, level, entity, seed) ->
                        stack.hasTag() ? (float) stack.getTag().getInt("Variant") : 0f));
    }
}
