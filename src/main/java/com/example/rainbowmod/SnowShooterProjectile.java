package com.example.rainbowmod;

import com.example.rainbowmod.network.ModNetwork;
import com.example.rainbowmod.network.SnowCoverPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PacketDistributor;

public class SnowShooterProjectile extends ThrowableItemProjectile {
    public SnowShooterProjectile(EntityType<? extends SnowShooterProjectile> type, Level level) {
        super(type, level);
    }

    public SnowShooterProjectile(Level level, LivingEntity owner, boolean ice, boolean volley) {
        super(RainbowMod.SNOW_PROJECTILE.get(), owner, level);
        getPersistentData().putBoolean("ice", ice);
        getPersistentData().putBoolean("volley", volley);
        setItem(new ItemStack(ice ? Items.PACKED_ICE : Items.SNOWBALL));
    }

    private boolean isIce() {
        return getPersistentData().getBoolean("ice");
    }

    @Override
    protected Item getDefaultItem() {
        return getPersistentData().getBoolean("ice") ? Items.PACKED_ICE : Items.SNOWBALL;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (level() instanceof ServerLevel serverLevel && hit.getEntity() instanceof LivingEntity target
                && target != getOwner()) {
            if (isIce()) {
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                        35, target.getBbWidth() * 0.7, target.getBbHeight() * 0.45,
                        target.getBbWidth() * 0.7, 0.025);
                target.addEffect(new MobEffectInstance(RainbowMod.ICE_SHELL.get(), 80, 0, false, false, false));
                if (serverLevel.random.nextFloat() < 0.3f) {
                    target.addEffect(new MobEffectInstance(RainbowMod.ICE_FREEZE.get(), 100, 0, false, true, true));
                }
            } else {
                boolean volley = getPersistentData().getBoolean("volley");
                float damage = volley ? 2.0f : 1.0f;
                DamageSource source = serverLevel.damageSources().thrown(this, getOwner());
                target.hurt(source, damage);
                if (volley && target instanceof ServerPlayer player && serverLevel.random.nextFloat() < 0.4f) {
                    player.addEffect(new MobEffectInstance(RainbowMod.SNOW_COVER.get(), 100, 0, false, false, false));
                    player.getPersistentData().putLong("rainbowmod_snow_cover_until",
                            serverLevel.getGameTime() + 100);
                    ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SnowCoverPacket(100));
                }
            }
        }
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (isIce() && level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, hit.getLocation().x, hit.getLocation().y,
                    hit.getLocation().z, 14, 0.3, 0.3, 0.3, 0.02);
        }
        discard();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
