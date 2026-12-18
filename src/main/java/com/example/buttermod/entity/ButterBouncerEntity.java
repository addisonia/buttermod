package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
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
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class ButterBouncerEntity extends Animal {
    private static final EntityDataAccessor<Boolean> DATA_LEAPING = SynchedEntityData
            .defineId(ButterBouncerEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private Vec3 leapStart;
    @Nullable
    private Vec3 leapEnd;
    private int leapTick;
    private int leapDuration;
    private double leapPeakY;
    @Nullable
    private BlockPos lastSafePos;

    public ButterBouncerEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_LEAPING, false);
    }

    public boolean isLeaping() {
        return this.entityData.get(DATA_LEAPING);
    }

    private void setLeaping(boolean leaping) {
        this.entityData.set(DATA_LEAPING, leaping);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new IslandHopGoal(this));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, this::isFood, false));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    public void startLeapTo(BlockPos targetPos) {
        this.leapStart = this.position();
        this.leapEnd = new Vec3(targetPos.getX() + 0.5, targetPos.getY() + 0.05, targetPos.getZ() + 0.5);
        double dist = this.leapStart.distanceTo(this.leapEnd);
        double heightDiff = Math.max(0.0, this.leapEnd.y - this.leapStart.y);
        // Up to 35 blocks high above takeoff for dramatic floating-island vaults!
        double arcBoost = Mth.clamp(4.5 + dist * 0.72, 6.0, Math.max(6.0, 35.0 - heightDiff));
        this.leapPeakY = Math.max(this.leapStart.y, this.leapEnd.y) + arcBoost;
        this.leapDuration = Mth.clamp((int) Math.round(16.0 + dist * 1.15 + arcBoost * 0.85), 18, 68);
        this.leapTick = 0;
        this.setNoGravity(true);
        this.setLeaping(true);
        this.playSound(ModSounds.BUTTER_BOUNCER_JUMP, 1.15F, 1.05F + this.random.nextFloat() * 0.2F);

        double dx = this.leapEnd.x - this.leapStart.x;
        double dz = this.leapEnd.z - this.leapStart.z;
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }

        // Smooth guided parabolic arc between floating islands so it never misses or
        // falls
        if (this.leapStart != null && this.leapEnd != null) {
            this.leapTick++;
            double t = Mth.clamp((double) this.leapTick / (double) this.leapDuration, 0.0, 1.0);
            double x = Mth.lerp(t, this.leapStart.x, this.leapEnd.x);
            double z = Mth.lerp(t, this.leapStart.z, this.leapEnd.z);
            double baseLineY = Mth.lerp(t, this.leapStart.y, this.leapEnd.y);
            double arcHeight = this.leapPeakY - Math.max(this.leapStart.y, this.leapEnd.y);
            double y = baseLineY + 4.0 * arcHeight * t * (1.0 - t);

            this.setPos(x, y, z);
            this.setDeltaMovement(Vec3.ZERO);
            this.fallDistance = 0.0F;

            if (this.leapTick >= this.leapDuration) {
                this.leapStart = null;
                this.leapEnd = null;
                this.setNoGravity(false);
                this.setLeaping(false);
                this.lastSafePos = this.blockPosition();
                this.playSound(SoundEvents.SLIME_SQUISH_SMALL, 0.7F, 1.2F);
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FALLING_HONEY,
                            this.getX(), this.getY() + 0.1, this.getZ(),
                            6, 0.25, 0.05, 0.25, 0.02);
                }
            }
            return;
        }

        // Track last solid perch & auto-bounce back if ever bumped off an island edge
        if (this.onGround() && isValidLandingSpot(this.level(), this.blockPosition())) {
            this.lastSafePos = this.blockPosition();
        } else if (!this.onGround() && this.getDeltaMovement().y < -0.25 && this.lastSafePos != null) {
            BlockPos below = this.blockPosition().below(2);
            if (this.level().isEmptyBlock(this.blockPosition().below()) && this.level().isEmptyBlock(below)) {
                startLeapTo(this.lastSafePos);
            }
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.BUTTERBALL) || stack.is(ModBlocks.BUTTERCUP.asItem());
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.BUTTER_BOUNCER.create(level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.BUTTER_BOUNCER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.BUTTER_BOUNCER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BUTTER_BOUNCER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.2F + this.random.nextFloat() * 0.2F;
    }

    public static boolean isValidLandingSpot(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return !below.isAir()
                && below.getFluidState().isEmpty()
                && below.isSolidRender(level, pos.below())
                && level.isEmptyBlock(pos)
                && level.isEmptyBlock(pos.above());
    }

    public static boolean canBouncerSpawn(EntityType<ButterBouncerEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (pos.getY() < 80) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        boolean islandTop = below.is(ModBlocks.MARGARINE_TURF)
                || below.is(ModBlocks.SOFT_BUTTER)
                || below.is(ModBlocks.BUTTER_BLOCK)
                || below.is(ModBlocks.HARDENED_BUTTER);
        return islandTop && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above());
    }

    private static class IslandHopGoal extends Goal {
        private final ButterBouncerEntity bouncer;
        private int cooldown = 35;

        public IslandHopGoal(ButterBouncerEntity bouncer) {
            this.bouncer = bouncer;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            if (this.bouncer.isLeaping() || !this.bouncer.onGround()) {
                return false;
            }
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            return true;
        }

        @Override
        public void start() {
            this.cooldown = 35 + this.bouncer.getRandom().nextInt(55);
            BlockPos dest = findIslandTarget();
            if (dest != null) {
                this.bouncer.startLeapTo(dest);
            }
        }

        @Nullable
        private BlockPos findIslandTarget() {
            Level level = this.bouncer.level();
            RandomSource rng = this.bouncer.getRandom();
            BlockPos origin = this.bouncer.blockPosition();

            // Search wide & high for neighboring floating islands (up to 34 blocks away,
            // +/- 32 blocks vertically!)
            for (int attempt = 0; attempt < 36; attempt++) {
                double angle = rng.nextDouble() * Math.PI * 2.0;
                double dist = 8.0 + rng.nextDouble() * 26.0;
                int tx = origin.getX() + Mth.floor(Math.cos(angle) * dist);
                int tz = origin.getZ() + Mth.floor(Math.sin(angle) * dist);
                for (int dy = 32; dy >= -24; dy -= 2) {
                    int ty = origin.getY() + dy;
                    if (ty < 80 || ty > level.getMaxBuildHeight() - 4) {
                        continue;
                    }
                    BlockPos candidate = new BlockPos(tx, ty, tz);
                    if (isValidLandingSpot(level, candidate)) {
                        return candidate;
                    }
                    BlockPos above = candidate.above();
                    if (isValidLandingSpot(level, above)) {
                        return above;
                    }
                }
            }

            // Fallback: big bouncy hop across the current floating island
            for (int attempt = 0; attempt < 14; attempt++) {
                int tx = origin.getX() + rng.nextInt(11) - 5;
                int tz = origin.getZ() + rng.nextInt(11) - 5;
                for (int dy = 4; dy >= -4; dy--) {
                    BlockPos candidate = new BlockPos(tx, origin.getY() + dy, tz);
                    if (candidate.distSqr(origin) >= 4.0 && isValidLandingSpot(level, candidate)) {
                        return candidate;
                    }
                }
            }
            return null;
        }
    }
}