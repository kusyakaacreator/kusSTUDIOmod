package com.example.rainbowmod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

/** Меч павшего короля: вокруг витает пыль. ПКМ — выбор способности, ЛКМ — применение. */
public class FallenKingSwordItem extends SwordItem implements LeftClickItem {
    public static final String MODE_TAG = "FallenMode";
    public static final int SUMMON = 0;
    public static final int INFECT = 1;
    private static final DustParticleOptions DUST = new DustParticleOptions(new Vector3f(0.45f, 0.4f, 0.35f), 1.0f);
    private static final DustParticleOptions SICK = new DustParticleOptions(new Vector3f(0.45f, 0.75f, 0.1f), 1.2f);

    public FallenKingSwordItem(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    public static int getMode(ItemStack stack) {
        return stack.hasTag() ? Math.floorMod(stack.getTag().getInt(MODE_TAG), 2) : 0;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (selected && level instanceof ServerLevel serverLevel && entity.tickCount % 3 == 0) {
            serverLevel.sendParticles(ParticleTypes.ASH, entity.getX(), entity.getY() + 1.1, entity.getZ(),
                    3, 0.45, 0.5, 0.45, 0.02);
            serverLevel.sendParticles(DUST, entity.getX(), entity.getY() + 1.0, entity.getZ(),
                    2, 0.5, 0.5, 0.5, 0.01);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.example.rainbowmod.client.ModeSelectScreen.open(3));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void onLeftClick(ServerPlayer player, ItemStack stack) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        if (getMode(stack) == SUMMON) summon(player);
        else infect(player);
    }

    private void summon(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        LivingEntity target = RayTargets.find(player, 30.0);
        if (target == null) target = player.getLastHurtMob();
        if (target != null && !target.isAlive()) target = null;
        double yaw = Math.toRadians(player.getYRot());
        double sideX = Math.cos(yaw);
        double sideZ = Math.sin(yaw);
        for (int i = 0; i < 2; i++) {
            double sign = i == 0 ? 1.8 : -1.8;
            FallenKnight knight = new FallenKnight(RainbowMod.FALLEN_KNIGHT.get(), level);
            knight.moveTo(player.getX() + sideX * sign, player.getY(), player.getZ() + sideZ * sign,
                    player.getYRot(), 0.0f);
            knight.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                    new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
            knight.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0.0f);
            knight.setPersistenceRequired();
            knight.setOwner(player);
            if (target != null) knight.setTarget(target);
            level.addFreshEntity(knight);
            knight.startEmerging();
        }
        player.getCooldowns().addCooldown(this, 20 * 50);
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.5f, 1.6f);
        level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 0.3, player.getZ(), 30, 1.6, 0.2, 1.6, 0.03);
        player.displayClientMessage(Component.translatable("message.rainbowmod.knights_risen"), true);
    }

    private void infect(ServerPlayer player) {
        LivingEntity target = RayTargets.find(player, 5.0);
        if (target == null) {
            player.displayClientMessage(Component.translatable("message.rainbowmod.no_target"), true);
            return;
        }
        ServerLevel level = player.serverLevel();
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20 * 6, 0));
        target.addEffect(new MobEffectInstance(MobEffects.POISON, 20 * 8, 0));
        target.addEffect(new MobEffectInstance(RainbowMod.INFECTED.get(), 20 * 30, 0));
        if (target.getHealth() > target.getMaxHealth()) target.setHealth(target.getMaxHealth());
        player.getCooldowns().addCooldown(this, 20 * 5);
        level.sendParticles(SICK, target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(),
                40, 0.4, 0.5, 0.4, 0.04);
        level.playSound(null, target.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.PLAYERS, 0.8f, 0.5f);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rainbowmod.fallen_king_sword"));
        tooltip.add(Component.translatable(getMode(stack) == SUMMON
                ? "mode.rainbowmod.fallen_summon" : "mode.rainbowmod.fallen_infect"));
    }
}
