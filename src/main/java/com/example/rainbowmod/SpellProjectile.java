package com.example.rainbowmod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;

public class SpellProjectile extends ThrowableItemProjectile {
    private static final DustParticleOptions PURPLE = new DustParticleOptions(new Vector3f(0.55f, 0.2f, 0.95f), 1.3f);
    private static final DustParticleOptions MAGENTA = new DustParticleOptions(new Vector3f(0.95f, 0.15f, 0.75f), 1.3f);

    public SpellProjectile(EntityType<? extends SpellProjectile> type, Level level) {
        super(type, level);
    }

    public SpellProjectile(Level level, LivingEntity owner) {
        super(RainbowMod.SPELL_PROJECTILE.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return RainbowMod.SPELL.get();
    }

    @Override
    protected float getGravity() {
        return 0.005f;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel serverLevel && !isRemoved()) {
            serverLevel.sendParticles(tickCount % 2 == 0 ? PURPLE : MAGENTA, getX(), getY(), getZ(), 4, 0.15, 0.15, 0.15, 0.01);
            serverLevel.sendParticles(ParticleTypes.WITCH, getX(), getY(), getZ(), 2, 0.2, 0.2, 0.2, 0.02);
            serverLevel.sendParticles(ParticleTypes.ENCHANT, getX(), getY(), getZ(), 2, 0.3, 0.3, 0.3, 0.3);
            if (tickCount > 80) discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (level() instanceof ServerLevel serverLevel && hit.getEntity() instanceof LivingEntity target
                && target != getOwner()) {
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120, 0));
            target.setSecondsOnFire(5);
            target.hurt(serverLevel.damageSources().indirectMagic(this, getOwner()), 2.0f);
            burst(serverLevel, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
        }
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (level() instanceof ServerLevel serverLevel) {
            burst(serverLevel, hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
        }
        discard();
    }

    private void burst(ServerLevel level, double x, double y, double z) {
        level.sendParticles(PURPLE, x, y, z, 30, 0.5, 0.5, 0.5, 0.05);
        level.sendParticles(MAGENTA, x, y, z, 30, 0.5, 0.5, 0.5, 0.05);
        level.sendParticles(ParticleTypes.WITCH, x, y, z, 25, 0.6, 0.6, 0.6, 0.1);
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 12, 0.35, 0.35, 0.35, 0.04);
        level.playSound(null, x, y, z, SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1.0f, 1.2f);
        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.4f, 1.6f);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
