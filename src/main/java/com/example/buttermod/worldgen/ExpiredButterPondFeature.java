package com.example.buttermod.worldgen;

import com.example.buttermod.block.ButtergrassBlock;
import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ExpiredButterPondFeature extends Feature<NoneFeatureConfiguration> {
    public ExpiredButterPondFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        int cx = ((context.origin().getX() >> 4) << 4) + 5 + random.nextInt(6);
        int cz = ((context.origin().getZ() >> 4) << 4) + 5 + random.nextInt(6);
        BlockPos center = findGround(level, new BlockPos(cx, context.origin().getY() + 4, cz));
        if (center == null || center.getY() < 63 || center.getY() > 86) {
            return false;
        }

        double radius = 3.0 + random.nextDouble() * 2.5;
        int bound = Mth.ceil(radius) + 2;
        double phase = random.nextDouble() * Math.PI * 2.0;

        // Verify terrain rim isn't hanging off a cliff
        for (int dx = -bound + 1; dx <= bound - 1; dx += bound - 1) {
            for (int dz = -bound + 1; dz <= bound - 1; dz += bound - 1) {
                if (level.getBlockState(new BlockPos(center.getX() + dx, center.getY() - 2, center.getZ() + dz)).isAir()) {
                    return false;
                }
            }
        }

        BlockState expired = ModBlocks.EXPIRED_BUTTER.defaultBlockState();
        BlockState moldy = ModBlocks.MOLDY_BUTTER.defaultBlockState();
        BlockState soil = ModBlocks.MARGARINE_SOIL.defaultBlockState();
        BlockState shrub = ModBlocks.SLIMY_SHRUB.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -bound; dx <= bound; dx++) {
            for (int dz = -bound; dz <= bound; dz++) {
                double angle = Math.atan2(dz, dx);
                double warp = 1.0 + 0.24 * Math.sin(angle * 3.0 + phase) + 0.12 * Math.cos(angle * 2.0 - phase);
                double norm = Math.sqrt(dx * dx + dz * dz) / (radius * warp);
                int wx = center.getX() + dx;
                int wz = center.getZ() + dz;

                if (norm <= 1.0) {
                    int depth = norm < 0.52 ? 2 : 1;
                    for (int dy = 1; dy <= 4; dy++) {
                        pos.set(wx, center.getY() + dy, wz);
                        level.setBlock(pos, air, 2);
                    }
                    for (int d = 0; d < depth; d++) {
                        pos.set(wx, center.getY() - d, wz);
                        level.setBlock(pos, expired, 2);
                    }
                    pos.set(wx, center.getY() - depth, wz);
                    level.setBlock(pos, random.nextFloat() < 0.7F ? moldy : soil, 2);
                } else if (norm <= 1.38) {
                    pos.set(wx, center.getY(), wz);
                    level.setBlock(pos, random.nextFloat() < 0.65F ? moldy : soil, 2);
                    BlockPos above = pos.above();
                    if (level.getBlockState(above).isAir()) {
                        float roll = random.nextFloat();
                        if (roll < 0.14F) {
                            level.setBlock(above, shrub, 2);
                        } else if (roll < 0.24F) {
                            placeTallButtergrass(level, above, 3 + random.nextInt(3));
                        }
                    }
                }
            }
        }
        return true;
    }

    private static void placeTallButtergrass(WorldGenLevel level, BlockPos base, int height) {
        for (int i = 0; i < height; i++) {
            if (!level.getBlockState(base.above(i)).isAir()) {
                return;
            }
        }
        for (int i = 0; i < height; i++) {
            ButtergrassBlock.Part part = (i == 0)
                    ? ButtergrassBlock.Part.BOTTOM
                    : (i == height - 1 ? ButtergrassBlock.Part.TOP : ButtergrassBlock.Part.MIDDLE);
            level.setBlock(base.above(i),
                    ModBlocks.BUTTERGRASS.defaultBlockState().setValue(ButtergrassBlock.PART, part), 2);
        }
    }

    private BlockPos findGround(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < 16; i++) {
            BlockPos below = cursor.below();
            if (below.getY() <= level.getMinBuildHeight() + 4 || !level.getFluidState(cursor).isEmpty()) {
                return null;
            }
            BlockState s = level.getBlockState(below);
            if (!s.isAir() && s.getFluidState().isEmpty() && s.isSolidRender(level, below)) {
                return below.immutable();
            }
            cursor.move(0, -1, 0);
        }
        return null;
    }
}