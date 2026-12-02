package com.example.rainbowmod;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Шоколадка Milkey: съедается за 4 укуса, с каждым укусом модель становится меньше. */
public class MilkeyItem extends Item {
    public MilkeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof Player player) {
            player.getFoodData().eat(4, 0.5f);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1.0f, 1.0f);
            int bites = stack.getDamageValue() + 1;
            if (bites >= stack.getMaxDamage()) {
                return ItemStack.EMPTY;
            }
            stack.setDamageValue(bites);
        }
        return stack;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }
}
