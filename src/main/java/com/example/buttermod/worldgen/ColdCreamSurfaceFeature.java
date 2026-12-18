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

    // Butter Dimension sea_level = 64 -> top ocean fluid block is Y = 63
    private static final int SEA_Y = 63;
    private static final double CORRIDOR_WIDTH = 195.0;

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

    private static double riverHalfWidth(double u) {
        return 3.3 + 0.9 * Math.sin(u * 0.045);
    }

    private static boolean isInsideBaseChannel(int x, int z) {
        double u = toU(x, z);
        double v = toV(x, z);
        return riverOffsetFromCenter(u, v) < riverHalfWidth(u);
    }

    private static boolean isColdCreamAt(WorldGenLevel level, int x, int y, int z) {
        return level.getBiome(new BlockPos(x, y, z)).is(COLD_CREAM);
    }

    private static boolean isSeaBiomeAt(WorldGenLevel level, int x, int y, int z) {
        Holder<Biome> b = level.getBiome(new BlockPos(x, y, z));
        return b.is(BUTTER_SEA) || b.is(SHALLOW_BUTTER_SEA);
    }

    /**
     * Returns approximate distance (0..12) to nearest sea fluid at Y=63, or 16 if
     * inland.
     */
    private static int distToSeaFluid(WorldGenLevel level, int wx, int wz) {
        if (!level.getFluidState(new BlockPos(wx, SEA_Y, wz)).isEmpty() && isSeaBiomeAt(level, wx, SEA_Y, wz)) {
            return 0;
        }
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 }, { 1, 1 }, { -1, 1 }, { 1, -1 }, { -1, -1 } };
        for (int r = 2; r <= 12; r += 2) {
            for (int[] d : dirs) {
                int nx = wx + d[0] * r;
                int nz = wz + d[1] * r;
                if (isSeaBiomeAt(level, nx, SEA_Y, nz)
                        && !level.getFluidState(new BlockPos(nx, SEA_Y, nz)).isEmpty()) {
                    return r;
                }
            }
        }
        return 16;
    }

    /**
     * Returns approximate distance (0..12) to nearest Cold Cream biome block, or 16
     * if far.
     */
    private static int distToColdCream(WorldGenLevel level, int wx, int wz) {
        if (isColdCreamAt(level, wx, SEA_Y, wz)) {
            return 0;
        }
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 }, { 1, 1 }, { -1, 1 }, { 1, -1 }, { -1, -1 } };
        for (int r = 2; r <= 12; r += 2) {
            for (int[] d : dirs) {
                if (isColdCreamAt(level, wx + d[0] * r, SEA_Y, wz + d[1] * r)) {
                    return r;
                }
            }
        }
        return 16;
    }

    private static boolean chunkNearColdCream(WorldGenLevel level, int startX, int startZ) {
        int[] offsets = { -12, 0, 8, 16, 28 };
        for (int ox : offsets) {
            for (int oz : offsets) {
                if (isColdCreamAt(level, startX + ox, 72, startZ + oz)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static double hashNoise(int x, int z) {
        int n = x * 374761393 + z * 668265263;
        n = (n ^ (n >> 13)) * 1274126177;
        return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int startX = (context.origin().getX() >> 4) << 4;
        int startZ = (context.origin().getZ() >> 4) << 4;

        if (!chunkNearColdCream(level, startX, startZ)) {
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
                if (topY < 56 || topY > level.getMaxBuildHeight() - 8) {
                    continue;
                }

                boolean inColdCream = isColdCreamAt(level, wx, topY, wz);
                boolean inSeaFluid = !level.getFluidState(new BlockPos(wx, SEA_Y, wz)).isEmpty();
                int coldDist = inColdCream ? 0 : distToColdCream(level, wx, wz);

                if (!inColdCream && coldDist > 12) {
                    continue;
                }

                double u = toU(wx, wz);
                double v = toV(wx, wz);
                double distFromCenter = riverOffsetFromCenter(u, v);
                double baseHalfW = riverHalfWidth(u);

                // 1) Coastal sea estuary plume: smoothly dither Heavy Cream into Melted Butter
                // sea at Y=63
                if (!inColdCream && inSeaFluid) {
                    double plumeWidth = baseHalfW + 3.5 + coldDist * 0.65;
                    if (distFromCenter < plumeWidth) {
                        double radial = 1.0 - (distFromCenter / plumeWidth);
                        double coastFade = 1.0 - (coldDist / 13.5);
                        double blendChance = Mth.clamp(radial * coastFade * 1.45, 0.0, 1.0);
                        double organic = 0.55 * hashNoise(wx, wz)
                                + 0.45 * (0.5 + 0.5 * Math.sin(wx * 0.27 + wz * 0.21));
                        if (organic < blendChance) {
                            pos.set(wx, SEA_Y, wz);
                            level.setBlock(pos, heavyCream, 2);
                            if (blendChance > 0.55) {
                                pos.set(wx, SEA_Y - 1, wz);
                                if (!level.getFluidState(pos).isEmpty()) {
                                    level.setBlock(pos, heavyCream, 2);
                                }
                            }
                        }
                    }
                    continue;
                }

                // 2) Cut cleanly through thin coastal berms (within 8 blocks of Cold Cream &
                // sea) so rivers always connect!
                int seaDist = inSeaFluid ? 0 : distToSeaFluid(level, wx, wz);
                double effectiveHalfW = baseHalfW + (seaDist <= 8 ? (8 - seaDist) * 0.32 : 0.0);
                boolean bridgeCoastLip = !inColdCream && coldDist <= 8 && seaDist <= 8 && topY <= SEA_Y + 5;

                if ((inColdCream || bridgeCoastLip) && distFromCenter < effectiveHalfW) {
                    // Gently grade elevation down to exact SEA_Y = 63 near the sea; inland stays
                    // 63..66
                    int plannedY;
                    if (seaDist <= 10 || bridgeCoastLip || inSeaFluid) {
                        plannedY = SEA_Y;
                    } else {
                        double elevWave = 0.5 + 0.5 * Math.sin(u * 0.0085 + 0.9);
                        plannedY = SEA_Y + (elevWave > 0.72 ? 2 : (elevWave > 0.42 ? 1 : 0));
                    }

                    // Keep water strictly at or below surrounding dry banks (never floating above
                    // dry land)
                    int bankCeiling = topY;
                    if (seaDist > 8 && !inSeaFluid) {
                        for (int sx = -2; sx <= 2; sx += 2) {
                            for (int sz = -2; sz <= 2; sz += 2) {
                                if (sx == 0 && sz == 0)
                                    continue;
                                int nx = wx + sx;
                                int nz = wz + sz;
                                if (isInsideBaseChannel(nx, nz))
                                    continue;
                                int nTop = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, nx, nz) - 1;
                                boolean nFluid = !level.getFluidState(new BlockPos(nx, Math.max(SEA_Y, nTop), nz))
                                        .isEmpty();
                                if (!nFluid) {
                                    bankCeiling = Math.min(bankCeiling, nTop);
                                }
                            }
                        }
                    }

                    int targetY = (seaDist <= 8 || inSeaFluid || bridgeCoastLip)
                            ? SEA_Y
                            : Math.max(SEA_Y, Math.min(plannedY, Math.min(topY, bankCeiling)));

                    if (seaDist > 8 && !inSeaFluid && topY < targetY) {
                        if (inColdCream) {
                            placeBlendedWhippedSnow(level, pos, wx, topY, wz, whippedLayer, random);
                        }
                        continue;
                    }

                    int waterDepth = distFromCenter < effectiveHalfW * 0.55 ? 2 : 1;
                    int overburden = topY - targetY;

                    if (overburden >= 8 && inColdCream && seaDist > 6) {
                        // Natural vaulted tunnel under tall Cold Cream mountains
                        int vaultH = distFromCenter < effectiveHalfW * 0.55 ? 4 : 3;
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
                        // Open-air valley river / coastal mouth flush with Melted Butter sea at Y = 63
                        for (int y = targetY + 1; y <= topY + 2; y++) {
                            pos.set(wx, y, wz);
                            level.setBlock(pos, air, 2);
                        }
                        for (int d = 0; d < waterDepth; d++) {
                            pos.set(wx, targetY - d, wz);
                            level.setBlock(pos, heavyCream, 2);
                        }
                        // Solid riverbed underneath (only overwrite air; never wall off deeper sea
                        // fluid)
                        pos.set(wx, targetY - waterDepth, wz);
                        if (seaDist > 4 && level.getFluidState(pos).isEmpty()) {
                            level.setBlock(pos, frozenButter, 2);
                        } else if (level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, frozenButter, 2);
                        }

                        // Plug dry cliff air drops on inland stretches only (never build dams against
                        // sea fluid!)
                        if (seaDist > 6) {
                            for (Direction dir : Direction.Plane.HORIZONTAL) {
                                int nx = wx + dir.getStepX();
                                int nz = wz + dir.getStepZ();
                                if (isInsideBaseChannel(nx, nz))
                                    continue;
                                pos.set(nx, targetY, nz);
                                BlockState side = level.getBlockState(pos);
                                if (side.isAir() && level.getFluidState(pos).isEmpty()) {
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
                        }

                        if (targetY > SEA_Y && ((int) Math.floor(u)) % 24 == 0) {
                            level.scheduleTick(new BlockPos(wx, targetY, wz), ModFluids.HEAVY_CREAM, 1);
                        }

                        if (otterSpot == null && inColdCream && distFromCenter < effectiveHalfW * 0.4) {
                            otterSpot = new BlockPos(wx, targetY, wz);
                        }
                    }
                    continue;
                }

                if (!inColdCream) {
                    continue;
                }

                // Smooth frozen/whipped bank border inland (never builds walls next to sea
                // fluid)
                if (seaDist > 4 && distFromCenter < effectiveHalfW + 1.5 && topY <= SEA_Y + 5) {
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