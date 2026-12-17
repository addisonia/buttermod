package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModFluids;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class FloatingButterIslandFeature extends Feature<NoneFeatureConfiguration> {
    public FloatingButterIslandFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        // Center strictly in the chunk so radius <= 7 never crosses outside the WorldGenRegion
        int cx = ((context.origin().getX() >> 4) << 4) + 8;
        int cz = ((context.origin().getZ() >> 4) << 4) + 8;
        int topY = 104 + random.nextInt(58); // Floating high at Y = 104..161

        if (topY > level.getMaxBuildHeight() - 24) {
            return false;
        }

        int radius = 4 + random.nextInt(4); // 4-7 block radius
        int bottomDepth = 6 + random.nextInt(9); // Dramatic Avatar-like tapering spire underside
        double wobblePhase = random.nextDouble() * Math.PI * 2.0;

        BlockState turf = ModBlocks.MARGARINE_TURF.defaultBlockState();
        BlockState soft = ModBlocks.SOFT_BUTTER.defaultBlockState();
        BlockState butter = ModBlocks.BUTTER_BLOCK.defaultBlockState();
        BlockState hard = ModBlocks.HARDENED_BUTTER.defaultBlockState();
        BlockState stone = ModBlocks.BUTTERSTONE.defaultBlockState();
        BlockState condensed = ModBlocks.CONDENSED_BUTTER.defaultBlockState();
        BlockState melted = ModBlocks.MELTED_BUTTER.defaultBlockState();
        BlockState buttercup = ModBlocks.BUTTERCUP.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // 1. Build the suspended floating butter chunk (lush/butter flat top + jagged inverted-cone bottom)
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double angle = Math.atan2(dz, dx);
                double edgeScale = 1.0 + 0.18 * Math.sin(angle * 3.0 + wobblePhase)
                        + 0.10 * Math.cos(angle * 5.0 - wobblePhase);
                double dist = Math.sqrt(dx * dx + dz * dz) / (radius * edgeScale);
                if (dist > 1.0) {
                    continue;
                }

                // Slight mound on top, deep jagged inverted spire below
                int crownOffset = (dist < 0.45 && random.nextFloat() < 0.45F) ? 1 : 0;
                int colDepth = Math.max(2, Mth.floor(Math.pow(1.0 - dist, 1.35) * bottomDepth)
                        + (random.nextFloat() < 0.35F ? 1 : 0));

                int wx = cx + dx;
                int wz = cz + dz;

                for (int y = topY - colDepth; y <= topY + crownOffset; y++) {
                    pos.set(wx, y, wz);
                    BlockState block;
                    if (y == topY + crownOffset) {
                        block = (dist < 0.72) ? (random.nextFloat() < 0.78F ? turf : soft) : butter;
                    } else if (y >= topY - 1) {
                        block = random.nextFloat() < 0.65F ? butter : hard;
                    } else if (y >= topY - 4) {
                        block = random.nextFloat() < 0.7F ? stone : hard;
                    } else {
                        block = random.nextFloat() < 0.55F ? stone : condensed;
                    }
                    level.setBlock(pos, block, 2);
                }

                // Scatter a few buttercups on top of the floating island
                if (dist < 0.65 && random.nextFloat() < 0.08F) {
                    pos.set(wx, topY + crownOffset + 1, wz);
                    if (level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, buttercup, 2);
                    }
                }
            }
        }

        // 2. Carve a small melted-butter spring on the island that spills off the rim as a waterfall!
        if (random.nextFloat() < 0.78F) {
            Direction fallDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            // Tiny golden headwater basin near center
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= 1) {
                        pos.set(cx + dx, topY, cz + dz);
                        level.setBlock(pos, melted, 2);
                        pos.set(cx + dx, topY + 1, cz + dz);
                        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
            // Channel leading straight off the floating edge
            for (int step = 1; step <= radius + 1; step++) {
                int wx = cx + fallDir.getStepX() * step;
                int wz = cz + fallDir.getStepZ() * step;
                pos.set(wx, topY, wz);
                level.setBlock(pos, melted, 2);
                pos.set(wx, topY + 1, wz);
                level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                if (step >= radius) {
                    // Schedule fluid tick on the rim so the melted butter cascades all the way down!
                    level.scheduleTick(pos.below(), ModFluids.MELTED_BUTTER, 1);
                    level.scheduleTick(new BlockPos(wx, topY, wz), ModFluids.MELTED_BUTTER, 1);
                }
            }
        }

        return true;
    }
}