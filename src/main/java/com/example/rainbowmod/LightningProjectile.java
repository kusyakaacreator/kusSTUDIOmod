package com.example.rainbowmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
    protected void onHitEntity(EntityHitResult hit) {
        strike(hit.getEntity().getX(), hit.getEntity().getY(), hit.getEntity().getZ());
        super.onHitEntity(hit);
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        strike(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
        super.onHitBlock(hit);
    }

    private void strike(double x, double y, double z) {
        if (level().isClientSide()) return;
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y + 0.5, z, 28, 0.55, 0.8, 0.55, 0.2);
            net.minecraft.world.entity.LightningBolt bolt =
                    net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(serverLevel);
            if (bolt != null) {
                bolt.moveTo(x, y, z);
                if (getOwner() instanceof ServerPlayer player) bolt.setCause(player);
                serverLevel.addFreshEntity(bolt);
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
