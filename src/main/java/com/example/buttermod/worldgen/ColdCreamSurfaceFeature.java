package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ColdCreamSurfaceFeature extends Feature<NoneFeatureConfiguration> {
    public ColdCreamSurfaceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int startX = (context.origin().getX() >> 4) << 4;
        int startZ = (context.origin().getZ() >> 4) << 4;

        BlockState heavyCream = ModBlocks.HEAVY_CREAM.defaultBlockState();
        BlockState frozenButter = ModBlocks.FROZEN_BUTTER.defaultBlockState();
        BlockState whippedBlock = ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();
        BlockState whippedLayer = ModBlocks.WHIPPED_CREAM_LAYER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int wx = startX + dx;
                int wz = startZ + dz;
                int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz) - 1;
                if (topY < 64 || topY > level.getMaxBuildHeight() - 8) {
                    continue;
                }

                // Deterministic continuous river channel function across the entire Cold Cream biome
                double wave = Math.sin(wx * 0.022 + Math.cos(wz * 0.017) * 2.1)
                        + 0.45 * Math.cos(wz * 0.029 - wx * 0.014);
                double channelDist = Math.abs(wave);

                // Carve winding Heavy Cream river (~5-7 blocks wide) at valley/plains heights
                if (channelDist < 0.095 && topY <= 86) {
                    int riverLevel = Math.min(topY, 66);
                    int depth = channelDist < 0.05 ? 3 : 2;

                    for (int y = riverLevel + 1; y <= topY + 2; y++) {
                        pos.set(wx, y, wz);
                        level.setBlock(pos, air, 2);
                    }
                    for (int d = 0; d < depth; d++) {
                        pos.set(wx, riverLevel - d, wz);
                        level.setBlock(pos, heavyCream, 2);
                    }
                    pos.set(wx, riverLevel - depth, wz);
                    level.setBlock(pos, frozenButter, 2);
                    continue;
                }

                // Natural frozen-butter riverbank lip
                if (channelDist < 0.14 && topY <= 86) {
                    pos.set(wx, topY, wz);
                    if (level.getBlockState(pos).getFluidState().isEmpty()) {
                        level.setBlock(pos, random.nextFloat() < 0.65F ? frozenButter : whippedBlock, 2);
                    }
                    continue;
                }

                // Blanket solid surface with snow-like Whipped Cream layers (1-3 layers deep)
                pos.set(wx, topY, wz);
                BlockState ground = level.getBlockState(pos);
                BlockPos above = pos.above();
                if (!ground.isAir()
                        && ground.getFluidState().isEmpty()
                        && ground.isSolidRender(level, pos)
                        && !ground.is(ModBlocks.ICE_CREAM_BLOCK)
                        && !ground.is(ModBlocks.BUTTERSCOTCH_BLOCK)
                        && level.getBlockState(above).isAir()) {
                    double drift = Math.sin(wx * 0.13) * Math.cos(wz * 0.13);
                    int layers = drift > 0.45 ? 3 : (drift > -0.15 ? 2 : 1);
                    level.setBlock(above, whippedLayer.setValue(SnowLayerBlock.LAYERS, Mth.clamp(layers, 1, 3)), 2);
                }
            }
        }
        return true;
    }
}