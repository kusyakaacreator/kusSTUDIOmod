package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = RainbowMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Переключает 3D-модель сердца в зависимости от выбранной вариации (NBT "Variant")
            ItemProperties.register(
                    RainbowMod.HEARTS.get(),
                    new ResourceLocation(RainbowMod.MODID, "variant"),
                    (stack, level, entity, seed) ->
                            stack.hasTag() ? (float) stack.getTag().getInt("Variant") : 0f);

            // Крутящийся вентилятор на бейсболке: 4 кадра, меняются по времени
            ItemProperties.register(
                    RainbowMod.PROPELLER_CAP.get(),
                    new ResourceLocation(RainbowMod.MODID, "spin"),
                    (stack, level, entity, seed) ->
                            ((System.currentTimeMillis() / 70L) % 4L) / 4.0f);
        });
    }

    @SubscribeEvent
    public static void onParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(RainbowMod.CODE_PARTICLE.get(), CodeParticle.Provider::new);
    }

    @SubscribeEvent
    public static void onEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(RainbowMod.POOP_PROJECTILE.get(),
                context -> new Model3DProjectileRenderer<>(context, 0.6f, 25.0f));
        event.registerEntityRenderer(RainbowMod.LIGHTNING_PROJECTILE.get(),
                context -> new Model3DProjectileRenderer<>(context, 0.75f, 0.0f));
        event.registerEntityRenderer(RainbowMod.SPELL_PROJECTILE.get(),
                context -> new Model3DProjectileRenderer<>(context, 1.4f, 12.0f));
        event.registerEntityRenderer(RainbowMod.CONFETTI_PROJECTILE.get(),
                context -> new Model3DProjectileRenderer<>(context, 0.9f, 20.0f));
        event.registerEntityRenderer(RainbowMod.JESTER_HEAD_PROJECTILE.get(),
                context -> new Model3DProjectileRenderer<>(context, 1.8f, 0.0f));
        event.registerEntityRenderer(RainbowMod.FALLEN_KNIGHT.get(), FallenKnightModel.Renderer::new);
        event.registerEntityRenderer(RainbowMod.JESTER_MINION.get(), JesterMinionModel.Renderer::new);
        event.registerEntityRenderer(RainbowMod.SNOW_PROJECTILE.get(),
                context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context));
    }

    @SubscribeEvent
    public static void onLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(AngelWingsModel.LAYER, AngelWingsModel::createLayer);
        event.registerLayerDefinition(JesterMinionModel.LAYER, JesterMinionModel::createLayer);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : new String[]{"default", "slim"}) {
            net.minecraft.client.renderer.entity.player.PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) renderer.addLayer(new AngelWingsLayer(renderer, event.getEntityModels()));
        }
    }
}
