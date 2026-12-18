package com.example.buttermod.worldgen;

import com.example.buttermod.ButterMod;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModTags;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SoftButterIslandFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<Biome> SHALLOW_BUTTER_SEA =
            ResourceKey.create(Registries.BIOME, ButterMod.id("shallow_butter_sea"));

    public SoftButterIslandFeature(Codec<NoneFeatureConfiguration> codec) {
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

        return Mth.lerp(uz, Mth.lerp(ux, v00, v10), Mth.lerp(ux, v01, v11));
    }

    private static double fbm(double x, double z, int seed) {
        return 0.56 * valueNoise(x, z, seed)
                + 0.29 * valueNoise(x * 2.11 + 13.4, z * 2.11 - 21.8, seed + 19)
                + 0.15 * valueNoise(x * 4.17 - 17.2, z * 4.17 + 9.6, seed + 41);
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

    private static double shoalDensity(int wx, int wz) {
        double macro = fbm(wx * 0.0031 + 14.7, wz * 0.0031 - 9.3, 911);
        // Leave ~60% of Shallow Butter Sea stretches completely clear of soft-butter shoals
        return Mth.clamp((macro - 0.53) / 0.25, 0.0, 1.0);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int startX = (context.origin().getX() >> 4) << 4;
        int startZ = (context.origin().getZ() >> 4) << 4;

        if (shoalDensity(startX + 8, startZ + 8) <= 0.0
                && shoalDensity(startX, startZ) <= 0.0
                && shoalDensity(startX + 15, startZ + 15) <= 0.0) {
            return false;
        }

        BlockState soft = ModBlocks.SOFT_BUTTER.defaultBlockState();
        BlockState butter = ModBlocks.BUTTER_BLOCK.defaultBlockState();
        BlockState buttercup = ModBlocks.BUTTERCUP.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int placed = 0;

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int wx = startX + dx;
                int wz = startZ + dz;

                double density = shoalDensity(wx, wz);
                if (density <= 0.01) {
                    continue;
                }

                // Organic asymmetric soft-butter shoals & drifting islets (zero chunk grid!)
                double warpX = wx + (fbm(wx * 0.028, wz * 0.028, 941) - 0.5) * 20.0;
                double warpZ = wz + (fbm(wx * 0.028, wz * 0.028, 977) - 0.5) * 20.0;
                double field = fbm(warpX * 0.044, warpZ * 0.044, 1009);

                double threshold = Mth.lerp(density, 0.74, 0.61);
                if (field <= threshold) {
                    continue;
                }

                int seaY = findOceanSurfaceY(level, wx, wz, pos);
                if (seaY < 0) {
                    continue;
                }
                pos.set(wx, seaY, wz);
                if (!level.getBiome(pos).is(SHALLOW_BUTTER_SEA)) {
                    continue;
                }

                level.setBlock(pos, soft, 2);
                placed++;

                double heightStrength = field - threshold;
                if (heightStrength > 0.065) {
                    pos.set(wx, seaY + 1, wz);
                    if (level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, soft, 2);
                    }
                    pos.set(wx, seaY - 1, wz);
                    level.setBlock(pos, random.nextFloat() < 0.72F ? soft : butter, 2);

                    if (heightStrength > 0.105 && random.nextFloat() < 0.08F) {
                        pos.set(wx, seaY + 2, wz);
                        if (level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, buttercup, 2);
                        }
                    }
                }
            }
        }
        return placed > 0;
    }
}
