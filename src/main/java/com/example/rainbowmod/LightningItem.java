package com.example.rainbowmod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LightningItem extends Item {
    public LightningItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel
                && !player.getCooldowns().isOnCooldown(this)) {
            LightningProjectile projectile = new LightningProjectile(serverLevel, player);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), -15.0f, 1.45f, 0.6f);
            serverLevel.addFreshEntity(projectile);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.8f, 1.1f);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            player.getCooldowns().addCooldown(this, 16);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
