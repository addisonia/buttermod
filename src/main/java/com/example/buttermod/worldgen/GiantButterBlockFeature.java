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

public class GiantButterBlockFeature extends Feature<NoneFeatureConfiguration> {
    public GiantButterBlockFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        BlockPos ground = findGround(level, origin);
        if (ground == null || ground.getY() < 65 || ground.getY() > level.getMaxBuildHeight() - 28) {
            return false;
        }

        // Dimensions: either chunky giant cube or massive angled stick of butter
        boolean isGiantStick = random.nextFloat() < 0.65F;
        double halfW = 2.0 + random.nextDouble() * 1.6;
        double halfD = isGiantStick ? halfW : (2.0 + random.nextDouble() * 1.6);
        double heightAbove = isGiantStick ? (9.0 + random.nextDouble() * 9.0) : (5.0 + random.nextDouble() * 5.0);
        double buryDepth = 6.5;

        // Require solid ground under the base footprint so giant blocks never overhang
        // water or air
        int checkR = Mth.ceil(Math.max(halfW, halfD));
        for (int dx = -checkR; dx <= checkR; dx += checkR) {
            for (int dz = -checkR; dz <= checkR; dz += checkR) {
                BlockPos sample = findGround(level,
                        new BlockPos(ground.getX() + dx, ground.getY() + 4, ground.getZ() + dz));
                if (sample == null || Math.abs(sample.getY() - ground.getY()) > 6) {
                    return false;
                }
            }
        }

        // Build an orthonormal 3D frame tilted 14-38 degrees off vertical
        double yaw = random.nextDouble() * Math.PI * 2.0;
        double tilt = Math.toRadians(14.0 + random.nextDouble() * 24.0);
        double roll = random.nextDouble() * Math.PI * 2.0;

        // W axis points along the jutting length of the butter block
        double wx = Math.sin(tilt) * Math.cos(yaw);
        double wy = Math.cos(tilt);
        double wz = Math.sin(tilt) * Math.sin(yaw);

        // Initial U perpendicular to W, then rotate around W by roll
        double ux0 = -Math.sin(yaw);
        double uy0 = 0.0;
        double uz0 = Math.cos(yaw);

        // V0 = W x U0
        double vx0 = wy * uz0 - wz * uy0;
        double vy0 = wz * ux0 - wx * uz0;
        double vz0 = wx * uy0 - wy * ux0;

        double cosR = Math.cos(roll);
        double sinR = Math.sin(roll);
        double ux = ux0 * cosR + vx0 * sinR;
        double uy = uy0 * cosR + vy0 * sinR;
        double uz = uz0 * cosR + vz0 * sinR;

        double vx = vx0 * cosR - ux0 * sinR;
        double vy = vy0 * cosR - uy0 * sinR;
        double vz = vz0 * cosR - uz0 * sinR;

        int boundXZ = Math.min(13, Mth.ceil(Math.max(halfW, halfD) * 1.5 + heightAbove * Math.sin(tilt)) + 2);
        int minY = -Mth.ceil(buryDepth) - 2;
        int maxY = Mth.ceil(heightAbove + Math.max(halfW, halfD)) + 2;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int placed = 0;

        for (int dx = -boundXZ; dx <= boundXZ; dx++) {
            for (int dz = -boundXZ; dz <= boundXZ; dz++) {
                int lowestColumnY = Integer.MAX_VALUE;
                for (int dy = minY; dy <= maxY; dy++) {
                    double u = dx * ux + dy * uy + dz * uz;
                    double v = dx * vx + dy * vy + dz * vz;
                    double w = dx * wx + dy * wy + dz * wz;

                    if (Math.abs(u) <= halfW && Math.abs(v) <= halfD && w >= -buryDepth && w <= heightAbove) {
                        int worldY = ground.getY() + dy;
                        if (worldY <= level.getMinBuildHeight() + 2 || worldY >= level.getMaxBuildHeight() - 1) {
                            continue;
                        }
                        pos.set(ground.getX() + dx, worldY, ground.getZ() + dz);
                        BlockState existing = level.getBlockState(pos);
                        if (existing.isAir() || existing.canBeReplaced() || isButterTerrain(existing)) {
                            boolean isEdge = Math.abs(Math.abs(u) - halfW) < 0.75
                                    || Math.abs(Math.abs(v) - halfD) < 0.75;
                            BlockState state = pickBlock(w, isEdge, random);
                            level.setBlock(pos, state, 2);
                            placed++;
                            if (worldY < lowestColumnY) {
                                lowestColumnY = worldY;
                            }
                        }
                    }
                }

                // Anchor any overhanging lower edge near the ground if it sits close to terrain
                if (lowestColumnY != Integer.MAX_VALUE && lowestColumnY <= ground.getY() + 2) {
                    for (int drop = 1; drop <= 8; drop++) {
                        int anchorY = lowestColumnY - drop;
                        if (anchorY <= level.getMinBuildHeight() + 2) {
                            break;
                        }
                        pos.set(ground.getX() + dx, anchorY, ground.getZ() + dz);
                        BlockState below = level.getBlockState(pos);
                        if (!below.isAir() && below.getFluidState().isEmpty() && below.isSolidRender(level, pos)) {
                            break;
                        }
                        level.setBlock(pos, ModBlocks.HARDENED_BUTTER.defaultBlockState(), 2);
                    }
                }
            }
        }

        return placed > 0;
    }

    private BlockState pickBlock(double w, boolean isEdge, RandomSource random) {
        if (w < 0.8 && random.nextFloat() < 0.45F) {
            return ModBlocks.HARDENED_BUTTER.defaultBlockState();
        }
        if (isEdge && random.nextFloat() < 0.14F) {
            return ModBlocks.CRACKED_BUTTER.defaultBlockState();
        }
        return ModBlocks.BUTTER_BLOCK.defaultBlockState();
    }

    private boolean isButterTerrain(BlockState state) {
        return state.is(ModBlocks.HARDENED_BUTTER)
                || state.is(ModBlocks.SOFT_BUTTER)
                || state.is(ModBlocks.CRACKED_BUTTER)
                || state.is(ModBlocks.BUTTERSTONE)
                || state.is(ModBlocks.BUTTERCRUNCH);
    }

    private BlockPos findGround(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < 16; i++) {
            BlockPos below = cursor.below();
            if (below.getY() <= level.getMinBuildHeight() + 4) {
                return null;
            }
            if (!level.getFluidState(cursor).isEmpty()) {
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