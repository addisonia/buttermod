package com.example.buttermod.entity;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.entity.MoverType;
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
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class GoopyGeckoEntity extends Animal {
    // Direction of the block the gecko is clinging to (DOWN=floor, UP=ceiling
    // upside-down, N/S/E/W=walls)
    private static final EntityDataAccessor<Direction> DATA_ATTACH_FACE = SynchedEntityData
            .defineId(GoopyGeckoEntity.class, EntityDataSerializers.DIRECTION);

    public GoopyGeckoEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ATTACH_FACE, Direction.DOWN);
    }

    public Direction getAttachFace() {
        return this.entityData.get(DATA_ATTACH_FACE);
    }

    public void setAttachFace(Direction face) {
        this.entityData.set(DATA_ATTACH_FACE, face);
        this.setNoGravity(face != Direction.DOWN);
    }

    public boolean isClimbing() {
        return this.getAttachFace() != Direction.DOWN;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.55));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));
        this.goalSelector.addGoal(4, new AllSurfaceCrawlGoal(this));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 7.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public boolean isSolidGripAt(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        return !state.isAir()
                && state.getFluidState().isEmpty()
                && !state.getCollisionShape(this.level(), pos).isEmpty();
    }

    @Nullable
    public Direction findBestNonFloorGrip() {
        BlockPos pos = this.blockPosition();
        Direction current = this.getAttachFace();
        if (current != Direction.DOWN && isSolidGripAt(pos.relative(current))) {
            return current;
        }
        // Prefer ceiling upside-down cling when available, then any adjacent wall
        if (isSolidGripAt(pos.above())) {
            return Direction.UP;
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (isSolidGripAt(pos.relative(dir))) {
                return dir;
            }
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            Direction face = this.getAttachFace();
            if (face != Direction.DOWN) {
                BlockPos gripPos = this.blockPosition().relative(face);
                if (!isSolidGripAt(gripPos)) {
                    // Wrap seamlessly onto an adjacent wall/ceiling if still touching a block
                    Direction alt = findBestNonFloorGrip();
                    setAttachFace(alt != null ? alt : Direction.DOWN);
                }
            } else if (this.horizontalCollision && !this.isInWater()) {
                Direction wall = findBestNonFloorGrip();
                if (wall != null) {
                    setAttachFace(wall);
                }
            }
        } else if (this.tickCount % 26 == 0) {
            boolean moving = this.getDeltaMovement().lengthSqr() > 0.0008 || this.isClimbing();
            if (moving) {
                this.level().addParticle(
                        this.random.nextBoolean() ? ParticleTypes.FALLING_HONEY : ParticleTypes.ITEM_SLIME,
                        this.getRandomX(0.45),
                        this.getY() + 0.14,
                        this.getRandomZ(0.45),
                        0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isClimbing() && !this.isInWater()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.82));
            this.calculateEntityAnimation(false);
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.BUTTERBALL)
                || stack.is(ModBlocks.BUTTER_LEAVES.asItem())
                || stack.is(ModBlocks.SLIMY_SHRUB.asItem())
                || stack.is(Items.SLIME_BALL);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.GOOPY_GECKO.create(level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GOOPY_GECKO_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.GOOPY_GECKO_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GOOPY_GECKO_DEATH;
    }

    public static boolean canGeckoSpawn(EntityType<GoopyGeckoEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!level.isEmptyBlock(pos) || !level.getFluidState(pos).isEmpty()) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        boolean validSurface = below.is(ModTags.Blocks.BUTTER_PLANTABLE)
                || below.is(ModBlocks.MOLDY_BUTTER)
                || below.is(ModBlocks.HARDENED_BUTTER)
                || below.is(ModBlocks.SOFT_BUTTER)
                || below.is(ModBlocks.BUTTER_LOG)
                || below.is(ModBlocks.BUTTER_LEAVES)
                || below.is(ModBlocks.MARGARINE_MANGROVE_LOG)
                || below.is(ModBlocks.MARGARINE_MANGROVE_LEAVES)
                || below.is(ModBlocks.MARGARINE_MANGROVE_ROOTS);
        return validSurface && level.getRawBrightness(pos, 0) > 6;
    }

    @Override
    public float getVoicePitch() {
        return 1.38F + this.random.nextFloat() * 0.22F;
    }

    @Override
    protected float getSoundVolume() {
        return 0.55F;
    }

    /**
     * Crawls freely across all 4 walls and upside-down along ceilings/canopy
     * undersides.
     */
    private static class AllSurfaceCrawlGoal extends Goal {
        private final GoopyGeckoEntity gecko;
        private Vec3 crawlDir = Vec3.ZERO;
        private int crawlTicks;
        private int dirTimer;
        private int cooldown = 20;

        public AllSurfaceCrawlGoal(GoopyGeckoEntity gecko) {
            this.gecko = gecko;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.gecko.isInWater()) {
                return false;
            }
            if (this.gecko.isClimbing()) {
                return true;
            }
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            Direction grip = this.gecko.findBestNonFloorGrip();
            if (grip != null && this.gecko.getRandom().nextInt(12) == 0) {
                this.gecko.setAttachFace(grip);
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            this.crawlTicks = 0;
            this.dirTimer = 0;
            this.gecko.getNavigation().stop();
            pickNewCrawlDirection();
        }

        @Override
        public boolean canContinueToUse() {
            return this.gecko.isAlive()
                    && !this.gecko.isInWater()
                    && this.gecko.isClimbing()
                    && this.crawlTicks < 240;
        }

        @Override
        public void tick() {
            this.crawlTicks++;
            this.dirTimer--;
            Direction face = this.gecko.getAttachFace();

            // Check if crawling up a wall meets an overhang/ceiling -> wrap upside down
            // onto ceiling!
            if (face.getAxis().isHorizontal() && this.gecko.isSolidGripAt(this.gecko.blockPosition().above())) {
                this.gecko.setAttachFace(Direction.UP);
                face = Direction.UP;
                pickNewCrawlDirection();
            }

            if (this.dirTimer <= 0 || this.crawlDir.lengthSqr() < 0.01) {
                pickNewCrawlDirection();
            }

            // Gentle inward adhesion force toward the attached block face + tangential
            // crawl velocity
            Vec3 normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
            Vec3 velocity = this.crawlDir.scale(0.13).add(normal.scale(0.06));
            this.gecko.setDeltaMovement(velocity);

            if (face == Direction.UP && (Math.abs(this.crawlDir.x) > 0.01 || Math.abs(this.crawlDir.z) > 0.01)) {
                float yaw = (float) (Mth.atan2(this.crawlDir.z, this.crawlDir.x) * (180.0 / Math.PI)) - 90.0F;
                this.gecko.setYRot(yaw);
                this.gecko.yBodyRot = yaw;
                this.gecko.yHeadRot = yaw;
            } else if (face.getAxis().isHorizontal()) {
                float yaw = face.toYRot();
                this.gecko.setYRot(yaw);
                this.gecko.yBodyRot = yaw;
                this.gecko.yHeadRot = yaw;
            }
        }

        @Override
        public void stop() {
            this.gecko.setAttachFace(Direction.DOWN);
            this.cooldown = 40 + this.gecko.getRandom().nextInt(60);
        }

        private void pickNewCrawlDirection() {
            Direction face = this.gecko.getAttachFace();
            this.dirTimer = 28 + this.gecko.getRandom().nextInt(36);
            List<Vec3> options = new ArrayList<>();
            if (face == Direction.UP) {
                // Crawl across the ceiling in any horizontal direction where ceiling continues
                for (Direction h : Direction.Plane.HORIZONTAL) {
                    BlockPos next = this.gecko.blockPosition().relative(h);
                    if (this.gecko.isSolidGripAt(next.above()) && !this.gecko.isSolidGripAt(next)) {
                        options.add(new Vec3(h.getStepX(), 0.0, h.getStepZ()));
                    }
                }
                if (options.isEmpty()) {
                    double a = this.gecko.getRandom().nextDouble() * Math.PI * 2.0;
                    options.add(new Vec3(Math.cos(a), 0.0, Math.sin(a)));
                }
            } else {
                // Wall crawl: prefer climbing upward (toward overhangs/canopies) or sideways
                // along the block
                options.add(new Vec3(0.0, 1.0, 0.0));
                options.add(new Vec3(0.0, 1.0, 0.0));
                Direction cw = face.getClockWise();
                Direction ccw = face.getCounterClockWise();
                options.add(new Vec3(cw.getStepX(), 0.35, cw.getStepZ()).normalize());
                options.add(new Vec3(ccw.getStepX(), 0.35, ccw.getStepZ()).normalize());
                options.add(new Vec3(0.0, -0.65, 0.0));
            }
            this.crawlDir = options.get(this.gecko.getRandom().nextInt(options.size()));
        }
    }
}