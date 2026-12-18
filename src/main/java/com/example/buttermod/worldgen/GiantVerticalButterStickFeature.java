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

public class GiantVerticalButterStickFeature extends Feature<NoneFeatureConfiguration> {
    public GiantVerticalButterStickFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        int chunkX = context.origin().getX() >> 4;
        int chunkZ = context.origin().getZ() >> 4;

        // Deterministic grid cell (1 monument per 6x6 chunk cell -> strictly ONE giant stick per biome)
        if (Math.floorMod(chunkX, 6) != 2 || Math.floorMod(chunkZ, 6) != 2) {
            return false;
        }

        int cx = (chunkX << 4) + 8;
        int cz = (chunkZ << 4) + 8;
        BlockPos ground = findGround(level, new BlockPos(cx, context.origin().getY() + 6, cz));
        if (ground == null || ground.getY() < 64 || ground.getY() > level.getMaxBuildHeight() - 75) {
            return false;
        }

        // Giant straight-vertical stick: 11x11 square cross-section (dx, dz in -5..5), 54 blocks tall!
        int halfW = 5;
        int height = 54 + random.nextInt(14);
        BlockState butter = ModBlocks.BUTTER_BLOCK.defaultBlockState();
        BlockState hardButter = ModBlocks.HARDENED_BUTTER.defaultBlockState();
        BlockState softButter = ModBlocks.SOFT_BUTTER.defaultBlockState();
        BlockState wrapper = ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int y = -8; y <= height; y++) {
            int wy = ground.getY() + y;
            if (wy <= level.getMinBuildHeight() + 2 || wy >= level.getMaxBuildHeight() - 1) {
                continue;
            }
            // Crisp white paper-wrapper band around the lower-middle section of the stick
            boolean wrapperBand = (y >= 10 && y <= 24);
            boolean wrapperStripe = (y == 12 || y == 22);

            for (int dx = -halfW; dx <= halfW; dx++) {
                for (int dz = -halfW; dz <= halfW; dz++) {
                    boolean outerShell = Math.abs(dx) == halfW || Math.abs(dz) == halfW;
                    boolean corner = Math.abs(dx) == halfW && Math.abs(dz) == halfW;
                    // Subtle beveled stick edges on the top & corners
                    if (y == height && outerShell) {
                        continue;
                    }
                    pos.set(cx + dx, wy, cz + dz);

                    BlockState state;
                    if (wrapperBand && outerShell) {
                        state = wrapperStripe ? hardButter : wrapper;
                    } else if (y == height || (y == height - 1 && !outerShell)) {
                        state = softButter;
                    } else if (corner || y < 0) {
                        state = hardButter;
                    } else {
                        state = random.nextFloat() < 0.85F ? butter : softButter;
                    }
                    level.setBlock(pos, state, 2);
                }
            }
        }

        return true;
    }

    private BlockPos findGround(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < 16; i++) {
            BlockPos below = cursor.below();
            if (below.getY() <= level.getMinBuildHeight() + 4 || !level.getFluidState(cursor).isEmpty()) {
                return null;
            }
            BlockState s = level.getBlockState(below);
            if (!s.isAir() && s.getFluidState().isEmpty() && s.isSolidRender(level, below)) {
                return below.immutable();
            }
            cursor.move(0, -1, 0);
        }
        return null;
    }
}