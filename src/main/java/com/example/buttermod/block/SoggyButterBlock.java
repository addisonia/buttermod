package com.example.buttermod.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class SoggyButterBlock extends CushionedButterBlock {
    public SoggyButterBlock(float fallDamageMultiplier, boolean squishyLanding, Properties properties) {
        super(fallDamageMultiplier, squishyLanding, properties);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, direction);
    }
}
