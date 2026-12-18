package com.example.buttermod.worldgen;

import com.example.buttermod.entity.OilyOtterEntity;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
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

    /**
     * Multi-octave domain-warped meandering river field (irregular, natural bends).
     */
    private static double riverField(int x, int z) {
        double warpX = x + 36.0 * Math.sin(z * 0.013 + 0.7) + 17.0 * Math.cos(x * 0.019 - z * 0.011);
        double warpZ = z + 36.0 * Math.cos(x * 0.011 + 1.9) + 17.0 * Math.sin(z * 0.021 + x * 0.009);
        return Math.sin(warpX * 0.018 + Math.cos(warpZ * 0.014) * 1.45)
                + 0.38 * Math.sin(warpZ * 0.027 - warpX * 0.012 + 2.3)
                + 0.16 * Math.cos((warpX + warpZ) * 0.039);
    }

    /**
     * Multi-elevation stepped river water height (Y = 66..74 in broad smooth
     * terraces).
     */
    private static int riverElevation(int x, int z) {
        double elevNoise = 0.5 + 0.5 * Math.sin(x * 0.0055 + 1.1) * Math.cos(z * 0.0055 - 0.6);
        int step = (int) Math.floor(elevNoise * 3.0); // 0, 1, 2
        return 66 + step * 3; // 66, 69, or 72
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int startX = (context.origin().getX() >> 4) << 4;
        int startZ = (context.origin().getZ() >> 4) << 4;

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
                if (topY < 63 || topY > level.getMaxBuildHeight() - 8) {
                    continue;
                }

                double dist = Math.abs(riverField(wx, wz));
                double widthNoise = 0.088 + 0.022 * Math.sin(wx * 0.05 + wz * 0.04);

                if (dist < widthNoise) {
                    int targetY = Math.min(topY, riverElevation(wx, wz));
                    int waterDepth = dist < widthNoise * 0.52 ? 2 : 1; // Natural shallow 1-2 block deep river!
                    int overburden = topY - targetY;

                    if (overburden >= 8) {
                        // Tall mountain ahead: carve a natural vaulted tunnel straight UNDER the
                        // mountain!
                        int vaultH = dist < widthNoise * 0.55 ? 4 : 3;
                        for (int y = targetY + 1; y <= targetY + vaultH; y++) {
                            pos.set(wx, y, wz);
                            level.setBlock(pos, air, 2);
                        }
                        // Solid icy-cream ceiling arch above tunnel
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
                        // Still blanket the mountain top above the tunnel with whipped cream snow
                        placeWhippedBlanket(level, pos, wx, topY, wz, whippedLayer);
                    } else {
                        // Open-air valley river: cleanly cut low hills and lay shallow Heavy Cream
                        for (int y = targetY + 1; y <= topY + 2; y++) {
                            pos.set(wx, y, wz);
                            level.setBlock(pos, air, 2);
                        }
                        for (int d = 0; d < waterDepth; d++) {
                            pos.set(wx, targetY - d, wz);
                            level.setBlock(pos, heavyCream, 2);
                        }
                        pos.set(wx, targetY - waterDepth, wz);
                        level.setBlock(pos, frozenButter, 2);

                        if (otterSpot == null && dist < widthNoise * 0.4) {
                            otterSpot = new BlockPos(wx, targetY, wz);
                        }
                    }
                    continue;
                }

                // Gentle tapered riverbank edges for open-air stretches
                if (dist < widthNoise + 0.035 && topY <= riverElevation(wx, wz) + 5) {
                    pos.set(wx, topY, wz);
                    if (level.getBlockState(pos).getFluidState().isEmpty()) {
                        level.setBlock(pos, random.nextFloat() < 0.65F ? frozenButter : whippedBlock, 2);
                    }
                    continue;
                }

                placeWhippedBlanket(level, pos, wx, topY, wz, whippedLayer);
            }
        }

        // Seed wild Oily Otters directly into newly carved open-air Heavy Cream river
        // stretches
        if (otterSpot != null && random.nextInt(3) == 0) {
            OilyOtterEntity otter = ModEntities.OILY_OTTER.create(level.getLevel());
            if (otter != null) {
                otter.moveTo(otterSpot.getX() + 0.5, otterSpot.getY() + 0.2, otterSpot.getZ() + 0.5,
                        random.nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(otter);
            }
        }

        return true;
    }

    private static void placeWhippedBlanket(WorldGenLevel level, BlockPos.MutableBlockPos pos,
            int wx, int topY, int wz, BlockState whippedLayer) {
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