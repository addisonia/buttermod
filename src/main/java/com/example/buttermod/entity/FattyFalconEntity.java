package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class FattyFalconEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_DIVING = SynchedEntityData.defineId(FattyFalconEntity.class,
            EntityDataSerializers.BOOLEAN);

    public FattyFalconEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 22.0)
                .add(Attributes.FLYING_SPEED, 0.72)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.ATTACK_DAMAGE, 8.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DIVING, false);
    }

    public boolean isDiving() {
        return this.entityData.get(DATA_DIVING);
    }

    public void setDiving(boolean diving) {
        this.entityData.set(DATA_DIVING, diving);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SoarAndHuntSlugsGoal(this));
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isControlledByLocalInstance()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.94));
        }
        this.calculateEntityAnimation(false);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.FATTY_FALCON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.FATTY_FALCON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.FATTY_FALCON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.35F + this.random.nextFloat() * 0.18F;
    }

    @Override
    protected float getSoundVolume() {
        return 0.75F;
    }

    @org.jetbrains.annotations.Nullable
    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty,
            MobSpawnType spawnType,
            @org.jetbrains.annotations.Nullable net.minecraft.world.entity.SpawnGroupData spawnData) {
        double liftY = Math.min(this.getY() + 18.0 + level.getRandom().nextDouble() * 10.0,
                level.getMaxBuildHeight() - 16.0);
        this.setPos(this.getX(), liftY, this.getZ());
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return distanceToClosestPlayer > 144.0 * 144.0;
    }

    public static boolean canFalconSpawn(EntityType<FattyFalconEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) != 0 || pos.getY() < 68 || !level.isEmptyBlock(pos) || !level.canSeeSky(pos)) {
            return false;
        }
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            return serverLevel.getEntitiesOfClass(
                    FattyFalconEntity.class, new AABB(pos).inflate(96.0)).isEmpty();
        }
        return true;
    }

    /**
     * Circles high above terrain like a golden eagle, occasionally diving to hunt
     * Butter Slugs.
     */
    private static class SoarAndHuntSlugsGoal extends Goal {
        private final FattyFalconEntity falcon;
        private double anchorX;
        private double anchorZ;
        private double orbitAngle;
        private double orbitRadius = 18.0;
        private double cruiseAltitude = 24.0;
        private int huntCooldown = 220;
        private int diveTimer = 0;
        @Nullable
        private ButterSlugEntity prey;

        public SoarAndHuntSlugsGoal(FattyFalconEntity falcon) {
            this.falcon = falcon;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public void start() {
            this.anchorX = this.falcon.getX();
            this.anchorZ = this.falcon.getZ();
            this.orbitAngle = this.falcon.getRandom().nextDouble() * Math.PI * 2.0;
            this.orbitRadius = 15.0 + this.falcon.getRandom().nextDouble() * 14.0;
            this.cruiseAltitude = 18.0 + this.falcon.getRandom().nextDouble() * 14.0;
        }

        @Override
        public void tick() {
            // 1. Active swoop on a Butter Slug
            if (this.prey != null) {
                this.diveTimer++;
                if (!this.prey.isAlive() || this.diveTimer > 120
                        || this.falcon.distanceToSqr(this.prey) > 52.0 * 52.0) {
                    this.prey = null;
                    this.falcon.setDiving(false);
                    this.huntCooldown = 320 + this.falcon.getRandom().nextInt(260);
                    return;
                }

                this.falcon.setDiving(true);
                Vec3 toPrey = this.prey.getBoundingBox().getCenter().subtract(this.falcon.position());
                double dist = toPrey.length();
                if (dist > 0.1) {
                    Vec3 dir = toPrey.scale(1.0 / dist);
                    this.falcon.setDeltaMovement(this.falcon.getDeltaMovement().lerp(dir.scale(0.68), 0.25));
                    faceVelocity(dir);
                }

                if (dist <= 1.8) {
                    this.prey.hurt(this.falcon.damageSources().mobAttack(this.falcon), 8.0F);
                    this.falcon.playSound(ModSounds.FATTY_FALCON_AMBIENT, 1.0F, 1.25F);
                    // Pull back up strongly after striking
                    this.falcon.setDeltaMovement(this.falcon.getDeltaMovement().x, 0.45,
                            this.falcon.getDeltaMovement().z);
                    this.prey = null;
                    this.falcon.setDiving(false);
                    this.huntCooldown = 380 + this.falcon.getRandom().nextInt(300);
                }
                return;
            }

            // 2. High-altitude soaring circle
            this.falcon.setDiving(false);
            this.orbitAngle += 0.024;
            if (this.falcon.tickCount % 240 == 0) {
                this.anchorX += (this.falcon.getRandom().nextDouble() - 0.5) * 28.0;
                this.anchorZ += (this.falcon.getRandom().nextDouble() - 0.5) * 28.0;
            }

            double targetX = this.anchorX + Math.cos(this.orbitAngle) * this.orbitRadius;
            double targetZ = this.anchorZ + Math.sin(this.orbitAngle) * this.orbitRadius;
            int groundY = this.falcon.level().getHeight(
                    Heightmap.Types.MOTION_BLOCKING, Mth.floor(targetX), Mth.floor(targetZ));
            double targetY = Mth.clamp(
                    Math.max(groundY, 64) + this.cruiseAltitude + Math.sin(this.orbitAngle * 2.0) * 3.0,
                    92.0, this.falcon.level().getMaxBuildHeight() - 18.0);

            Vec3 desired = new Vec3(targetX - this.falcon.getX(), targetY - this.falcon.getY(),
                    targetZ - this.falcon.getZ());
            if (desired.lengthSqr() > 0.25) {
                Vec3 dir = desired.normalize();
                this.falcon.setDeltaMovement(this.falcon.getDeltaMovement().lerp(dir.scale(0.42), 0.14));
                faceVelocity(dir);
            }

            // 3. Occasionally scan below for a Butter Slug to hunt
            if (this.huntCooldown > 0) {
                this.huntCooldown--;
            } else {
                List<ButterSlugEntity> slugs = this.falcon.level().getEntitiesOfClass(
                        ButterSlugEntity.class,
                        new AABB(this.falcon.blockPosition()).inflate(34.0, 42.0, 34.0),
                        ButterSlugEntity::isAlive);
                if (!slugs.isEmpty()) {
                    this.prey = slugs.stream()
                            .min(Comparator.comparingDouble(this.falcon::distanceToSqr))
                            .orElse(null);
                    this.diveTimer = 0;
                    if (this.prey != null) {
                        this.falcon.playSound(ModSounds.FATTY_FALCON_AMBIENT, 1.1F, 1.55F);
                    }
                } else {
                    this.huntCooldown = 140;
                }
            }
        }

        private void faceVelocity(Vec3 dir) {
            float yaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
            this.falcon.setYRot(yaw);
            this.falcon.yBodyRot = yaw;
            this.falcon.yHeadRot = yaw;
        }
    }
}