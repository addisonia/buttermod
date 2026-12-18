package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class IceCreamBlobFeature extends Feature<NoneFeatureConfiguration> {
    public IceCreamBlobFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        int cx = ((context.origin().getX() >> 4) << 4) + 5 + random.nextInt(6);
        int cz = ((context.origin().getZ() >> 4) << 4) + 5 + random.nextInt(6);
        BlockPos ground = findGround(level, new BlockPos(cx, context.origin().getY() + 4, cz));
        if (ground == null || ground.getY() < 65 || ground.getY() > level.getMaxBuildHeight() - 12) {
            return false;
        }

        BlockState iceCream = ModBlocks.ICE_CREAM_BLOCK.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int placed = 0;

        // 1/3 protrude proudly out of the ground as dome-shaped Ice Cream Mounds
        boolean protrudingMound = random.nextInt(3) == 0;
        if (protrudingMound) {
            double rx = 2.6 + random.nextDouble() * 2.0;
            double ry = 2.4 + random.nextDouble() * 1.8;
            double rz = 2.6 + random.nextDouble() * 2.0;
            int rMax = Mth.ceil(Math.max(rx, rz));
            int hMax = Mth.ceil(ry);

            for (int dx = -rMax; dx <= rMax; dx++) {
                for (int dy = -2; dy <= hMax; dy++) {
                    for (int dz = -rMax; dz <= rMax; dz++) {
                        double yNorm = dy < 0 ? (dy / 2.2) : (dy / ry);
                        double norm = (dx * dx) / (rx * rx) + (yNorm * yNorm) + (dz * dz) / (rz * rz);
                        if (norm <= 1.0 + (random.nextDouble() - 0.5) * 0.2) {
                            pos.set(ground.getX() + dx, ground.getY() + dy, ground.getZ() + dz);
                            BlockState existing = level.getBlockState(pos);
                            if (existing.isAir() || existing.canBeReplaced() || dy <= 0) {
                                level.setBlock(pos, iceCream, 2);
                                placed++;
                            }
                        }
                    }
                }
            }
            return placed > 0;
        }

        // Remaining 2/3 are embedded ice cream blobs flush inside the ground
        double rx = 2.0 + random.nextDouble() * 1.8;
        double ry = 1.6 + random.nextDouble() * 1.2;
        double rz = 2.0 + random.nextDouble() * 1.8;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -3; dy <= 1; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    double norm = (dx * dx) / (rx * rx) + (dy * dy) / (ry * ry) + (dz * dz) / (rz * rz);
                    if (norm <= 1.0 + (random.nextDouble() - 0.5) * 0.25) {
                        pos.set(ground.getX() + dx, ground.getY() + dy, ground.getZ() + dz);
                        BlockState existing = level.getBlockState(pos);
                        if (!existing.isAir() && existing.getFluidState().isEmpty()
                                && (existing.is(ModBlocks.FROZEN_BUTTER)
                                        || existing.is(ModBlocks.WHIPPED_CREAM_BLOCK)
                                        || existing.is(ModBlocks.BUTTERSTONE)
                                        || existing.is(ModBlocks.HARDENED_BUTTER))) {
                            level.setBlock(pos, iceCream, 2);
                            placed++;
                        }
                    }
                }
            }
        }
        return placed > 0;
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