package com.example.buttermod.worldgen;

import com.example.buttermod.entity.ButterBouncerEntity;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModFluids;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class FloatingButterIslandFeature extends Feature<NoneFeatureConfiguration> {
    public FloatingButterIslandFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        int cx = ((context.origin().getX() >> 4) << 4) + 8;
        int cz = ((context.origin().getZ() >> 4) << 4) + 8;
        int groundY = Math.max(68, context.origin().getY());

        // Spawn 1 large primary floating butter chunk + optional smaller companion
        // satellite chunk
        int primaryY = Mth.clamp(groundY + 26 + random.nextInt(44), 96, level.getMaxBuildHeight() - 26);
        int primaryR = 5 + random.nextInt(4); // 5-8 radius
        int primaryDepth = 8 + random.nextInt(10);
        buildFloatingChunk(level, random, cx, primaryY, cz, primaryR, primaryDepth, true);

        if (random.nextFloat() < 0.65F) {
            int ox = cx + (random.nextBoolean() ? 4 : -4);
            int oz = cz + (random.nextBoolean() ? 4 : -4);
            int satY = Mth.clamp(primaryY + (random.nextBoolean() ? 14 : -14), 88, level.getMaxBuildHeight() - 20);
            buildFloatingChunk(level, random, ox, satY, oz, 3 + random.nextInt(2), 5 + random.nextInt(5), false);
        }

        return true;
    }

    private void buildFloatingChunk(WorldGenLevel level, RandomSource random,
            int cx, int topY, int cz, int radius, int bottomDepth, boolean addWaterfall) {
        double wobblePhase = random.nextDouble() * Math.PI * 2.0;

        BlockState turf = ModBlocks.MARGARINE_TURF.defaultBlockState();
        BlockState soft = ModBlocks.SOFT_BUTTER.defaultBlockState();
        BlockState butter = ModBlocks.BUTTER_BLOCK.defaultBlockState();
        BlockState hard = ModBlocks.HARDENED_BUTTER.defaultBlockState();
        BlockState stone = ModBlocks.BUTTERSTONE.defaultBlockState();
        BlockState condensed = ModBlocks.CONDENSED_BUTTER.defaultBlockState();
        BlockState melted = ModBlocks.MELTED_BUTTER.defaultBlockState();
        BlockState buttercup = ModBlocks.BUTTERCUP.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double angle = Math.atan2(dz, dx);
                double edgeScale = 1.0 + 0.20 * Math.sin(angle * 3.0 + wobblePhase)
                        + 0.10 * Math.cos(angle * 5.0 - wobblePhase);
                double dist = Math.sqrt(dx * dx + dz * dz) / (radius * edgeScale);
                if (dist > 1.0) {
                    continue;
                }

                int crownOffset = (dist < 0.48 && random.nextFloat() < 0.5F) ? 1 : 0;
                int colDepth = Math.max(2, Mth.floor(Math.pow(1.0 - dist, 1.35) * bottomDepth)
                        + (random.nextFloat() < 0.35F ? 1 : 0));

                int wx = cx + dx;
                int wz = cz + dz;

                for (int y = topY - colDepth; y <= topY + crownOffset; y++) {
                    pos.set(wx, y, wz);
                    BlockState block;
                    if (y == topY + crownOffset) {
                        block = (dist < 0.72) ? (random.nextFloat() < 0.75F ? turf : soft) : butter;
                    } else if (y >= topY - 1) {
                        block = random.nextFloat() < 0.65F ? butter : hard;
                    } else if (y >= topY - 4) {
                        block = random.nextFloat() < 0.68F ? stone : hard;
                    } else {
                        block = random.nextFloat() < 0.55F ? stone : condensed;
                    }
                    level.setBlock(pos, block, 2);
                }

                if (dist < 0.65 && random.nextFloat() < 0.10F) {
                    pos.set(wx, topY + crownOffset + 1, wz);
                    if (level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, buttercup, 2);
                    }
                }
            }
        }

        // Seed 1-2 Butter Bouncers directly on top of primary floating islands
        if (addWaterfall && random.nextFloat() < 0.78F) {
            int count = 1 + (random.nextFloat() < 0.45F ? 1 : 0);
            for (int i = 0; i < count; i++) {
                int bx = cx + random.nextInt(5) - 2;
                int bz = cz + random.nextInt(5) - 2;
                BlockPos perch = new BlockPos(bx, topY + 2, bz);
                while (perch.getY() > topY - 1 && level.getBlockState(perch.below()).isAir()) {
                    perch = perch.below();
                }
                if (level.getBlockState(perch).isAir()
                        && level.getBlockState(perch.below()).isSolidRender(level, perch.below())) {
                    ButterBouncerEntity bouncer = ModEntities.BUTTER_BOUNCER.create(level.getLevel());
                    if (bouncer != null) {
                        bouncer.moveTo(perch.getX() + 0.5, perch.getY(), perch.getZ() + 0.5,
                                random.nextFloat() * 360.0F, 0.0F);
                        bouncer.setPersistenceRequired();
                        level.addFreshEntity(bouncer);
                    }
                }
            }
        }
    }
}