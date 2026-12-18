package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class MrButtermanEntity extends Monster {
    public static final int BEACON_IDLE = 0;
    public static final int BEACON_CHARGING = 1;
    public static final int BEACON_FIRING = 2;

    public static final int CHARGE_DURATION = 200; // 10 seconds
    public static final int FIRE_DURATION = 80; // 4 seconds
    private static final double BEACON_RANGE = 26.0;
    private static final double BEACON_RADIUS = 2.4;

    private static final EntityDataAccessor<Integer> DATA_BEACON_STATE = SynchedEntityData
            .defineId(MrButtermanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BEACON_TICKS = SynchedEntityData
            .defineId(MrButtermanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_BEAM_X = SynchedEntityData.defineId(MrButtermanEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_BEAM_Y = SynchedEntityData.defineId(MrButtermanEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_BEAM_Z = SynchedEntityData.defineId(MrButtermanEntity.class,
            EntityDataSerializers.FLOAT);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.YELLOW,
            BossEvent.BossBarOverlay.PROGRESS);

    @Nullable
    private BlockPos homeCenter;

    public MrButtermanEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
        this.xpReward = 350;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 450.0)
                .add(Attributes.FLYING_SPEED, 0.52)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BEACON_STATE, BEACON_IDLE);
        builder.define(DATA_BEACON_TICKS, 0);
        builder.define(DATA_BEAM_X, 0.0F);
        builder.define(DATA_BEAM_Y, 0.0F);
        builder.define(DATA_BEAM_Z, 0.0F);
    }

    public int getBeaconState() {
        return this.entityData.get(DATA_BEACON_STATE);
    }

    public int getBeaconTicks() {
        return this.entityData.get(DATA_BEACON_TICKS);
    }

    public float getChargeProgress() {
        if (this.getBeaconState() == BEACON_FIRING) {
            return 1.0F;
        }
        if (this.getBeaconState() == BEACON_CHARGING) {
            return Mth.clamp((float) this.getBeaconTicks() / (float) CHARGE_DURATION, 0.0F, 1.0F);
        }
        return 0.0F;
    }

    public boolean isPhaseTwo() {
        return this.getHealth() <= this.getMaxHealth() * 0.5F;
    }

    public Vec3 getBeamTarget() {
        return new Vec3(
                this.entityData.get(DATA_BEAM_X),
                this.entityData.get(DATA_BEAM_Y),
                this.entityData.get(DATA_BEAM_Z));
    }

    private void setBeaconData(int state, int ticks) {
        this.entityData.set(DATA_BEACON_STATE, state);
        this.entityData.set(DATA_BEACON_TICKS, ticks);
    }

    private void setBeamTarget(Vec3 pos) {
        this.entityData.set(DATA_BEAM_X, (float) pos.x);
        this.entityData.set(DATA_BEAM_Y, (float) pos.y);
        this.entityData.set(DATA_BEAM_Z, (float) pos.z);
    }

    public void setHomeCenter(@Nullable BlockPos homeCenter) {
        this.homeCenter = homeCenter;
    }

    @Nullable
    public BlockPos getHomeCenter() {
        return this.homeCenter;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ButtermanCombatGoal(this));
        this.goalSelector.addGoal(2, new HoverNearTempleGoal(this));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, Player.class, 6, false, false,
                target -> this.level().getDifficulty() != Difficulty.PEACEFUL));
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isControlledByLocalInstance()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.88));
        }
        this.calculateEntityAnimation(false);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.setNoGravity(true);
        if (this.level().isClientSide) {
            // Constantly dripping with warm butter
            if (this.tickCount % 2 == 0) {
                this.level().addParticle(
                        ParticleTypes.FALLING_HONEY,
                        this.getRandomX(0.9),
                        this.getY() + 0.4 + this.random.nextDouble() * 2.1,
                        this.getRandomZ(0.9),
                        0.0, -0.05, 0.0);
            }
            if (this.getBeaconState() == BEACON_CHARGING && this.tickCount % 2 == 0) {
                Vec3 nozzle = this.getEyePosition().add(this.getLookAngle().scale(1.4));
                double angle = this.tickCount * 0.5;
                double r = 1.8 * (1.0 - this.getChargeProgress()) + 0.25;
                this.level().addParticle(
                        ParticleTypes.END_ROD,
                        nozzle.x + Math.cos(angle) * r,
                        nozzle.y + (this.random.nextDouble() - 0.5) * r,
                        nozzle.z + Math.sin(angle) * r,
                        0.0, 0.02, 0.0);
            }
        }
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
        // Guarantee strictly 1 Mr. Butterman per Butter Mountain biome (safe
        // post-worldgen check)
        if (this.tickCount == 20 && this.level() instanceof ServerLevel serverLevel) {
            List<MrButtermanEntity> nearby = serverLevel.getEntitiesOfClass(
                    MrButtermanEntity.class,
                    this.getBoundingBox().inflate(180.0),
                    other -> other != this && other.isAlive());
            for (MrButtermanEntity other : nearby) {
                if (this.getUUID().compareTo(other.getUUID()) > 0) {
                    this.discard();
                    return;
                }
            }
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        this.bossEvent.setName(this.getDisplayName());
        this.bossEvent.setColor(this.isPhaseTwo() ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.YELLOW);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.homeCenter != null) {
            compound.putInt("HomeX", this.homeCenter.getX());
            compound.putInt("HomeY", this.homeCenter.getY());
            compound.putInt("HomeZ", this.homeCenter.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("HomeX")) {
            this.homeCenter = new BlockPos(
                    compound.getInt("HomeX"),
                    compound.getInt("HomeY"),
                    compound.getInt("HomeZ"));
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public void fireButterMissile(LivingEntity target, float yawOffsetDegrees, double speed) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 spawnPos = new Vec3(this.getX(), this.getEyeY() - 0.45, this.getZ());
        Vec3 targetPos = new Vec3(target.getX(), target.getY(0.45), target.getZ());
        Vec3 dir = targetPos.subtract(spawnPos).normalize();

        if (yawOffsetDegrees != 0.0F) {
            float rad = yawOffsetDegrees * ((float) Math.PI / 180.0F);
            double cos = Mth.cos(rad);
            double sin = Mth.sin(rad);
            dir = new Vec3(dir.x * cos - dir.z * sin, dir.y, dir.x * sin + dir.z * cos).normalize();
        }

        ButterMissileEntity missile = new ButterMissileEntity(serverLevel, this, dir.scale(speed));
        missile.setPos(spawnPos.add(dir.scale(1.3)));
        serverLevel.addFreshEntity(missile);
    }

    public void tickButterBeaconSpray(Vec3 aimPos, int fireTick) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 origin = this.getEyePosition().add(0.0, -0.45, 0.0);
        Vec3 rawDir = aimPos.subtract(origin);
        Vec3 dir = rawDir.lengthSqr() > 1.0E-4 ? rawDir.normalize() : this.getLookAngle();

        // Wide golden spray particles along the 26-block beacon beam
        for (double d = 1.5; d <= BEACON_RANGE; d += 1.6) {
            Vec3 p = origin.add(dir.scale(d));
            double spread = 0.4 + (d / BEACON_RANGE) * 1.1;
            serverLevel.sendParticles(ParticleTypes.FALLING_HONEY, p.x, p.y, p.z, 4, spread, spread * 0.75, spread,
                    0.03);
            if (fireTick % 2 == 0) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, spread * 0.35, spread * 0.35,
                        spread * 0.35, 0.01);
            }
        }

        if (fireTick % 8 == 0) {
            this.playSound(SoundEvents.BEACON_AMBIENT, 2.0F, 1.25F);
        }

        // Exact 10 damage/second -> 5.0 damage every 10 ticks (50% reduced by full
        // Butter Armor)
        if (fireTick % 10 == 0) {
            AABB searchBox = this.getBoundingBox().expandTowards(dir.scale(BEACON_RANGE)).inflate(BEACON_RADIUS + 1.5);
            List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, searchBox, e -> e != this && e.isAlive());

            for (LivingEntity victim : victims) {
                Vec3 center = victim.getBoundingBox().getCenter();
                double proj = center.subtract(origin).dot(dir);
                if (proj < 0.0 || proj > BEACON_RANGE) {
                    continue;
                }
                Vec3 closest = origin.add(dir.scale(proj));
                double allowed = BEACON_RADIUS + victim.getBbWidth() * 0.5;
                if (center.distanceToSqr(closest) <= allowed * allowed) {
                    float dmg = ButterArmorHelper.scaleButterDamage(victim, 5.0F);
                    victim.hurt(serverLevel.damageSources().mobAttack(this), dmg);
                    if (!ButterArmorHelper.hasFullButterArmor(victim)) {
                        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0));
                        victim.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 100, 0));
                    }
                }
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.MR_BUTTERMAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.MR_BUTTERMAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MR_BUTTERMAN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.72F + this.random.nextFloat() * 0.12F;
    }

    private static class ButtermanCombatGoal extends Goal {
        private final MrButtermanEntity boss;
        private int fireCooldown = 25;
        private int shotsUntilBarrage = 4;
        private int beaconCooldown = 20;
        private int beaconState = BEACON_IDLE;
        private int beaconTimer = 0;
        private Vec3 smoothedAim = Vec3.ZERO;
        private float orbitAngle;

        public ButtermanCombatGoal(MrButtermanEntity boss) {
            this.boss = boss;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.boss.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void stop() {
            this.beaconState = BEACON_IDLE;
            this.beaconTimer = 0;
            this.boss.setBeaconData(BEACON_IDLE, 0);
        }

        @Override
        public void tick() {
            LivingEntity target = this.boss.getTarget();
            if (target == null) {
                return;
            }

            this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);

            // Smoothly orbit above the player (slower and steadier while charging/firing
            // the Butter Beacon)
            this.orbitAngle += (this.beaconState == BEACON_IDLE) ? 0.045F : 0.015F;
            double radius = (this.beaconState == BEACON_IDLE) ? 10.5 : 9.0;
            double desiredX = target.getX() + Mth.cos(this.orbitAngle) * radius;
            double desiredY = target.getY() + 4.5 + Mth.sin(this.boss.tickCount * 0.08F) * 1.1;
            double desiredZ = target.getZ() + Mth.sin(this.orbitAngle) * radius;

            Vec3 toDesired = new Vec3(
                    desiredX - this.boss.getX(),
                    desiredY - this.boss.getY(),
                    desiredZ - this.boss.getZ());
            if (toDesired.lengthSqr() > 1.0) {
                this.boss.setDeltaMovement(this.boss.getDeltaMovement().add(toDesired.normalize().scale(0.055)));
            }

            // Phase 2 (<= 50% HP): slowly bring out & charge the Butter Beacon (10s), then
            // spray (4s)
            if (this.beaconState == BEACON_CHARGING) {
                this.beaconTimer++;
                this.smoothedAim = target.getBoundingBox().getCenter();
                this.boss.setBeamTarget(this.smoothedAim);
                this.boss.setBeaconData(BEACON_CHARGING, this.beaconTimer);

                if (this.beaconTimer % 25 == 1) {
                    float pitch = 0.65F + 0.9F * ((float) this.beaconTimer / (float) CHARGE_DURATION);
                    this.boss.playSound(SoundEvents.BEACON_ACTIVATE, 1.4F, pitch);
                }

                if (this.beaconTimer >= CHARGE_DURATION) {
                    this.beaconState = BEACON_FIRING;
                    this.beaconTimer = 0;
                    this.boss.setBeaconData(BEACON_FIRING, 0);
                    this.boss.playSound(SoundEvents.BEACON_POWER_SELECT, 2.2F, 0.85F);
                }
                return;
            }

            if (this.beaconState == BEACON_FIRING) {
                this.beaconTimer++;
                // Track the player smoothly so they can dodge or use cover
                Vec3 desiredAim = target.getBoundingBox().getCenter();
                this.smoothedAim = this.smoothedAim.lerp(desiredAim, 0.14);
                this.boss.setBeamTarget(this.smoothedAim);
                this.boss.setBeaconData(BEACON_FIRING, this.beaconTimer);

                this.boss.tickButterBeaconSpray(this.smoothedAim, this.beaconTimer);

                if (this.beaconTimer >= FIRE_DURATION) {
                    this.beaconState = BEACON_IDLE;
                    this.beaconTimer = 0;
                    this.beaconCooldown = 140; // 7s before next charge-up
                    this.boss.setBeaconData(BEACON_IDLE, 0);
                    this.boss.playSound(SoundEvents.BEACON_DEACTIVATE, 1.6F, 0.9F);
                }
                return;
            }

            // Enter Butter Beacon charge immediately once HP <= 50% and cooldown is ready
            if (this.boss.isPhaseTwo()) {
                if (this.beaconCooldown > 0) {
                    this.beaconCooldown--;
                } else if (this.boss.distanceToSqr(target) <= BEACON_RANGE * BEACON_RANGE) {
                    this.beaconState = BEACON_CHARGING;
                    this.beaconTimer = 0;
                    this.smoothedAim = target.getBoundingBox().getCenter();
                    this.boss.setBeamTarget(this.smoothedAim);
                    this.boss.setBeaconData(BEACON_CHARGING, 0);
                    return;
                }
            }

            // Phase 1 (and between beacon bursts): throw held sticks of butter
            if (this.fireCooldown > 0) {
                this.fireCooldown--;
                return;
            }
            if (this.boss.distanceToSqr(target) <= 44.0 * 44.0) {
                if (this.shotsUntilBarrage <= 0) {
                    for (float angle : new float[] { -22.0F, -11.0F, 0.0F, 11.0F, 22.0F }) {
                        this.boss.fireButterMissile(target, angle, 1.05);
                    }
                    this.boss.playSound(ModSounds.MR_BUTTERMAN_SHOOT, 1.5F, 0.72F);
                    this.shotsUntilBarrage = 4;
                    this.fireCooldown = 48;
                } else {
                    this.boss.fireButterMissile(target, 0.0F, 1.15);
                    this.boss.playSound(ModSounds.MR_BUTTERMAN_SHOOT, 1.1F, 1.05F);
                    this.shotsUntilBarrage--;
                    this.fireCooldown = 26;
                }
            }
        }
    }

    private static class HoverNearTempleGoal extends Goal {
        private final MrButtermanEntity boss;

        public HoverNearTempleGoal(MrButtermanEntity boss) {
            this.boss = boss;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.boss.getTarget() == null;
        }

        @Override
        public void tick() {
            BlockPos home = this.boss.getHomeCenter();
            if (home == null) {
                this.boss.setHomeCenter(this.boss.blockPosition());
                return;
            }
            double targetY = home.getY() + 2.5 + Mth.sin(this.boss.tickCount * 0.07F) * 0.9;
            Vec3 drift = new Vec3(
                    home.getX() + 0.5 - this.boss.getX(),
                    targetY - this.boss.getY(),
                    home.getZ() + 0.5 - this.boss.getZ());
            if (drift.lengthSqr() > 0.25) {
                this.boss.setDeltaMovement(this.boss.getDeltaMovement().add(drift.normalize().scale(0.03)));
            }
        }
    }
}