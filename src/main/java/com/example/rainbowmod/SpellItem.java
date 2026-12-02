package com.example.rainbowmod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

/** Заклинание: зажми ПКМ на 5 секунд и отпусти, чтобы выпустить. */
public class SpellItem extends Item {
    public static final int CHARGE_TICKS = 100;

    public SpellItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        int charged = getUseDuration(stack) - remaining;
        double progress = Math.min(1.0, charged / (double) CHARGE_TICKS);
        Vec3 look = entity.getLookAngle();
        Vec3 pos = entity.getEyePosition().add(look.scale(0.8)).add(0, -0.35, 0);
        float r = 0.55f + (float) progress * 0.4f;
        serverLevel.sendParticles(new DustParticleOptions(new Vector3f(r, 0.2f, 0.95f - (float) progress * 0.2f), 1.0f),
                pos.x, pos.y, pos.z, 2, 0.25, 0.25, 0.25, 0.0);
        if (charged % 10 == 0) {
            serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.x, pos.y, pos.z, 6, 0.4, 0.4, 0.4, 0.4);
        }
        if (charged == CHARGE_TICKS) {
            serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 0.8f, 1.4f);
            serverLevel.sendParticles(ParticleTypes.WITCH, pos.x, pos.y, pos.z, 20, 0.4, 0.4, 0.4, 0.1);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player player)) return;
        int charged = getUseDuration(stack) - remaining;
        if (charged < CHARGE_TICKS) {
            player.displayClientMessage(Component.translatable("message.rainbowmod.spell_not_ready"), true);
            return;
        }
        SpellProjectile projectile = new SpellProjectile(serverLevel, player);
        projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 1.7f, 0.0f);
        serverLevel.addFreshEntity(projectile);
        Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(1.0));
        serverLevel.sendParticles(ParticleTypes.WITCH, start.x, start.y, start.z, 30, 0.4, 0.4, 0.4, 0.15);
        serverLevel.sendParticles(ParticleTypes.ENCHANT, start.x, start.y, start.z, 30, 0.5, 0.5, 0.5, 0.6);
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1.0f, 1.0f);
        if (!player.getAbilities().instabuild) stack.shrink(1);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rainbowmod.spell"));
    }
}
