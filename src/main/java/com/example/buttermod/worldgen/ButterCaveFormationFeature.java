package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ButterCaveFormationFeature extends Feature<NoneFeatureConfiguration> {
    public ButterCaveFormationFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        if (origin.getY() >= 56 || origin.getY() <= level.getMinBuildHeight() + 8) {
            return false;
        }
        if (!level.getBlockState(origin).isAir()) {
            return false;
        }

        boolean placedAny = false;

        // Scan up for a cave ceiling to hang a butter stalactite
        BlockPos ceiling = scanForSolid(level, origin, 1, 18);
        if (ceiling != null) {
            int length = 3 + random.nextInt(7);
            placeCone(level, random, ceiling.below(), -1, length, random.nextFloat() < 0.45F);
            placedAny = true;
        }

        // Scan down for a cave floor to build a butter stalagmite
        BlockPos floor = scanForSolid(level, origin, -1, 18);
        if (floor != null) {
            int length = 2 + random.nextInt(6);
            placeCone(level, random, floor.above(), 1, length, random.nextFloat() < 0.4F);
            placedAny = true;
        }

        return placedAny;
    }

    private void placeCone(WorldGenLevel level, RandomSource random, BlockPos start,
                           int yDir, int length, boolean thickBase) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < length; i++) {
            int y = start.getY() + i * yDir;
            if (y <= level.getMinBuildHeight() + 4 || y >= level.getMaxBuildHeight() - 2) {
                break;
            }
            pos.set(start.getX(), y, start.getZ());
            if (!level.getBlockState(pos).isAir()) {
                break;
            }

            BlockState mainState = pickCaveButter(i, length, yDir, random);
            level.setBlock(pos, mainState, 2);

            if (thickBase && i <= 1) {
                int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] d : dirs) {
                    if (i == 0 || random.nextFloat() < 0.55F) {
                        pos.set(start.getX() + d[0], y, start.getZ() + d[1]);
                        if (level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, ModBlocks.HARDENED_BUTTER.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
    }

    private BlockState pickCaveButter(int step, int length, int yDir, RandomSource random) {
        if (step == length - 1) {
            return yDir < 0
                    ? ModBlocks.SOFT_BUTTER.defaultBlockState()
                    : ModBlocks.BUTTER_BLOCK.defaultBlockState();
        }
        float roll = random.nextFloat();
        if (roll < 0.42F) {
            return ModBlocks.BUTTER_BLOCK.defaultBlockState();
        }
        if (roll < 0.78F) {
            return ModBlocks.SOFT_BUTTER.defaultBlockState();
        }
        return ModBlocks.HARDENED_BUTTER.defaultBlockState();
    }

    private BlockPos scanForSolid(WorldGenLevel level, BlockPos start, int yDir, int maxSteps) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < maxSteps; i++) {
            cursor.move(0, yDir, 0);
            if (cursor.getY() <= level.getMinBuildHeight() + 4 || cursor.getY() >= level.getMaxBuildHeight() - 4) {
                return null;
            }
            BlockState state = level.getBlockState(cursor);
            if (!state.getFluidState().isEmpty()) {
                return null;
            }
            if (!state.isAir() && state.isSolidRender(level, cursor)) {
                return cursor.immutable();
            }
        }
        return null;
    }
}