package com.example.buttermod.entity;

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
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class GoopyGeckoEntity extends Animal {
    private static final EntityDataAccessor<Boolean> DATA_CLIMBING = SynchedEntityData.defineId(GoopyGeckoEntity.class,
            EntityDataSerializers.BOOLEAN);

    public GoopyGeckoEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.30);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CLIMBING, false);
    }

    public boolean isClimbing() {
        return this.entityData.get(DATA_CLIMBING);
    }

    private void setClimbing(boolean climbing) {
        this.entityData.set(DATA_CLIMBING, climbing);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.55));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));
        this.goalSelector.addGoal(4, new ClimbTreeOrMangroveGoal(this));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 7.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.setClimbing(this.horizontalCollision && isAdjacentToClimbableWood());
        } else if (this.tickCount % 26 == 0) {
            boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 0.0008 || this.isClimbing();
            if (moving) {
                this.level().addParticle(
                        this.random.nextBoolean() ? ParticleTypes.FALLING_HONEY : ParticleTypes.ITEM_SLIME,
                        this.getRandomX(0.45),
                        this.getY() + 0.12,
                        this.getRandomZ(0.45),
                        0.0, 0.0, 0.0);
            }
        }
    }

    private boolean isAdjacentToClimbableWood() {
        BlockPos pos = this.blockPosition();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                BlockState state = this.level().getBlockState(pos.offset(dx, 0, dz));
                if (isClimbableTreeBlock(state)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isClimbableTreeBlock(BlockState state) {
        return state.is(BlockTags.LOGS)
                || state.is(BlockTags.LEAVES)
                || state.is(ModBlocks.MARGARINE_MANGROVE_ROOTS);
    }

    @Override
    public boolean onClimbable() {
        return this.isClimbing();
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
        return SoundEvents.AXOLOTL_IDLE_AIR;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.AXOLOTL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AXOLOTL_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.38F + this.random.nextFloat() * 0.22F;
    }

    @Override
    protected float getSoundVolume() {
        return 0.55F;
    }

    public static boolean canGeckoSpawn(EntityType<GoopyGeckoEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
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

    /**
     * Seeks out nearby Butter Trees and Margarine Mangroves and scurries up into
     * their branches.
     */
    private static class ClimbTreeOrMangroveGoal extends Goal {
        private final GoopyGeckoEntity gecko;
        @Nullable
        private BlockPos targetTrunk;
        private int climbTicks;

        public ClimbTreeOrMangroveGoal(GoopyGeckoEntity gecko) {
            this.gecko = gecko;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.gecko.getRandom().nextInt(38) != 0) {
                return false;
            }
            BlockPos origin = this.gecko.blockPosition();
            for (BlockPos candidate : BlockPos.withinManhattan(origin, 10, 6, 10)) {
                BlockState state = this.gecko.level().getBlockState(candidate);
                if (state.is(BlockTags.LOGS) || state.is(ModBlocks.MARGARINE_MANGROVE_ROOTS)) {
                    this.targetTrunk = candidate.immutable();
                    return true;
                }
            }
            return false;
        }

        @Override
        public void start() {
            this.climbTicks = 0;
            if (this.targetTrunk != null) {
                this.gecko.getNavigation().moveTo(
                        this.targetTrunk.getX() + 0.5,
                        this.targetTrunk.getY() + 8.0,
                        this.targetTrunk.getZ() + 0.5,
                        1.15);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.targetTrunk != null && this.climbTicks < 180;
        }

        @Override
        public void tick() {
            this.climbTicks++;
            if (this.gecko.isClimbing()) {
                this.gecko.setDeltaMovement(
                        this.gecko.getDeltaMovement().x,
                        0.17,
                        this.gecko.getDeltaMovement().z);
            }
        }
    }
}