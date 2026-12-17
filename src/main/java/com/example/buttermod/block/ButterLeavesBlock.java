package com.example.buttermod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ButterLeavesBlock extends LeavesBlock {
    public ButterLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(55) == 0 && level.isEmptyBlock(pos.below())) {
            level.addParticle(
                    ParticleTypes.FALLING_HONEY,
                    pos.getX() + 0.15 + random.nextDouble() * 0.7,
                    pos.getY() - 0.05,
                    pos.getZ() + 0.15 + random.nextDouble() * 0.7,
                    0.0, 0.0, 0.0);
        }
    }
}