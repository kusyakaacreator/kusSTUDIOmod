package com.example.rainbowmod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Игрушка со скином автора: по ПКМ «говорит» спасибо. */
public class PlushItem extends Item {
    public PlushItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.literal("<KusStudio> ").withStyle(ChatFormatting.GOLD)
                    .append(Component.translatable("message.rainbowmod.plush").withStyle(ChatFormatting.WHITE)), false);
            level.playSound(null, player.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.PLAYERS, 1.0f, 1.3f);
            ((ServerLevel) level).sendParticles(ParticleTypes.HEART,
                    player.getX(), player.getY() + 1.9, player.getZ(), 5, 0.3, 0.3, 0.3, 0.0);
            player.getCooldowns().addCooldown(this, 30);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
