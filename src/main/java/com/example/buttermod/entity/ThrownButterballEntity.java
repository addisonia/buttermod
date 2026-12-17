package com.example.buttermod.entity;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class ThrownButterballEntity extends ThrowableItemProjectile {
    public ThrownButterballEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public ThrownButterballEntity(Level level, LivingEntity shooter) {
        super(ModEntities.THROWN_BUTTERBALL, shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.BUTTERBALL;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide) {
            Entity target = result.getEntity();
            float dmg = 1.0F; // 0.5 hearts
            if (target instanceof LivingEntity living) {
                dmg = ButterArmorHelper.scaleButterDamage(living, dmg);
            }
            target.hurt(this.damageSources().thrown(this, this.getOwner()), dmg);
            if (target instanceof LivingEntity living && !ButterArmorHelper.hasFullButterArmor(living)) {
                living.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 100, 0));
            }
            placeSplat(target.blockPosition());
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            placeSplat(result.getBlockPos().relative(result.getDirection()));
            this.discard();
        }
    }

    private void placeSplat(BlockPos center) {
        Level level = this.level();
        level.playSound(null, center, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.BLOCKS, 0.9F, 1.1F);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.FALLING_HONEY,
                    center.getX() + 0.5, center.getY() + 0.2, center.getZ() + 0.5,
                    10, 0.35, 0.2, 0.35, 0.04);
        }

        for (int dy = 1; dy >= -2; dy--) {
            BlockPos pos = center.above(dy);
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