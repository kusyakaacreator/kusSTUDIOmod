package com.example.rainbowmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.NetworkHooks;

public class LightningProjectile extends ThrowableItemProjectile {
    public LightningProjectile(EntityType<? extends LightningProjectile> type, Level level) {
        super(type, level);
    }

    public LightningProjectile(Level level, LivingEntity owner) {
        super(RainbowMod.LIGHTNING_PROJECTILE.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return RainbowMod.LIGHTNING.get();
    }

    @Override
    protected float getGravity() {
        return 0.0f;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel serverLevel && !isRemoved()) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 3, 0.08, 0.08, 0.08, 0.02);
            if (tickCount > 12) discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (level() instanceof ServerLevel serverLevel && hit.getEntity() instanceof LivingEntity target
                && target != getOwner()) {
            target.hurt(serverLevel.damageSources().lightningBolt(), 6.0f);
            strike(serverLevel, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
        }
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (level() instanceof ServerLevel serverLevel) {
            strike(serverLevel, hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
        }
        discard();
    }

    private void strike(ServerLevel level, double x, double y, double z) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 40, 0.5, 0.6, 0.5, 0.25);
        level.sendParticles(ParticleTypes.FLASH, x, y, z, 1, 0, 0, 0, 0);
        level.playSound(null, x, y, z, net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_IMPACT,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.7f, 1.6f);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
