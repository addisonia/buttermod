package com.example.buttermod.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class SlipperySpiderEntity extends Spider {
    public SlipperySpiderEntity(EntityType<? extends Spider> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (target instanceof LivingEntity living) {
            dmg = ButterArmorHelper.scaleButterDamage(living, dmg);
        }
        boolean hit = target.hurt(this.damageSources().mobAttack(this), dmg);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 140, 0));
            if (!ButterArmorHelper.hasFullButterArmor(living)) {
                living.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 200, 0));
            }
        }
        return hit;
    }

    public static boolean canSlipperySpiderSpawn(EntityType<SlipperySpiderEntity> type, ServerLevelAccessor level,
                                                 MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || pos.getY() >= 56) {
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
        return caveFloor && level.isEmptyBlock(pos) && level.getFluidState(pos).isEmpty();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SLIPPERY_SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.SLIPPERY_SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SLIPPERY_SPIDER_DEATH;
    }
}