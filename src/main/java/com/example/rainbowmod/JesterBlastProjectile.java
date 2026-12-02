package com.example.rainbowmod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;


/** Снаряд с взрывом без разрушения блоков: конфетти-залп и голова Джестера. */
public class JesterBlastProjectile extends ThrowableItemProjectile {
    public enum Kind {
        CONFETTI(5.0f, 3.0, 40),
        HEAD(14.0f, 4.5, 70);

        final float damage;
        final double radius;
        final int life;

        Kind(float damage, double radius, int life) {
            this.damage = damage;
            this.radius = radius;
            this.life = life;
        }
    }

    private static final float[][] COLORS = {
            {1.0f, 0.2f, 0.25f}, {1.0f, 0.85f, 0.1f}, {0.2f, 0.8f, 0.3f},
            {0.2f, 0.5f, 1.0f}, {0.9f, 0.3f, 0.9f}};

    private Kind kind = Kind.CONFETTI;

    public JesterBlastProjectile(EntityType<? extends JesterBlastProjectile> type, Level level) {
        super(type, level);
    }

    public JesterBlastProjectile(Level level, LivingEntity owner, Kind kind) {
        super(kind == Kind.HEAD ? RainbowMod.JESTER_HEAD_PROJECTILE.get() : RainbowMod.CONFETTI_PROJECTILE.get(),
                owner, level);
        this.kind = kind;
    }

    public static JesterBlastProjectile confetti(EntityType<? extends JesterBlastProjectile> type, Level level) {
        JesterBlastProjectile p = new JesterBlastProjectile(type, level);
        p.kind = Kind.CONFETTI;
        return p;
    }

    public static JesterBlastProjectile head(EntityType<? extends JesterBlastProjectile> type, Level level) {
        JesterBlastProjectile p = new JesterBlastProjectile(type, level);
        p.kind = Kind.HEAD;
        return p;
    }

    @Override
    protected Item getDefaultItem() {
        return kind == Kind.HEAD ? RainbowMod.JESTER_HEAD_ITEM.get() : RainbowMod.CONFETTI_ITEM.get();
    }

    @Override
    protected float getGravity() {
        return kind == Kind.HEAD ? 0.0f : 0.02f;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel serverLevel && !isRemoved()) {
            float[] c = COLORS[random.nextInt(COLORS.length)];
            serverLevel.sendParticles(new DustParticleOptions(new Vector3f(c[0], c[1], c[2]), 1.2f),
                    getX(), getY(), getZ(), kind == Kind.HEAD ? 6 : 3, 0.2, 0.2, 0.2, 0.02);
            if (kind == Kind.HEAD) {
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 2, 0.2, 0.2, 0.2, 0.01);
            }
            if (tickCount > kind.life) explode(serverLevel);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (hit.getEntity() == getOwner()) return;
        if (level() instanceof ServerLevel serverLevel) explode(serverLevel);
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (level() instanceof ServerLevel serverLevel) explode(serverLevel);
    }

    @Override
    protected void onHit(HitResult result) {
        if (result instanceof EntityHitResult entityHit && entityHit.getEntity() == getOwner()) return;
        super.onHit(result);
    }

    private void explode(ServerLevel level) {
        if (isRemoved()) return;
        double x = getX();
        double y = getY();
        double z = getZ();
        AABB area = new AABB(x - kind.radius, y - kind.radius, z - kind.radius,
                x + kind.radius, y + kind.radius, z + kind.radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != getOwner() && e.isAlive() && !(e instanceof JesterMinion))) {
            double dist = Math.sqrt(target.distanceToSqr(x, y, z));
            float scale = (float) Math.max(0.4, 1.0 - dist / (kind.radius + 1.0));
            target.hurt(level.damageSources().explosion(this, getOwner()), kind.damage * scale);
            target.knockback(0.8 * scale, x - target.getX(), z - target.getZ());
        }
        for (int i = 0; i < COLORS.length; i++) {
            float[] c = COLORS[i];
            level.sendParticles(new DustParticleOptions(new Vector3f(c[0], c[1], c[2]), 1.5f),
                    x, y, z, kind == Kind.HEAD ? 40 : 24, kind.radius * 0.35, kind.radius * 0.35, kind.radius * 0.35, 0.1);
        }
        level.sendParticles(ParticleTypes.FIREWORK, x, y, z, 30, 0.6, 0.6, 0.6, 0.15);
        level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, kind == Kind.HEAD ? 3 : 1, 0.4, 0.4, 0.4, 0.0);
        level.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.4f, 0.9f);
        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.9f, 1.3f);
        discard();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
