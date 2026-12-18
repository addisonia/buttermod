package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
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

public class SlipperySlothEntity extends Animal {
    private static final EntityDataAccessor<Boolean> DATA_CLIMBING = SynchedEntityData
            .defineId(SlipperySlothEntity.class, EntityDataSerializers.BOOLEAN);

    public SlipperySlothEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.14);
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
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, this::isFood, false));
        this.goalSelector.addGoal(4, new ClimbButterTreeGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.setClimbing(this.horizontalCollision && isAdjacentToTree());
        }
    }

    private boolean isAdjacentToTree() {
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
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModBlocks.BUTTER_LEAVES.asItem())
                || stack.is(ModBlocks.BUTTER_SAPLING.asItem())
                || stack.is(ModItems.BUTTERBALL);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.SLIPPERY_SLOTH.create(level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SLIPPERY_SLOTH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.SLIPPERY_SLOTH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SLIPPERY_SLOTH_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.25F + this.random.nextFloat() * 0.15F;
    }

    public static boolean canSlothSpawn(EntityType<SlipperySlothEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return (below.is(ModTags.Blocks.BUTTER_PLANTABLE)
                || below.is(ModBlocks.HARDENED_BUTTER)
                || below.is(ModBlocks.SOFT_BUTTER)
                || below.is(ModBlocks.BUTTER_LOG)
                || below.is(ModBlocks.BUTTER_LEAVES))
                && level.getRawBrightness(pos, 0) > 6;
    }

    private static class ClimbButterTreeGoal extends Goal {
        private final SlipperySlothEntity sloth;
        @Nullable
        private BlockPos targetTrunk;
        private int climbTicks;

        public ClimbButterTreeGoal(SlipperySlothEntity sloth) {
            this.sloth = sloth;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.sloth.getRandom().nextInt(45) != 0) {
                return false;
            }
            BlockPos origin = this.sloth.blockPosition();
            for (BlockPos candidate : BlockPos.withinManhattan(origin, 10, 5, 10)) {
                if (this.sloth.level().getBlockState(candidate).is(BlockTags.LOGS)) {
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
                this.sloth.getNavigation().moveTo(
                        this.targetTrunk.getX() + 0.5,
                        this.targetTrunk.getY() + 10.0,
                        this.targetTrunk.getZ() + 0.5,
                        1.0);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.targetTrunk != null && this.climbTicks < 220;
        }

        @Override
        public void tick() {
            this.climbTicks++;
            if (this.sloth.isClimbing()) {
                this.sloth.setDeltaMovement(this.sloth.getDeltaMovement().x, 0.11, this.sloth.getDeltaMovement().z);
            }
        }
    }
}