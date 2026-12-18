package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class StinkySpoonbillEntity extends Animal {
    private static final EntityDataAccessor<Boolean> DATA_FLYING = SynchedEntityData
            .defineId(StinkySpoonbillEntity.class, EntityDataSerializers.BOOLEAN);

    private int flightRequestTicks = 0;
    private double flockCenterX;
    private double flockCenterZ;
    private double flockTargetY;

    public StinkySpoonbillEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.FLYING_SPEED, 0.45);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLYING, false);
    }

    public boolean isFlying() {
        return this.entityData.get(DATA_FLYING);
    }

    public void setFlying(boolean flying) {
        this.entityData.set(DATA_FLYING, flying);
        this.setNoGravity(flying);
    }

    public void triggerFlockFlight(double centerX, double targetY, double centerZ, int duration) {
        if (this.isBaby() || this.isFlying()) {
            return;
        }
        this.flockCenterX = centerX;
        this.flockTargetY = targetY;
        this.flockCenterZ = centerZ;
        this.flightRequestTicks = duration;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.45));
        this.goalSelector.addGoal(2, new FlockFlyGoal(this));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.15, this::isFood, false));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.tickCount % 22 == 0) {
            this.level().addParticle(
                    ParticleTypes.SNEEZE,
                    this.getRandomX(0.6),
                    this.getY() + 0.65 + this.random.nextDouble() * 0.4,
                    this.getRandomZ(0.6),
                    0.0, 0.025, 0.0);
        }
        // Gentle flapping glide when descending back to the swamp
        if (!this.onGround() && !this.isFlying() && this.getDeltaMovement().y < -0.18) {
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x, vel.y * 0.65, vel.z);
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.RAW_BUTTERFISH)
                || stack.is(ModItems.BUTTERBALL)
                || stack.is(Items.COD);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.STINKY_SPOONBILL.create(level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.STINKY_SPOONBILL_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.STINKY_SPOONBILL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.STINKY_SPOONBILL_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.62F + this.random.nextFloat() * 0.14F;
    }

    public static boolean canSpoonbillSpawn(EntityType<StinkySpoonbillEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean swampGround = below.is(ModBlocks.MOLDY_BUTTER)
                || below.is(ModBlocks.MARGARINE_TURF)
                || below.is(ModBlocks.MARGARINE_SOIL)
                || below.is(ModBlocks.SOFT_BUTTER)
                || below.is(ModBlocks.BUTTER_BLOCK)
                || level.getFluidState(pos.below()).is(ModTags.Fluids.EXPIRED_BUTTER);
        return swampGround && level.getRawBrightness(pos, 0) > 6;
    }

    /**
     * Periodically takes off with nearby Spoonbills to circle in a loose flock over
     * the swamp.
     */
    private static class FlockFlyGoal extends Goal {
        private final StinkySpoonbillEntity bird;
        private int flightTicks;
        private int maxFlightTicks;
        private int cooldown = 160;
        private double orbitAngle;
        private double orbitRadius;
        private double heightOffset;

        public FlockFlyGoal(StinkySpoonbillEntity bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.bird.isBaby() || this.bird.isInLove()) {
                return false;
            }
            if (this.bird.flightRequestTicks > 0) {
                return true;
            }
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (!this.bird.onGround() || this.bird.getRandom().nextInt(70) != 0) {
                return false;
            }
            if (!this.bird.level().canSeeSky(this.bird.blockPosition().above())) {
                return false;
            }
            return true;
        }

        @Override
        public void start() {
            this.flightTicks = 0;
            this.orbitAngle = this.bird.getRandom().nextDouble() * Math.PI * 2.0;
            this.orbitRadius = 8.0 + this.bird.getRandom().nextDouble() * 8.0;
            this.heightOffset = (this.bird.getRandom().nextDouble() - 0.5) * 3.0;

            if (this.bird.flightRequestTicks > 0) {
                this.maxFlightTicks = this.bird.flightRequestTicks;
                this.bird.flightRequestTicks = 0;
            } else {
                this.maxFlightTicks = 130 + this.bird.getRandom().nextInt(120);
                this.bird.flockCenterX = this.bird.getX() + (this.bird.getRandom().nextDouble() - 0.5) * 14.0;
                this.bird.flockCenterZ = this.bird.getZ() + (this.bird.getRandom().nextDouble() - 0.5) * 14.0;
                int groundY = this.bird.level().getHeight(
                        Heightmap.Types.MOTION_BLOCKING,
                        Mth.floor(this.bird.flockCenterX),
                        Mth.floor(this.bird.flockCenterZ));
                this.bird.flockTargetY = Math.max(groundY, 64) + 8.5 + this.bird.getRandom().nextDouble() * 4.5;

                // Rally nearby Spoonbills to lift off together as a flock!
                List<StinkySpoonbillEntity> flock = this.bird.level().getEntitiesOfClass(
                        StinkySpoonbillEntity.class,
                        new AABB(this.bird.blockPosition()).inflate(16.0),
                        other -> other != this.bird && other.isAlive() && !other.isFlying());
                int invited = 0;
                for (StinkySpoonbillEntity mate : flock) {
                    if (invited >= 5)
                        break;
                    mate.triggerFlockFlight(
                            this.bird.flockCenterX,
                            this.bird.flockTargetY,
                            this.bird.flockCenterZ,
                            this.maxFlightTicks + this.bird.getRandom().nextInt(25));
                    invited++;
                }
            }

            this.bird.getNavigation().stop();
            this.bird.setFlying(true);
            this.bird.setDeltaMovement(0.0, 0.35, 0.0);
            this.bird.playSound(ModSounds.STINKY_SPOONBILL_FLY, 0.9F, 0.72F);
        }

        @Override
        public boolean canContinueToUse() {
            return this.bird.isAlive() && this.flightTicks < this.maxFlightTicks;
        }

        @Override
        public void tick() {
            this.flightTicks++;
            this.orbitAngle += 0.055;

            double tx = this.bird.flockCenterX + Math.cos(this.orbitAngle) * this.orbitRadius;
            double tz = this.bird.flockCenterZ + Math.sin(this.orbitAngle) * this.orbitRadius;
            int groundY = this.bird.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(tx), Mth.floor(tz));

            boolean landing = this.flightTicks > this.maxFlightTicks - 35;
            double ty = landing
                    ? groundY + 1.0
                    : Math.max(groundY + 6.5, this.bird.flockTargetY + this.heightOffset
                            + Math.sin(this.orbitAngle * 2.0) * 1.4);

            Vec3 desired = new Vec3(tx - this.bird.getX(), ty - this.bird.getY(), tz - this.bird.getZ());
            if (desired.lengthSqr() > 0.25) {
                Vec3 dir = desired.normalize();
                this.bird.setDeltaMovement(this.bird.getDeltaMovement().lerp(dir.scale(0.32), 0.16));
                float yaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
                this.bird.setYRot(yaw);
                this.bird.yBodyRot = yaw;
                this.bird.yHeadRot = yaw;
            }

            if (landing && this.bird.getY() <= groundY + 1.8) {
                this.flightTicks = this.maxFlightTicks;
            }
        }

        @Override
        public void stop() {
            this.bird.setFlying(false);
            this.cooldown = 220 + this.bird.getRandom().nextInt(260);
        }
    }
}