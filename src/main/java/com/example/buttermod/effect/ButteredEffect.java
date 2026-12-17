package com.example.buttermod.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class ButteredEffect extends MobEffect {
    public ButteredEffect() {
        super(MobEffectCategory.NEUTRAL, 0xF7D348);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 8 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.FALLING_HONEY,
                    entity.getX(),
                    entity.getY() + entity.getBbHeight() * 0.55,
                    entity.getZ(),
                    2,
                    entity.getBbWidth() * 0.35,
                    entity.getBbHeight() * 0.25,
                    entity.getBbWidth() * 0.35,
                    0.0);
        }
        return true;
    }
}