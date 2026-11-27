package net.satisfy.griffins_and_roosts.core.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.griffins_and_roosts.core.registry.EntityTypeRegistry;
import net.satisfy.griffins_and_roosts.core.registry.ObjectRegistry;

public class GriffinFlare extends ThrowableItemProjectile {
    private static final double ASCENT_SPEED = 1.4;
    private static final double FORWARD_SPEED = 0.3;
    private static final double ARC_GRAVITY = 0.03;
    private static final double DIVE_GRAVITY = 0.006;
    private static final double DIVE_SPEED = -0.1;
    private static final int MAX_AGE = 20 * 40;
    private static final EntityDataAccessor<Boolean> BURST = SynchedEntityData.defineId(GriffinFlare.class, EntityDataSerializers.BOOLEAN);

    public GriffinFlare(EntityType<? extends GriffinFlare> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public GriffinFlare(Level level, LivingEntity owner) {
        super(EntityTypeRegistry.GRIFFIN_FLARE.get(), owner, level);
        setNoGravity(true);
        setPos(owner.getX(), owner.getEyeY(), owner.getZ());
        Vec3 forward = new Vec3(owner.getLookAngle().x, 0.0, owner.getLookAngle().z);
        forward = forward.lengthSqr() < 1.0E-4 ? Vec3.ZERO : forward.normalize().scale(FORWARD_SPEED);
        setDeltaMovement(forward.x, ASCENT_SPEED, forward.z);
    }

    public static void launch(Level level, LivingEntity owner) {
        level.addFreshEntity(new GriffinFlare(level, owner));
        level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.6F, 1.8F);
        level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 3.0F, 0.9F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BURST, false);
    }

    @Override
    protected Item getDefaultItem() {
        return ObjectRegistry.FLARE_GUN.get();
    }

    public boolean isBurst() {
        return entityData.get(BURST);
    }

    @Override
    public void tick() {
        super.tick();
        Level level = level();
        if (level.isClientSide()) {
            spawnTrail(level);
            return;
        }
        Vec3 motion = getDeltaMovement();
        if (!isBurst()) {
            setDeltaMovement(motion.x, motion.y - ARC_GRAVITY, motion.z);
            if (motion.y <= 0.0) {
                burst((ServerLevel) level);
            }
        } else {
            setDeltaMovement(motion.x * 0.97, Math.max(DIVE_SPEED, motion.y - DIVE_GRAVITY), motion.z * 0.97);
        }
        if (tickCount > MAX_AGE || isInWater()) {
            discard();
        }
    }

    private void spawnTrail(Level level) {
        if (isBurst()) {
            level.addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0.0, -0.02, 0.0);
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.LAVA, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
            }
            if (random.nextInt(2) == 0) {
                level.addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.2, getZ(), 0.0, 0.03, 0.0);
            }
        } else {
            level.addParticle(ParticleTypes.FIREWORK, getX(), getY() - 0.3, getZ(), random.nextGaussian() * 0.03, -0.1, random.nextGaussian() * 0.03);
            level.addParticle(ParticleTypes.SMOKE, getX(), getY() - 0.3, getZ(), 0.0, 0.0, 0.0);
        }
    }

    private void burst(ServerLevel level) {
        entityData.set(BURST, true);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_BLAST_FAR, SoundSource.PLAYERS, 4.0F, 0.8F);
        level.sendParticles(ParticleTypes.FLASH, getX(), getY(), getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 40, 0.4, 0.4, 0.4, 0.15);
    }

    @Override
    protected void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.ENTITY) {
            return;
        }
        super.onHit(result);
        if (!level().isClientSide()) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.5F, 1.2F);
            discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Burst", isBurst());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BURST, tag.getBoolean("Burst"));
    }
}
