package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CreamSpireFeature extends Feature<NoneFeatureConfiguration> {
    public CreamSpireFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        if (origin.getY() < 76 || origin.getY() > level.getMaxBuildHeight() - 24) {
            return false;
        }
        if (!isValidBase(level.getBlockState(origin.below()))) {
            return false;
        }

        int maxAllowed = Math.min(44, level.getMaxBuildHeight() - origin.getY() - 6);
        int mainHeight = Math.min(maxAllowed, 20 + random.nextInt(25));
        double mainRadius = 3.6 + random.nextDouble() * 2.6;
        double leanX = (random.nextDouble() - 0.5) * 4.5;
        double leanZ = (random.nextDouble() - 0.5) * 4.5;

        placeSpire(level, origin, random, mainHeight, mainRadius, leanX, leanZ);

        // Add 1-2 smaller flanking spikes for a jagged, sculpted silhouette
        int sideCount = 1 + random.nextInt(2);
        for (int i = 0; i < sideCount; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double dist = 2.0 + random.nextDouble() * 2.2;
            BlockPos sideOrigin = origin.offset(
                    (int) Math.round(Math.cos(angle) * dist),
                    -random.nextInt(3),
                    (int) Math.round(Math.sin(angle) * dist));
            int sideHeight = 10 + random.nextInt(13);
            double sideRadius = 2.0 + random.nextDouble() * 1.2;
            double sideLeanX = Math.cos(angle) * (1.2 + random.nextDouble() * 1.8);
            double sideLeanZ = Math.sin(angle) * (1.2 + random.nextDouble() * 1.8);
            placeSpire(level, sideOrigin, random, sideHeight, sideRadius, sideLeanX, sideLeanZ);
        }

        return true;
    }

    private void placeSpire(WorldGenLevel level, BlockPos origin, RandomSource random,
                            int height, double baseRadius, double leanX, double leanZ) {
        int lobes = 3 + random.nextInt(3);
        double phase = random.nextDouble() * Math.PI * 2.0;
        double twist = (random.nextDouble() - 0.5) * 2.2;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int y = -6; y <= height; y++) {
            double t = y <= 0 ? 0.0 : (double) y / height;
            double centerX = origin.getX() + 0.5 + leanX * t * t;
            double centerZ = origin.getZ() + 0.5 + leanZ * t * t;
            double radius = y < 0
                    ? baseRadius * (1.0 + (-y) * 0.06)
                    : baseRadius * Math.pow(1.0 - t, 1.38);

            int worldY = origin.getY() + y;
            if (level.isOutsideBuildHeight(worldY)) {
                continue;
            }

            if (y == height) {
                cursor.set((int) Math.floor(centerX), worldY, (int) Math.floor(centerZ));
                if (canReplace(level.getBlockState(cursor))) {
                    level.setBlock(cursor, ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
                continue;
            }

            int bound = (int) Math.ceil(radius * 1.25);
            int baseX = (int) Math.floor(centerX);
            int baseZ = (int) Math.floor(centerZ);

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    double relX = (baseX + dx + 0.5) - centerX;
                    double relZ = (baseZ + dz + 0.5) - centerZ;
                    double dist = Math.hypot(relX, relZ);
                    double angle = Math.atan2(relZ, relX);
                    double flute = 1.0 + 0.20 * Math.cos(angle * lobes + twist * t + phase);

                    if (dist <= radius * flute) {
                        cursor.set(baseX + dx, worldY, baseZ + dz);
                        if (canReplace(level.getBlockState(cursor))) {
                            level.setBlock(cursor, pickState(t, y, height, random), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }

    private BlockState pickState(double t, int y, int height, RandomSource random) {
        if (y >= height - 2) {
            return ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();
        }
        double band = t + (random.nextDouble() - 0.5) * 0.14;
        if (band >= 0.72) {
            return ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();
        }
        if (band >= 0.34) {
            return ModBlocks.CREAMY_STONE.defaultBlockState();
        }
        return ModBlocks.BUTTERSTONE.defaultBlockState();
    }

    private boolean isValidBase(BlockState state) {
        return state.is(ModBlocks.BUTTERSTONE)
                || state.is(ModBlocks.CREAMY_STONE)
                || state.is(ModBlocks.WHIPPED_CREAM_BLOCK)
                || state.is(ModBlocks.HARDENED_BUTTER);
    }

    private boolean canReplace(BlockState state) {
        return state.isAir() || state.canBeReplaced() || state.is(ModBlocks.MELTED_BUTTER);
    }
}