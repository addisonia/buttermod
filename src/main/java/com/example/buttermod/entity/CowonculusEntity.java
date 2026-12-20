package com.example.buttermod.entity;

import com.example.buttermod.network.CowonculusAtmospherePayload;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.util.CowonculusEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CowonculusEntity extends Monster {
    public static final float SCALE = 40.0F; // ~200 blocks tall/wide

    private static final TicketType<ChunkPos> COWONCULUS_TICKET = TicketType.create("cowonculus",
            Comparator.comparingLong(ChunkPos::toLong), 40);

    private static final EntityDataAccessor<Integer> DATA_BEAM_TICKS = SynchedEntityData
            .defineId(CowonculusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_BEAM_X = SynchedEntityData.defineId(CowonculusEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_BEAM_Y = SynchedEntityData.defineId(CowonculusEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_BEAM_Z = SynchedEntityData.defineId(CowonculusEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_TAIL_TICKS = SynchedEntityData
            .defineId(CowonculusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SONAR_TICKS = SynchedEntityData
            .defineId(CowonculusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_WALK_PHASE = SynchedEntityData.defineId(CowonculusEntity.class,
            EntityDataSerializers.FLOAT);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.NOTCHED_20);

    private final List<CowonculusPartEntity> parts = new ArrayList<>();
    @Nullable
    private ChunkPos lastTicketChunk;
    private int beamCooldown = 140;
    private int sonarCooldown = 180;
    private int tailCooldown = 90;
    private int stepSoundTimer = 0;

    // 15 well-proportioned cow-shaped hitboxes (avoids overly massive single AABBs)
    // {partName, rightX, upY, forwardZ, width, height}
    private static final Object[][] PART_LAYOUT = {
            { "leg_fl", -50.0, 0.0, 68.0, 28.0F, 82.0F },
            { "leg_fr", 50.0, 0.0, 68.0, 28.0F, 82.0F },
            { "leg_bl", -50.0, 0.0, -68.0, 28.0F, 82.0F },
            { "leg_br", 50.0, 0.0, -68.0, 28.0F, 82.0F },
            { "torso_fl", -28.0, 76.0, 52.0, 48.0F, 74.0F },
            { "torso_fr", 28.0, 76.0, 52.0, 48.0F, 74.0F },
            { "torso_ml", -32.0, 78.0, 0.0, 52.0F, 84.0F },
            { "torso_mr", 32.0, 78.0, 0.0, 52.0F, 84.0F },
            { "torso_bl", -28.0, 76.0, -52.0, 48.0F, 74.0F },
            { "torso_br", 28.0, 76.0, -52.0, 48.0F, 74.0F },
            { "udder", 0.0, 38.0, -26.0, 46.0F, 38.0F },
            { "neck", 0.0, 102.0, 98.0, 44.0F, 48.0F },
            { "head", 0.0, 114.0, 132.0, 54.0F, 56.0F },
            { "tail_base", 0.0, 96.0, -118.0, 24.0F, 28.0F },
            { "tail_tip", 0.0, 64.0, -158.0, 30.0F, 30.0F }
    };

    public CowonculusEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 2500;
        this.noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 2000.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 24.0)
                .add(Attributes.FOLLOW_RANGE, 400.0)
                .add(Attributes.ARMOR, 14.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BEAM_TICKS, 0);
        builder.define(DATA_BEAM_X, 0.0F);
        builder.define(DATA_BEAM_Y, 0.0F);
        builder.define(DATA_BEAM_Z, 0.0F);
        builder.define(DATA_TAIL_TICKS, 0);
        builder.define(DATA_SONAR_TICKS, 0);
        builder.define(DATA_WALK_PHASE, 0.0F);
    }

    public int getBeamTicks() {
        return this.entityData.get(DATA_BEAM_TICKS);
    }

    public Vec3 getBeamTarget() {
        return new Vec3(this.entityData.get(DATA_BEAM_X), this.entityData.get(DATA_BEAM_Y),
                this.entityData.get(DATA_BEAM_Z));
    }

    public int getTailTicks() {
        return this.entityData.get(DATA_TAIL_TICKS);
    }

    public int getSonarTicks() {
        return this.entityData.get(DATA_SONAR_TICKS);
    }

    public float getWalkPhase() {
        return this.entityData.get(DATA_WALK_PHASE);
    }

    public Vec3 getMouthWorldPos() {
        return localToWorld(0.0, 120.0, 158.0);
    }

    public Vec3 localToWorld(double right, double up, double forward) {
        double rad = Math.toRadians(this.yBodyRot);
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);
        double wx = this.getX() + (-sin * forward) + (-cos * right);
        double wy = this.getY() + up;
        double wz = this.getZ() + (cos * forward) + (-sin * right);
        return new Vec3(wx, wy, wz);
    }

    @Override
    protected boolean updateInWaterStateAndDoFluidPushing() {
        return false;
    }

    @Override
    protected void checkInsideBlocks() {
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    private void ensurePartsSpawned(ServerLevel serverLevel) {
        if (this.parts.size() == PART_LAYOUT.length && this.parts.stream().allMatch(Entity::isAlive)) {
            return;
        }
        for (CowonculusPartEntity p : this.parts) {
            p.discard();
        }
        this.parts.clear();

        for (Object[] spec : PART_LAYOUT) {
            CowonculusPartEntity part = ModEntities.COWONCULUS_PART.create(serverLevel);
            if (part != null) {
                part.configure(this, (String) spec[0], (Float) spec[4], (Float) spec[5]);
                Vec3 pos = localToWorld((Double) spec[1], (Double) spec[2], (Double) spec[3]);
                part.setPos(pos.x, pos.y, pos.z);
                serverLevel.addFreshEntity(part);
                this.parts.add(part);
            }
        }
    }

    private void updatePartPositions() {
        float tailSwing = 0.0F;
        int tt = this.getTailTicks();
        if (tt > 0) {
            tailSwing = Mth.sin(((float) tt / 30.0F) * (float) Math.PI * 2.0F) * 65.0F;
        }

        for (int i = 0; i < this.parts.size() && i < PART_LAYOUT.length; i++) {
            Object[] spec = PART_LAYOUT[i];
            double right = (Double) spec[1];
            double up = (Double) spec[2];
            double forward = (Double) spec[3];

            if ("tail_base".equals(spec[0])) {
                right += tailSwing * 0.45;
            } else if ("tail_tip".equals(spec[0])) {
                right += tailSwing;
            }

            Vec3 pos = localToWorld(right, up, forward);
            CowonculusPartEntity part = this.parts.get(i);
            if (part.distanceToSqr(pos.x, pos.y, pos.z) > 0.01) {
                part.setPos(pos.x, pos.y, pos.z);
            }
        }
    }

    public boolean hurtFromPart(CowonculusPartEntity part, DamageSource source, float amount) {
        float mult = ("head".equals(part.getPartName()) || "udder".equals(part.getPartName())) ? 1.2F : 1.0F;
        return super.hurt(source, amount * mult);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 640.0 * 640.0;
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

    private List<ServerPlayer> findNearbyPlayers(ServerLevel level, double radius) {
        double r2 = radius * radius;
        List<ServerPlayer> result = new ArrayList<>();
        for (ServerPlayer sp : level.players()) {
            if (sp.distanceToSqr(this) <= r2) {
                result.add(sp);
            }
        }
        return result;
    }

    private void updateChunkTicket(ServerLevel serverLevel) {
        ChunkPos current = new ChunkPos(this.blockPosition());
        if (this.lastTicketChunk != null && !this.lastTicketChunk.equals(current)) {
            serverLevel.getChunkSource().removeRegionTicket(COWONCULUS_TICKET, this.lastTicketChunk, 2,
                    this.lastTicketChunk);
            this.lastTicketChunk = null;
        }
        if (this.lastTicketChunk == null || this.tickCount % 30 == 0) {
            serverLevel.getChunkSource().addRegionTicket(COWONCULUS_TICKET, current, 2, current);
            this.lastTicketChunk = current;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();

        // Lightweight client-side oozing butter & purple corruption spore drips
        if (this.level().isClientSide) {
            if (this.tickCount % 3 == 0) {
                Vec3 drip = localToWorld(
                        (this.random.nextDouble() - 0.5) * 90.0,
                        42.0 + this.random.nextDouble() * 48.0,
                        (this.random.nextDouble() - 0.5) * 140.0);
                this.level().addParticle(ParticleTypes.FALLING_HONEY, drip.x, drip.y, drip.z, 0.0, -0.4, 0.0);
                this.level().addParticle(ParticleTypes.WITCH, drip.x, drip.y + 20.0, drip.z, 0.0, 0.05, 0.0);
            }
            return;
        }

        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        this.updateChunkTicket(serverLevel);
        this.ensurePartsSpawned(serverLevel);

        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        this.bossEvent.setName(this.getDisplayName());

        List<ServerPlayer> nearbyPlayers = this.findNearbyPlayers(serverLevel, 340.0);

        Player target = null;
        double bestDistSq = 400.0 * 400.0;
        for (ServerPlayer sp : serverLevel.players()) {
            if (!sp.isAlive() || sp.isSpectator())
                continue;
            double d2 = sp.distanceToSqr(this);
            if (d2 < bestDistSq && !sp.isCreative()) {
                bestDistSq = d2;
                target = sp;
            }
        }
        if (target == null && !nearbyPlayers.isEmpty()) {
            target = nearbyPlayers.get(0);
        }

        if (this.tickCount % 15 == 0) {
            CowonculusAtmospherePayload env = new CowonculusAtmospherePayload(
                    CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 0.0F);
            for (ServerPlayer sp : nearbyPlayers) {
                ServerPlayNetworking.send(sp, env);
                this.bossEvent.addPlayer(sp);
            }
        }

        if (target != null) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double horizDist = Math.sqrt(dx * dx + dz * dz);

            float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            this.yBodyRot = Mth.approachDegrees(this.yBodyRot, targetYaw, 1.4F);
            this.setYRot(this.yBodyRot);
            this.yHeadRot = this.yBodyRot;

            if (horizDist > 42.0) {
                double marchSpeed = 0.34;
                double vx = (dx / horizDist) * marchSpeed;
                double vz = (dz / horizDist) * marchSpeed;
                int surfaceY = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        Mth.floor(this.getX() + vx * 4.0), Mth.floor(this.getZ() + vz * 4.0));
                double nextY = Mth.lerp(0.12, this.getY(), surfaceY);
                this.setPos(this.getX() + vx, nextY, this.getZ() + vz);
                this.setDeltaMovement(vx, 0.0, vz);

                this.entityData.set(DATA_WALK_PHASE, this.getWalkPhase() + 0.065F);

                this.stepSoundTimer++;
                if (this.stepSoundTimer >= 36) {
                    this.stepSoundTimer = 0;
                    for (ServerPlayer sp : nearbyPlayers) {
                        sp.playNotifySound(SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 3.0F, 0.25F);
                        sp.playNotifySound(SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.4F, 0.35F);
                        ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                                CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 0.75F));
                    }
                }
            }

            tickAttacks(serverLevel, target, nearbyPlayers, horizDist);
        }

        if (this.tickCount % 3 == 0) {
            checkHoofStomps(serverLevel, nearbyPlayers);
        }

        this.updatePartPositions();
    }

    private void tickAttacks(ServerLevel level, Player target, List<ServerPlayer> nearbyPlayers, double dist) {
        if (this.beamCooldown > 0)
            this.beamCooldown--;
        if (this.sonarCooldown > 0)
            this.sonarCooldown--;
        if (this.tailCooldown > 0)
            this.tailCooldown--;

        // 1. Mouth Butter Beacon Beam (Double Butter Beacon damage = 24.0F)
        int bt = this.getBeamTicks();
        if (bt > 0) {
            this.entityData.set(DATA_BEAM_TICKS, bt - 1);
            Vec3 tracked = this.getBeamTarget().lerp(target.getEyePosition(), 0.14);
            this.entityData.set(DATA_BEAM_X, (float) tracked.x);
            this.entityData.set(DATA_BEAM_Y, (float) tracked.y);
            this.entityData.set(DATA_BEAM_Z, (float) tracked.z);

            if (bt <= 60) {
                performMouthBeaconBeamTick(level, tracked, bt);
            } else if (bt % 6 == 0) {
                Vec3 mouth = getMouthWorldPos();
                level.sendParticles(ParticleTypes.GLOW, mouth.x, mouth.y, mouth.z, 12, 5.0, 5.0, 5.0, 0.08);
            }
        } else if (this.beamCooldown <= 0 && dist <= 260.0) {
            this.entityData.set(DATA_BEAM_TICKS, 85);
            this.entityData.set(DATA_BEAM_X, (float) target.getX());
            this.entityData.set(DATA_BEAM_Y, (float) target.getEyeY());
            this.entityData.set(DATA_BEAM_Z, (float) target.getZ());
            this.beamCooldown = 190 + this.random.nextInt(70);
            for (ServerPlayer sp : nearbyPlayers) {
                sp.playNotifySound(SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 0.35F);
            }
        }

        // 2. Sonar Moo Blast
        int st = this.getSonarTicks();
        if (st > 0) {
            this.entityData.set(DATA_SONAR_TICKS, st - 1);
            if (st == 18) {
                unleashSonarMoo(level, target, nearbyPlayers);
            }
        } else if (this.sonarCooldown <= 0 && dist <= 220.0) {
            this.entityData.set(DATA_SONAR_TICKS, 40);
            this.sonarCooldown = 210 + this.random.nextInt(80);
            for (ServerPlayer sp : nearbyPlayers) {
                sp.playNotifySound(SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3.5F, 0.32F);
            }
        }

        // 3. Tail Flick (12 hearts = 24.0F + Ender Dragon launch)
        int tt = this.getTailTicks();
        if (tt > 0) {
            this.entityData.set(DATA_TAIL_TICKS, tt - 1);
            if (tt == 14) {
                performTailFlickStrike(level, nearbyPlayers);
            }
        } else if (this.tailCooldown <= 0 && dist <= 135.0) {
            this.entityData.set(DATA_TAIL_TICKS, 30);
            this.tailCooldown = 110 + this.random.nextInt(50);
            for (ServerPlayer sp : nearbyPlayers) {
                sp.playNotifySound(SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 3.5F, 0.45F);
            }
        }
    }

    private void performMouthBeaconBeamTick(ServerLevel level, Vec3 endPos, int remainingTicks) {
        if (remainingTicks % 2 == 0) {
            Vec3 start = getMouthWorldPos();
            Vec3 delta = endPos.subtract(start);
            double len = delta.length();
            Vec3 dir = len > 0.01 ? delta.normalize() : Vec3.ZERO;

            int steps = Math.min(24, Math.max(6, (int) (len / 8.0)));
            for (int i = 1; i <= steps; i++) {
                Vec3 p = start.add(dir.scale((len * i) / steps));
                level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 1, 1.0, 1.0, 1.0, 0.02);
                level.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 1, 1.2, 1.2, 1.2, 0.01);
            }
            level.sendParticles(ParticleTypes.EXPLOSION, endPos.x, endPos.y, endPos.z, 1, 2.0, 1.5, 2.0, 0.04);
        }

        if (remainingTicks % 10 == 0) {
            DamageSource beamSource = new DamageSource(
                    level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(CowonculusEvents.BEAM_DAMAGE),
                    this);

            List<LivingEntity> victims = level.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(endPos, endPos).inflate(10.0),
                    e -> e != this && !(e instanceof CowonculusEntity) && e.isAlive());
            for (LivingEntity victim : victims) {
                victim.hurt(beamSource, 24.0F);
                victim.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 140, 1));
                victim.igniteForSeconds(4);
            }
            level.playSound(null, endPos.x, endPos.y, endPos.z,
                    SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.6F, 0.45F);
        }
    }

    private void unleashSonarMoo(ServerLevel level, Player primaryTarget, List<ServerPlayer> nearbyPlayers) {
        Vec3 mouth = getMouthWorldPos();
        Vec3 targetPos = primaryTarget.getEyePosition();
        Vec3 dir = targetPos.subtract(mouth);
        double dist = Math.min(220.0, dir.length());
        Vec3 step = dist > 0.01 ? dir.normalize() : Vec3.ZERO;

        int rings = Math.min(28, Math.max(8, Mth.floor(dist / 6.0)));
        for (int i = 1; i <= rings; i++) {
            Vec3 p = mouth.add(step.scale(i * 6.0));
            level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 1.2, 1.2, 1.2, 0.0);
        }

        for (ServerPlayer sp : nearbyPlayers) {
            sp.playNotifySound(SoundEvents.COW_AMBIENT, SoundSource.HOSTILE, 6.0F, 0.20F);
            sp.playNotifySound(SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 4.5F, 0.38F);
            ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                    CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 1.6F));

            if (sp == primaryTarget || sp.distanceTo(this) <= 135.0) {
                sp.hurt(level.damageSources().sonicBoom(this), 18.0F);
                Vec3 push = sp.position().subtract(this.position()).normalize();
                sp.push(push.x * 2.4, 0.75, push.z * 2.4);
                sp.hurtMarked = true;
                sp.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                sp.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
            }
        }
    }

    private void performTailFlickStrike(ServerLevel level, List<ServerPlayer> nearbyPlayers) {
        Vec3 tailSweepCenter = localToWorld(0.0, 22.0, -110.0);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, tailSweepCenter.x, tailSweepCenter.y, tailSweepCenter.z,
                4, 24.0, 10.0, 24.0, 0.1);

        for (ServerPlayer sp : nearbyPlayers) {
            sp.playNotifySound(SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 3.5F, 0.35F);
            sp.playNotifySound(SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 3.0F, 0.40F);

            if (sp.isAlive() && !sp.isSpectator()
                    && (sp.position().distanceTo(tailSweepCenter) <= 95.0 || sp.distanceTo(this) <= 85.0)) {
                sp.hurt(level.damageSources().mobAttack(this), 24.0F);
                Vec3 away = sp.position().subtract(this.position());
                Vec3 horiz = new Vec3(away.x, 0.0, away.z);
                if (horiz.lengthSqr() < 0.01)
                    horiz = new Vec3(1.0, 0.0, 0.0);
                horiz = horiz.normalize();
                sp.setDeltaMovement(horiz.x * 2.4, 2.25, horiz.z * 2.4);
                sp.hurtMarked = true;
            }
        }
    }

    /**
     * Zero-scan direct player check: stepping on a player with any colossal hoof
     * kills them instantly.
     */
    private void checkHoofStomps(ServerLevel level, List<ServerPlayer> nearbyPlayers) {
        if (nearbyPlayers.isEmpty() || this.parts.size() < 4) {
            return;
        }
        DamageSource stompSource = new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(CowonculusEvents.STOMP_DAMAGE),
                this);

        for (ServerPlayer victim : nearbyPlayers) {
            if (!victim.isAlive() || victim.isCreative() || victim.isSpectator())
                continue;
            for (int i = 0; i < 4; i++) {
                CowonculusPartEntity leg = this.parts.get(i);
                if (Math.abs(victim.getX() - leg.getX()) <= 15.0
                        && Math.abs(victim.getZ() - leg.getZ()) <= 15.0
                        && victim.getY() >= leg.getY() - 2.0
                        && victim.getY() <= leg.getY() + 11.0) {
                    victim.invulnerableTime = 0;
                    victim.hurt(stompSource, 10000.0F);
                    level.sendParticles(ParticleTypes.EXPLOSION, victim.getX(), victim.getY(), victim.getZ(),
                            6, 2.0, 0.5, 2.0, 0.1);
                    level.playSound(null, victim.blockPosition(), SoundEvents.ANVIL_LAND,
                            SoundSource.HOSTILE, 2.5F, 0.35F);
                    break;
                }
            }
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (this.level() instanceof ServerLevel serverLevel) {
            CowonculusAtmospherePayload clear = new CowonculusAtmospherePayload(
                    CowonculusAtmospherePayload.SKY_NORMAL, 0.0F, 0.0F);
            for (ServerPlayer sp : serverLevel.players()) {
                ServerPlayNetworking.send(sp, clear);
            }
            cleanupPartsAndTicket(serverLevel);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (this.level() instanceof ServerLevel serverLevel) {
            cleanupPartsAndTicket(serverLevel);
        } else {
            this.parts.clear();
        }
    }

    private void cleanupPartsAndTicket(ServerLevel serverLevel) {
        if (this.lastTicketChunk != null) {
            serverLevel.getChunkSource().removeRegionTicket(COWONCULUS_TICKET, this.lastTicketChunk, 2,
                    this.lastTicketChunk);
            this.lastTicketChunk = null;
        }
        for (CowonculusPartEntity p : this.parts) {
            p.discard();
        }
        this.parts.clear();
    }

    @Override
    public void travel(Vec3 travelVector) {
        this.move(MoverType.SELF, Vec3.ZERO);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COW_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.COW_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDER_DRAGON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.24F + this.random.nextFloat() * 0.06F;
    }

    @Override
    protected float getSoundVolume() {
        return 6.0F;
    }
}