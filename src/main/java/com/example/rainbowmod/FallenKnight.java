package com.example.rainbowmod;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/** Павший рыцарь: ходит как мертвец, вылезает из-под земли, при смерти проваливается под землю. */
public class FallenKnight extends Zombie {
    private static final EntityDataAccessor<Integer> DEATH_VARIANT =
            SynchedEntityData.defineId(FallenKnight.class, EntityDataSerializers.INT);
    private static final int EMERGE_TICKS = 24;
    private static final int LIFETIME = 20 * 45;

    private UUID ownerId;
    private int emerge;
    private double groundY;

    public FallenKnight(EntityType<? extends FallenKnight> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 26.0)
                .add(Attributes.ATTACK_DAMAGE, 4.5)
                .add(Attributes.MOVEMENT_SPEED, 0.24);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DEATH_VARIANT, 0);
    }

    public int getDeathVariant() {
        return entityData.get(DEATH_VARIANT);
    }

    public void setOwner(LivingEntity owner) {
        ownerId = owner.getUUID();
    }

    /** Запускает анимацию «вылезает из-под земли». */
    public void startEmerging() {
        groundY = getY();
        emerge = EMERGE_TICKS;
        noPhysics = true;
        setNoAi(true);
        setPos(getX(), groundY - 2.0, getZ());
    }

    @Override
    protected void addBehaviourGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                e -> e instanceof Enemy && !(e instanceof FallenKnight)));
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        setDropChance(EquipmentSlot.MAINHAND, 0.0f);
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof FallenKnight || target instanceof JesterMinion) return false;
        if (ownerId != null && ownerId.equals(target.getUUID())) return false;
        return super.canAttack(target);
    }

    @Override
    public void tick() {
        if (emerge > 0) {
            emerge--;
            setPos(getX(), groundY - 2.0 + 2.0 * (EMERGE_TICKS - emerge) / EMERGE_TICKS, getZ());
            setDeltaMovement(0, 0, 0);
            if (level() instanceof ServerLevel serverLevel) {
                BlockState below = level().getBlockState(blockPosition().below());
                if (!below.isAir()) {
                    serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below),
                            getX(), groundY + 0.1, getZ(), 4, 0.35, 0.05, 0.35, 0.05);
                }
            }
            if (emerge == 0) {
                noPhysics = false;
                setNoAi(false);
                setPos(getX(), groundY, getZ());
            }
        }
        super.tick();
        if (!level().isClientSide() && isAlive()) {
            if (tickCount > LIFETIME) {
                kill();
            } else if (emerge == 0 && tickCount % 10 == 0) {
                chooseTarget();
            }
        }
    }

    private void chooseTarget() {
        if (ownerId == null || !(level() instanceof ServerLevel serverLevel)) return;
        if (!(serverLevel.getEntity(ownerId) instanceof Player owner)) return;
        LivingEntity current = getTarget();
        if (current != null && current.isAlive()) return;
        LivingEntity wanted = owner.getLastHurtMob();
        if (wanted == null || !wanted.isAlive()) wanted = owner.getLastHurtByMob();
        if (wanted != null && wanted.isAlive() && canAttack(wanted)) {
            setTarget(wanted);
        } else if (distanceToSqr(owner) > 64.0) {
            getNavigation().moveTo(owner, 1.1);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!isDeadOrDying()) {
            int variant = random.nextInt(2);
            entityData.set(DEATH_VARIANT, variant);
            if (variant == 1) setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        super.die(source);
    }

    @Override
    protected void tickDeath() {
        if (level() instanceof ServerLevel serverLevel) {
            if (getDeathVariant() == 1) {
                serverLevel.sendParticles(ParticleTypes.LAVA, getX(), getY() + 0.2, getZ(), 2, 0.3, 0.05, 0.3, 0.0);
                serverLevel.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.1, getZ(), 2, 0.3, 0.05, 0.3, 0.01);
                if (deathTime == 1) {
                    serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.LAVA_EXTINGUISH,
                            SoundSource.HOSTILE, 1.0f, 0.6f);
                }
            } else {
                BlockState below = level().getBlockState(blockPosition().below());
                if (!below.isAir()) {
                    serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below),
                            getX(), getY() + 0.1, getZ(), 4, 0.3, 0.05, 0.3, 0.05);
                }
            }
        }
        super.tickDeath();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerId != null) tag.putUUID("Owner", ownerId);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) ownerId = tag.getUUID("Owner");
    }
}
