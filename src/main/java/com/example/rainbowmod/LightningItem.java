package com.example.rainbowmod;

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

public class LightningItem extends Item implements LeftClickItem {
    public LightningItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @javax.annotation.Nullable Level level,
                                java.util.List<net.minecraft.network.chat.Component> tooltip,
                                net.minecraft.world.item.TooltipFlag flag) {
        tooltip.add(net.minecraft.network.chat.Component.translatable("tooltip.rainbowmod.lightning"));
    }

    @Override
    public void onLeftClick(ServerPlayer player, ItemStack stack) {
        if (player.serverLevel() instanceof ServerLevel serverLevel
                && !player.getCooldowns().isOnCooldown(this)) {
            LightningProjectile projectile = new LightningProjectile(serverLevel, player);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 2.2f, 0.0f);
            serverLevel.addFreshEntity(projectile);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.8f, 1.1f);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            player.getCooldowns().addCooldown(this, 100);
        }
    }
}
