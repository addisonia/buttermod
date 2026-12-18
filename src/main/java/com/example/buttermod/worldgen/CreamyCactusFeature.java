package com.example.buttermod.worldgen;

import com.example.buttermod.entity.SaltySnakeEntity;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CreamyCactusFeature extends Feature<NoneFeatureConfiguration> {
    public CreamyCactusFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int wx = origin.getX();
        int wz = origin.getZ();
        int wy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz);
        if (wy < 64 || wy > level.getMaxBuildHeight() - 8) {
            return false;
        }

        BlockPos base = new BlockPos(wx, wy, wz);
        BlockState cactus = ModBlocks.CREAMY_CACTUS.defaultBlockState();
        if (!level.isEmptyBlock(base) || !cactus.canSurvive(level, base)) {
            return false;
        }

        int height = 1 + random.nextInt(3);
        int placed = 0;
        for (int i = 0; i < height; i++) {
            BlockPos p = base.above(i);
            if (!level.isEmptyBlock(p) || !cactus.canSurvive(level, p)) {
                break;
            }
            level.setBlock(p, cactus, 2);
            placed++;
        }

        // Occasionally seed a desert Salty Snake near cacti when difficulty is not
        // Peaceful
        if (placed > 0 && level.getDifficulty() != Difficulty.PEACEFUL && random.nextFloat() < 0.25F) {
            BlockPos snakePos = base.offset(random.nextBoolean() ? 2 : -2, 0, random.nextBoolean() ? 2 : -2);
            int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, snakePos.getX(), snakePos.getZ());
            BlockPos sp = new BlockPos(snakePos.getX(), sy, snakePos.getZ());
            if (level.isEmptyBlock(sp) && level.getFluidState(sp.below()).isEmpty()) {
                SaltySnakeEntity snake = ModEntities.SALTY_SNAKE.create(level.getLevel());
                if (snake != null) {
                    snake.moveTo(sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
                    level.addFreshEntity(snake);
                }
            }
        }

        return placed > 0;
    }
}