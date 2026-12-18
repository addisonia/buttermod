package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModTags;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SoftButterIslandFeature extends Feature<NoneFeatureConfiguration> {
    public SoftButterIslandFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        int cx = ((context.origin().getX() >> 4) << 4) + 5 + random.nextInt(6);
        int cz = ((context.origin().getZ() >> 4) << 4) + 5 + random.nextInt(6);
        int seaY = -1;
        for (int y = 65; y >= 59; y--) {
            BlockPos check = new BlockPos(cx, y, cz);
            if ((level.getBlockState(check).is(ModBlocks.MELTED_BUTTER) || level.getFluidState(check).is(ModTags.Fluids.MELTED_BUTTER)) && level.getBlockState(check.above()).isAir()) {
                seaY = y;
                break;
            }
        }
        if (seaY < 0) {
            return false;
        }

        BlockPos probe = new BlockPos(cx, seaY, cz);
        if (!level.getFluidState(probe).is(ModTags.Fluids.MELTED_BUTTER) || !level.getBlockState(probe.above()).isAir()) {
            return false;
        }

        double radius = 2.6 + random.nextDouble() * 3.0;
        int rMax = Mth.ceil(radius);
        double phase = random.nextDouble() * Math.PI * 2.0;

        BlockState soft = ModBlocks.SOFT_BUTTER.defaultBlockState();
        BlockState butter = ModBlocks.BUTTER_BLOCK.defaultBlockState();
        BlockState buttercup = ModBlocks.BUTTERCUP.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -rMax; dx <= rMax; dx++) {
            for (int dz = -rMax; dz <= rMax; dz++) {
                double angle = Math.atan2(dz, dx);
                double wobble = 1.0 + 0.22 * Math.sin(angle * 3.0 + phase);
                double norm = Math.sqrt(dx * dx + dz * dz) / (radius * wobble);
                if (norm > 1.0) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;

                // Soft butter pad floating right at water level, slightly mounded in the middle with shallow keel
                pos.set(wx, seaY, wz);
                if (!level.getFluidState(pos).isEmpty() || level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, soft, 2);
                }
                if (norm < 0.65) {
                    pos.set(wx, seaY + 1, wz);
                    if (level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, soft, 2);
                    }
                    pos.set(wx, seaY - 1, wz);
                    level.setBlock(pos, random.nextFloat() < 0.7F ? soft : butter, 2);

                    if (norm < 0.45 && random.nextFloat() < 0.14F) {
                        pos.set(wx, seaY + 2, wz);
                        if (level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, buttercup, 2);
                        }
                    }
                }
            }
        }
        return true;
    }
}