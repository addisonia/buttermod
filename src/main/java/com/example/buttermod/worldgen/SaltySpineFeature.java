package com.example.buttermod.worldgen;

import net.minecraft.world.level.levelgen.Heightmap;
import com.example.buttermod.entity.SlipperyScorpionEntity;
import com.example.buttermod.entity.SaltySnakeEntity;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SaltySpineFeature extends Feature<NoneFeatureConfiguration> {
    public SaltySpineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        BlockPos base = findSolidSurface(level, origin, 20);
        if (base == null || base.getY() < 67 || base.getY() > level.getMaxBuildHeight() - 32) {
            return false;
        }

        int height = 11 + random.nextInt(15);
        double baseRadius = 1.9 + random.nextDouble() * 1.4;
        int checkR = Mth.ceil(baseRadius);

        for (int dx = -checkR; dx <= checkR; dx += checkR) {
            for (int dz = -checkR; dz <= checkR; dz += checkR) {
                BlockPos sample = findSolidSurface(level,
                        new BlockPos(base.getX() + dx, base.getY() + 4, base.getZ() + dz), 12);
                if (sample == null || Math.abs(sample.getY() - base.getY()) > 7) {
                    return false;
                }
            }
        }

        double angle = random.nextDouble() * Math.PI * 2.0;
        double tilt = 0.14 + random.nextDouble() * 0.22;
        double leanX = Math.cos(angle) * tilt;
        double leanZ = Math.sin(angle) * tilt;

        placeSpine(level, random, base, height, baseRadius, leanX, leanZ);

        // Cluster 1-2 smaller jagged salt-butter shards around the main spine
        int shards = 1 + random.nextInt(2);
        for (int i = 0; i < shards; i++) {
            double a = angle + (i == 0 ? 2.1 : -2.1) + (random.nextDouble() - 0.5) * 0.7;
            BlockPos shardOrigin = base.offset(
                    Mth.floor(Math.cos(a) * (baseRadius + 1.0)),
                    3,
                    Mth.floor(Math.sin(a) * (baseRadius + 1.0)));
            BlockPos shardBase = findSolidSurface(level, shardOrigin, 10);
            if (shardBase != null && Math.abs(shardBase.getY() - base.getY()) <= 6) {
                placeSpine(level, random, shardBase,
                        Math.max(6, height / 2 + random.nextInt(4)),
                        1.1 + random.nextDouble() * 0.7,
                        Math.cos(a) * 0.2, Math.sin(a) * 0.2);
            }
        }

        if (level.getDifficulty() != Difficulty.PEACEFUL && random.nextFloat() < 0.35F) {
            BlockPos snakePos = findSolidSurface(level, base.offset(random.nextInt(5) - 2, 4, random.nextInt(5) - 2),
                    10);
            if (snakePos != null && level.getBlockState(snakePos.above()).isAir()) {
                SaltySnakeEntity snake = ModEntities.SALTY_SNAKE.create(level.getLevel());
                if (snake != null) {
                    snake.moveTo(snakePos.getX() + 0.5, snakePos.getY() + 1.0, snakePos.getZ() + 0.5,
                            random.nextFloat() * 360.0F, 0.0F);
                    level.addFreshEntity(snake);
                }
            }
        }

        
        if (context.level().getDifficulty() != Difficulty.PEACEFUL && context.random().nextFloat() < 0.45F) {
            int mx = context.origin().getX() + (context.random().nextBoolean() ? 3 : -3);
            int mz = context.origin().getZ() + (context.random().nextBoolean() ? 3 : -3);
            int my = context.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mx, mz);
            net.minecraft.core.BlockPos mpos = new net.minecraft.core.BlockPos(mx, my, mz);
            if (my > 62 && context.level().isEmptyBlock(mpos) && context.level().getFluidState(mpos.below()).isEmpty()) {
                if (context.random().nextBoolean()) {
                    SlipperyScorpionEntity scorp = ModEntities.SLIPPERY_SCORPION.create(context.level().getLevel());
                    if (scorp != null) {
                        scorp.moveTo(mx + 0.5, my, mz + 0.5, context.random().nextFloat() * 360.0F, 0.0F);
                        context.level().addFreshEntity(scorp);
                    }
                } else {
                    SaltySnakeEntity snake = ModEntities.SALTY_SNAKE.create(context.level().getLevel());
                    if (snake != null) {
                        snake.moveTo(mx + 0.5, my, mz + 0.5, context.random().nextFloat() * 360.0F, 0.0F);
                        context.level().addFreshEntity(snake);
                    }
                }
            }
        }
        return true;
    }

    private void placeSpine(WorldGenLevel level, RandomSource random, BlockPos base,
            int height, double baseRadius, double leanX, double leanZ) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = -5; y <= height; y++) {
            double progress = Math.max(0.0, (double) y / (double) height);
            double radius = y < 0
                    ? baseRadius * (1.0 + (-y) * 0.08)
                    : Math.max(0.45, baseRadius * Math.pow(1.0 - progress, 1.25));
            double cx = base.getX() + Math.max(0, y) * leanX;
            double cz = base.getZ() + Math.max(0, y) * leanZ;
            int rCeil = Mth.ceil(radius);

            for (int dx = -rCeil; dx <= rCeil; dx++) {
                for (int dz = -rCeil; dz <= rCeil; dz++) {
                    int wx = Mth.floor(cx) + dx;
                    int wz = Mth.floor(cz) + dz;
                    // Diamond/crystalline Manhattan cross-section for sharp salt-crystal look
                    double manhattan = Math.abs(wx - cx) + Math.abs(wz - cz);
                    if (manhattan <= radius * 1.25) {
                        int wy = base.getY() + y;
                        if (wy <= level.getMinBuildHeight() + 2 || wy >= level.getMaxBuildHeight() - 1) {
                            continue;
                        }
                        pos.set(wx, wy, wz);
                        BlockState existing = level.getBlockState(pos);
                        if (existing.isAir() || existing.canBeReplaced() || y <= 0) {
                            level.setBlock(pos, pickSaltedBlock(progress, random), 2);
                        }
                    }
                }
            }
        }
    }

    private BlockState pickSaltedBlock(double progress, RandomSource random) {
        if (progress < 0.28 || (progress < 0.45 && random.nextFloat() < 0.4F)) {
            return ModBlocks.AGED_SALTED_BUTTER.defaultBlockState();
        }
        if (progress < 0.72 || random.nextFloat() < 0.35F) {
            return ModBlocks.HARDENED_SALTED_BUTTER.defaultBlockState();
        }
        return ModBlocks.SALTED_BUTTER.defaultBlockState();
    }

    private BlockPos findSolidSurface(WorldGenLevel level, BlockPos start, int maxDrop) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i <= maxDrop; i++) {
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