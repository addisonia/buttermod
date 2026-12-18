package com.example.buttermod.block;

import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.Vec3;

public class ExpiredButterLiquidBlock extends LiquidBlock {
    public ExpiredButterLiquidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (entity instanceof LivingEntity living && !ButterArmorHelper.hasFullButterArmor(living)) {
            Vec3 vel = entity.getDeltaMovement();
            entity.setDeltaMovement(vel.x * 0.88, vel.y, vel.z * 0.88);
            if (!level.isClientSide && entity instanceof Player && entity.tickCount % 30 == 0) {
                living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 70, 0, true, false, true));
            }
        }
    }
}