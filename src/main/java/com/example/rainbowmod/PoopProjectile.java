package com.example.rainbowmod;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.NetworkHooks;

public class PoopProjectile extends ThrowableItemProjectile {
    public PoopProjectile(EntityType<? extends PoopProjectile> type, Level level) {
        super(type, level);
    }

    public PoopProjectile(Level level, LivingEntity owner) {
        super(RainbowMod.POOP_PROJECTILE.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return RainbowMod.POOP.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (!level().isClientSide() && hit.getEntity() instanceof LivingEntity living) {
            living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.CONFUSION, 200, 0));
            if (level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SPIT,
                        living.getX(), living.getEyeY(), living.getZ(), 8, 0.25, 0.15, 0.25, 0.08);
            }
        }
        super.onHitEntity(hit);
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (!level().isClientSide()) {
            BlockPos splatPos = hit.getBlockPos().relative(hit.getDirection());
            if (level().getBlockState(splatPos).isAir()) {
                level().setBlock(splatPos, RainbowMod.POOP_SPLAT.get().defaultBlockState(), 3);
                level().playSound(null, splatPos, SoundEvents.SLIME_BLOCK_PLACE,
                        SoundSource.BLOCKS, 0.7f, 0.65f);
            }
        }
        super.onHitBlock(hit);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
