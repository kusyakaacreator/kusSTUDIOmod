package com.example.rainbowmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SnowShooterItem extends Item {
    public static final String MODE_TAG = "SnowMode";

    public SnowShooterItem(Properties properties) {
        super(properties);
    }

    public static int getMode(ItemStack stack) {
        return stack.hasTag() ? Math.floorMod(stack.getTag().getInt(MODE_TAG), 3) : 0;
    }

    public static void cycleMode(ServerLevel level, Player player) {
        ItemStack stack = player.getMainHandItem();
        if (!stack.is(RainbowMod.SNOW_SHOOTER.get())) return;
        int next = (getMode(stack) + 1) % 3;
        stack.getOrCreateTag().putInt(MODE_TAG, next);
        player.displayClientMessage(Component.translatable("message.rainbowmod.snow_mode_" + next), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && !player.getCooldowns().isOnCooldown(this)) {
            int mode = getMode(stack);
            int count = mode == 2 ? 10 : 1;
            boolean ice = mode == 1;
            for (int i = 0; i < count; i++) {
                SnowShooterProjectile projectile = new SnowShooterProjectile(serverLevel, player, ice, count > 1);
                float spread = count == 1 ? 0.0f : 7.0f;
                projectile.shootFromRotation(player, player.getXRot(), player.getYRot(),
                        -10.0f, 1.65f, spread);
                serverLevel.addFreshEntity(projectile);
            }
            if (!player.getAbilities().instabuild) stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            player.getCooldowns().addCooldown(this, mode == 2 ? 28 : 12);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("message.rainbowmod.snow_mode_" + getMode(stack)));
        tooltip.add(Component.translatable("tooltip.rainbowmod.snow_shooter"));
    }
}
