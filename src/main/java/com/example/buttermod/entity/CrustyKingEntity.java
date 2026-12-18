package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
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

import java.util.EnumSet;
import java.util.List;

public class CrustyKingEntity extends WaterAnimal implements Enemy {
    private static final int BITE_ANIM_DURATION = 22;
    private static final int SONAR_ANIM_DURATION = 30;
    private static final float SONAR_DAMAGE = 10.0F;
    private static final double SONAR_RANGE = 34.0;

    private static final EntityDataAccessor<Integer> DATA_BITE_TICKS = SynchedEntityData
            .defineId(CrustyKingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SONAR_TICKS = SynchedEntityData
            .defineId(CrustyKingEntity.class, EntityDataSerializers.INT);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.YELLOW,
            BossEvent.BossBarOverlay.NOTCHED_10);

    public CrustyKingEntity(EntityType<? extends WaterAnimal> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 50, 8, 0.032F, 0.08F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 8);
        this.xpReward = 250;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return WaterAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0)
                .add(Attributes.MOVEMENT_SPEED, 1.35)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BITE_TICKS, 0);
        builder.define(DATA_SONAR_TICKS, 0);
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
        this.goalSelector.addGoal(1, new CrustyKingCombatGoal(this));
        this.goalSelector.addGoal(3, new RandomSwimmingGoal(this, 0.85, 22));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, Player.class, 4, false, false,
                target -> this.level().getDifficulty() != Difficulty.PEACEFUL
                        && (target.isInWaterOrBubble() || target.isPassenger())));
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public int getMaxAirSupply() {
        return 1200;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    public int getBiteTicks() {
        return this.entityData.get(DATA_BITE_TICKS);
    }

    public int getSonarTicks() {
        return this.entityData.get(DATA_SONAR_TICKS);
    }

    public void triggerBite() {
        this.entityData.set(DATA_BITE_TICKS, BITE_ANIM_DURATION);
    }

    public void triggerSonarVisual() {
        this.entityData.set(DATA_SONAR_TICKS, SONAR_ANIM_DURATION);
    }

    public float getBiteProgress() {
        int ticks = this.getBiteTicks();
        if (ticks <= 0) {
            return 0.0F;
        }
        return Mth.sin(((float) ticks / (float) BITE_ANIM_DURATION) * (float) Math.PI);
    }

    public float getSonarProgress() {
        int ticks = this.getSonarTicks();
        if (ticks <= 0) {
            return 0.0F;
        }
        return Mth.sin(((float) ticks / (float) SONAR_ANIM_DURATION) * (float) Math.PI);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            int bite = this.getBiteTicks();
            if (bite > 0) {
                this.entityData.set(DATA_BITE_TICKS, bite - 1);
            }
            int sonar = this.getSonarTicks();
            if (sonar > 0) {
                this.entityData.set(DATA_SONAR_TICKS, sonar - 1);
            }
            LivingEntity target = this.getTarget();
            if (target != null && (!target.isAlive() || (!target.isInWaterOrBubble() && !target.isPassenger()))) {
                this.setTarget(null);
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.triggerBite();
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (target instanceof LivingEntity living) {
            dmg = ButterArmorHelper.scaleButterDamage(living, dmg);
        }
        boolean hit = target.hurt(this.damageSources().mobAttack(this), dmg);
        if (hit) {
            this.playSound(ModSounds.CRUSTY_KING_BITE, 1.8F, 0.38F);
            if (target instanceof LivingEntity living && !ButterArmorHelper.hasFullButterArmor(living)) {
                living.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 140, 0));
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            }
        }
        return hit;
    }

    /**
     * Fires a crushing 10-damage abyssal sonar blast toward its prey and
     * surrounding water.
     */
    public void unleashSonarAttack(LivingEntity primaryTarget) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        this.triggerSonarVisual();
        Vec3 mouthPos = this.getEyePosition().add(this.getLookAngle().scale(4.5));
        Vec3 targetCenter = primaryTarget.getEyePosition();
        Vec3 dir = targetCenter.subtract(mouthPos);
        double dist = Math.min(SONAR_RANGE, dir.length());
        Vec3 step = dist > 0.01 ? dir.normalize() : this.getLookAngle();

        // Sonic boom rings streaking through the dark butter abyss
        int rings = Math.max(6, Mth.floor(dist / 1.5));
        for (int i = 1; i <= rings; i++) {
            Vec3 p = mouthPos.add(step.scale(i * 1.5));
            serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }

        // Expanding radial shockwave dust around the head
        serverLevel.sendParticles(
                ParticleTypes.BUBBLE_POP,
                mouthPos.x, mouthPos.y, mouthPos.z,
                36, 3.0, 2.0, 3.0, 0.15);

        this.playSound(ModSounds.CRUSTY_KING_SONAR, 3.0F, 0.52F);

        // Damage primary target + any nearby swimmers caught in the sonar pulse
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(SONAR_RANGE),
                entity -> entity != this
                        && entity.isAlive()
                        && !(entity instanceof CrustyKingEntity)
                        && (entity == primaryTarget || entity.distanceToSqr(mouthPos) <= 225.0));

        for (LivingEntity victim : victims) {
            if (victim == primaryTarget || victim.isInWaterOrBubble() || victim.isPassenger()) {
                float scaledSonar = ButterArmorHelper.scaleButterDamage(victim, SONAR_DAMAGE);
                victim.hurt(serverLevel.damageSources().sonicBoom(this), scaledSonar);
                Vec3 push = victim.position().subtract(this.position()).normalize();
                victim.push(push.x * 1.6, 0.35, push.z * 1.6);
                if (!ButterArmorHelper.hasFullButterArmor(victim)) {
                    victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 70, 0));
                    victim.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 100, 0));
                }
            }
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.91));
            if (this.getTarget() == null) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.003, 0.0));
            }
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CRUSTY_KING_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.CRUSTY_KING_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CRUSTY_KING_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.42F + this.random.nextFloat() * 0.08F;
    }

    @Override
    protected float getSoundVolume() {
        return 2.2F;
    }

    public static boolean canCrustyKingSpawn(EntityType<CrustyKingEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL
                || random.nextInt(40) != 0
                || pos.getY() < -26
                || pos.getY() > 26
                || !serverLevel.getFluidState(pos).is(FluidTags.WATER)
                || !serverLevel.getFluidState(pos.above(3)).is(FluidTags.WATER)
                || !serverLevel.getFluidState(pos.below(2)).is(FluidTags.WATER)) {
            return false;
        }
        return serverLevel.getEntitiesOfClass(CrustyKingEntity.class, new AABB(pos).inflate(256.0)).isEmpty();
    }

    private static class CrustyKingCombatGoal extends Goal {
        private final CrustyKingEntity king;
        private int meleeCooldown;
        private int sonarCooldown = 80;
        private int sonarWindup;

        public CrustyKingCombatGoal(CrustyKingEntity king) {
            this.king = king;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.king.getTarget();
            return target != null && target.isAlive() && (target.isInWaterOrBubble() || target.isPassenger());
        }

        @Override
        public void start() {
            this.meleeCooldown = 0;
            this.sonarWindup = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.king.getTarget();
            if (target == null) {
                return;
            }
            this.king.getLookControl().setLookAt(target, 25.0F, 25.0F);
            this.king.getNavigation().moveTo(target, 1.35);

            if (this.meleeCooldown > 0) {
                this.meleeCooldown--;
            }
            if (this.sonarCooldown > 0) {
                this.sonarCooldown--;
            }

            double distSqr = this.king.distanceToSqr(target);

            // Melee bite (generous reach to match the colossal moray head)
            if (distSqr <= 81.0 && this.meleeCooldown == 0) {
                this.meleeCooldown = 26;
                this.king.doHurtTarget(target);
            }

            // Sonar charge & blast (10 damage up to 34 blocks)
            if (this.sonarWindup > 0) {
                this.sonarWindup--;
                if (this.sonarWindup == 0 && distSqr <= SONAR_RANGE * SONAR_RANGE) {
                    this.king.unleashSonarAttack(target);
                    this.sonarCooldown = 120 + this.king.getRandom().nextInt(40);
                }
            } else if (this.sonarCooldown == 0 && distSqr <= SONAR_RANGE * SONAR_RANGE && distSqr >= 36.0) {
                this.sonarWindup = 24;
                this.king.triggerSonarVisual();
                this.king.playSound(ModSounds.CRUSTY_KING_SONAR, 2.5F, 0.55F);
            }
        }
    }
}