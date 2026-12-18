package com.example.buttermod.entity;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class SlipperyScorpionEntity extends Monster {
    public SlipperyScorpionEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 7.0) // Exact 7 health
                .add(Attributes.MOVEMENT_SPEED, 0.31)
                .add(Attributes.ATTACK_DAMAGE, 6.0) // Exact 3 hearts
                .add(Attributes.FOLLOW_RANGE, 18.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, false));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.85));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, Player.class, 6, true, false,
                target -> this.level().getDifficulty() != Difficulty.PEACEFUL));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (target instanceof LivingEntity living) {
            dmg = ButterArmorHelper.scaleButterDamage(living, dmg);
        }
        boolean hit = target.hurt(this.damageSources().mobAttack(this), dmg);
        if (hit && target instanceof LivingEntity living) {
            this.playSound(ModSounds.SLIPPERY_SCORPION_AMBIENT, 0.9F, 1.4F);
            // Inflicts Wither + Poison II (amplifier 1)
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 0));
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 1));
        }
        return hit;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SLIPPERY_SCORPION_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.SLIPPERY_SCORPION_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SLIPPERY_SCORPION_DEATH;
    }

    public static boolean canScorpionSpawn(EntityType<SlipperyScorpionEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        boolean saltyGround = below.is(ModBlocks.SALTED_BUTTER)
                || below.is(ModBlocks.HARDENED_SALTED_BUTTER)
                || below.is(ModBlocks.AGED_SALTED_BUTTER)
                || below.is(ModBlocks.HARDENED_BUTTER)
                || below.is(ModBlocks.SOFT_BUTTER)
                || below.is(ModBlocks.CRACKED_BUTTER)
                || below.is(ModBlocks.BUTTER_BLOCK)
                || below.is(ModBlocks.BUTTERSTONE);
        if (!saltyGround || !level.isEmptyBlock(pos) || !level.getFluidState(pos).isEmpty()) {
            return false;
        }
        if (level instanceof ServerLevel sl) {
            return sl.getEntitiesOfClass(SlipperyScorpionEntity.class, new AABB(pos).inflate(44.0)).size() < 4;
        }
        return true;
    }

    @Override
    public float getVoicePitch() {
        return 1.45F + this.random.nextFloat() * 0.15F;
    }

}