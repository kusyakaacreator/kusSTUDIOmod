package com.example.rainbowmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.core.particles.ParticleTypes;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BoxingGloveItem extends Item implements LeftClickItem {
    public static final String RANGE_TAG = "PunchRange";

    public BoxingGloveItem(Properties properties) {
        super(properties);
    }

    public static int getRange(ItemStack stack) {
        int storedRange = stack.hasTag() ? stack.getTag().getInt(RANGE_TAG) : 1;
        return Mth.clamp(storedRange, 1, 30);
    }

    public static void increaseRange(ItemStack stack) {
        stack.getOrCreateTag().putInt(RANGE_TAG, getRange(stack) % 30 + 1);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.example.rainbowmod.client.ModeSelectScreen.open(1));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void onLeftClick(ServerPlayer player, ItemStack stack) {
        ServerLevel serverLevel = player.serverLevel();
        if (!player.getCooldowns().isOnCooldown(this)) {
            Level level = serverLevel;
            Vec3 eye = player.getEyePosition();
            Vec3 end = eye.add(player.getLookAngle().scale(4.0));
            BlockHitResult blockHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, player));
            if (blockHit.getType() == HitResult.Type.BLOCK) end = blockHit.getLocation();
            AABB search = player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0);
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(serverLevel, player, eye, end, search,
                    entity -> entity instanceof LivingEntity living && living != player && living.isPickable());
            if (hit != null && hit.getEntity() instanceof LivingEntity target) {
                Vec3 direction = target.position().subtract(player.position());
                Vec3 horizontal = new Vec3(direction.x, 0, direction.z).normalize();
                double force = 0.24 + (getRange(stack) - 1) * 0.136;
                target.setDeltaMovement(horizontal.x * force, 0.2 + force * 0.08, horizontal.z * force);
                target.hurtMarked = true;
                if (target instanceof Player) {
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            RainbowMod.BOXING_STUN.get(), 60, 0, false, false, true));
                }
                serverLevel.sendParticles(ParticleTypes.CRIT,
                        target.getX(), target.getEyeY() + 0.25, target.getZ(),
                        10, 0.35, 0.2, 0.35, 0.12);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.8f, 0.8f);
            player.getCooldowns().addCooldown(this, 30);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rainbowmod.boxing_glove", getRange(stack)));
    }
}
