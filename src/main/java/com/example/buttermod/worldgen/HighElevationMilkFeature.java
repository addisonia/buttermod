package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class HighElevationMilkFeature extends Feature<NoneFeatureConfiguration> {
    public HighElevationMilkFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        // High elevations only — lower elevations stay Melted Butter!
        if (origin.getY() < 82 || origin.getY() > level.getMaxBuildHeight() - 14) {
            return false;
        }

        BlockPos ground = findGround(level, origin);
        if (ground == null || ground.getY() < 82) {
            return false;
        }

        BlockState milk = ModBlocks.LIQUID_MILK.defaultBlockState();
        BlockState rimBlock = ModBlocks.CREAMY_STONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Carve a cozy mini milk pond basin (radius 2-3, depth 1-2) with solid rim
        // containment
        int radius = 2 + random.nextInt(2);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // Verify the entire pond perimeter at water level and below is solid (never
        // floats on cliff rims)
        for (int dx = -(radius + 1); dx <= radius + 1; dx++) {
            for (int dz = -(radius + 1); dz <= radius + 1; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > (radius + 1) * (radius + 1)) {
                    continue;
                }
                pos.set(ground.getX() + dx, ground.getY(), ground.getZ() + dz);
                if (distSq > radius * radius && !level.getBlockState(pos).isSolidRender(level, pos)) {
                    return false;
                }
                pos.set(ground.getX() + dx, ground.getY() - 2, ground.getZ() + dz);
                if (!level.getBlockState(pos).isSolidRender(level, pos)) {
                    return false;
                }
            }
        }

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > radius * radius) {
                    continue;
                }
                int depth = (distSq <= 1) ? 2 : 1;
                for (int dy = 1; dy <= 3; dy++) {
                    pos.set(ground.getX() + dx, ground.getY() + dy, ground.getZ() + dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, 2);
                    }
                }
                for (int d = 0; d < depth; d++) {
                    pos.set(ground.getX() + dx, ground.getY() - d, ground.getZ() + dz);
                    level.setBlock(pos, milk, 2);
                }
                pos.set(ground.getX() + dx, ground.getY() - depth, ground.getZ() + dz);
                level.setBlock(pos, rimBlock, 2);
            }
        }

        // 2. Carve a winding downhill flowing milk stream out of the pond
        Direction flowDir = pickDownhillDirection(level, ground, random);
        BlockPos streamPos = ground.relative(flowDir, radius);
        int length = 6 + random.nextInt(6);

        for (int step = 0; step < length; step++) {
            // Stay safely within the current chunk write border
            if (Math.abs(streamPos.getX() - ground.getX()) > 10 || Math.abs(streamPos.getZ() - ground.getZ()) > 10) {
                break;
            }
            BlockPos stepGround = findGround(level, streamPos.above(2));
            if (stepGround == null || stepGround.getY() > streamPos.getY() || stepGround.getY() < 76) {
                break;
            }

            level.setBlock(stepGround, milk, 2);
            level.setBlock(stepGround.below(), rimBlock, 2);
            level.setBlock(stepGround.above(), air, 2);
            level.setBlock(stepGround.above(2), air, 2);

            // Schedule fluid tick so milk cascades down cliffs naturally
            level.scheduleTick(stepGround, ModBlocks.LIQUID_MILK.defaultBlockState().getFluidState().getType(), 1);

            if (random.nextFloat() < 0.3F) {
                flowDir = random.nextBoolean() ? flowDir.getClockWise() : flowDir.getCounterClockWise();
            }
            streamPos = stepGround.relative(flowDir);
        }

        return true;
    }

    private Direction pickDownhillDirection(WorldGenLevel level, BlockPos center, RandomSource random) {
        Direction best = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int lowestY = center.getY();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos sample = findGround(level, center.relative(dir, 4).above(2));
            if (sample != null && sample.getY() < lowestY) {
                lowestY = sample.getY();
                best = dir;
            }
        }
        return best;
    }

    private BlockPos findGround(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < 12; i++) {
            BlockPos below = cursor.below();
            if (below.getY() <= level.getMinBuildHeight() + 4) {
                return null;
            }
            BlockState belowState = level.getBlockState(below);
            if (!belowState.isAir() && belowState.getFluidState().isEmpty() && belowState.isSolidRender(level, below)) {
                return below.immutable();
            }
            cursor.move(0, -1, 0);
        }
        return null;
    }
}