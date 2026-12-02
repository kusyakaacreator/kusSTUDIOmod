package com.example.rainbowmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.UUID;

/** Приспешник Джестера: маленький забавный человечек (0 — кабанчик, 1 — жаба, 2 — ящерица). */
public class JesterMinion extends PathfinderMob {
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(JesterMinion.class, EntityDataSerializers.INT);
    private static final int LIFETIME = 20 * 40;

    private UUID ownerId;

    public JesterMinion(EntityType<? extends JesterMinion> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 2.5)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(VARIANT, 0);
    }

    public int getVariant() {
        return Math.floorMod(entityData.get(VARIANT), 3);
    }

    public void setVariant(int variant) {
        entityData.set(VARIANT, variant);
    }

    public void setOwner(LivingEntity owner) {
        ownerId = owner.getUUID();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(2, new FollowOwnerGoal(this));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.9));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6.0f));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                e -> e instanceof Enemy && !(e instanceof FallenKnight)));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof JesterMinion || target instanceof FallenKnight) return false;
        if (ownerId != null && ownerId.equals(target.getUUID())) return false;
        return super.canAttack(target);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 0.85f;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel serverLevel && isAlive()) {
            if (tickCount > LIFETIME) {
                serverLevel.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.5, getZ(), 12, 0.3, 0.4, 0.3, 0.02);
                discard();
            } else if (tickCount % 10 == 0 && getTarget() == null && ownerId != null
                    && serverLevel.getEntity(ownerId) instanceof Player owner) {
                LivingEntity wanted = owner.getLastHurtMob();
                if (wanted == null || !wanted.isAlive()) wanted = owner.getLastHurtByMob();
                if (wanted != null && wanted.isAlive() && canAttack(wanted)) setTarget(wanted);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return switch (getVariant()) {
            case 0 -> SoundEvents.PIG_AMBIENT;
            case 1 -> SoundEvents.FROG_AMBIENT;
            default -> SoundEvents.AXOLOTL_IDLE_AIR;
        };
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return switch (getVariant()) {
            case 0 -> SoundEvents.PIG_HURT;
            case 1 -> SoundEvents.FROG_HURT;
            default -> SoundEvents.AXOLOTL_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (getVariant()) {
            case 0 -> SoundEvents.PIG_DEATH;
            case 1 -> SoundEvents.FROG_DEATH;
            default -> SoundEvents.AXOLOTL_DEATH;
        };
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", getVariant());
        if (ownerId != null) tag.putUUID("Owner", ownerId);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setVariant(tag.getInt("Variant"));
        if (tag.hasUUID("Owner")) ownerId = tag.getUUID("Owner");
    }

    private static class FollowOwnerGoal extends Goal {
        private final JesterMinion minion;

        FollowOwnerGoal(JesterMinion minion) {
            this.minion = minion;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        private Player owner() {
            if (minion.ownerId == null || !(minion.level() instanceof ServerLevel level)) return null;
            return level.getEntity(minion.ownerId) instanceof Player p ? p : null;
        }

        @Override
        public boolean canUse() {
            Player owner = owner();
            return owner != null && minion.getTarget() == null && minion.distanceToSqr(owner) > 25.0;
        }

        @Override
        public boolean canContinueToUse() {
            Player owner = owner();
            return owner != null && minion.getTarget() == null && minion.distanceToSqr(owner) > 6.0;
        }

        @Override
        public void tick() {
            Player owner = owner();
            if (owner != null) minion.getNavigation().moveTo(owner, 1.2);
        }
    }
}
