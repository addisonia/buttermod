package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.server.level.ServerLevel;

import java.util.EnumSet;

public class ButteragonEntity extends WaterAnimal implements Enemy {
    private static final int BITE_ANIM_DURATION = 16;

    private static final EntityDataAccessor<Integer> DATA_BITE_TICKS = SynchedEntityData
            .defineId(ButteragonEntity.class, EntityDataSerializers.INT);

    public ButteragonEntity(EntityType<? extends WaterAnimal> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 65, 10, 0.032F, 0.09F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.xpReward = 25;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return WaterAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.MOVEMENT_SPEED, 1.35)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.FOLLOW_RANGE, 44.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BITE_TICKS, 0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(1, new ButteragonHuntGoal(this));
        this.goalSelector.addGoal(3, new RandomSwimmingGoal(this, 0.9, 16));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, Player.class, 4, true, false,
                target -> this.level().getDifficulty() != Difficulty.PEACEFUL
                        && (target.isInWaterOrBubble() || target.isPassenger())));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                this, ButterOceanFishEntity.class, 80, true, false,
                Entity::isInWaterOrBubble));
    }

    @Override
    public int getMaxAirSupply() {
        return 600;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    public int getBiteTicks() {
        return this.entityData.get(DATA_BITE_TICKS);
    }

    public void triggerBiteAnimation() {
        this.entityData.set(DATA_BITE_TICKS, BITE_ANIM_DURATION);
    }

    public float getJawExtendProgress() {
        int ticks = this.getBiteTicks();
        if (ticks <= 0) {
            return 0.0F;
        }
        float normalized = (float) ticks / (float) BITE_ANIM_DURATION;
        return Mth.sin(normalized * (float) Math.PI);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // Keep Butteragons patrolling beneath the surface (sea surface is Y=63; body
        // height is 2.3)
        if (!this.level().isClientSide && this.isInWater()) {
            double maxSubmergedY = (this.getTarget() != null) ? 58.2 : 56.5;
            if (this.getY() > maxSubmergedY) {
                Vec3 vel = this.getDeltaMovement();
                this.setDeltaMovement(vel.x, Math.min(vel.y, -0.09), vel.z);
                if (this.getY() > 59.5) {
                    this.setPos(this.getX(), 59.5, this.getZ());
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.triggerBiteAnimation();
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (target instanceof LivingEntity living) {
            dmg = ButterArmorHelper.scaleButterDamage(living, dmg);
        }
        boolean hit = target.hurt(this.damageSources().mobAttack(this), dmg);
        if (hit) {
            this.playSound(ModSounds.BUTTERAGON_BITE, 1.15F, 0.55F);
            if (target instanceof LivingEntity living && !ButterArmorHelper.hasFullButterArmor(living)) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 70, 0));
            }
        }
        return hit;
    }

    public static boolean canButteragonSpawn(EntityType<ButteragonEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        int seaLevel = serverLevel.getSeaLevel();
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL
                || random.nextInt(32) != 0
                || pos.getY() < seaLevel - 46
                || pos.getY() > seaLevel - 8
                || !serverLevel.getFluidState(pos).is(FluidTags.WATER)
                || !serverLevel.getFluidState(pos.above()).is(FluidTags.WATER)
                || !serverLevel.getFluidState(pos.below()).is(FluidTags.WATER)) {
            return false;
        }
        return serverLevel.getEntitiesOfClass(ButteragonEntity.class, new AABB(pos).inflate(72.0)).isEmpty();
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
            double ceilingY = (this.getTarget() != null) ? 58.0 : 56.2;
            if (this.getY() > ceilingY) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.06, 0.0));
            } else if (this.getTarget() == null) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.004, 0.0));
            }
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.BUTTERAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.BUTTERAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BUTTERAGON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.52F + this.random.nextFloat() * 0.12F;
    }

    @Override
    protected float getSoundVolume() {
        return 1.35F;
    }

    private static class ButteragonHuntGoal extends Goal {
        private final ButteragonEntity shark;
        private int attackCooldown;

        public ButteragonHuntGoal(ButteragonEntity shark) {
            this.shark = shark;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.shark.getTarget();
            return target != null && target.isAlive() && (target.isInWaterOrBubble() || target.isPassenger());
        }

        @Override
        public void start() {
            this.attackCooldown = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.shark.getTarget();
            if (target == null) {
                return;
            }
            this.shark.getLookControl().setLookAt(target, 30.0F, 30.0F);
            this.shark.getNavigation().moveTo(target, 1.45);
            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            double distSqr = this.shark.distanceToSqr(target);
            if (distSqr < 36.0 && this.shark.getBiteTicks() == 0) {
                this.shark.triggerBiteAnimation();
            }
            if (distSqr <= 20.0 && this.attackCooldown == 0) {
                this.attackCooldown = 22;
                this.shark.doHurtTarget(target);
            }
        }
    }
}