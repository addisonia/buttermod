package com.example.buttermod.entity;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.world.phys.Vec3;

public class ButterMissileEntity extends Projectile {
    private static final float DIRECT_DAMAGE = 8.0F;
    private int lifeTicks;

    public ButterMissileEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public ButterMissileEntity(Level level, LivingEntity shooter, Vec3 velocity) {
        this(ModEntities.BUTTER_MISSILE, level);
        this.setOwner(shooter);
        this.setDeltaMovement(velocity);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        this.lifeTicks++;
        if (this.lifeTicks > 140) {
            this.discard();
            return;
        }

        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hitResult.getType() != HitResult.Type.MISS) {
            this.onHit(hitResult);
            return;
        }

        Vec3 motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
        ProjectileUtil.rotateTowardsMovement(this, 0.5F);

        if (this.level().isClientSide) {
            this.level().addParticle(
                    ParticleTypes.FALLING_HONEY,
                    this.getX(), this.getY(), this.getZ(),
                    0.0, 0.0, 0.0);
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (target instanceof MrButtermanEntity) {
            return false;
        }
        return super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide) {
            Entity target = result.getEntity();
            Entity owner = this.getOwner();
            float dmg = (target instanceof LivingEntity living)
                    ? ButterArmorHelper.scaleButterDamage(living, DIRECT_DAMAGE)
                    : DIRECT_DAMAGE;
            if (owner instanceof LivingEntity livingOwner) {
                target.hurt(this.damageSources().mobProjectile(this, livingOwner), dmg);
            } else {
                target.hurt(this.damageSources().generic(), dmg);
            }
            if (target instanceof LivingEntity livingTarget && !ButterArmorHelper.hasFullButterArmor(livingTarget)) {
                livingTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                livingTarget.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 140, 0));
            }
            splashAt(target.blockPosition());
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            BlockPos impact = result.getBlockPos().relative(result.getDirection());
            splashAt(impact);
            this.discard();
        }
    }

    private void splashAt(BlockPos center) {
        Level level = this.level();
        level.playSound(null, center, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 1.1F, 0.85F);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.FALLING_HONEY,
                    center.getX() + 0.5, center.getY() + 0.3, center.getZ() + 0.5,
                    18, 0.9, 0.4, 0.9, 0.08);
        }

        // Coat a 3x3 patch around the impact point with temporary Butter Splash
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && level.random.nextFloat() < 0.45F) {
                    continue;
                }
                for (int dy = 1; dy >= -2; dy--) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    BlockState existing = level.getBlockState(pos);
                    BlockState below = level.getBlockState(pos.below());
                    if ((existing.isAir() || existing.canBeReplaced())
                            && existing.getFluidState().isEmpty()
                            && below.isFaceSturdy(level, pos.below(), Direction.UP)) {
                        level.setBlock(pos, ModBlocks.BUTTER_SPLASH.defaultBlockState(), 3);
                        break;
                    }
                }
            }
        }
    }
}