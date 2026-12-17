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

public class CreamSpireFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MAX_FOUNDATION_DEPTH = 28;
    private static final int MAX_FOOTPRINT_DROP = 10;

    public CreamSpireFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        BlockPos base = findSolidSurface(level, origin, 24);
        if (base == null || base.getY() < 74 || base.getY() > level.getMaxBuildHeight() - 36) {
            return false;
        }

        int height = 16 + random.nextInt(19);
        double baseRadius = 2.6 + random.nextDouble() * 1.9;
        int checkRadius = Mth.ceil(baseRadius);

        // Verify solid terrain under the full footprint so spires never perch on floating crags or cliff lips
        if (!hasSolidFootprint(level, base, checkRadius)) {
            return false;
        }

        double leanAngle = random.nextDouble() * Math.PI * 2.0;
        double leanStrength = 0.04 + random.nextDouble() * 0.08;
        double leanX = Math.cos(leanAngle) * leanStrength;
        double leanZ = Math.sin(leanAngle) * leanStrength;
        double flutePhase = random.nextDouble() * Math.PI * 2.0;
        int fluteCount = 3 + random.nextInt(3);

        placeSingleSpire(level, random, base, height, baseRadius, leanX, leanZ, flutePhase, fluteCount);

        // Place 1-2 smaller flanking spikes only where solid ground exists under them
        int flanks = 1 + random.nextInt(2);
        for (int i = 0; i < flanks; i++) {
            double angle = leanAngle + (i == 0 ? 1.9 : -1.9) + (random.nextDouble() - 0.5) * 0.8;
            int offsetX = Mth.floor(Math.cos(angle) * (baseRadius + 1.2));
            int offsetZ = Mth.floor(Math.sin(angle) * (baseRadius + 1.2));
            BlockPos flankOrigin = new BlockPos(base.getX() + offsetX, base.getY() + 4, base.getZ() + offsetZ);
            BlockPos flankBase = findSolidSurface(level, flankOrigin, 14);
            if (flankBase == null || Math.abs(flankBase.getY() - base.getY()) > 8) {
                continue;
            }
            double flankRadius = 1.6 + random.nextDouble() * 1.1;
            if (!hasSolidFootprint(level, flankBase, Mth.ceil(flankRadius))) {
                continue;
            }
            int flankHeight = Math.max(8, (int) (height * (0.42 + random.nextDouble() * 0.22)));
            placeSingleSpire(
                    level, random, flankBase, flankHeight, flankRadius,
                    Math.cos(angle) * 0.06, Math.sin(angle) * 0.06,
                    flutePhase + i * 1.3, fluteCount);
        }

        return true;
    }

    private void placeSingleSpire(WorldGenLevel level, RandomSource random, BlockPos base,
                                  int height, double baseRadius, double leanX, double leanZ,
                                  double flutePhase, int fluteCount) {
        int maxR = Mth.ceil(baseRadius) + 2;
        int gridSize = maxR * 2 + 1;
        int[][] lowestPlacedY = new int[gridSize][gridSize];
        for (int gx = 0; gx < gridSize; gx++) {
            for (int gz = 0; gz < gridSize; gz++) {
                lowestPlacedY[gx][gz] = Integer.MAX_VALUE;
            }
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int y = 0; y <= height; y++) {
            double progress = (double) y / (double) height;
            double taper = Math.pow(1.0 - progress, 1.45);
            double radius = Math.max(0.55, baseRadius * taper);

            // Start leaning gently above the base so the root stays directly over solid rock
            double leanFactor = Math.max(0.0, y - 2);
            double centerX = base.getX() + leanX * leanFactor;
            double centerZ = base.getZ() + leanZ * leanFactor;
            int rCeil = Mth.ceil(radius) + 1;

            for (int dx = -rCeil; dx <= rCeil; dx++) {
                for (int dz = -rCeil; dz <= rCeil; dz++) {
                    int wx = Mth.floor(centerX) + dx;
                    int wz = Mth.floor(centerZ) + dz;
                    double rx = wx - centerX;
                    double rz = wz - centerZ;
                    double dist = Math.sqrt(rx * rx + rz * rz);
                    double theta = Math.atan2(rz, rx);
                    double flute = 1.0 + 0.16 * (1.0 - progress * 0.6) * Math.sin(theta * fluteCount + flutePhase);

                    if (dist <= radius * flute) {
                        int wy = base.getY() + y;
                        if (wy >= level.getMaxBuildHeight() - 1) {
                            continue;
                        }
                        pos.set(wx, wy, wz);
                        BlockState existing = level.getBlockState(pos);
                        if (existing.isAir() || existing.canBeReplaced() || !existing.getFluidState().isEmpty()) {
                            level.setBlock(pos, pickSpireBlock(progress, random), 2);
                        }

                        // Record lowest placed block per base-relative column for downward anchoring
                        int gx = wx - base.getX() + maxR;
                        int gz = wz - base.getZ() + maxR;
                        if (gx >= 0 && gx < gridSize && gz >= 0 && gz < gridSize && wy < lowestPlacedY[gx][gz]) {
                            lowestPlacedY[gx][gz] = wy;
                        }
                    }
                }
            }
        }

        // Extend solid roots down from every column that touched the base until hitting real ground
        for (int gx = 0; gx < gridSize; gx++) {
            for (int gz = 0; gz < gridSize; gz++) {
                int startY = lowestPlacedY[gx][gz];
                if (startY == Integer.MAX_VALUE) {
                    continue;
                }
                int wx = base.getX() + (gx - maxR);
                int wz = base.getZ() + (gz - maxR);
                for (int depth = 1; depth <= MAX_FOUNDATION_DEPTH; depth++) {
                    int wy = startY - depth;
                    if (wy <= level.getMinBuildHeight() + 2) {
                        break;
                    }
                    pos.set(wx, wy, wz);
                    if (isSolidTerrain(level, pos)) {
                        break;
                    }
                    BlockState rootBlock = depth <= 2 && random.nextFloat() < 0.45F
                            ? ModBlocks.CREAMY_STONE.defaultBlockState()
                            : ModBlocks.BUTTERSTONE.defaultBlockState();
                    level.setBlock(pos, rootBlock, 2);
                }
            }
        }
    }

    private BlockState pickSpireBlock(double progress, RandomSource random) {
        if (progress > 0.78 || (progress > 0.68 && random.nextFloat() < 0.55F)) {
            return ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();
        }
        if (progress > 0.24 || random.nextFloat() < 0.55F) {
            return ModBlocks.CREAMY_STONE.defaultBlockState();
        }
        return ModBlocks.BUTTERSTONE.defaultBlockState();
    }

    private boolean hasSolidFootprint(WorldGenLevel level, BlockPos base, int radius) {
        int[][] offsets = {
                {0, 0},
                {radius, 0}, {-radius, 0}, {0, radius}, {0, -radius},
                {radius, radius}, {radius, -radius}, {-radius, radius}, {-radius, -radius}
        };
        for (int[] off : offsets) {
            BlockPos sample = findSolidSurface(
                    level,
                    new BlockPos(base.getX() + off[0], base.getY() + 4, base.getZ() + off[1]),
                    MAX_FOOTPRINT_DROP + 4);
            if (sample == null || base.getY() - sample.getY() > MAX_FOOTPRINT_DROP) {
                return false;
            }
        }
        return true;
    }

    private BlockPos findSolidSurface(WorldGenLevel level, BlockPos start, int maxDrop) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        // Move up briefly if we started inside terrain
        int upSteps = 0;
        while (upSteps < 8 && isSolidTerrain(level, cursor) && cursor.getY() < level.getMaxBuildHeight() - 4) {
            cursor.move(0, 1, 0);
            upSteps++;
        }
        // Scan downward for solid terrain (never anchor on fluids or air)
        for (int i = 0; i <= maxDrop; i++) {
            BlockPos below = cursor.below();
            if (below.getY() <= level.getMinBuildHeight() + 4) {
                return null;
            }
            if (!level.getFluidState(cursor).isEmpty()) {
                return null;
            }
            if (isSolidTerrain(level, below)) {
                return below.immutable();
            }
            cursor.move(0, -1, 0);
        }
        return null;
    }

    private boolean isSolidTerrain(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir()
                && state.getFluidState().isEmpty()
                && state.isSolidRender(level, pos);
    }
}