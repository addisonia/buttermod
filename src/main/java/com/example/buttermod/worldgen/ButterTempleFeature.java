package com.example.buttermod.worldgen;

import com.example.buttermod.entity.MrButtermanEntity;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.AABB;

public class ButterTempleFeature extends Feature<NoneFeatureConfiguration> {
    public ButterTempleFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        // Center cleanly inside the current chunk so the 17x17 temple stays inside WorldGenRegion bounds
        int chunkX = origin.getX() >> 4;
        int chunkZ = origin.getZ() >> 4;

        // Deterministic 1-per-4x4-chunk grid anchor so mountain temples never overlap
        int cellX = Math.floorDiv(chunkX, 4);
        int cellZ = Math.floorDiv(chunkZ, 4);
        long seedHash = (cellX * 341873128712L) ^ (cellZ * 132897987541L) ^ 0x5B077E4L;
        int targetOffsetX = Math.floorMod((int) (seedHash >> 4), 4);
        int targetOffsetZ = Math.floorMod((int) (seedHash >> 12), 4);
        if (Math.floorMod(chunkX, 4) != targetOffsetX || Math.floorMod(chunkZ, 4) != targetOffsetZ) {
            return false;
        }

        int cx = (chunkX << 4) + 8;
        int cz = (chunkZ << 4) + 8;
        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz) - 1;

        // Crown high mountain peaks only
        if (surfaceY < 130 || surfaceY > level.getMaxBuildHeight() - 28) {
            return false;
        }

        BlockPos center = new BlockPos(cx, surfaceY, cz);
        if (!level.getEntitiesOfClass(MrButtermanEntity.class, new AABB(center).inflate(96.0)).isEmpty()) {
            return false;
        }

        BlockState butter = ModBlocks.BUTTER_BLOCK.defaultBlockState();
        BlockState hardButter = ModBlocks.HARDENED_BUTTER.defaultBlockState();
        BlockState condensed = ModBlocks.CONDENSED_BUTTER.defaultBlockState();
        BlockState cream = ModBlocks.CREAMY_STONE.defaultBlockState();
        BlockState whipped = ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();
        BlockState ore = ModBlocks.BUTTER_ORE.defaultBlockState();
        BlockState lantern = Blocks.SHROOMLIGHT.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // 1. Solid stepped plinth & deep downward foundation so the temple NEVER floats on steep peaks
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dz));
                if (dist == 8 && (Math.abs(dx) == 8 && Math.abs(dz) == 8)) {
                    continue; // chamfered outer corners
                }
                for (int drop = 1; drop <= 26; drop++) {
                    int wy = surfaceY - drop;
                    if (wy <= level.getMinBuildHeight() + 2) {
                        break;
                    }
                    pos.set(cx + dx, wy, cz + dz);
                    BlockState existing = level.getBlockState(pos);
                    if (!existing.isAir() && existing.getFluidState().isEmpty() && existing.isSolidRender(level, pos)) {
                        break;
                    }
                    level.setBlock(pos, drop <= 3 ? condensed : cream, 2);
                }
            }
        }

        // 2. Clear interior air dome above the temple platform
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                for (int dy = 1; dy <= 16; dy++) {
                    pos.set(cx + dx, surfaceY + dy, cz + dz);
                    level.setBlock(pos, air, 2);
                }
            }
        }

        // 3. Three-tier stepped gilded sanctuary floor (Y=0, Y=1, Y=2)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dz));
                pos.set(cx + dx, surfaceY, cz + dz);
                level.setBlock(pos, dist == 8 ? condensed : hardButter, 2);
                if (dist <= 6) {
                    pos.set(cx + dx, surfaceY + 1, cz + dz);
                    level.setBlock(pos, dist == 6 ? cream : butter, 2);
                }
                if (dist <= 4) {
                    pos.set(cx + dx, surfaceY + 2, cz + dz);
                    boolean inlay = (dx == 0 || dz == 0) && dist <= 3;
                    level.setBlock(pos, inlay ? ore : (dist == 4 ? condensed : butter), 2);
                }
            }
        }

        // 4. Eight towering butter sanctuary columns around the arena perimeter
        int[][] pillars = {
                {-6, -6}, {6, -6}, {-6, 6}, {6, 6},
                {-6, -2}, {-6, 2}, {6, -2}, {6, 2},
                {-2, -6}, {2, -6}, {-2, 6}, {2, 6}
        };
        for (int[] p : pillars) {
            boolean corner = Math.abs(p[0]) == 6 && Math.abs(p[1]) == 6;
            int colHeight = corner ? 10 : 8;
            for (int dy = 2; dy <= colHeight; dy++) {
                pos.set(cx + p[0], surfaceY + dy, cz + p[1]);
                BlockState state = (dy == 2 || dy == colHeight) ? cream : (dy % 2 == 0 ? butter : hardButter);
                level.setBlock(pos, state, 2);
            }
            // Glowing butter-light brazier on every pillar top
            pos.set(cx + p[0], surfaceY + colHeight + 1, cz + p[1]);
            level.setBlock(pos, corner ? lantern : whipped, 2);
            if (corner) {
                pos.set(cx + p[0], surfaceY + colHeight + 2, cz + p[1]);
                level.setBlock(pos, butter, 2);
            }
        }

        // 5. Open-air golden cornice beams + grand arch crown (open sky so Mr. Butterman can float freely!)
        for (int i = -6; i <= 6; i++) {
            for (int edge : new int[]{-6, 6}) {
                pos.set(cx + i, surfaceY + 9, cz + edge);
                level.setBlock(pos, Math.abs(i) <= 1 ? air : butter, 2);
                pos.set(cx + edge, surfaceY + 9, cz + i);
                level.setBlock(pos, Math.abs(i) <= 1 ? air : butter, 2);
            }
        }

        // 6. Central Butter Altar pedestal where Mr. Butterman hovers
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                pos.set(cx + dx, surfaceY + 3, cz + dz);
                level.setBlock(pos, (dx == 0 && dz == 0) ? lantern : condensed, 2);
            }
        }
        pos.set(cx, surfaceY + 4, cz);
        level.setBlock(pos, butter, 2);

        // 7. Spawn Mr. Butterman hovering proudly above his temple altar!
        MrButtermanEntity boss = ModEntities.MR_BUTTERMAN.create(level.getLevel());
        if (boss != null) {
            boss.moveTo(cx + 0.5, surfaceY + 6.5, cz + 0.5, random.nextFloat() * 360.0F, 0.0F);
            boss.setPersistenceRequired();
            boss.setHomeCenter(new BlockPos(cx, surfaceY + 6, cz));
            level.addFreshEntityWithPassengers(boss);
        }

        return true;
    }
}