package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class SlimerEntity extends Animal {
    private static final EntityDataAccessor<Boolean> DATA_SMALL =
            SynchedEntityData.defineId(SlimerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_CLIMBING =
            SynchedEntityData.defineId(SlimerEntity.class, EntityDataSerializers.BOOLEAN);

    public SlimerEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.21);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SMALL, false);
        builder.define(DATA_CLIMBING, false);
    }

    public boolean isSmall() {
        return this.entityData.get(DATA_SMALL);
    }

    public void setSmall(boolean small) {
        this.entityData.set(DATA_SMALL, small);
        this.refreshDimensions();
    }

    public boolean isClimbing() {
        return this.entityData.get(DATA_CLIMBING);
    }

    public void setClimbing(boolean climbing) {
        this.entityData.set(DATA_CLIMBING, climbing);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_SMALL.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.isSmall()
                ? EntityDimensions.scalable(0.55F, 0.35F).withEyeHeight(0.2F)
                : EntityDimensions.scalable(0.85F, 0.52F).withEyeHeight(0.32F);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.35));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.15, this::isFood, false));
        this.goalSelector.addGoal(3, new ClimbButterTreeGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.setSmall(level.getRandom().nextBoolean());
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            boolean canClimbHere = this.isSmall() && this.horizontalCollision && isNextToTree();
            this.setClimbing(canClimbHere);
        }
    }

    private boolean isNextToTree() {
        BlockPos pos = this.blockPosition();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                BlockState s = this.level().getBlockState(pos.offset(dx, 0, dz));
                if (s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean onClimbable() {
        return this.isClimbing();
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return !this.isSmall() && super.causeFallDamage(fallDistance, multiplier * 0.25F, source);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.BUTTERBALL) || stack.is(ModBlocks.BUTTER_LEAVES.asItem());
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        SlimerEntity child = ModEntities.SLIMER.create(level);
        if (child != null) {
            child.setSmall(true);
        }
        return child;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("Small", this.isSmall());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setSmall(compound.getBoolean("Small"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SLIMER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.SLIMER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SLIMER_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return this.isSmall() ? 0.45F : 0.7F;
    }

    public static boolean canSlimerSpawn(EntityType<SlimerEntity> type, ServerLevelAccessor level,
                                         MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return (below.is(ModTags.Blocks.BUTTER_PLANTABLE) || below.is(ModBlocks.BUTTER_LOG))
                && level.getRawBrightness(pos, 0) > 7;
    }

    /** Small Slimers actively seek out nearby Butter Trees and slither up their trunks. */
    private static class ClimbButterTreeGoal extends Goal {
        private final SlimerEntity slimer;
        @Nullable
        private BlockPos targetTrunk;
        private int climbTicks;

        public ClimbButterTreeGoal(SlimerEntity slimer) {
            this.slimer = slimer;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.slimer.isSmall() || this.slimer.getRandom().nextInt(60) != 0) {
                return false;
            }
            BlockPos origin = this.slimer.blockPosition();
            for (BlockPos candidate : BlockPos.withinManhattan(origin, 8, 4, 8)) {
                if (this.slimer.level().getBlockState(candidate).is(BlockTags.LOGS)) {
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
                this.slimer.getNavigation().moveTo(
                        this.targetTrunk.getX() + 0.5,
                        this.targetTrunk.getY() + 6.0,
                        this.targetTrunk.getZ() + 0.5,
                        1.05);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.targetTrunk != null && this.climbTicks < 140 && this.slimer.isSmall();
        }

        @Override
        public void tick() {
            this.climbTicks++;
            if (this.targetTrunk != null && this.slimer.isClimbing()) {
                this.slimer.setDeltaMovement(this.slimer.getDeltaMovement().x, 0.14, this.slimer.getDeltaMovement().z);
            }
        }
    }
}