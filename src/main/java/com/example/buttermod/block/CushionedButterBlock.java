package com.example.buttermod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CushionedButterBlock extends Block {
    private final float fallDamageMultiplier;

    public CushionedButterBlock(float fallDamageMultiplier, Properties properties) {
        super(properties);
        this.fallDamageMultiplier = fallDamageMultiplier;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, this.fallDamageMultiplier, level.damageSources().fall());
    }
}