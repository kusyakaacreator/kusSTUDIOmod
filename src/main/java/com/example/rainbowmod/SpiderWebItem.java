package com.example.rainbowmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Паутина.
 * ПКМ — переключить режим (0 = выстрел паутиной, 1 = полёт на паутине).
 * ЛКМ — выполнить действие выбранного режима.
 */
public class SpiderWebItem extends Item implements LeftClickItem {
    public static final String MODE_TAG = "WebMode";
    private static final double RANGE = 40.0;

    public SpiderWebItem(Properties properties) {
        super(properties);
    }

    public static int getMode(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt(MODE_TAG) : 0;
    }

    public static void toggleMode(ItemStack stack) {
        stack.getOrCreateTag().putInt(MODE_TAG, 1 - getMode(stack));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            toggleMode(stack);
            player.displayClientMessage(Component.translatable(getMode(stack) == 1
                    ? "message.rainbowmod.web_swing" : "message.rainbowmod.web_shoot"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void onLeftClick(ServerPlayer player, ItemStack stack) {
        act(player.serverLevel(), player, stack);
    }

    private void act(ServerLevel level, Player player, ItemStack stack) {
        if (player.getCooldowns().isOnCooldown(this)) return;

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(RANGE));

        BlockHitResult blockHit = level.clip(
                new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 point = null;
        Entity target = null;
        double best = RANGE * RANGE;
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            point = blockHit.getLocation();
            best = eye.distanceToSqr(point);
        }
        AABB box = player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                level, player, eye, end, box, e -> !e.isSpectator() && e.isPickable());
        if (entityHit != null && eye.distanceToSqr(entityHit.getLocation()) < best) {
            target = entityHit.getEntity();
            point = entityHit.getLocation();
        }
        if (point == null) return;

        // Нить паутины от игрока до цели
        Vec3 dir = point.subtract(eye);
        double len = dir.length();
        Vec3 step = dir.normalize();
        for (double d = 1.0; d < len; d += 0.8) {
            Vec3 p = eye.add(step.scale(d));
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.COBWEB)),
                    p.x, p.y - 0.2, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }

        if (getMode(stack) == 1) {
            // Полёт: подтягиваемся к точке, куда попала паутина
            Vec3 from = player.position().add(0, player.getBbHeight() * 0.5, 0);
            Vec3 pull = point.subtract(from);
            double dist = pull.length();
            if (dist > 1.5) {
                Vec3 motion = pull.normalize().scale(Math.min(1.8, 0.6 + dist * 0.05));
                player.setDeltaMovement(motion.x, motion.y + 0.15, motion.z);
                player.hurtMarked = true;
                player.fallDistance = 0.0f;
                player.startFallFlying();
                player.getPersistentData().putInt("rainbowmod_web_flight", 12);
            }
        } else {
            // Выстрел: оставляем паутину на месте попадания
            BlockPos pos;
            if (target != null) {
                pos = target.blockPosition();
                if (target instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 5));
                    if (living instanceof Player) {
                        living.addEffect(new MobEffectInstance(RainbowMod.WEB_BIND.get(), 300, 0, false, false, true));
                    }
                }
            } else {
                pos = blockHit.getBlockPos().relative(blockHit.getDirection());
            }
            if (level.getBlockState(pos).isAir()) {
                level.setBlock(pos, RainbowMod.TEMPORARY_WEB.get().defaultBlockState(), 3);
            }
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SLIME_BLOCK_PLACE, SoundSource.PLAYERS, 1.0f, 1.3f);
        player.getCooldowns().addCooldown(this, 12);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getMode(stack) == 1
                ? "message.rainbowmod.web_swing" : "message.rainbowmod.web_shoot"));
        tooltip.add(Component.translatable("tooltip.rainbowmod.web"));
    }
}
