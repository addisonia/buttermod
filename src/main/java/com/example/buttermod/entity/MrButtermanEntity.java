package com.example.buttermod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class MrButtermanEntity extends Monster {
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
        this.goalSelector.addGoal(1, new ButtermanMissileCombatGoal(this));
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
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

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
        if (this.level().isClientSide && this.tickCount % 4 == 0) {
            this.level().addParticle(
                    ParticleTypes.FALLING_HONEY,
                    this.getRandomX(0.7),
                    this.getY() + 0.3,
                    this.getRandomZ(0.7),
                    0.0, -0.04, 0.0);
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
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        this.bossEvent.setName(this.getDisplayName());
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
        Vec3 spawnPos = new Vec3(this.getX(), this.getEyeY() - 0.35, this.getZ());
        Vec3 targetPos = new Vec3(target.getX(), target.getY(0.45), target.getZ());
        Vec3 dir = targetPos.subtract(spawnPos).normalize();

        if (yawOffsetDegrees != 0.0F) {
            float rad = yawOffsetDegrees * ((float) Math.PI / 180.0F);
            double cos = Mth.cos(rad);
            double sin = Mth.sin(rad);
            dir = new Vec3(dir.x * cos - dir.z * sin, dir.y, dir.x * sin + dir.z * cos).normalize();
        }

        ButterMissileEntity missile = new ButterMissileEntity(serverLevel, this, dir.scale(speed));
        missile.setPos(spawnPos.add(dir.scale(1.2)));
        serverLevel.addFreshEntity(missile);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.HONEY_BLOCK_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.72F + this.random.nextFloat() * 0.12F;
    }

    private static class ButtermanMissileCombatGoal extends Goal {
        private final MrButtermanEntity boss;
        private int fireCooldown = 25;
        private int shotsUntilBarrage = 4;
        private float orbitAngle;

        public ButtermanMissileCombatGoal(MrButtermanEntity boss) {
            this.boss = boss;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.boss.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = this.boss.getTarget();
            if (target == null) {
                return;
            }

            this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);

            // Smoothly orbit 9-12 blocks away and 4.5 blocks above the player
            this.orbitAngle += 0.045F;
            double desiredX = target.getX() + Mth.cos(this.orbitAngle) * 10.5;
            double desiredY = target.getY() + 4.5 + Mth.sin(this.boss.tickCount * 0.08F) * 1.4;
            double desiredZ = target.getZ() + Mth.sin(this.orbitAngle) * 10.5;

            Vec3 toDesired = new Vec3(
                    desiredX - this.boss.getX(),
                    desiredY - this.boss.getY(),
                    desiredZ - this.boss.getZ());
            if (toDesired.lengthSqr() > 1.0) {
                this.boss.setDeltaMovement(this.boss.getDeltaMovement().add(toDesired.normalize().scale(0.06)));
            }

            if (this.fireCooldown > 0) {
                this.fireCooldown--;
                return;
            }

            if (this.boss.distanceToSqr(target) <= 44.0 * 44.0) {
                if (this.shotsUntilBarrage <= 0) {
                    // 5-stick missile fan barrage!
                    for (float angle : new float[]{-22.0F, -11.0F, 0.0F, 11.0F, 22.0F}) {
                        this.boss.fireButterMissile(target, angle, 1.05);
                    }
                    this.boss.playSound(SoundEvents.BLAZE_SHOOT, 1.5F, 0.72F);
                    this.shotsUntilBarrage = 4;
                    this.fireCooldown = 48;
                } else {
                    // Fast single aimed butter missile
                    this.boss.fireButterMissile(target, 0.0F, 1.15);
                    this.boss.playSound(SoundEvents.BLAZE_SHOOT, 1.1F, 1.05F);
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