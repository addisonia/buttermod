package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class GreaseGuardianEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_SWOOPING = SynchedEntityData
            .defineId(GreaseGuardianEntity.class, EntityDataSerializers.BOOLEAN);

    public GreaseGuardianEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
        this.xpReward = 45;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 110.0)
                .add(Attributes.FLYING_SPEED, 1.05)
                .add(Attributes.MOVEMENT_SPEED, 0.45)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SWOOPING, false);
    }

    public boolean isSwooping() {
        return this.entityData.get(DATA_SWOOPING);
    }

    public void setSwooping(boolean swooping) {
        this.entityData.set(DATA_SWOOPING, swooping);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SoarAndSnatchGoal(this));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, @Nullable SpawnGroupData spawnData) {
        double liftY = Math.min(this.getY() + 18.0 + level.getRandom().nextDouble() * 8.0,
                level.getMaxBuildHeight() - 18.0);
        this.setPos(this.getX(), liftY, this.getZ());
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.getPassengers().isEmpty() && distanceToClosestPlayer > 192.0 * 192.0;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunction) {
        if (this.hasPassenger(passenger)) {
            double y = this.getY() - passenger.getBbHeight() - 0.1;
            moveFunction.accept(passenger, this.getX(), y, this.getZ());
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide && !this.getPassengers().isEmpty() && this.random.nextFloat() < 0.35F) {
            this.ejectPassengers();
        }
        return hurt;
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isControlledByLocalInstance()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.93));
        }
        this.calculateEntityAnimation(false);
    }

    // Unique deep raptor shriek (no Ender Dragon sounds)
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GREASE_GUARDIAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.GREASE_GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GREASE_GUARDIAN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.46F + this.random.nextFloat() * 0.10F;
    }

    @Override
    protected float getSoundVolume() {
        return 1.65F;
    }

    public static boolean canGuardianSpawn(EntityType<GreaseGuardianEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (pos.getY() < 80 || !level.isEmptyBlock(pos) || !level.canSeeSky(pos)) {
            return false;
        }
        // Lower spawn rate: rare sky apex (max 1 per 190-block radius)
        if (level instanceof ServerLevel serverLevel) {
            return random.nextInt(14) == 0
                    && serverLevel.getEntitiesOfClass(GreaseGuardianEntity.class, new AABB(pos).inflate(190.0))
                            .isEmpty();
        }
        return random.nextInt(16) == 0;
    }

    private static boolean isFlyingCreature(LivingEntity entity) {
        if (entity instanceof Bee
                || entity instanceof FlyingAnimal
                || entity instanceof FlyingMob
                || entity instanceof AmbientCreature
                || entity instanceof Parrot
                || entity instanceof Blaze
                || entity instanceof Vex
                || entity instanceof FattyFalconEntity
                || entity instanceof CreamCrowEntity
                || entity instanceof GreaseGuardianEntity
                || entity instanceof MrButtermanEntity) {
            return true;
        }
        if (entity instanceof StinkySpoonbillEntity spoonbill && spoonbill.isFlying()) {
            return true;
        }
        return !(entity instanceof Player) && entity.isNoGravity();
    }

    private static boolean isValidTarget(GreaseGuardianEntity guardian, LivingEntity entity) {
        if (entity == guardian || !entity.isAlive() || entity.isVehicle()) {
            return false;
        }
        if (entity.getVehicle() instanceof GreaseGuardianEntity) {
            return false;
        }
        if (isFlyingCreature(entity)) {
            return false;
        }
        // Can snatch players right off Butter Hogs or Slimy Stags
        if (entity.isPassenger()
                && !(entity instanceof Player && (entity.getVehicle() instanceof ButterHogEntity
                        || entity.getVehicle() instanceof SlimyStagEntity))) {
            return false;
        }
        if (entity instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return false;
        }
        return true;
    }

    private static class SoarAndSnatchGoal extends Goal {
        private final GreaseGuardianEntity guardian;
        private double anchorX;
        private double anchorZ;
        private double orbitAngle;
        private int grabCooldown = 110;
        private int carryTicks = 0;
        private int swoopTicks = 0;
        private double dropTargetY = 170.0;
        @Nullable
        private LivingEntity target;

        public SoarAndSnatchGoal(GreaseGuardianEntity guardian) {
            this.guardian = guardian;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public void start() {
            this.anchorX = this.guardian.getX();
            this.anchorZ = this.guardian.getZ();
            this.orbitAngle = this.guardian.getRandom().nextDouble() * Math.PI * 2.0;
        }

        @Override
        public void tick() {
            // 1. Carrying a grabbed victim high into the sky, then dropping it
            if (!this.guardian.getPassengers().isEmpty()) {
                this.guardian.setSwooping(false);
                this.carryTicks++;
                this.orbitAngle += 0.035;

                double climbX = this.anchorX + Math.cos(this.orbitAngle) * 20.0;
                double climbZ = this.anchorZ + Math.sin(this.orbitAngle) * 20.0;
                Vec3 toSky = new Vec3(
                        climbX - this.guardian.getX(),
                        this.dropTargetY - this.guardian.getY(),
                        climbZ - this.guardian.getZ());
                Vec3 dir = toSky.lengthSqr() > 0.25 ? toSky.normalize() : new Vec3(0.0, 1.0, 0.0);
                this.guardian.setDeltaMovement(this.guardian.getDeltaMovement().lerp(
                        new Vec3(dir.x * 0.48, Math.max(0.36, dir.y * 0.58), dir.z * 0.48), 0.18));
                faceVelocity(dir);

                if (this.guardian.getY() >= this.dropTargetY - 2.0 || this.carryTicks >= 100) {
                    this.guardian.ejectPassengers();
                    this.guardian.playSound(ModSounds.GREASE_GUARDIAN_AMBIENT, 1.8F, 0.52F);
                    this.target = null;
                    this.carryTicks = 0;
                    this.grabCooldown = 180 + this.guardian.getRandom().nextInt(120);
                }
                return;
            }

            // 2. Fast, aggressive swoop toward target (extra fast & farther range vs
            // players)
            if (this.target != null) {
                this.swoopTicks++;
                double maxChase = (this.target instanceof Player) ? 104.0 : 78.0;
                if (!isValidTarget(this.guardian, this.target)
                        || this.swoopTicks > 210
                        || this.guardian.distanceToSqr(this.target) > maxChase * maxChase) {
                    this.target = null;
                    this.guardian.setSwooping(false);
                    this.grabCooldown = 100;
                    return;
                }

                this.guardian.setSwooping(true);
                Vec3 aim = this.target.position().add(0.0, this.target.getBbHeight() + 0.45, 0.0)
                        .subtract(this.guardian.position());
                double dist = aim.length();
                if (dist > 0.1) {
                    Vec3 dir = aim.scale(1.0 / dist);
                    double chaseSpeed = (this.target instanceof Player) ? 1.18 : 0.95;
                    this.guardian.setDeltaMovement(this.guardian.getDeltaMovement().lerp(dir.scale(chaseSpeed), 0.34));
                    faceVelocity(dir);
                }

                if (dist <= 3.1) {
                    if (this.target.isPassenger()) {
                        this.target.stopRiding();
                    }
                    if (this.target.startRiding(this.guardian, true)) {
                        int groundY = this.guardian.level().getHeight(
                                Heightmap.Types.MOTION_BLOCKING,
                                this.guardian.blockPosition().getX(),
                                this.guardian.blockPosition().getZ());
                        this.dropTargetY = Math.min(
                                Math.max(groundY, (int) this.guardian.getY()) + 34.0,
                                this.guardian.level().getMaxBuildHeight() - 14.0);
                        this.carryTicks = 0;
                        this.guardian.playSound(ModSounds.GREASE_GUARDIAN_SWOOP, 1.6F, 0.58F);
                        this.guardian.setSwooping(false);
                    } else {
                        this.target = null;
                        this.grabCooldown = 120;
                    }
                }
                return;
            }

            // 3. Majestic soaring & scanning farther out for players and ground prey
            this.guardian.setSwooping(false);
            this.orbitAngle += 0.018;
            if (this.guardian.tickCount % 300 == 0) {
                this.anchorX += (this.guardian.getRandom().nextDouble() - 0.5) * 32.0;
                this.anchorZ += (this.guardian.getRandom().nextDouble() - 0.5) * 32.0;
            }

            double tx = this.anchorX + Math.cos(this.orbitAngle) * 28.0;
            double tz = this.anchorZ + Math.sin(this.orbitAngle) * 28.0;
            int groundY = this.guardian.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(tx),
                    Mth.floor(tz));
            double ty = Mth.clamp(
                    Math.max(groundY, 72) + 15.0 + Math.sin(this.orbitAngle * 2.0) * 3.0,
                    86.0, this.guardian.level().getMaxBuildHeight() - 24.0);

            Vec3 desired = new Vec3(tx - this.guardian.getX(), ty - this.guardian.getY(), tz - this.guardian.getZ());
            if (desired.lengthSqr() > 0.5) {
                Vec3 dir = desired.normalize();
                this.guardian.setDeltaMovement(this.guardian.getDeltaMovement().lerp(dir.scale(0.56), 0.14));
                faceVelocity(dir);
            }

            if (this.grabCooldown > 0) {
                this.grabCooldown--;
            } else {
                // Prioritize players from farther away (72 blocks horizontal, 84 vertical)
                List<Player> players = this.guardian.level().getEntitiesOfClass(
                        Player.class,
                        new AABB(this.guardian.blockPosition()).inflate(72.0, 84.0, 72.0),
                        p -> isValidTarget(this.guardian, p));
                if (!players.isEmpty()) {
                    this.target = players.stream()
                            .min(Comparator.comparingDouble(this.guardian::distanceToSqr))
                            .orElse(null);
                } else {
                    List<LivingEntity> nearby = this.guardian.level().getEntitiesOfClass(
                            LivingEntity.class,
                            new AABB(this.guardian.blockPosition()).inflate(48.0, 62.0, 48.0),
                            e -> isValidTarget(this.guardian, e));
                    this.target = nearby.stream()
                            .min(Comparator.comparingDouble(this.guardian::distanceToSqr))
                            .orElse(null);
                }

                if (this.target != null) {
                    this.swoopTicks = 0;
                    // Distinct piercing raptor dive shriek (replaces Ender Dragon growl)
                    this.guardian.playSound(ModSounds.GREASE_GUARDIAN_SWOOP, 1.8F, 0.42F);
                } else {
                    this.grabCooldown = 55;
                }
            }
        }

        private void faceVelocity(Vec3 dir) {
            float yaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
            this.guardian.setYRot(yaw);
            this.guardian.yBodyRot = yaw;
            this.guardian.yHeadRot = yaw;
        }
    }
}