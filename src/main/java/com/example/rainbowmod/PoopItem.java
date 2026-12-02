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
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PoopItem extends Item implements LeftClickItem {
    public PoopItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onLeftClick(ServerPlayer player, ItemStack stack) {
        if (player.serverLevel() instanceof ServerLevel serverLevel
                && !player.getCooldowns().isOnCooldown(this)) {
            PoopProjectile projectile = new PoopProjectile(serverLevel, player);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(),
                    -20.0f, 1.4f, 1.0f);
            serverLevel.addFreshEntity(projectile);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SLIME_BLOCK_PLACE, SoundSource.PLAYERS, 0.8f, 0.8f);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            player.getCooldowns().addCooldown(this, 100);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rainbowmod.poop"));
    }
}
