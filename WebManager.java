package com.example.rainbowmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Серверная логика паутины: выстрел (временная паутина) и полёт на ней (как крюк). */
public final class WebManager {
    private static final Map<UUID, Swing> SWINGS = new HashMap<>();
    private static final List<Pending> PENDING = new ArrayList<>();

    private record Swing(Vec3 anchor, long end) {}

    private static final class Pending {
        final ServerLevel level;
        final BlockPos pos;
        final long time;

        Pending(ServerLevel level, BlockPos pos, long time) {
            this.level = level;
            this.pos = pos;
            this.time = time;
        }
    }

    private WebManager() {}

    // ---------------- Выстрел ----------------

    public static boolean shoot(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        double range = 40.0;
        Vec3 start = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        Vec3 end = start.add(look.scale(range));

        BlockHitResult bhr = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        double blockDistSq = bhr.getType() == HitResult.Type.MISS
                ? Double.MAX_VALUE : bhr.getLocation().distanceToSqr(start);

        AABB box = p.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        EntityHitResult ehr = ProjectileUtil.getEntityHitResult(level, p, start, end, box,
                e -> !e.isSpectator() && e.isPickable());

        Vec3 hit;
        if (ehr != null && ehr.getLocation().distanceToSqr(start) < blockDistSq) {
            hit = ehr.getLocation();
            Entity target = ehr.getEntity();
            BlockPos feet = target.blockPosition();
            placeWeb(level, feet);
            placeWeb(level, feet.above());
            if (target instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
            }
        } else if (bhr.getType() != HitResult.Type.MISS) {
            hit = bhr.getLocation();
            placeWeb(level, bhr.getBlockPos().relative(bhr.getDirection()));
        } else {
            hit = end;
        }

        // след выстрела
        Vec3 from = start.add(0, -0.25, 0);
        Vec3 dir = hit.subtract(from);
        double len = dir.length();
        if (len > 0.5) {
            Vec3 step = dir.normalize();
            for (double d = 1.0; d < len; d += 0.8) {
                Vec3 pt = from.add(step.scale(d));
                level.sendParticles(ParticleTypes.CLOUD, pt.x, pt.y, pt.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        level.playSound(null, p.blockPosition(), SoundEvents.SLIME_BLOCK_PLACE, SoundSource.PLAYERS, 1.0f, 1.6f);
        return true;
    }

    private static void placeWeb(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos).isAir()) {
            level.setBlock(pos, Blocks.COBWEB.defaultBlockState(), 3);
            PENDING.add(new Pending(level, pos.immutable(), level.getGameTime() + 200));
        }
    }

    /** Выстрелянная паутина исчезает через 10 секунд. */
    public static void tickServer() {
        if (PENDING.isEmpty()) return;
        Iterator<Pending> it = PENDING.iterator();
        while (it.hasNext()) {
            Pending pd = it.next();
            if (pd.level.getGameTime() >= pd.time) {
                if (pd.level.getBlockState(pd.pos).is(Blocks.COBWEB)) {
                    pd.level.removeBlock(pd.pos, false);
                }
                it.remove();
            }
        }
    }

    // ---------------- Полёт ----------------

    public static void toggleSwing(ServerPlayer p) {
        if (SWINGS.remove(p.getUUID()) != null) return;
        ServerLevel level = p.serverLevel();
        Vec3 start = p.getEyePosition();
        Vec3 end = start.add(p.getLookAngle().scale(45.0));
        BlockHitResult bhr = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (bhr.getType() == HitResult.Type.MISS) return;
        SWINGS.put(p.getUUID(), new Swing(bhr.getLocation(), level.getGameTime() + 100));
        level.playSound(null, p.blockPosition(), SoundEvents.SLIME_BLOCK_PLACE, SoundSource.PLAYERS, 1.0f, 1.2f);
    }

    public static void stopSwing(ServerPlayer p) {
        SWINGS.remove(p.getUUID());
    }

    private static boolean holdingWeb(ServerPlayer p) {
        return p.getMainHandItem().getItem() instanceof WebItem
                || p.getOffhandItem().getItem() instanceof WebItem;
    }

    public static void tickPlayer(ServerPlayer p) {
        if (SWINGS.isEmpty()) return;
        Swing s = SWINGS.get(p.getUUID());
        if (s == null) return;
        ServerLevel level = p.serverLevel();
        if (p.isShiftKeyDown() || p.isSpectator() || !p.isAlive()
                || level.getGameTime() >= s.end() || !holdingWeb(p)) {
            SWINGS.remove(p.getUUID());
            return;
        }
        Vec3 center = p.getBoundingBox().getCenter();
        Vec3 to = s.anchor().subtract(center);
        double dist = to.length();
        if (dist < 2.0) {
            SWINGS.remove(p.getUUID());
            return;
        }
        Vec3 motion = p.getDeltaMovement().add(to.normalize().scale(0.13));
        double max = 1.5;
        if (motion.lengthSqr() > max * max) motion = motion.normalize().scale(max);
        p.setDeltaMovement(motion);
        p.hurtMarked = true;
        p.resetFallDistance();

        if (level.getGameTime() % 2 == 0) {
            Vec3 from = center.add(0, 0.3, 0);
            Vec3 step = s.anchor().subtract(from).normalize();
            for (double d = 0.5; d < dist; d += 1.2) {
                Vec3 pt = from.add(step.scale(d));
                level.sendParticles(ParticleTypes.CLOUD, pt.x, pt.y, pt.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }
}
