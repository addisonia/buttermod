package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ButterscotchArchFeature extends Feature<NoneFeatureConfiguration> {
    public ButterscotchArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        int cx = ((context.origin().getX() >> 4) << 4) + 8;
        int cz = ((context.origin().getZ() >> 4) << 4) + 8;
        BlockPos centerGround = findGround(level, new BlockPos(cx, context.origin().getY() + 6, cz));
        if (centerGround == null || centerGround.getY() < 66 || centerGround.getY() > level.getMaxBuildHeight() - 28) {
            return false;
        }

        double angle = random.nextDouble() * Math.PI;
        double dirX = Math.cos(angle);
        double dirZ = Math.sin(angle);
        double halfSpan = 8.5 + random.nextDouble() * 3.0; // Total span 17-23 blocks wide!
        double archHeight = 13.0 + random.nextDouble() * 6.0;

        BlockState butterscotch = ModBlocks.BUTTERSCOTCH_BLOCK.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int steps = 44;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / (double) steps; // 0..1
            double theta = t * Math.PI;
            double along = -Math.cos(theta) * halfSpan;
            double up = Math.sin(theta) * archHeight;

            // Thick sturdy feet tapering slightly toward the soaring crown
            double thickness = 2.6 - 0.85 * Math.sin(theta);
            int r = Mth.ceil(thickness);

            double px = cx + dirX * along;
            double py = centerGround.getY() + up - 2.0;
            double pz = cz + dirZ * along;

            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= thickness * thickness) {
                            int wx = Mth.floor(px) + dx;
                            int wy = Mth.floor(py) + dy;
                            int wz = Mth.floor(pz) + dz;
                            if (Math.abs(wx - cx) > 13 || Math.abs(wz - cz) > 13) {
                                continue;
                            }
                            if (wy <= level.getMinBuildHeight() + 2 || wy >= level.getMaxBuildHeight() - 1) {
                                continue;
                            }
                            pos.set(wx, wy, wz);
                            level.setBlock(pos, butterscotch, 2);
                        }
                    }
                }
            }

            // Anchor both arch pillars deeply down to solid terrain so feet never float
            if (i <= 4 || i >= steps - 4) {
                int footX = Mth.floor(px);
                int footZ = Mth.floor(pz);
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        if (dx * dx + dz * dz > 5) {
                            continue;
                        }
                        for (int drop = 0; drop <= 14; drop++) {
                            int wy = Mth.floor(py) - drop;
                            if (wy <= level.getMinBuildHeight() + 2) {
                                break;
                            }
                            pos.set(footX + dx, wy, footZ + dz);
                            if (drop > 2 && level.getBlockState(pos).isSolidRender(level, pos)
                                    && !level.getBlockState(pos).is(ModBlocks.BUTTERSCOTCH_BLOCK)) {
                                break;
                            }
                            level.setBlock(pos, butterscotch, 2);
                        }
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
            BlockState s = level.getBlockState(below);
            if (!s.isAir() && s.getFluidState().isEmpty() && s.isSolidRender(level, below)) {
                return below.immutable();
            }
            cursor.move(0, -1, 0);
        }
        return null;
    }
}