package com.example.buttermod.worldgen;

import net.minecraft.world.level.levelgen.Heightmap;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.entity.GoopyGeckoEntity;
import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CarboniferousButterTreeFeature extends Feature<NoneFeatureConfiguration> {
    public CarboniferousButterTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        BlockPos ground = findGround(level, origin);
        if (ground == null || ground.getY() < 65 || ground.getY() > level.getMaxBuildHeight() - 44) {
            return false;
        }

        // Allow growth on Margarine Turf/Soil, Butter Plantables, or vanilla Dirt/Grass
        // (for saplings)
        BlockState groundState = level.getBlockState(ground);
        if (!groundState.is(com.example.buttermod.registry.ModTags.Blocks.BUTTER_PLANTABLE)
                && !groundState.is(net.minecraft.tags.BlockTags.DIRT)) {
            return false;
        }

        // Keep wild worldgen trees spaced apart in open fields, while player-planted
        // saplings always grow
        boolean isWorldGen = !(level instanceof net.minecraft.server.level.ServerLevel);
        if (isWorldGen) {
            for (int dx = -6; dx <= 6; dx += 2) {
                for (int dz = -6; dz <= 6; dz += 2) {
                    for (int dy = 1; dy <= 6; dy += 2) {
                        if (level.getBlockState(ground.offset(dx, dy, dz)).is(ModBlocks.BUTTER_LOG)) {
                            return false;
                        }
                    }
                }
            }
        }

        int height = 22 + random.nextInt(15); // Towering 22-36 blocks tall!
        BlockState logY = ModBlocks.BUTTER_LOG.defaultBlockState();
        BlockState leaves = ModBlocks.BUTTER_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false);

        // 1. Flared Carboniferous buttress roots anchored solidly into the ground
        int[][] rootDirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        for (int[] d : rootDirs) {
            int rootHeight = 2 + random.nextInt(3);
            for (int y = -3; y <= rootHeight; y++) {
                placeLog(level, ground.offset(d[0], y, d[1]), logY);
            }
            for (int y = -3; y <= 1; y++) {
                placeLog(level, ground.offset(d[0] * 2, y, d[1] * 2), logY);
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                placeLog(level, ground.offset(dx, 0, dz), logY);
                placeLog(level, ground.offset(dx, -1, dz), logY);
            }
        }

        // 2. Tall slender scale-tree trunk (thick base tapering to a towering 1x1
        // spire)
        int thickHeight = 6 + random.nextInt(4);
        for (int y = 1; y <= height; y++) {
            placeLog(level, ground.above(y), logY);
            if (y <= thickHeight) {
                for (int[] d : rootDirs) {
                    if (y <= 3 || random.nextFloat() < 0.45F) {
                        placeLog(level, ground.offset(d[0], y, d[1]), logY);
                    }
                }
            }
        }

        // 3. Dichotomous Carboniferous crown branches near the top + high frond
        // clusters
        BlockPos crownBase = ground.above(height - 5);
        int branchCount = 4;
        for (int i = 0; i < branchCount; i++) {
            double angle = (i * Math.PI / 2.0) + (random.nextDouble() - 0.5) * 0.45;
            int bx = crownBase.getX();
            int by = crownBase.getY();
            int bz = crownBase.getZ();
            int branchLen = 4 + random.nextInt(3);

            for (int step = 1; step <= branchLen; step++) {
                int nx = crownBase.getX() + (int) Math.round(Math.cos(angle) * step);
                int ny = crownBase.getY() + step + (step > 2 ? 1 : 0);
                int nz = crownBase.getZ() + (int) Math.round(Math.sin(angle) * step);
                Direction.Axis axis = Math.abs(nx - bx) >= Math.abs(nz - bz)
                        ? Direction.Axis.X
                        : Direction.Axis.Z;
                placeLog(level, new BlockPos(nx, ny, nz),
                        logY.setValue(RotatedPillarBlock.AXIS, step % 2 == 0 ? Direction.Axis.Y : axis));
                bx = nx;
                by = ny;
                bz = nz;
            }
            placeFrondCluster(level, random, new BlockPos(bx, by + 1, bz), leaves, 3);
        }

        // Central apex frond umbrella at the very summit
        placeFrondCluster(level, random, ground.above(height + 1), leaves, 3);
        
        if (!(context.level() instanceof net.minecraft.server.level.ServerLevel) && context.random().nextFloat() < 0.52F) {
            int gx = context.origin().getX() + context.random().nextInt(5) - 2;
            int gz = context.origin().getZ() + context.random().nextInt(5) - 2;
            int gy = context.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, gx, gz);
            net.minecraft.core.BlockPos gpos = new net.minecraft.core.BlockPos(gx, gy, gz);
            if (gy > 62 && context.level().isEmptyBlock(gpos) && context.level().getFluidState(gpos.below()).isEmpty()) {
                GoopyGeckoEntity gecko = ModEntities.GOOPY_GECKO.create(context.level().getLevel());
                if (gecko != null) {
                    gecko.moveTo(gx + 0.5, gy, gz + 0.5, context.random().nextFloat() * 360.0F, 0.0F);
                    context.level().addFreshEntity(gecko);
                }
            }
        }
        return true;
    }

    private void placeFrondCluster(WorldGenLevel level, RandomSource random, BlockPos center,
            BlockState leaves, int radius) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = -1; dy <= 2; dy++) {
            int r = dy == 0 ? radius : Math.max(1, radius - Math.abs(dy));
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz <= r * r + 1) {
                        if (Math.abs(dx) == r && Math.abs(dz) == r && random.nextBoolean()) {
                            continue;
                        }
                        pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                        BlockState existing = level.getBlockState(pos);
                        if (existing.isAir() || existing.canBeReplaced()) {
                            level.setBlock(pos, leaves, 2);
                        }
                    }
                }
            }
        }
        // Subtle drooping prehistoric frond tips around the rim
        int[][] tips = { { radius, 0 }, { -radius, 0 }, { 0, radius }, { 0, -radius } };
        for (int[] t : tips) {
            int droop = 1 + random.nextInt(3);
            for (int d = 1; d <= droop; d++) {
                pos.set(center.getX() + t[0], center.getY() - 1 - d, center.getZ() + t[1]);
                if (level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, leaves, 2);
                }
            }
        }
    }

    private void placeLog(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (pos.getY() <= level.getMinBuildHeight() + 2 || pos.getY() >= level.getMaxBuildHeight() - 1) {
            return;
        }
        BlockState existing = level.getBlockState(pos);
        if (existing.isAir()
                || existing.canBeReplaced()
                || existing.is(ModBlocks.BUTTER_LEAVES)
                || existing.is(ModBlocks.MARGARINE_TURF)
                || existing.is(ModBlocks.MARGARINE_SOIL)
                || existing.is(ModBlocks.HARDENED_BUTTER)) {
            level.setBlock(pos, state, 2);
        }
    }

    private BlockPos findGround(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < 16; i++) {
            BlockPos below = cursor.below();
            if (below.getY() <= level.getMinBuildHeight() + 4 || !level.getFluidState(cursor).isEmpty()) {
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