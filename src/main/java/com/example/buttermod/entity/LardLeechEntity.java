package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class LardLeechEntity extends Monster {
    private static final EntityDataAccessor<Integer> DATA_LATCHED_ID =
            SynchedEntityData.defineId(LardLeechEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID latchedPlayerUuid;
    private int suckTimer = 0;
    private int relatchCooldown = 0;

    public LardLeechEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_LATCHED_ID, -1);
    }

    public boolean isLatched() {
        return this.entityData.get(DATA_LATCHED_ID) != -1;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.85));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, Player.class, 4, true, false,
                target -> this.level().getDifficulty() != Difficulty.PEACEFUL));
    }

    private void detach() {
        this.latchedPlayerUuid = null;
        this.entityData.set(DATA_LATCHED_ID, -1);
        this.setNoGravity(false);
        this.relatchCooldown = 45;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof Player player && !player.isCreative() && !player.isSpectator() && this.relatchCooldown == 0) {
            this.latchedPlayerUuid = player.getUUID();
            this.entityData.set(DATA_LATCHED_ID, player.getId());
            this.setNoGravity(true);
            this.suckTimer = 10;
            this.playSound(SoundEvents.SLIME_ATTACK, 0.9F, 0.75F);
            return true;
        }
        return super.doHurtTarget(target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        // Striking a latched leech knocks it off you briefly so you can fight it
        if (hurt && !this.level().isClientSide && this.latchedPlayerUuid != null) {
            detach();
            this.setDeltaMovement((this.random.nextDouble() - 0.5) * 0.4, 0.3, (this.random.nextDouble() - 0.5) * 0.4);
        }
        return hurt;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.relatchCooldown > 0) {
            this.relatchCooldown--;
        }

        if (this.latchedPlayerUuid != null) {
            Player host = this.level().getPlayerByUUID(this.latchedPlayerUuid);
            if (host == null || !host.isAlive() || host.isCreative() || host.isSpectator()
                    || host.level() != this.level() || this.distanceToSqr(host) > 25.0) {
                detach();
                return;
            }

            // Cling visibly onto the front/side of the player's torso so they can see & swat it
            float rad = host.yBodyRot * ((float) Math.PI / 180.0F);
            double ox = -Mth.sin(rad) * 0.48;
            double oz = Mth.cos(rad) * 0.48;
            this.setPos(host.getX() + ox, host.getY() + host.getBbHeight() * 0.52, host.getZ() + oz);
            this.setDeltaMovement(Vec3.ZERO);
            this.fallDistance = 0.0F;
            this.setYRot(host.yBodyRot + 180.0F);
            this.yBodyRot = this.getYRot();

            // Drain 1 full heart (2.0F) every second (20 ticks), scaled by Full Butter Armor
            this.suckTimer++;
            if (this.suckTimer >= 20) {
                this.suckTimer = 0;
                float drain = ButterArmorHelper.scaleButterDamage(host, 2.0F);
                host.hurt(this.damageSources().mobAttack(this), drain);
                this.heal(1.0F);
                this.playSound(SoundEvents.HONEY_DRINK, 0.7F, 0.65F);
            }
        } else if (this.relatchCooldown == 0 && this.getTarget() instanceof Player p
                && !p.isCreative() && !p.isSpectator() && this.distanceToSqr(p) <= 2.4) {
            doHurtTarget(p);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.LARD_LEECH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.LARD_LEECH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LARD_LEECH_DEATH;
    }

    public static boolean canLeechSpawn(EntityType<LardLeechEntity> type, ServerLevelAccessor level,
                                        MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || pos.getY() >= 54) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        boolean caveFloor = below.is(ModBlocks.BUTTERSTONE)
                || below.is(ModBlocks.CONDENSED_BUTTER)
                || below.is(ModBlocks.ULTRA_CONDENSED_BUTTER)
                || below.is(ModBlocks.CARBONIZED_BUTTER)
                || below.is(ModBlocks.HARDENED_BUTTER)
                || below.is(ModBlocks.SOFT_BUTTER)
                || below.is(ModBlocks.CRACKED_BUTTER);
        return caveFloor && level.getBlockState(pos).isAir() && level.getFluidState(pos).isEmpty();
    }
}