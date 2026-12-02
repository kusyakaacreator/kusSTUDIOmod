package com.example.rainbowmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Мухомор: красный (+1) увеличивает игрока на одну ступень, синий (-1) уменьшает. */
public class SizeMushroomItem extends Item {
    private final int delta;

    public SizeMushroomItem(int delta, Properties properties) {
        super(properties);
        this.delta = delta;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof ServerPlayer player) {
            SizeManager.step(player, delta);
            float scale = SizeManager.scaleOf(player);
            player.displayClientMessage(Component.translatable("message.rainbowmod.size", String.valueOf(scale)), true);
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
