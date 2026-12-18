package com.example.buttermod.worldgen;

import net.minecraft.world.level.levelgen.Heightmap;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.entity.GoopyGeckoEntity;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModTags;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class MargarineMangroveFeature extends Feature<NoneFeatureConfiguration> {
    public MargarineMangroveFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        boolean isWorldGen = !(level instanceof ServerLevel);

        // Allow rooting on Moldy Butter, Butter Plantables, Dirt, OR wading in shallow Expired Butter
        BlockPos base = origin;
        if (isWorldGen) {
            int drop = 0;
            while (drop < 6 && (level.getBlockState(base.below()).isAir()
                    || !level.getFluidState(base.below()).isEmpty())) {
                base = base.below();
                drop++;
            }
        }

        BlockState below = level.getBlockState(base.below());
        if (!below.is(ModBlocks.MOLDY_BUTTER)
                && !below.is(ModTags.Blocks.BUTTER_PLANTABLE)
                && !below.is(BlockTags.DIRT)) {
            return false;
        }

        if (base.getY() > level.getMaxBuildHeight() - 16) {
            return false;
        }

        // Keep wild mangroves pleasantly spaced in Slop Swamp
        if (isWorldGen) {
            for (int dx = -4; dx <= 4; dx += 2) {
                for (int dz = -4; dz <= 4; dz += 2) {
                    if (level.getBlockState(base.offset(dx, 4, dz)).is(ModBlocks.MARGARINE_MANGROVE_LOG)) {
                        return false;
                    }
                }
            }
        }

        BlockState log = ModBlocks.MARGARINE_MANGROVE_LOG.defaultBlockState();
        BlockState roots = ModBlocks.MARGARINE_MANGROVE_ROOTS.defaultBlockState();
        BlockState leaves = ModBlocks.MARGARINE_MANGROVE_LEAVES.defaultBlockState();

        // 1. Elevated stilt-root archways anchoring trunk 3-4 blocks above the muck
        int rootHeight = 3 + random.nextInt(2);
        BlockPos trunkStart = base.above(rootHeight);
        int rootCount = 4 + random.nextInt(2);
        double baseAngle = random.nextDouble() * Math.PI * 2.0;

        for (int i = 0; i < rootCount; i++) {
            double angle = baseAngle + (i * Math.PI * 2.0 / rootCount) + (random.nextDouble() - 0.5) * 0.4;
            int spread = 2 + random.nextInt(2);
            int targetX = base.getX() + Mth.floor(Math.cos(angle) * spread);
            int targetZ = base.getZ() + Mth.floor(Math.sin(angle) * spread);

            // Arch outward from trunk base then plunge straight down into solid ground
            for (int step = 0; step <= spread; step++) {
                double t = step / (double) spread;
                int rx = Mth.floor(Mth.lerp(t, base.getX(), targetX));
                int rz = Mth.floor(Mth.lerp(t, base.getZ(), targetZ));
                int ry = trunkStart.getY() - Mth.floor(t * rootHeight);
                setReplaceable(level, new BlockPos(rx, ry, rz), roots);
            }
            for (int d = 0; d <= 5; d++) {
                BlockPos legPos = new BlockPos(targetX, base.getY() - d, targetZ);
                BlockState cur = level.getBlockState(legPos);
                if (d > 0 && !cur.isAir() && cur.getFluidState().isEmpty() && cur.isSolidRender(level, legPos)) {
                    break;
                }
                level.setBlock(legPos, roots, 2);
            }
        }

        // 2. Slightly crooked trunk rising from the prop-root hub
        int trunkHeight = 5 + random.nextInt(4);
        BlockPos cursor = trunkStart;
        int leanX = random.nextInt(3) - 1;
        int leanZ = random.nextInt(3) - 1;

        for (int y = 0; y < trunkHeight; y++) {
            if (y == trunkHeight / 2) {
                cursor = cursor.offset(leanX, 0, leanZ);
            }
            level.setBlock(cursor.above(y), log, 2);
        }
        BlockPos crownCenter = cursor.above(trunkHeight - 1);

        // 3. Spreading gnarled canopy branches + lush drooping Margarine Mangrove foliage
        placeCanopyCluster(level, random, crownCenter, 3, leaves);

        int branches = 2 + random.nextInt(2);
        for (int b = 0; b < branches; b++) {
            double a = baseAngle + b * (Math.PI * 2.0 / branches) + 0.6;
            int bx = Mth.floor(Math.cos(a) * 2.5);
            int bz = Mth.floor(Math.sin(a) * 2.5);
            BlockPos mid = crownCenter.offset(bx / 2, 0, bz / 2);
            BlockPos tip = crownCenter.offset(bx, 1, bz);
            level.setBlock(mid, log, 2);
            level.setBlock(tip, log, 2);
            placeCanopyCluster(level, random, tip, 2, leaves);
        }

        
        if (!(context.level() instanceof net.minecraft.server.level.ServerLevel) && context.random().nextFloat() < 0.55F) {
            int gx = context.origin().getX() + context.random().nextInt(5) - 2;
            int gz = context.origin().getZ() + context.random().nextInt(5) - 2;
            int gy = context.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, gx, gz);
            net.minecraft.core.BlockPos gpos = new net.minecraft.core.BlockPos(gx, gy, gz);
            if (gy > 62 && context.level().isEmptyBlock(gpos) && context.level().getFluidState(gpos.below()).isEmpty()) {
                GoopyGeckoEntity gecko = ModEntities.GOOPY_GECKO.create(context.level().getLevel());
                if (gecko != null) {
                    gecko.moveTo(gx + 0.5, gy, gz + 0.5, context.random().nextFloat() * 360.0F, 0.0F);
                    context.level().addFreshEntity(gecko);
                }
            }
        }
        return true;
    }

    private static void placeCanopyCluster(WorldGenLevel level, RandomSource random,
                                           BlockPos center, int radius, BlockState leaves) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = -1; dy <= 2; dy++) {
            int r = (dy == 2) ? Math.max(1, radius - 1) : radius;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz > r * r + 1) {
                        continue;
                    }
                    if (Math.abs(dx) == r && Math.abs(dz) == r && random.nextBoolean()) {
                        continue;
                    }
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    setReplaceable(level, pos, leaves);

                    // Hanging swamp leaf drapes on outer canopy rim
                    if (dy == -1 && (Math.abs(dx) >= r - 1 || Math.abs(dz) >= r - 1) && random.nextFloat() < 0.32F) {
                        int drape = 1 + random.nextInt(3);
                        for (int h = 1; h <= drape; h++) {
                            BlockPos hang = pos.below(h);
                            if (level.getBlockState(hang).isAir()) {
                                level.setBlock(hang, leaves, 2);
                            } else {
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    private static void setReplaceable(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState existing = level.getBlockState(pos);
        if (existing.isAir() || existing.canBeReplaced() || !existing.getFluidState().isEmpty()) {
            level.setBlock(pos, state, 2);
        }
    }
}