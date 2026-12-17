package com.example.buttermod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.Vec3;

public class MeltedButterLiquidBlock extends LiquidBlock {
    public MeltedButterLiquidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof LivingEntity living) {
            Vec3 vel = entity.getDeltaMovement();
            double yScale = vel.y < 0.1 ? 0.90 : 1.0;
            entity.setDeltaMovement(vel.x * 0.86, vel.y * yScale, vel.z * 0.86);

            if (!level.isClientSide && entity.tickCount % 20 == 0) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 0, true, false, false));
            }
        }
    }
}