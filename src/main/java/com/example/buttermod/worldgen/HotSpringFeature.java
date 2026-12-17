package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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

        // Keep centered in chunk so a radius-5 spring stays strictly within WorldGenRegion bounds
        int cx = ((context.origin().getX() >> 4) << 4) + 5 + random.nextInt(6);
        int cz = ((context.origin().getZ() >> 4) << 4) + 5 + random.nextInt(6);
        BlockPos ground = findGround(level, new BlockPos(cx, context.origin().getY() + 4, cz));
        if (ground == null || ground.getY() < 66 || ground.getY() > level.getMaxBuildHeight() - 16) {
            return false;
        }

        int rx = 3 + random.nextInt(3); // 3-5
        int rz = 3 + random.nextInt(3);

        // Confirm solid terrain around the perimeter so springs never spill into midair
        for (int dx = -rx - 1; dx <= rx + 1; dx += rx + 1) {
            for (int dz = -rz - 1; dz <= rz + 1; dz += rz + 1) {
                BlockPos check = new BlockPos(ground.getX() + dx, ground.getY() - 2, ground.getZ() + dz);
                if (level.getBlockState(check).isAir()) {
                    return false;
                }
            }
        }

        BlockState hotCream = ModBlocks.HOT_CREAM.defaultBlockState();
        BlockState rim = ModBlocks.CREAMY_STONE.defaultBlockState();
        BlockState foam = ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();
        BlockState floor = ModBlocks.CONDENSED_BUTTER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -rx - 1; dx <= rx + 1; dx++) {
            for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                double norm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                int wx = ground.getX() + dx;
                int wz = ground.getZ() + dz;

                if (norm <= 1.0) {
                    int depth = norm < 0.45 ? 3 : 2;
                    for (int dy = 1; dy <= 4; dy++) {
                        pos.set(wx, ground.getY() + dy, wz);
                        level.setBlock(pos, air, 2);
                    }
                    for (int d = 0; d < depth; d++) {
                        pos.set(wx, ground.getY() - d, wz);
                        level.setBlock(pos, hotCream, 2);
                    }
                    pos.set(wx, ground.getY() - depth, wz);
                    level.setBlock(pos, floor, 2);
                } else if (norm <= 1.55) {
                    // Raised terraced mineral-cream rim around the hot spring
                    pos.set(wx, ground.getY(), wz);
                    level.setBlock(pos, random.nextFloat() < 0.35F ? foam : rim, 2);
                    if (random.nextFloat() < 0.35F) {
                        pos.set(wx, ground.getY() + 1, wz);
                        if (level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, random.nextFloat() < 0.5F ? rim : foam, 2);
                        }
                    }
                    // Anchor rim down if ground slopes away
                    for (int drop = 1; drop <= 5; drop++) {
                        pos.set(wx, ground.getY() - drop, wz);
                        BlockState below = level.getBlockState(pos);
                        if (!below.isAir() && below.isSolidRender(level, pos)) {
                            break;
                        }
                        level.setBlock(pos, rim, 2);
                    }
                }
            }
        }

        return true;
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