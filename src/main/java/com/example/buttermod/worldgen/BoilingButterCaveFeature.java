package com.example.buttermod.worldgen;

import com.example.buttermod.ButterMod;
import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class BoilingButterCaveFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<Biome> BUTTER_SEA = ResourceKey.create(Registries.BIOME,
            ButterMod.id("butter_sea"));
    private static final ResourceKey<Biome> SHALLOW_BUTTER_SEA = ResourceKey.create(Registries.BIOME,
            ButterMod.id("shallow_butter_sea"));
    private static final ResourceKey<Biome> DEEP_BUTTER_SEA = ResourceKey.create(Registries.BIOME,
            ButterMod.id("deep_butter_sea"));
    private static final ResourceKey<Biome> DARK_BUTTER_SEA = ResourceKey.create(Registries.BIOME,
            ButterMod.id("dark_butter_sea"));

    public BoilingButterCaveFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static boolean isOceanChunk(WorldGenLevel level, int cx, int cz) {
        Holder<Biome> surface = level.getBiome(new BlockPos(cx, 63, cz));
        return surface.is(BUTTER_SEA)
                || surface.is(SHALLOW_BUTTER_SEA)
                || surface.is(DEEP_BUTTER_SEA)
                || surface.is(DARK_BUTTER_SEA);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        int startX = (context.origin().getX() >> 4) << 4;
        int startZ = (context.origin().getZ() >> 4) << 4;
        int minY = level.getMinBuildHeight() + 1;
        boolean ocean = isOceanChunk(level, startX + 8, startZ + 8);

        BlockState boilingBase = ModBlocks.BOILING_BUTTER.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int replaced = 0;

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int wx = startX + dx;
                int wz = startZ + dz;
                for (int y = minY; y <= 54; y++) {
                    pos.set(wx, y, wz);
                    BlockState state = level.getBlockState(pos);
                    if (state.is(Blocks.LAVA)) {
                        int lvl = state.hasProperty(LiquidBlock.LEVEL) ? state.getValue(LiquidBlock.LEVEL) : 0;
                        level.setBlock(pos, boilingBase.setValue(LiquidBlock.LEVEL, lvl), 2);
                        replaced++;
                    } else if (!ocean && y <= -38 && state.is(ModBlocks.MELTED_BUTTER)) {
                        // Deep subterranean cave pools become glowing Boiling Butter
                        int lvl = state.hasProperty(LiquidBlock.LEVEL) ? state.getValue(LiquidBlock.LEVEL) : 0;
                        level.setBlock(pos, boilingBase.setValue(LiquidBlock.LEVEL, lvl), 2);
                        replaced++;
                    }
                }
            }
        }
        return replaced > 0;
    }
}