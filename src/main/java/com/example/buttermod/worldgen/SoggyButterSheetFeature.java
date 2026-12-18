package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModTags;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SoggyButterSheetFeature extends Feature<NoneFeatureConfiguration> {
    public SoggyButterSheetFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static boolean isMeltedButterFluid(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.MELTED_BUTTER)
                || level.getFluidState(pos).is(ModTags.Fluids.MELTED_BUTTER);
    }

    private static int findOceanSurfaceY(WorldGenLevel level, int x, int z) {
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        for (int y = 65; y >= 59; y--) {
            probe.set(x, y, z);
            if (isMeltedButterFluid(level, probe) && level.getBlockState(probe.above()).isAir()) {
                return y;
            }
        }
        return -1;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        int cx = ((context.origin().getX() >> 4) << 4) + 5 + random.nextInt(6);
        int cz = ((context.origin().getZ() >> 4) << 4) + 5 + random.nextInt(6);
        int seaY = findOceanSurfaceY(level, cx, cz);
        if (seaY < 0) {
            return false;
        }

        double rx = 2.8 + random.nextDouble() * 3.4;
        double rz = 2.8 + random.nextDouble() * 3.4;
        int bound = Mth.ceil(Math.max(rx, rz)) + 1;
        double phase1 = random.nextDouble() * Math.PI * 2.0;
        double phase2 = random.nextDouble() * Math.PI * 2.0;

        BlockState soggy = ModBlocks.SOGGY_BUTTER.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int placed = 0;

        for (int dx = -bound; dx <= bound; dx++) {
            for (int dz = -bound; dz <= bound; dz++) {
                double angle = Math.atan2(dz, dx);
                double edgeWarp = 1.0
                        + 0.24 * Math.sin(angle * 3.0 + phase1)
                        + 0.14 * Math.cos(angle * 5.0 - phase2);
                double norm = Math.hypot(dx / rx, dz / rz) / edgeWarp;
                if (norm > 1.0) {
                    continue;
                }
                if (norm > 0.84 && random.nextFloat() < 0.35F) {
                    continue;
                }

                pos.set(cx + dx, seaY, cz + dz);
                if (isMeltedButterFluid(level, pos) && level.getBlockState(pos.above()).isAir()) {
                    level.setBlock(pos, soggy, 2);
                    placed++;
                }
            }
        }
        return placed > 0;
    }
}
