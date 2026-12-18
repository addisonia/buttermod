package com.example.buttermod.entity;

import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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

public class GreasyWormEntity extends Monster {
    private static final EntityDataAccessor<Integer> DATA_EMERGE_TICKS =
            SynchedEntityData.defineId(GreasyWormEntity.class, EntityDataSerializers.INT);

    public GreasyWormEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 45.0)
                .add(Attributes.MOVEMENT_SPEED, 0.31)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_EMERGE_TICKS, 0);
    }

    public void startEmerging() {
        this.entityData.set(DATA_EMERGE_TICKS, 22);
    }

    public int getEmergeTicks() {
        return this.entityData.get(DATA_EMERGE_TICKS);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, Player.class, 2, false, false,
                target -> this.level().getDifficulty() != Difficulty.PEACEFUL));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Never suffocate inside blocks while emerging from underground
        if (source.is(DamageTypes.IN_WALL) && (this.getEmergeTicks() > 0 || this.tickCount < 60)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && (this.getEmergeTicks() > 0 || this.tickCount < 45)) {
            // Smoothly pop clear of any overlapping terrain/slope blocks on spawn
            if (this.isInWall() || !this.level().noCollision(this)) {
                this.setPos(this.getX(), this.getY() + 0.35, this.getZ());
            }
        }
        int emerge = this.getEmergeTicks();
        if (emerge > 0) {
            if (!this.level().isClientSide) {
                this.entityData.set(DATA_EMERGE_TICKS, emerge - 1);
            } else {
                this.level().addParticle(
                        ParticleTypes.FALLING_HONEY,
                        this.getRandomX(0.9), this.getY() + 0.4, this.getRandomZ(0.9),
                        0.0, 0.08, 0.0);
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (target instanceof LivingEntity living) {
            dmg = ButterArmorHelper.scaleButterDamage(living, dmg);
        }
        boolean hit = target.hurt(this.damageSources().mobAttack(this), dmg);
        if (hit) {
            this.playSound(SoundEvents.SLIME_ATTACK, 1.2F, 0.62F);
            if (target instanceof LivingEntity living && !ButterArmorHelper.hasFullButterArmor(living)) {
                living.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 100, 0));
            }
        }
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GREASY_WORM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.GREASY_WORM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GREASY_WORM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.55F + this.random.nextFloat() * 0.14F;
    }
}
