package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class HotSpringFeature extends Feature<NoneFeatureConfiguration> {
    public HotSpringFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        int cx = ((context.origin().getX() >> 4) << 4) + 8;
        int cz = ((context.origin().getZ() >> 4) << 4) + 8;
        BlockPos mainCenter = findGround(level, new BlockPos(cx, context.origin().getY() + 6, cz));
        if (mainCenter == null || mainCenter.getY() < 66 || mainCenter.getY() > level.getMaxBuildHeight() - 18) {
            return false;
        }

        // Skip if already overlapping another hot spring so pools stay organic and well-spaced
        for (int dx = -6; dx <= 6; dx += 3) {
            for (int dz = -6; dz <= 6; dz += 3) {
                if (level.getBlockState(mainCenter.offset(dx, 0, dz)).is(ModBlocks.HOT_CREAM)) {
                    return false;
                }
            }
        }

        // 1. Primary organic hot spring terrace
        double mainRadius = 3.2 + random.nextDouble() * 2.4;
        if (!placeOrganicTerrace(level, random, mainCenter, mainRadius, true)) {
            return false;
        }

        // 2. Natural downhill stepped spill-terrace (1-2 blocks lower) for realistic travertine cascade
        Direction downhill = findDownhillDir(level, mainCenter, random);
        int offsetDist = Mth.floor(mainRadius) + 2;
        BlockPos lowerProbe = mainCenter.relative(downhill, offsetDist);
        BlockPos lowerGround = findGround(level, lowerProbe.above(4));
        if (lowerGround != null && lowerGround.getY() <= mainCenter.getY() - 1 && lowerGround.getY() >= mainCenter.getY() - 4) {
            double subRadius = Math.max(2.2, mainRadius * (0.58 + random.nextDouble() * 0.22));
            placeOrganicTerrace(level, random, lowerGround, subRadius, false);

            // Smooth mineral-crusted spillover channel connecting upper spring to lower terrace
            BlockPos.MutableBlockPos spill = mainCenter.mutable();
            for (int step = Mth.floor(mainRadius) - 1; step <= offsetDist; step++) {
                int wx = mainCenter.getX() + downhill.getStepX() * step;
                int wz = mainCenter.getZ() + downhill.getStepZ() * step;
                int wy = (step <= Mth.floor(mainRadius)) ? mainCenter.getY() : lowerGround.getY() + 1;
                spill.set(wx, wy, wz);
                level.setBlock(spill, ModBlocks.HOT_CREAM.defaultBlockState(), 2);
                level.setBlock(spill.below(), ModBlocks.CREAMY_STONE.defaultBlockState(), 2);
                level.setBlock(spill.above(), Blocks.AIR.defaultBlockState(), 2);
            }
        }

        return true;
    }

    private boolean placeOrganicTerrace(WorldGenLevel level, RandomSource random, BlockPos center,
                                        double baseRadius, boolean addMineralMound) {
        int bound = Mth.ceil(baseRadius) + 3;
        double phase1 = random.nextDouble() * Math.PI * 2.0;
        double phase2 = random.nextDouble() * Math.PI * 2.0;
        double stretchAngle = random.nextDouble() * Math.PI;
        double cosA = Math.cos(stretchAngle);
        double sinA = Math.sin(stretchAngle);
        double aspect = 0.72 + random.nextDouble() * 0.45; // Natural kidney/teardrop elongation

        // Verify terrain stability under outer rim
        for (int dx = -bound + 1; dx <= bound - 1; dx += bound - 1) {
            for (int dz = -bound + 1; dz <= bound - 1; dz += bound - 1) {
                if (level.getBlockState(new BlockPos(center.getX() + dx, center.getY() - 3, center.getZ() + dz)).isAir()) {
                    return false;
                }
            }
        }

        BlockState hotCream = ModBlocks.HOT_CREAM.defaultBlockState();
        BlockState creamyStone = ModBlocks.CREAMY_STONE.defaultBlockState();
        BlockState whipped = ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();
        BlockState softButter = ModBlocks.SOFT_BUTTER.defaultBlockState();
        BlockState condensed = ModBlocks.CONDENSED_BUTTER.defaultBlockState();
        BlockState hardened = ModBlocks.HARDENED_BUTTER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -bound; dx <= bound; dx++) {
            for (int dz = -bound; dz <= bound; dz++) {
                // Rotate & warp coordinates for irregular natural shoreline
                double rx = dx * cosA + dz * sinA;
                double rz = (-dx * sinA + dz * cosA) / aspect;
                double angle = Math.atan2(rz, rx);
                double warp = 1.0
                        + 0.22 * Math.sin(angle * 2.0 + phase1)
                        + 0.14 * Math.cos(angle * 3.0 - phase2)
                        + 0.08 * Math.sin(angle * 5.0 + phase1);
                double norm = Math.sqrt(rx * rx + rz * rz) / (baseRadius * warp);

                int wx = center.getX() + dx;
                int wz = center.getZ() + dz;

                if (norm <= 1.0) {
                    // Deep steaming center tapering gently up to shallow mineral shelves
                    int depth = norm < 0.38 ? 3 : (norm < 0.72 ? 2 : 1);
                    for (int dy = 1; dy <= 5; dy++) {
                        pos.set(wx, center.getY() + dy, wz);
                        level.setBlock(pos, air, 2);
                    }
                    for (int d = 0; d < depth; d++) {
                        pos.set(wx, center.getY() - d, wz);
                        level.setBlock(pos, hotCream, 2);
                    }
                    pos.set(wx, center.getY() - depth, wz);
                    BlockState bed = (norm < 0.4)
                            ? condensed
                            : (random.nextFloat() < 0.55F ? creamyStone : softButter);
                    level.setBlock(pos, bed, 2);
                } else if (norm <= 1.38) {
                    // Thin organic travertine lip that sits flush with surrounding ground
                    pos.set(wx, center.getY(), wz);
                    BlockState lip = (norm < 1.15)
                            ? (random.nextFloat() < 0.4F ? whipped : creamyStone)
                            : (random.nextFloat() < 0.5F ? creamyStone : hardened);
                    level.setBlock(pos, lip, 2);

                    // Clear overhanging turf directly above the water edge so pools look natural
                    pos.set(wx, center.getY() + 1, wz);
                    if (!level.getBlockState(pos).isAir() && norm < 1.18) {
                        level.setBlock(pos, air, 2);
                    }

                    // Anchor lip softly downward on sloped hillsides
                    for (int drop = 1; drop <= 5; drop++) {
                        pos.set(wx, center.getY() - drop, wz);
                        BlockState below = level.getBlockState(pos);
                        if (!below.isAir() && below.isSolidRender(level, pos)) {
                            break;
                        }
                        level.setBlock(pos, drop == 1 ? creamyStone : hardened, 2);
                    }
                } else if (norm <= 1.65 && random.nextFloat() < 0.45F) {
                    // Feather mineral deposits smoothly into surrounding meadow/butter terrain
                    BlockPos edgeGround = findGround(level, new BlockPos(wx, center.getY() + 3, wz));
                    if (edgeGround != null && Math.abs(edgeGround.getY() - center.getY()) <= 2) {
                        level.setBlock(edgeGround,
                                random.nextFloat() < 0.4F ? creamyStone : softButter, 2);
                    }
                }
            }
        }

        // Occasional natural bubbling travertine vent mound on the bank
        if (addMineralMound && random.nextFloat() < 0.65F) {
            double a = random.nextDouble() * Math.PI * 2.0;
            int mx = center.getX() + (int) Math.round(Math.cos(a) * (baseRadius + 1.4));
            int mz = center.getZ() + (int) Math.round(Math.sin(a) * (baseRadius + 1.4));
            for (int dy = 0; dy <= 1; dy++) {
                pos.set(mx, center.getY() + dy, mz);
                level.setBlock(pos, dy == 1 ? whipped : creamyStone, 2);
            }
        }

        return true;
    }

    private Direction findDownhillDir(WorldGenLevel level, BlockPos center, RandomSource random) {
        Direction best = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int lowest = center.getY();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos sample = findGround(level, center.relative(d, 5).above(4));
            if (sample != null && sample.getY() < lowest) {
                lowest = sample.getY();
                best = d;
            }
        }
        return best;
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