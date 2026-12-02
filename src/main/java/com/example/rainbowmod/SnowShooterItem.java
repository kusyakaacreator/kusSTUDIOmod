package com.example.rainbowmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SnowShooterItem extends Item implements LeftClickItem {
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
        if (level.isClientSide()) {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.example.rainbowmod.client.ModeSelectScreen.open(2));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void onLeftClick(ServerPlayer player, ItemStack stack) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        int mode = getMode(stack);
        if (mode == 2) {
            SnowBurstEvents.start(player);
        } else {
            fire(player, mode == 1, false);
        }
        if (!player.getAbilities().instabuild) stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        player.getCooldowns().addCooldown(this, 30);
    }

    public static void fire(ServerPlayer player, boolean ice, boolean volley) {
        ServerLevel level = player.serverLevel();
        SnowShooterProjectile projectile = new SnowShooterProjectile(level, player, ice, volley);
        projectile.shootFromRotation(player, player.getXRot(), player.getYRot(),
                0.0f, 1.65f, volley ? 3.0f : 0.0f);
        level.addFreshEntity(projectile);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                net.minecraft.sounds.SoundEvents.SNOWBALL_THROW, net.minecraft.sounds.SoundSource.PLAYERS, 0.6f, 1.2f);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("message.rainbowmod.snow_mode_" + getMode(stack)));
        tooltip.add(Component.translatable("tooltip.rainbowmod.snow_shooter"));
    }
}
