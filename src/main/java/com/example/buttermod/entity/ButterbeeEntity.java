package com.example.buttermod.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ButterbeeEntity extends Bee {
    public ButterbeeEntity(EntityType<? extends Bee> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Bee.createAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.FLYING_SPEED, 0.65);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, this::isFood, false));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModBlocks.BUTTERCUP.asItem()) || super.isFood(stack);
    }

    @Nullable
    @Override
    public Bee getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.BUTTERBEE.create(level);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.random.nextInt(18) == 0) {
            this.level().addParticle(
                    ParticleTypes.FALLING_NECTAR,
                    this.getRandomX(0.5),
                    this.getRandomY(),
                    this.getRandomZ(0.5),
                    0.0, -0.01, 0.0);
        }
    }

    public static boolean canButterSpawn(EntityType<ButterbeeEntity> type, ServerLevelAccessor level,
                                         MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean validGround = below.is(ModTags.Blocks.BUTTER_PLANTABLE)
                || below.is(BlockTags.ANIMALS_SPAWNABLE_ON);
        return validGround && (spawnType == MobSpawnType.SPAWNER || level.getRawBrightness(pos, 0) > 8);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.BUTTERBEE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BUTTERBEE_DEATH;
    }
}