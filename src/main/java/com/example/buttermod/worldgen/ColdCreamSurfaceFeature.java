package com.example.buttermod.worldgen;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.OilyOtterEntity;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModFluids;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ColdCreamSurfaceFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<Biome> COLD_CREAM = ResourceKey.create(Registries.BIOME,
            ButterMod.id("cold_cream"));
    private static final ResourceKey<Biome> BUTTER_SEA = ResourceKey.create(Registries.BIOME,
            ButterMod.id("butter_sea"));
    private static final ResourceKey<Biome> SHALLOW_BUTTER_SEA = ResourceKey.create(Registries.BIOME,
            ButterMod.id("shallow_butter_sea"));

    private static final int SEA_Y = 62;
    private static final double CORRIDOR_WIDTH = 220.0;
    private static final double BASIN_LENGTH = 384.0;

    public ColdCreamSurfaceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static double toU(int x, int z) {
        return (x * 3.0 + z * 4.0) * 0.2;
    }

    private static double toV(int x, int z) {
        return (x * 4.0 - z * 3.0) * 0.2;
    }

    private static double riverOffsetFromCenter(double u, double v) {
        double meander = 24.0 * Math.sin(u * 0.011 + 0.7)
                + 11.0 * Math.cos(u * 0.024 - 1.4)
                + 4.5 * Math.sin(u * 0.051 + 2.2);
        double shifted = v + meander;
        double mod = ((shifted % CORRIDOR_WIDTH) + CORRIDOR_WIDTH) % CORRIDOR_WIDTH;
        return Math.abs(mod - (CORRIDOR_WIDTH * 0.5));
    }

    /**
     * Strictly monotonic downhill elevation along +u (Y = 67 down to SEA_Y = 62).
     */
    private static int riverWaterY(double uLocal) {
        if (uLocal >= 150.0) {
            return SEA_Y;
        }
        int drop = (int) Math.floor(uLocal / 30.0); // 0..4
        return Mth.clamp(67 - drop, SEA_Y, 67);
    }

    private static boolean isInsideRiverChannel(int x, int z) {
        double u = toU(x, z);
        double v = toV(x, z);
        double uLocal = ((u % BASIN_LENGTH) + BASIN_LENGTH) % BASIN_LENGTH;
        boolean insideSpan = uLocal >= 12.0 && uLocal <= 356.0;
        double dist = riverOffsetFromCenter(u, v);
        double halfWidth = 3.2 + 0.9 * Math.sin(u * 0.045) + (uLocal > 260.0 ? 1.2 : 0.0);
        if (uLocal >= 6.0 && uLocal < 12.0) {
            double headDist = Math.hypot(dist, 12.0 - uLocal);
            if (headDist < halfWidth) {
                return true;
            }
        }
        return insideSpan && dist < halfWidth;
    }

    private static boolean isColdCreamAt(WorldGenLevel level, int x, int y, int z) {
        return level.getBiome(new BlockPos(x, y, z)).is(COLD_CREAM);
    }

    private static boolean isSeaAt(WorldGenLevel level, int x, int y, int z) {
        Holder<Biome> b = level.getBiome(new BlockPos(x, y, z));
        return b.is(BUTTER_SEA) || b.is(SHALLOW_BUTTER_SEA);
    }

    /**
     * Fast 9-point check so running in neighboring biomes costs virtually nothing
     * when far from Cold Cream.
     */
    private static boolean chunkTouchesColdCream(WorldGenLevel level, int startX, int startZ) {
        int[] offsets = { -4, 4, 12, 20 };
        for (int ox : offsets) {
            for (int oz : offsets) {
                if (isColdCreamAt(level, startX + ox, 72, startZ + oz)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int startX = (context.origin().getX() >> 4) << 4;
        int startZ = (context.origin().getZ() >> 4) << 4;

        if (!chunkTouchesColdCream(level, startX, startZ)) {
            return false;
        }

        BlockState heavyCream = ModBlocks.HEAVY_CREAM.defaultBlockState();
        BlockState frozenButter = ModBlocks.FROZEN_BUTTER.defaultBlockState();
        BlockState creamyStone = ModBlocks.CREAMY_STONE.defaultBlockState();
        BlockState whippedBlock = ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();
        BlockState whippedLayer = ModBlocks.WHIPPED_CREAM_LAYER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos otterSpot = null;

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int wx = startX + dx;
                int wz = startZ + dz;
                int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz) - 1;
                if (topY < 58 || topY > level.getMaxBuildHeight() - 8) {
                    continue;
                }

                boolean inColdCream = isColdCreamAt(level, wx, topY, wz);
                boolean nearColdCoast = !inColdCream && isSeaAt(level, wx, SEA_Y, wz)
                        && (isColdCreamAt(level, wx + 4, SEA_Y, wz)
                                || isColdCreamAt(level, wx - 4, SEA_Y, wz)
                                || isColdCreamAt(level, wx, SEA_Y, wz + 4)
                                || isColdCreamAt(level, wx, SEA_Y, wz - 4));

                if (!inColdCream && !nearColdCoast) {
                    continue;
                }

                double u = toU(wx, wz);
                double v = toV(wx, wz);
                double uLocal = ((u % BASIN_LENGTH) + BASIN_LENGTH) % BASIN_LENGTH;

                boolean insideRiverSpan = uLocal >= 12.0 && uLocal <= 356.0;
                double distFromCenter = riverOffsetFromCenter(u, v);
                double halfWidth = 3.2 + 0.9 * Math.sin(u * 0.045)
                        + (uLocal > 260.0 ? 1.2 : 0.0);

                if (uLocal >= 6.0 && uLocal < 12.0) {
                    double headDist = Math.hypot(distFromCenter, 12.0 - uLocal);
                    if (headDist < halfWidth) {
                        insideRiverSpan = true;
                        distFromCenter = headDist;
                    }
                }

                if (insideRiverSpan && distFromCenter < halfWidth) {
                    boolean inSeaFluid = nearColdCoast || !level.getFluidState(new BlockPos(wx, SEA_Y, wz)).isEmpty();
                    int plannedY = inSeaFluid ? SEA_Y : riverWaterY(uLocal);

                    // Compute lowest dry bank height nearby so river water NEVER sits above
                    // surrounding land!
                    int bankCeiling = topY;
                    for (int sx = -2; sx <= 2; sx += 2) {
                        for (int sz = -2; sz <= 2; sz += 2) {
                            if (sx == 0 && sz == 0)
                                continue;
                            int nx = wx + sx;
                            int nz = wz + sz;
                            if (isInsideRiverChannel(nx, nz))
                                continue;
                            int nTop = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, nx, nz) - 1;
                            boolean nHasFluid = !level.getFluidState(new BlockPos(nx, Math.max(SEA_Y, nTop), nz))
                                    .isEmpty();
                            if (!nHasFluid) {
                                bankCeiling = Math.min(bankCeiling, nTop);
                            }
                        }
                    }

                    // Water must never float above dry terrain; clamp down to local ground (minimum
                    // SEA_Y)
                    int targetY = inSeaFluid ? SEA_Y : Math.max(SEA_Y, Math.min(plannedY, Math.min(topY, bankCeiling)));

                    // If dry ground itself is still lower than targetY (not connected to sea), skip
                    // water here
                    if (!inSeaFluid && topY < targetY) {
                        placeBlendedWhippedSnow(level, pos, wx, topY, wz, whippedLayer, random);
                        continue;
                    }

                    int waterDepth = distFromCenter < halfWidth * 0.52 ? 2 : 1;
                    int overburden = topY - targetY;

                    if (overburden >= 8 && inColdCream) {
                        int vaultH = distFromCenter < halfWidth * 0.55 ? 4 : 3;
                        for (int y = targetY + 1; y <= targetY + vaultH; y++) {
                            pos.set(wx, y, wz);
                            level.setBlock(pos, air, 2);
                        }
                        pos.set(wx, targetY + vaultH + 1, wz);
                        if (level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, creamyStone, 2);
                        }
                        for (int d = 0; d < waterDepth; d++) {
                            pos.set(wx, targetY - d, wz);
                            level.setBlock(pos, heavyCream, 2);
                        }
                        pos.set(wx, targetY - waterDepth, wz);
                        level.setBlock(pos, frozenButter, 2);

                        placeBlendedWhippedSnow(level, pos, wx, topY, wz, whippedLayer, random);
                    } else {
                        // Clear above river surface
                        for (int y = targetY + 1; y <= topY + 2; y++) {
                            pos.set(wx, y, wz);
                            level.setBlock(pos, air, 2);
                        }
                        // Place Heavy Cream recessed into solid frozen butter bed
                        for (int d = 0; d < waterDepth; d++) {
                            pos.set(wx, targetY - d, wz);
                            level.setBlock(pos, heavyCream, 2);
                        }
                        // Solid bed + support down to existing ground so riverbed never floats over a
                        // cave/lip
                        for (int y = targetY - waterDepth; y >= targetY - waterDepth - 4; y--) {
                            pos.set(wx, y, wz);
                            BlockState belowState = level.getBlockState(pos);
                            if (y == targetY - waterDepth || belowState.isAir()
                                    || !belowState.getFluidState().isEmpty()) {
                                level.setBlock(pos, frozenButter, 2);
                            } else {
                                break;
                            }
                        }

                        // Containment check: plug any non-river air gap right on the bank edge so fluid
                        // never hangs
                        for (Direction dir : Direction.Plane.HORIZONTAL) {
                            int nx = wx + dir.getStepX();
                            int nz = wz + dir.getStepZ();
                            if (isInsideRiverChannel(nx, nz))
                                continue;
                            pos.set(nx, targetY, nz);
                            BlockState side = level.getBlockState(pos);
                            if (side.isAir()) {
                                for (int fy = targetY; fy >= targetY - 4; fy--) {
                                    pos.set(nx, fy, nz);
                                    if (level.getBlockState(pos).isAir()) {
                                        level.setBlock(pos, frozenButter, 2);
                                    } else {
                                        break;
                                    }
                                }
                            }
                        }

                        if (uLocal < 152.0 && ((int) Math.floor(uLocal)) % 30 == 0) {
                            level.scheduleTick(new BlockPos(wx, targetY, wz), ModFluids.HEAVY_CREAM, 1);
                        }

                        if (otterSpot == null && inColdCream && distFromCenter < halfWidth * 0.4) {
                            otterSpot = new BlockPos(wx, targetY, wz);
                        }
                    }
                    continue;
                }

                if (!inColdCream) {
                    continue;
                }

                if (insideRiverSpan && distFromCenter < halfWidth + 1.8 && topY <= riverWaterY(uLocal) + 5) {
                    pos.set(wx, topY, wz);
                    if (level.getBlockState(pos).getFluidState().isEmpty()) {
                        level.setBlock(pos, random.nextFloat() < 0.65F ? frozenButter : whippedBlock, 2);
                    }
                    continue;
                }

                placeBlendedWhippedSnow(level, pos, wx, topY, wz, whippedLayer, random);
            }
        }

        if (otterSpot != null && random.nextInt(9) == 0) {
            OilyOtterEntity otter = ModEntities.OILY_OTTER.create(level.getLevel());
            if (otter != null) {
                otter.moveTo(otterSpot.getX() + 0.5, otterSpot.getY() + 0.2, otterSpot.getZ() + 0.5,
                        random.nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(otter);
            }
        }

        return true;
    }

    /**
     * Feathers Whipped Cream snow smoothly across a 6-block organic border fade.
     */
    private static void placeBlendedWhippedSnow(WorldGenLevel level, BlockPos.MutableBlockPos pos,
            int wx, int topY, int wz, BlockState whippedLayer,
            RandomSource random) {
        pos.set(wx, topY, wz);
        BlockState ground = level.getBlockState(pos);
        BlockPos above = pos.above();
        if (ground.isAir()
                || !ground.getFluidState().isEmpty()
                || !ground.isSolidRender(level, pos)
                || ground.is(ModBlocks.ICE_CREAM_BLOCK)
                || ground.is(ModBlocks.BUTTERSCOTCH_BLOCK)
                || !level.getBlockState(above).isAir()) {
            return;
        }

        int coldScore = 0;
        int[][] samples = { { 3, 0 }, { -3, 0 }, { 0, 3 }, { 0, -3 }, { 6, 0 }, { -6, 0 }, { 0, 6 }, { 0, -6 } };
        for (int[] s : samples) {
            if (isColdCreamAt(level, wx + s[0], topY, wz + s[1])) {
                coldScore++;
            }
        }

        if (coldScore < 8) {
            double organicNoise = 0.5 + 0.5 * Math.sin(wx * 0.21 + wz * 0.17);
            float chance = (coldScore + (float) organicNoise) / 9.2F;
            if (random.nextFloat() > chance) {
                return;
            }
            level.setBlock(above, whippedLayer.setValue(SnowLayerBlock.LAYERS, 1), 2);
            return;
        }

        double drift = Math.sin(wx * 0.13) * Math.cos(wz * 0.13);
        int layers = drift > 0.45 ? 3 : (drift > -0.15 ? 2 : 1);
        level.setBlock(above, whippedLayer.setValue(SnowLayerBlock.LAYERS, Mth.clamp(layers, 1, 3)), 2);
    }
}