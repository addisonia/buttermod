package com.example.buttermod.worldgen;

import com.example.buttermod.ButterMod;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModTags;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SoggyButterSheetFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<Biome> BUTTER_SEA =
            ResourceKey.create(Registries.BIOME, ButterMod.id("butter_sea"));
    private static final ResourceKey<Biome> SHALLOW_BUTTER_SEA =
            ResourceKey.create(Registries.BIOME, ButterMod.id("shallow_butter_sea"));

    public SoggyButterSheetFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static double hash2(int x, int z, int seed) {
        int n = x * 374761393 + z * 668265263 + seed * 1442695041;
        n = (n ^ (n >>> 13)) * 1274126177;
        return ((n ^ (n >>> 16)) & 0xFFFF) / 65535.0;
    }

    private static double valueNoise(double x, double z, int seed) {
        int x0 = Mth.floor(x);
        int z0 = Mth.floor(z);
        double fx = x - x0;
        double fz = z - z0;
        double ux = fx * fx * (3.0 - 2.0 * fx);
        double uz = fz * fz * (3.0 - 2.0 * fz);

        double v00 = hash2(x0, z0, seed);
        double v10 = hash2(x0 + 1, z0, seed);
        double v01 = hash2(x0, z0 + 1, seed);
        double v11 = hash2(x0 + 1, z0 + 1, seed);

        double ix0 = Mth.lerp(ux, v00, v10);
        double ix1 = Mth.lerp(ux, v01, v11);
        return Mth.lerp(uz, ix0, ix1);
    }

    private static double fbm(double x, double z, int seed) {
        return 0.56 * valueNoise(x, z, seed)
                + 0.29 * valueNoise(x * 2.09 + 19.7, z * 2.09 - 11.3, seed + 17)
                + 0.15 * valueNoise(x * 4.21 - 27.1, z * 4.21 + 31.9, seed + 37);
    }

    private static boolean isMeltedButterFluid(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.MELTED_BUTTER)
                || level.getFluidState(pos).is(ModTags.Fluids.MELTED_BUTTER);
    }

    private static int findOceanSurfaceY(WorldGenLevel level, int x, int z, BlockPos.MutableBlockPos probe) {
        for (int y = 65; y >= 59; y--) {
            probe.set(x, y, z);
            if (isMeltedButterFluid(level, probe) && level.getBlockState(probe.above()).isAir()) {
                return y;
            }
        }
        return -1;
    }

    private static boolean isAllowedSea(WorldGenLevel level, BlockPos pos) {
        Holder<Biome> b = level.getBiome(pos);
        return b.is(BUTTER_SEA) || b.is(SHALLOW_BUTTER_SEA);
    }

    /** Macro sea-scale density (0 = completely clear sea; >0 = sparse to dense natural floes). */
    private static double regionalDensity(int wx, int wz) {
        // Broad ~360-block macro regions so many whole seas have zero patches while others vary in density
        double macro = fbm(wx * 0.0028, wz * 0.0028, 701);
        double sub = valueNoise(wx * 0.0095 + 5.2, wz * 0.0095 - 8.4, 719);
        double combined = macro * 0.78 + sub * 0.22;
        // Values below 0.52 produce completely open, clean Melted Butter seas (~55% of ocean regions)
        return Mth.clamp((combined - 0.52) / 0.28, 0.0, 1.0);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        int startX = (context.origin().getX() >> 4) << 4;
        int startZ = (context.origin().getZ() >> 4) << 4;

        // Fast skip chunks located inside clean, patch-free seas
        if (regionalDensity(startX + 8, startZ + 8) <= 0.0
                && regionalDensity(startX, startZ) <= 0.0
                && regionalDensity(startX + 15, startZ + 15) <= 0.0) {
            return false;
        }

        BlockState soggy = ModBlocks.SOGGY_BUTTER.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int placed = 0;

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int wx = startX + dx;
                int wz = startZ + dz;

                double density = regionalDensity(wx, wz);
                if (density <= 0.01) {
                    continue;
                }

                // Organic domain-warped fBM evaluated continuously in world space (zero chunk-grid seams!)
                double warpX = wx + (fbm(wx * 0.032, wz * 0.032, 733) - 0.5) * 18.0;
                double warpZ = wz + (fbm(wx * 0.032, wz * 0.032, 769) - 0.5) * 18.0;

                double floeField = fbm(warpX * 0.058, warpZ * 0.058, 797);
                double wispDetail = valueNoise(warpX * 0.16, warpZ * 0.16, 823);
                double field = floeField * 0.82 + wispDetail * 0.18;

                // Smoothly shifts from sparse scattered blobs (density ~ 0.15) to wider organic rafts (density ~ 0.85)
                double threshold = Mth.lerp(density, 0.74, 0.54);
                if (field <= threshold) {
                    continue;
                }

                int seaY = findOceanSurfaceY(level, wx, wz, pos);
                if (seaY < 0) {
                    continue;
                }
                pos.set(wx, seaY, wz);
                if (!isAllowedSea(level, pos)) {
                    continue;
                }

                level.setBlock(pos, soggy, 2);
                placed++;
            }
        }
        return placed > 0;
    }
}
