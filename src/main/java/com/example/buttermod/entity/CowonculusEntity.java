package com.example.buttermod.entity;

import com.example.buttermod.network.CowonculusAtmospherePayload;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.util.ButterWorldData;
import com.example.buttermod.util.CowonculusEvents;
import com.example.buttermod.util.ModAdvancements;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CowonculusEntity extends Monster {
    public static final float SCALE = 28.0F;
    public static final int TEAT_COUNT = 6;
    public static final float HIND_PIVOT_Z = 49.0F;
    public static final int REAR_TOTAL_TICKS = 90;
    public static final int REAR_IMPACT_TICK = 18;
    public static final float MAX_REAR_DEGREES = 56.0F;
    public static final int SNEEZE_TOTAL_TICKS = 46;
    public static final int SNEEZE_BURST_TICK = 20;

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
    private static final EntityDataAccessor<Integer> DATA_MILK_TICKS = SynchedEntityData
            .defineId(CowonculusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_MILK_X = SynchedEntityData.defineId(CowonculusEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_MILK_Y = SynchedEntityData.defineId(CowonculusEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_MILK_Z = SynchedEntityData.defineId(CowonculusEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_REAR_TICKS = SynchedEntityData
            .defineId(CowonculusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SNEEZE_TICKS = SynchedEntityData
            .defineId(CowonculusEntity.class, EntityDataSerializers.INT);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.NOTCHED_20);

    private final List<CowonculusPartEntity> parts = new ArrayList<>();
    private final Set<UUID> beamEffectRolledTargets = new HashSet<>();
    @Nullable
    private ChunkPos lastTicketChunk;
    private int beamCooldown = 140;
    private int sonarCooldown = 180;
    private int tailCooldown = 90;
    private int milkCooldown = 40;
    private int rearCooldown = 360;
    private int sneezeCooldown = 120;
    private int stepSoundTimer = 0;
    private boolean stepAlternate = false;
    private boolean enragedAnnounced = false;

    private static final Object[][] PART_LAYOUT = {
            { "leg_fl", -35.0, 0.0, 49.0, 28.0F, 60.0F },
            { "leg_fr", 35.0, 0.0, 49.0, 28.0F, 60.0F },
            { "leg_bl", -35.0, 0.0, -49.0, 28.0F, 60.0F },
            { "leg_br", 35.0, 0.0, -49.0, 28.0F, 60.0F },
            { "torso_fl", -21.0, 56.0, 44.0, 42.0F, 60.0F },
            { "torso_fr", 21.0, 56.0, 44.0, 42.0F, 60.0F },
            { "torso_ml", -21.0, 52.0, 0.0, 44.0F, 64.0F },
            { "torso_mr", 21.0, 52.0, 0.0, 44.0F, 64.0F },
            { "torso_bl", -21.0, 56.0, -44.0, 42.0F, 60.0F },
            { "torso_br", 21.0, 56.0, -44.0, 42.0F, 60.0F },
            { "hump_f", 0.0, 114.0, 20.0, 48.0F, 26.0F },
            { "hump_b", 0.0, 114.0, -18.0, 48.0F, 26.0F },
            { "udder", 0.0, 18.0, -23.0, 44.0F, 36.0F },
            { "neck", 0.0, 66.0, 72.0, 40.0F, 56.0F },
            { "head", 0.0, 84.0, 105.0, 52.0F, 50.0F },
            { "snout", 0.0, 78.0, 136.0, 44.0F, 38.0F },
            { "horn_l", -36.0, 128.0, 112.0, 18.0F, 36.0F },
            { "horn_r", 36.0, 128.0, 112.0, 18.0F, 36.0F },
            { "tail_base", 0.0, 74.0, -80.0, 20.0F, 24.0F },
            { "tail_mid", 0.0, 62.0, -108.0, 18.0F, 20.0F },
            { "tail_tip", 0.0, 48.0, -134.0, 28.0F, 28.0F }
    };

    private static final double[][] TEAT_OFFSETS = {
            { -13.1, 19.25, -12.25 },
            { 13.1, 19.25, -12.25 },
            { -13.1, 17.50, -24.50 },
            { 13.1, 17.50, -24.50 },
            { -7.0, 19.25, -36.75 },
            { 7.0, 17.50, -36.75 }
    };

    public CowonculusEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5000;
        this.noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10000.0)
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
        builder.define(DATA_MILK_TICKS, 0);
        builder.define(DATA_MILK_X, 0.0F);
        builder.define(DATA_MILK_Y, 0.0F);
        builder.define(DATA_MILK_Z, 0.0F);
        builder.define(DATA_REAR_TICKS, 0);
        builder.define(DATA_SNEEZE_TICKS, 0);
    }

    public boolean isEnraged() {
        return this.getHealth() <= this.getMaxHealth() * 0.5F;
    }

    /**
     * Doubles damage on all existing attacks once Cowmunculus hits half health or
     * lower.
     */
    private float getDamageMultiplier() {
        return this.isEnraged() ? 2.0F : 1.0F;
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

    public int getMilkSprayTicks() {
        return this.entityData.get(DATA_MILK_TICKS);
    }

    public Vec3 getMilkSprayTarget() {
        return new Vec3(this.entityData.get(DATA_MILK_X), this.entityData.get(DATA_MILK_Y),
                this.entityData.get(DATA_MILK_Z));
    }

    public int getRearTicks() {
        return this.entityData.get(DATA_REAR_TICKS);
    }

    public int getSneezeTicks() {
        return this.entityData.get(DATA_SNEEZE_TICKS);
    }

    public float getRearProgress(float partialTick) {
        int ticks = this.getRearTicks();
        if (ticks <= 0) {
            return 0.0F;
        }
        float t = Math.max(0.0F, ticks - partialTick);
        if (t > 44.0F) {
            float p = Mth.clamp((REAR_TOTAL_TICKS - t) / (REAR_TOTAL_TICKS - 44.0F), 0.0F, 1.0F);
            return p * p * (3.0F - 2.0F * p);
        } else if (t > 28.0F) {
            return 1.0F + Mth.sin(t * 1.4F) * 0.025F;
        } else if (t > REAR_IMPACT_TICK) {
            float p = Mth.clamp((t - REAR_IMPACT_TICK) / (28.0F - REAR_IMPACT_TICK), 0.0F, 1.0F);
            return p * p;
        }
        return 0.0F;
    }

    public Vec3 getMouthWorldPos() {
        return localToWorld(0.0, 86.0, 132.0);
    }

    public Vec3 getTeatWorldPos(int index) {
        double[] off = TEAT_OFFSETS[Mth.clamp(index, 0, TEAT_COUNT - 1)];
        return localToWorld(off[0], off[1], off[2]);
    }

    public Vec3 getMilkStreamEndPos(int index, Vec3 baseTarget, float ageTicks) {
        double angle = (index * (Math.PI * 2.0 / TEAT_COUNT)) + ageTicks * 0.09;
        double sway = 1.25 + Math.sin(ageTicks * 0.17 + index * 1.4) * 0.65;
        return new Vec3(
                baseTarget.x + Math.cos(angle) * sway,
                baseTarget.y,
                baseTarget.z + Math.sin(angle) * sway);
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

    @Override
    public boolean isPickable() {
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
            tailSwing = Mth.sin(((float) tt / 30.0F) * (float) Math.PI * 2.0F) * 48.0F;
        }

        float rearProg = this.getRearProgress(0.0F);
        double rearRad = Math.toRadians(rearProg * MAX_REAR_DEGREES);
        double cosR = Math.cos(rearRad);
        double sinR = Math.sin(rearRad);

        for (int i = 0; i < this.parts.size() && i < PART_LAYOUT.length; i++) {
            Object[] spec = PART_LAYOUT[i];
            double right = (Double) spec[1];
            double up = (Double) spec[2];
            double forward = (Double) spec[3];

            String name = (String) spec[0];
            if ("tail_base".equals(name)) {
                right += tailSwing * 0.35;
            } else if ("tail_mid".equals(name)) {
                right += tailSwing * 0.70;
            } else if ("tail_tip".equals(name)) {
                right += tailSwing;
            }

            if (rearProg > 0.005F && !"leg_bl".equals(name) && !"leg_br".equals(name)) {
                double relF = forward - (-HIND_PIVOT_Z);
                double rotUp = Math.max(0.0, up * cosR + relF * sinR);
                double rotRelF = relF * cosR - up * sinR;
                up = rotUp;
                forward = (-HIND_PIVOT_Z) + rotRelF;
            }

            Vec3 pos = localToWorld(right, up, forward);
            CowonculusPartEntity part = this.parts.get(i);
            if (part.distanceToSqr(pos.x, pos.y, pos.z) > 0.01) {
                part.setPos(pos.x, pos.y, pos.z);
            }
        }
    }

    public boolean hurtFromPart(CowonculusPartEntity part, DamageSource source, float amount) {
        String name = part.getPartName();
        float mult = 1.0F;
        if ("udder".equals(name)) {
            mult = 5.0F;
        } else if ("head".equals(name) || "snout".equals(name) || "horn_l".equals(name) || "horn_r".equals(name)) {
            mult = 2.0F;
        }
        boolean hit = super.hurt(source, amount * mult);
        if (hit && mult > 1.0F && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT,
                    part.getX(), part.getY() + part.getBbHeight() * 0.5, part.getZ(),
                    mult >= 5.0F ? 28 : 14, 4.0, 4.0, 4.0, 0.25);
            sl.playSound(null, part.getX(), part.getY() + part.getBbHeight() * 0.5, part.getZ(),
                    SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 2.2F, mult >= 5.0F ? 1.35F : 1.05F);
        }
        return hit;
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

        if (this.level().isClientSide) {
            if (this.tickCount % 3 == 0) {
                Vec3 drip = localToWorld(
                        (this.random.nextDouble() - 0.5) * 62.0,
                        30.0 + this.random.nextDouble() * 34.0,
                        (this.random.nextDouble() - 0.5) * 98.0);
                this.level().addParticle(ParticleTypes.FALLING_HONEY, drip.x, drip.y, drip.z, 0.0, -0.4, 0.0);
                this.level().addParticle(
                        this.isEnraged() ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.WITCH,
                        drip.x, drip.y + 14.0, drip.z, 0.0, 0.05, 0.0);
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

        // Phase 2 Enrage transition at <= 50% HP
        if (this.isEnraged() && !this.enragedAnnounced) {
            this.enragedAnnounced = true;
            this.bossEvent.setColor(BossEvent.BossBarColor.RED);
            Component rageMsg = Component.literal("Cowmunculus grows furious! Its attacks now deal double damage!")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
            for (ServerPlayer sp : nearbyPlayers) {
                sp.sendSystemMessage(rageMsg);
                sp.playNotifySound(ModSounds.COWONCULUS_ENRAGE, SoundSource.HOSTILE, 6.0F, 0.50F);
                sp.playNotifySound(ModSounds.COWONCULUS_SLAM_EARTHQUAKE, SoundSource.HOSTILE, 5.0F, 0.50F);
                ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                        CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 2.4F, 0.0F));
            }
        } else if (!this.isEnraged() && this.enragedAnnounced) {
            this.enragedAnnounced = false;
            this.bossEvent.setColor(BossEvent.BossBarColor.PURPLE);
        }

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
                    CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 0.0F, 0.0F);
            for (ServerPlayer sp : nearbyPlayers) {
                ServerPlayNetworking.send(sp, env);
                this.bossEvent.addPlayer(sp);
            }
        }

        if (target != null) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double horizDist = Math.sqrt(dx * dx + dz * dz);

            boolean rearing = this.getRearTicks() > 0;

            float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            this.yBodyRot = Mth.approachDegrees(this.yBodyRot, targetYaw, rearing ? 0.35F : 1.4F);
            this.setYRot(this.yBodyRot);
            this.yHeadRot = this.yBodyRot;

            if (!rearing && horizDist > 30.0) {
                double marchSpeed = 0.32;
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
                    triggerHoofLandingShockwave(serverLevel, nearbyPlayers);
                }
            }

            tickAttacks(serverLevel, target, nearbyPlayers, horizDist);
        }

        if (this.getRearTicks() <= REAR_IMPACT_TICK && this.tickCount % 3 == 0) {
            checkHoofStomps(serverLevel, nearbyPlayers);
        }

        this.updatePartPositions();
    }

    private void triggerHoofLandingShockwave(ServerLevel level, List<ServerPlayer> nearbyPlayers) {
        this.stepAlternate = !this.stepAlternate;
        int[] landingIndices = this.stepAlternate ? new int[] { 0, 3 } : new int[] { 1, 2 };

        for (int idx : landingIndices) {
            if (idx >= this.parts.size())
                continue;
            CowonculusPartEntity hoof = this.parts.get(idx);
            double hx = hoof.getX();
            double hy = hoof.getY() + 1.0;
            double hz = hoof.getZ();

            level.sendParticles(ParticleTypes.EXPLOSION, hx, hy, hz, 6, 8.0, 1.0, 8.0, 0.12);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, hx, hy, hz, 16, 10.0, 0.8, 10.0, 0.08);
            level.playSound(null, hx, hy, hz, ModSounds.COWONCULUS_STEP, SoundSource.HOSTILE, 3.6F, 0.50F);
            level.playSound(null, hx, hy, hz, ModSounds.COWONCULUS_SLAM_CRACK, SoundSource.HOSTILE, 1.8F, 0.50F);
            level.playSound(null, hx, hy, hz, ModSounds.COWONCULUS_SLAM_EARTHQUAKE, SoundSource.HOSTILE, 1.5F, 0.52F);

            for (ServerPlayer sp : nearbyPlayers) {
                double d = Math.hypot(sp.getX() - hx, sp.getZ() - hz);
                if (d <= 36.0 && Math.abs(sp.getY() - hoof.getY()) <= 18.0) {
                    float falloff = (float) Mth.clamp(1.0 - (d / 36.0), 0.25, 1.0);
                    ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                            CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 1.85F * falloff, 0.0F));

                    if (!sp.isSpectator() && !sp.getAbilities().flying) {
                        Vec3 push = new Vec3(sp.getX() - hx, 0.0, sp.getZ() - hz);
                        if (push.lengthSqr() < 0.01)
                            push = new Vec3(1.0, 0.0, 0.0);
                        push = push.normalize();
                        double strength = 0.85 + 0.85 * falloff;
                        double lift = 0.52 + 0.38 * falloff;
                        sp.setDeltaMovement(
                                sp.getDeltaMovement().x * 0.3 + push.x * strength,
                                Math.max(sp.getDeltaMovement().y, lift),
                                sp.getDeltaMovement().z * 0.3 + push.z * strength);
                        sp.hurtMarked = true;
                    }
                } else if (d <= 140.0) {
                    ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                            CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 0.70F, 0.0F));
                }
            }
        }
    }

    private void tickAttacks(ServerLevel level, Player target, List<ServerPlayer> nearbyPlayers, double dist) {
        if (this.beamCooldown > 0)
            this.beamCooldown--;
        if (this.sonarCooldown > 0)
            this.sonarCooldown--;
        if (this.tailCooldown > 0)
            this.tailCooldown--;
        if (this.rearCooldown > 0)
            this.rearCooldown--;
        if (this.sneezeCooldown > 0)
            this.sneezeCooldown--;

        // 0. Rare Rear-Up & Distorted Earthquake Front-Hoof Slam
        int rt = this.getRearTicks();
        if (rt > 0) {
            this.entityData.set(DATA_REAR_TICKS, rt - 1);

            if (rt == 65 || rt == 42) {
                for (ServerPlayer sp : nearbyPlayers) {
                    sp.playNotifySound(ModSounds.COWONCULUS_ROAR, SoundSource.HOSTILE, 4.0F, 0.50F);
                    sp.playNotifySound(ModSounds.COWONCULUS_SLAM_EARTHQUAKE, SoundSource.HOSTILE, 2.2F, 0.50F);
                    ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                            CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 0.65F, 0.0F));
                }
            }

            if (rt == REAR_IMPACT_TICK) {
                performRearSlamImpact(level, nearbyPlayers);
            } else if (rt == 15 || rt == 10 || rt == 4) {
                float afterShake = (rt == 15) ? 4.8F : (rt == 10 ? 3.8F : 2.4F);
                for (ServerPlayer sp : nearbyPlayers) {
                    ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                            CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, afterShake, 0.0F));
                    sp.playNotifySound(ModSounds.COWONCULUS_SLAM_EARTHQUAKE, SoundSource.HOSTILE,
                            rt == 4 ? 3.6F : 5.2F, 0.50F + (18 - rt) * 0.004F);
                    if (rt == 15 || rt == 10) {
                        sp.playNotifySound(ModSounds.COWONCULUS_SLAM_DISTORT, SoundSource.HOSTILE, 4.2F, 0.53F);
                        sp.playNotifySound(ModSounds.COWONCULUS_SLAM_CRACK, SoundSource.HOSTILE, 3.8F, 0.50F);
                    }
                }
            }
            return;
        } else if (this.rearCooldown <= 0
                && this.getBeamTicks() <= 0
                && this.getTailTicks() <= 0
                && this.getSneezeTicks() <= 0
                && dist <= 145.0
                && this.tickCount % 20 == 0
                && this.random.nextFloat() < 0.14F) {
            this.entityData.set(DATA_REAR_TICKS, REAR_TOTAL_TICKS);
            this.entityData.set(DATA_MILK_TICKS, 0);
            this.rearCooldown = 540 + this.random.nextInt(300);
            for (ServerPlayer sp : nearbyPlayers) {
                sp.playNotifySound(ModSounds.COWONCULUS_REAR, SoundSource.HOSTILE, 6.0F, 0.50F);
                sp.playNotifySound(ModSounds.COWONCULUS_ROAR_LAYER, SoundSource.HOSTILE, 4.5F, 0.50F);
                ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                        CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 0.85F, 0.0F));
            }
            return;
        }

        // 1. Mouth Butter Beacon Beam (2x damage when <= 50% HP + 40% chance to erupt 8
        // Greasy Worms!)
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
                level.sendParticles(ParticleTypes.GLOW, mouth.x, mouth.y, mouth.z, 12, 4.5, 4.5, 4.5, 0.08);
            }
        } else if (this.beamCooldown <= 0 && this.getSneezeTicks() <= 0 && dist <= 230.0) {
            this.beamEffectRolledTargets.clear();
            this.entityData.set(DATA_BEAM_TICKS, 85);
            this.entityData.set(DATA_BEAM_X, (float) target.getX());
            this.entityData.set(DATA_BEAM_Y, (float) target.getEyeY());
            this.entityData.set(DATA_BEAM_Z, (float) target.getZ());
            this.beamCooldown = 190 + this.random.nextInt(70);
            for (ServerPlayer sp : nearbyPlayers) {
                sp.playNotifySound(ModSounds.COWONCULUS_BEAM_CHARGE, SoundSource.HOSTILE, 3.0F, 0.52F);
            }

            // Phase 2 (<= 50% HP): 40% chance of 8 Greasy Worms erupting from the ground!
            if (this.isEnraged() && this.random.nextFloat() < 0.40F) {
                eruptGreasyWorms(level, target, nearbyPlayers);
            }
        }

        // 2. Phase 2 Sneeze Attack (<= 50% HP: deals 18 damage to everything nearby)
        int snt = this.getSneezeTicks();
        if (snt > 0) {
            this.entityData.set(DATA_SNEEZE_TICKS, snt - 1);
            if (snt == SNEEZE_BURST_TICK) {
                performSneezeAttack(level, nearbyPlayers);
            } else if (snt > SNEEZE_BURST_TICK && snt % 5 == 0) {
                Vec3 snout = getMouthWorldPos();
                level.sendParticles(ParticleTypes.SNEEZE, snout.x, snout.y, snout.z, 10, 4.0, 3.0, 4.0, 0.08);
            }
        } else if (this.isEnraged()
                && this.sneezeCooldown <= 0
                && this.getBeamTicks() <= 0
                && dist <= 135.0) {
            this.entityData.set(DATA_SNEEZE_TICKS, SNEEZE_TOTAL_TICKS);
            this.sneezeCooldown = 180 + this.random.nextInt(90);
            for (ServerPlayer sp : nearbyPlayers) {
                sp.playNotifySound(ModSounds.COWONCULUS_SNEEZE_INHALE, SoundSource.HOSTILE, 4.5F, 0.52F);
            }
        }

        // 3. Sonar Moo Blast
        int st = this.getSonarTicks();
        if (st > 0) {
            this.entityData.set(DATA_SONAR_TICKS, st - 1);
            if (st == 18) {
                unleashSonarMoo(level, target, nearbyPlayers);
            }
        } else if (this.sonarCooldown <= 0 && dist <= 200.0) {
            this.entityData.set(DATA_SONAR_TICKS, 40);
            this.sonarCooldown = 210 + this.random.nextInt(80);
            for (ServerPlayer sp : nearbyPlayers) {
                sp.playNotifySound(ModSounds.COWONCULUS_SONAR_CHARGE, SoundSource.HOSTILE, 3.5F, 0.50F);
            }
        }

        // 4. Tail Flick
        int tt = this.getTailTicks();
        if (tt > 0) {
            this.entityData.set(DATA_TAIL_TICKS, tt - 1);
            if (tt == 14) {
                performTailFlickStrike(level, nearbyPlayers);
            }
        } else if (this.tailCooldown <= 0 && dist <= 105.0) {
            this.entityData.set(DATA_TAIL_TICKS, 30);
            this.tailCooldown = 110 + this.random.nextInt(50);
            for (ServerPlayer sp : nearbyPlayers) {
                sp.playNotifySound(ModSounds.COWONCULUS_TAIL_SWING, SoundSource.HOSTILE, 3.5F, 0.52F);
            }
        }

        // 5. Udder Milk Spray Attack (8s duration + 12-17s cooldown, 2x damage when <=
        // 50% HP)
        ServerPlayer underneath = findPlayerUnderneath(nearbyPlayers);
        int mt = this.getMilkSprayTicks();
        if (mt > 0) {
            int nextMt = mt - 1;
            this.entityData.set(DATA_MILK_TICKS, nextMt);
            Vec3 aim = underneath != null
                    ? this.getMilkSprayTarget().lerp(underneath.position().add(0.0, 0.6, 0.0), 0.22)
                    : this.getMilkSprayTarget();
            this.entityData.set(DATA_MILK_X, (float) aim.x);
            this.entityData.set(DATA_MILK_Y, (float) aim.y);
            this.entityData.set(DATA_MILK_Z, (float) aim.z);

            performMilkSprayTick(level, aim, nearbyPlayers, mt);

            if (nextMt == 0) {
                this.milkCooldown = 240 + this.random.nextInt(100);
            }
        } else {
            if (this.milkCooldown > 0) {
                this.milkCooldown--;
            } else if (underneath != null) {
                this.entityData.set(DATA_MILK_TICKS, 160);
                this.entityData.set(DATA_MILK_X, (float) underneath.getX());
                this.entityData.set(DATA_MILK_Y, (float) underneath.getY());
                this.entityData.set(DATA_MILK_Z, (float) underneath.getZ());
                for (ServerPlayer sp : nearbyPlayers) {
                    sp.playNotifySound(ModSounds.COWONCULUS_MILK_SPRAY, SoundSource.HOSTILE, 3.4F, 0.55F);
                }
            }
        }
    }

    /**
     * Phase 2 Butter Beam proc: erupts 8 Giant Greasy Worms cleanly from the ground
     * around the target.
     */
    private void eruptGreasyWorms(ServerLevel level, Player target, List<ServerPlayer> nearbyPlayers) {
        double cx = target.getX();
        double cz = target.getZ();

        for (int i = 0; i < 8; i++) {
            double angle = (i * (Math.PI * 2.0 / 8.0)) + (this.random.nextDouble() - 0.5) * 0.35;
            double dist = 5.5 + this.random.nextDouble() * 7.5;
            int wx = (int) Math.round(cx + Math.cos(angle) * dist);
            int wz = (int) Math.round(cz + Math.sin(angle) * dist);
            int wy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz);

            BlockState ground = level.getBlockState(new BlockPos(wx, wy - 1, wz));
            if (ground.isAir()) {
                ground = ModBlocks.HARDENED_BUTTER.defaultBlockState();
            }

            GreasyWormEntity worm = ModEntities.GREASY_WORM.create(level);
            if (worm != null) {
                worm.moveTo(wx + 0.5, wy + 0.15, wz + 0.5, this.random.nextFloat() * 360.0F, 0.0F);
                worm.setDeltaMovement(0.0, 0.58, 0.0);
                worm.startEmerging();
                if (!target.isCreative() && !target.isSpectator()) {
                    worm.setTarget(target);
                }
                level.addFreshEntity(worm);

                level.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, ground),
                        wx + 0.5, wy + 0.4, wz + 0.5,
                        22, 0.8, 0.5, 0.8, 0.15);
                level.playSound(null, wx, wy, wz,
                        SoundEvents.GRAVEL_BREAK, SoundSource.HOSTILE, 1.3F, 0.6F);
            }
        }

        for (ServerPlayer sp : nearbyPlayers) {
            if (sp.distanceToSqr(target) <= 96.0 * 96.0) {
                ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                        CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 1.0F, 0.0F));
            }
        }
    }

    /**
     * Phase 2 Sneeze Attack: explosive snot/butter sneeze dealing 18 damage to
     * everything nearby.
     */
    private void performSneezeAttack(ServerLevel level, List<ServerPlayer> nearbyPlayers) {
        Vec3 snout = getMouthWorldPos();
        Vec3 forward = localToWorld(0.0, 40.0, 175.0).subtract(snout).normalize();

        // Massive blast of snot, spit & melted butter particles spraying outward
        for (int i = 0; i < 45; i++) {
            double dist = 4.0 + this.random.nextDouble() * 68.0;
            double spread = 6.0 + dist * 0.42;
            Vec3 p = snout.add(forward.scale(dist));
            level.sendParticles(ParticleTypes.SNEEZE, p.x, Math.max(this.getY() + 1.0, p.y), p.z,
                    4, spread * 0.25, spread * 0.18, spread * 0.25, 0.18);
            level.sendParticles(ParticleTypes.FALLING_HONEY, p.x, Math.max(this.getY() + 1.0, p.y), p.z,
                    3, spread * 0.25, spread * 0.15, spread * 0.25, 0.12);
            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, p.x, Math.max(this.getY() + 1.0, p.y), p.z,
                        2, spread * 0.2, spread * 0.15, spread * 0.2, 0.14);
            }
        }

        for (ServerPlayer sp : nearbyPlayers) {
            sp.playNotifySound(ModSounds.COWONCULUS_SNEEZE, SoundSource.HOSTILE, 6.0F, 0.50F);
            sp.playNotifySound(ModSounds.COWONCULUS_SLAM_CRACK, SoundSource.HOSTILE, 3.8F, 0.62F);
            ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                    CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 2.2F, 0.0F));
        }

        // Hit EVERYTHING nearby (within 95 blocks of Cowmunculus's body or 85 blocks of
        // its snout) for 18 damage
        AABB sneezeArea = new AABB(this.blockPosition()).inflate(105.0);
        List<LivingEntity> victims = level.getEntitiesOfClass(
                LivingEntity.class, sneezeArea,
                e -> e != this && !(e instanceof CowonculusEntity) && e.isAlive());

        for (LivingEntity victim : victims) {
            if (victim instanceof Player p && (p.isCreative() || p.isSpectator())) {
                continue;
            }
            if (victim.distanceTo(this) <= 95.0 || victim.position().distanceTo(snout) <= 85.0) {
                victim.hurt(level.damageSources().mobAttack(this), 18.0F);
                victim.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 140, 0));
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
                Vec3 push = victim.position().subtract(this.position());
                Vec3 horiz = new Vec3(push.x, 0.0, push.z);
                if (horiz.lengthSqr() < 0.01)
                    horiz = new Vec3(1.0, 0.0, 0.0);
                horiz = horiz.normalize();
                victim.push(horiz.x * 1.9, 0.65, horiz.z * 1.9);
                victim.hurtMarked = true;
            }
        }
    }

    private void performRearSlamImpact(ServerLevel level, List<ServerPlayer> nearbyPlayers) {
        DamageSource stompSource = new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(CowonculusEvents.STOMP_DAMAGE),
                this);

        Vec3 frontLeft = localToWorld(-35.0, 0.0, 49.0);
        Vec3 frontRight = localToWorld(35.0, 0.0, 49.0);
        Vec3[] frontHooves = { frontLeft, frontRight };

        Set<UUID> killedOrHit = new HashSet<>();

        for (Vec3 hoof : frontHooves) {
            int groundY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Mth.floor(hoof.x), Mth.floor(hoof.z));
            double hx = hoof.x;
            double hy = groundY;
            double hz = hoof.z;

            BlockState groundBlock = level.getBlockState(BlockPos.containing(hx, hy - 1.0, hz));

            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, hx, hy + 1.5, hz, 8, 12.0, 2.0, 12.0, 0.15);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, hx, hy + 1.0, hz, 65, 16.0, 2.5, 16.0, 0.14);
            if (!groundBlock.isAir()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, groundBlock),
                        hx, hy + 1.0, hz, 90, 16.0, 3.0, 16.0, 0.35);
            }
            for (int i = 0; i < 24; i++) {
                double ang = (Math.PI * 2.0 * i) / 24.0;
                level.sendParticles(ParticleTypes.SONIC_BOOM,
                        hx + Math.cos(ang) * 20.0, hy + 1.5, hz + Math.sin(ang) * 20.0,
                        1, 0.0, 0.0, 0.0, 0.0);
            }

            AABB slamBox = new AABB(hx - 56.0, hy - 20.0, hz - 56.0, hx + 56.0, hy + 32.0, hz + 56.0);
            List<LivingEntity> victims = level.getEntitiesOfClass(
                    LivingEntity.class, slamBox,
                    e -> e != this && !(e instanceof CowonculusEntity) && e.isAlive());

            for (LivingEntity victim : victims) {
                double horizDist = Math.hypot(victim.getX() - hx, victim.getZ() - hz);
                double vertDist = Math.abs(victim.getY() - hy);

                if (horizDist <= 20.0 && vertDist <= 20.0) {
                    if (victim instanceof Player p && (p.isCreative() || p.isSpectator())) {
                        continue;
                    }
                    killedOrHit.add(victim.getUUID());
                    victim.invulnerableTime = 0;
                    victim.hurt(stompSource, 100000.0F);
                    if (victim.isAlive() && !(victim instanceof Player)) {
                        victim.kill();
                    }
                } else if (horizDist <= 56.0 && vertDist <= 24.0 && killedOrHit.add(victim.getUUID())) {
                    if (victim instanceof Player p && (p.isSpectator() || p.getAbilities().flying)) {
                        continue;
                    }
                    Vec3 push = new Vec3(victim.getX() - hx, 0.0, victim.getZ() - hz);
                    if (push.lengthSqr() < 0.01)
                        push = new Vec3(1.0, 0.0, 0.0);
                    push = push.normalize();
                    double factor = Mth.clamp(1.0 - ((horizDist - 20.0) / 36.0), 0.25, 1.0);
                    victim.setDeltaMovement(push.x * (1.8 + 1.4 * factor), 1.15 + 0.85 * factor,
                            push.z * (1.8 + 1.4 * factor));
                    victim.hurtMarked = true;
                }
            }
        }

        for (ServerPlayer sp : nearbyPlayers) {
            double d = Math.min(
                    Math.hypot(sp.getX() - frontLeft.x, sp.getZ() - frontLeft.z),
                    Math.hypot(sp.getX() - frontRight.x, sp.getZ() - frontRight.z));
            float shakePower = (d <= 90.0) ? 5.6F : (d <= 190.0 ? 4.2F : 2.8F);
            ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                    CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, shakePower, 0.0F));

            sp.playNotifySound(ModSounds.COWONCULUS_SLAM, SoundSource.HOSTILE, 6.0F, 0.50F);
            sp.playNotifySound(ModSounds.COWONCULUS_SLAM_DISTORT, SoundSource.HOSTILE, 6.0F, 0.50F);
            sp.playNotifySound(ModSounds.COWONCULUS_SLAM_DISTORT, SoundSource.HOSTILE, 5.5F, 0.55F);
            sp.playNotifySound(ModSounds.COWONCULUS_SLAM_CRACK, SoundSource.HOSTILE, 6.0F, 0.50F);
            sp.playNotifySound(ModSounds.COWONCULUS_SLAM_CRACK, SoundSource.HOSTILE, 5.0F, 0.59F);
            sp.playNotifySound(ModSounds.COWONCULUS_SLAM_EARTHQUAKE, SoundSource.HOSTILE, 6.0F, 0.50F);
            sp.playNotifySound(ModSounds.COWONCULUS_SLAM_EARTHQUAKE, SoundSource.HOSTILE, 5.5F, 0.53F);
        }
    }

    @Nullable
    private ServerPlayer findPlayerUnderneath(List<ServerPlayer> nearbyPlayers) {
        Vec3 udderCenter = localToWorld(0.0, 0.0, -18.0);
        ServerPlayer bestSurvival = null;
        double bestSurvivalSq = 62.0 * 62.0;
        ServerPlayer bestCreative = null;
        double bestCreativeSq = 62.0 * 62.0;

        for (ServerPlayer sp : nearbyPlayers) {
            if (!sp.isAlive() || sp.isSpectator())
                continue;
            if (sp.getY() > this.getY() + 56.0)
                continue;
            double dx = sp.getX() - udderCenter.x;
            double dz = sp.getZ() - udderCenter.z;
            double hSq = dx * dx + dz * dz;
            if (!sp.isCreative()) {
                if (hSq <= bestSurvivalSq) {
                    bestSurvivalSq = hSq;
                    bestSurvival = sp;
                }
            } else if (hSq <= bestCreativeSq) {
                bestCreativeSq = hSq;
                bestCreative = sp;
            }
        }
        return bestSurvival != null ? bestSurvival : bestCreative;
    }

    private void performMilkSprayTick(ServerLevel level, Vec3 baseTarget,
            List<ServerPlayer> nearbyPlayers, int remainingTicks) {
        Vec3[] starts = new Vec3[TEAT_COUNT];
        Vec3[] ends = new Vec3[TEAT_COUNT];
        for (int i = 0; i < TEAT_COUNT; i++) {
            starts[i] = getTeatWorldPos(i);
            ends[i] = getMilkStreamEndPos(i, baseTarget, this.tickCount);
        }

        if (remainingTicks % 2 == 0) {
            for (int i = 0; i < TEAT_COUNT; i++) {
                Vec3 end = ends[i];
                level.sendParticles(ParticleTypes.CLOUD, end.x, end.y + 0.3, end.z, 2, 0.5, 0.25, 0.5, 0.05);
                Vec3 mid = starts[i].lerp(end, 0.5);
                level.sendParticles(ParticleTypes.SPLASH, mid.x, mid.y, mid.z, 2, 0.35, 0.35, 0.35, 0.04);
            }
        }

        if (remainingTicks % 10 == 0) {
            level.playSound(null, baseTarget.x, baseTarget.y, baseTarget.z,
                    ModSounds.COWONCULUS_MILK_SPLASH, SoundSource.HOSTILE, 2.0F, 0.85F);
        }

        if (remainingTicks % 20 == 0) {
            float dmgMult = this.getDamageMultiplier();
            for (ServerPlayer victim : nearbyPlayers) {
                if (!victim.isAlive() || victim.isSpectator() || victim.isCreative())
                    continue;
                Vec3 pCenter = victim.getBoundingBox().getCenter();
                int streamsHit = 0;
                for (int i = 0; i < TEAT_COUNT; i++) {
                    if (distanceToSegmentSq(pCenter, starts[i], ends[i]) <= 2.6 * 2.6) {
                        streamsHit++;
                    }
                }
                if (streamsHit > 0) {
                    victim.invulnerableTime = 0;
                    victim.hurt(level.damageSources().mobAttack(this), streamsHit * 2.0F * dmgMult);
                    level.sendParticles(ParticleTypes.SPLASH, victim.getX(), victim.getY() + 1.0, victim.getZ(),
                            6 * streamsHit, 0.6, 0.8, 0.6, 0.12);
                }
            }
        }
    }

    private static double distanceToSegmentSq(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double lenSq = ab.lengthSqr();
        if (lenSq < 1.0E-6) {
            return p.distanceToSqr(a);
        }
        double t = Mth.clamp(p.subtract(a).dot(ab) / lenSq, 0.0, 1.0);
        Vec3 closest = a.add(ab.scale(t));
        return p.distanceToSqr(closest);
    }

    private void performMouthBeaconBeamTick(ServerLevel level, Vec3 endPos, int remainingTicks) {
        if (remainingTicks % 2 == 0) {
            Vec3 start = getMouthWorldPos();
            Vec3 delta = endPos.subtract(start);
            double len = delta.length();
            Vec3 dir = len > 0.01 ? delta.normalize() : Vec3.ZERO;

            int steps = Math.min(24, Math.max(6, (int) (len / 7.0)));
            for (int i = 1; i <= steps; i++) {
                Vec3 p = start.add(dir.scale((len * i) / steps));
                level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 1, 0.9, 0.9, 0.9, 0.02);
                level.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 1, 1.1, 1.1, 1.1, 0.01);
            }
            level.sendParticles(ParticleTypes.EXPLOSION, endPos.x, endPos.y, endPos.z, 1, 1.8, 1.3, 1.8, 0.04);
        }

        if (remainingTicks % 10 == 0) {
            DamageSource beamSource = new DamageSource(
                    level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(CowonculusEvents.BEAM_DAMAGE),
                    this);
            float beamDmg = 24.0F * this.getDamageMultiplier();

            List<LivingEntity> victims = level.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(endPos, endPos).inflate(9.0),
                    e -> e != this && !(e instanceof CowonculusEntity) && e.isAlive());
            for (LivingEntity victim : victims) {
                victim.hurt(beamSource, beamDmg);
                victim.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 140, 1));
                victim.igniteForSeconds(4);

                if (victim instanceof ServerPlayer sp) {
                    ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                            CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 1.15F, 0.68F));
                }

                if (this.beamEffectRolledTargets.add(victim.getUUID())) {
                    rollBeaconStatusEffects(victim);
                }
            }
            level.playSound(null, endPos.x, endPos.y, endPos.z,
                    ModSounds.COWONCULUS_BEAM_FIRE, SoundSource.HOSTILE, 2.6F, 0.55F);
        }
    }

    private void rollBeaconStatusEffects(LivingEntity victim) {
        if (this.random.nextFloat() < 0.30F) {
            victim.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 220, 0));
        }
        if (this.random.nextFloat() < 0.15F) {
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1));
        }
        if (this.random.nextFloat() < 0.25F) {
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 180, 1));
        }
        if (this.random.nextFloat() < 0.10F) {
            if (victim instanceof ServerPlayer sp && sp.getServer() != null) {
                ButterWorldData data = ButterWorldData.get(sp.getServer());
                ButterWorldData.PlayerHealthRecord rec = data.getHealth(sp.getUUID());
                if (rec.heartDiseaseLevel < 5) {
                    int prev = rec.heartDiseaseLevel;
                    rec.heartDiseaseLevel = prev + 1;
                    rec.intakeHistory.clear();
                    if (prev == 0) {
                        rec.minuteTickCounter = 0;
                        ModAdvancements.grant(sp, "who_needs_nutrition_anyways");
                    }
                    if (rec.heartDiseaseLevel >= 5) {
                        ModAdvancements.grant(sp, "obesity");
                    }
                    data.setDirty();
                    String roman = switch (rec.heartDiseaseLevel) {
                        case 1 -> "I";
                        case 2 -> "II";
                        case 3 -> "III";
                        case 4 -> "IV";
                        default -> "V";
                    };
                    sp.displayClientMessage(
                            Component.literal(
                                    "Cowmunculus's butter beam clogged your arteries! Heart Disease progressed to "
                                            + roman + "!"),
                            false);
                }
                int amp = Math.max(0, rec.heartDiseaseLevel - 1);
                sp.addEffect(new MobEffectInstance(
                        ModEffects.HEART_DISEASE, MobEffectInstance.INFINITE_DURATION, amp, false, false, true));
            } else {
                MobEffectInstance cur = victim.getEffect(ModEffects.HEART_DISEASE);
                int nextAmp = cur == null ? 0 : Math.min(4, cur.getAmplifier() + 1);
                victim.addEffect(new MobEffectInstance(ModEffects.HEART_DISEASE, 600, nextAmp));
            }
        }
    }

    private void unleashSonarMoo(ServerLevel level, Player primaryTarget, List<ServerPlayer> nearbyPlayers) {
        Vec3 mouth = getMouthWorldPos();
        Vec3 targetPos = primaryTarget.getEyePosition();
        Vec3 dir = targetPos.subtract(mouth);
        double dist = Math.min(200.0, dir.length());
        Vec3 step = dist > 0.01 ? dir.normalize() : Vec3.ZERO;

        int rings = Math.min(24, Math.max(8, Mth.floor(dist / 6.0)));
        for (int i = 1; i <= rings; i++) {
            Vec3 p = mouth.add(step.scale(i * 6.0));
            level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 1.2, 1.2, 1.2, 0.0);
        }

        float sonarDmg = 18.0F * this.getDamageMultiplier();
        for (ServerPlayer sp : nearbyPlayers) {
            sp.playNotifySound(ModSounds.COWONCULUS_SONAR, SoundSource.HOSTILE, 6.0F, 0.50F);
            sp.playNotifySound(ModSounds.COWONCULUS_SONAR_LAYER, SoundSource.HOSTILE, 4.5F, 0.50F);
            ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                    CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 1.6F, 0.0F));

            if (sp == primaryTarget || sp.distanceTo(this) <= 110.0) {
                sp.hurt(level.damageSources().sonicBoom(this), sonarDmg);
                Vec3 push = sp.position().subtract(this.position()).normalize();
                sp.push(push.x * 2.4, 0.75, push.z * 2.4);
                sp.hurtMarked = true;
                sp.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                sp.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
            }
        }
    }

    private void performTailFlickStrike(ServerLevel level, List<ServerPlayer> nearbyPlayers) {
        Vec3 tailSweepCenter = localToWorld(0.0, 16.0, -78.0);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, tailSweepCenter.x, tailSweepCenter.y, tailSweepCenter.z,
                4, 18.0, 8.0, 18.0, 0.1);

        float tailDmg = 24.0F * this.getDamageMultiplier();
        for (ServerPlayer sp : nearbyPlayers) {
            sp.playNotifySound(ModSounds.COWONCULUS_TAIL_STRIKE, SoundSource.HOSTILE, 3.5F, 0.52F);
            sp.playNotifySound(ModSounds.COWONCULUS_TAIL_LAYER, SoundSource.HOSTILE, 3.0F, 0.50F);

            if (sp.isAlive() && !sp.isSpectator()
                    && (sp.position().distanceTo(tailSweepCenter) <= 72.0 || sp.distanceTo(this) <= 64.0)) {
                sp.hurt(level.damageSources().mobAttack(this), tailDmg);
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
                if (Math.abs(victim.getX() - leg.getX()) <= 11.0
                        && Math.abs(victim.getZ() - leg.getZ()) <= 11.0
                        && victim.getY() >= leg.getY() - 2.0
                        && victim.getY() <= leg.getY() + 9.0) {
                    victim.invulnerableTime = 0;
                    victim.hurt(stompSource, 10000.0F);
                    level.sendParticles(ParticleTypes.EXPLOSION, victim.getX(), victim.getY(), victim.getZ(),
                            6, 1.8, 0.5, 1.8, 0.1);
                    level.playSound(null, victim.blockPosition(), ModSounds.COWONCULUS_STOMP_CRUSH,
                            SoundSource.HOSTILE, 3.0F, 0.50F);
                    level.playSound(null, victim.blockPosition(), ModSounds.COWONCULUS_SLAM_CRACK,
                            SoundSource.HOSTILE, 2.2F, 0.50F);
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
                    CowonculusAtmospherePayload.SKY_NORMAL, 0.0F, 0.0F, 0.0F);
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
        return ModSounds.COWONCULUS_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.COWONCULUS_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.COWONCULUS_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.50F + this.random.nextFloat() * 0.05F;
    }

    @Override
    protected float getSoundVolume() {
        return 6.0F;
    }
}