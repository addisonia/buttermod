package com.example.buttermod.worldgen;

import com.example.buttermod.entity.MrButtermanEntity;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class ButterTemplePiece extends StructurePiece {
    private final int cx;
    private final int surfaceY;
    private final int cz;
    private boolean spawnedBoss;

    public ButterTemplePiece(int cx, int surfaceY, int cz) {
        super(ModStructures.BUTTER_TEMPLE_PIECE, 0,
                new BoundingBox(cx - 8, surfaceY - 28, cz - 8, cx + 8, surfaceY + 18, cz + 8));
        this.cx = cx;
        this.surfaceY = surfaceY;
        this.cz = cz;
        this.spawnedBoss = false;
    }

    public ButterTemplePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.BUTTER_TEMPLE_PIECE, tag);
        this.cx = tag.getInt("CX");
        this.surfaceY = tag.getInt("SY");
        this.cz = tag.getInt("CZ");
        this.spawnedBoss = tag.getBoolean("SpawnedBoss");
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.cx);
        tag.putInt("SY", this.surfaceY);
        tag.putInt("CZ", this.cz);
        tag.putBoolean("SpawnedBoss", this.spawnedBoss);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        BlockState butter = ModBlocks.BUTTER_BLOCK.defaultBlockState();
        BlockState hardButter = ModBlocks.HARDENED_BUTTER.defaultBlockState();
        BlockState condensed = ModBlocks.CONDENSED_BUTTER.defaultBlockState();
        BlockState cream = ModBlocks.CREAMY_STONE.defaultBlockState();
        BlockState whipped = ModBlocks.WHIPPED_CREAM_BLOCK.defaultBlockState();
        BlockState ore = ModBlocks.BUTTER_ORE.defaultBlockState();
        BlockState lantern = Blocks.SHROOMLIGHT.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // 1. Deep downward foundation under every column inside this chunk's bounding box
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                if (Math.abs(dx) == 8 && Math.abs(dz) == 8) {
                    continue;
                }
                int wx = this.cx + dx;
                int wz = this.cz + dz;
                if (!box.isInside(wx, this.surfaceY, wz)) {
                    continue;
                }
                for (int drop = 1; drop <= 26; drop++) {
                    int wy = this.surfaceY - drop;
                    if (wy <= level.getMinBuildHeight() + 2) {
                        break;
                    }
                    pos.set(wx, wy, wz);
                    BlockState existing = level.getBlockState(pos);
                    if (!existing.isAir() && existing.getFluidState().isEmpty() && existing.isSolidRender(level, pos)) {
                        break;
                    }
                    level.setBlock(pos, drop <= 3 ? condensed : cream, 2);
                }
            }
        }

        // 2. Clear interior air dome
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                for (int dy = 1; dy <= 16; dy++) {
                    setIfInside(level, box, pos, this.cx + dx, this.surfaceY + dy, this.cz + dz, air);
                }
            }
        }

        // 3. Three-tier stepped gilded sanctuary floor
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dz));
                setIfInside(level, box, pos, this.cx + dx, this.surfaceY, this.cz + dz,
                        dist == 8 ? condensed : hardButter);
                if (dist <= 6) {
                    setIfInside(level, box, pos, this.cx + dx, this.surfaceY + 1, this.cz + dz,
                            dist == 6 ? cream : butter);
                }
                if (dist <= 4) {
                    boolean inlay = (dx == 0 || dz == 0) && dist <= 3;
                    setIfInside(level, box, pos, this.cx + dx, this.surfaceY + 2, this.cz + dz,
                            inlay ? ore : (dist == 4 ? condensed : butter));
                }
            }
        }

        // 4. Twelve sanctuary columns & shroomlight braziers
        int[][] pillars = {
                {-6, -6}, {6, -6}, {-6, 6}, {6, 6},
                {-6, -2}, {-6, 2}, {6, -2}, {6, 2},
                {-2, -6}, {2, -6}, {-2, 6}, {2, 6}
        };
        for (int[] p : pillars) {
            boolean corner = Math.abs(p[0]) == 6 && Math.abs(p[1]) == 6;
            int colHeight = corner ? 10 : 8;
            for (int dy = 2; dy <= colHeight; dy++) {
                BlockState state = (dy == 2 || dy == colHeight) ? cream : (dy % 2 == 0 ? butter : hardButter);
                setIfInside(level, box, pos, this.cx + p[0], this.surfaceY + dy, this.cz + p[1], state);
            }
            setIfInside(level, box, pos, this.cx + p[0], this.surfaceY + colHeight + 1, this.cz + p[1],
                    corner ? lantern : whipped);
            if (corner) {
                setIfInside(level, box, pos, this.cx + p[0], this.surfaceY + colHeight + 2, this.cz + p[1], butter);
            }
        }

        // 5. Open-air cornice beams
        for (int i = -6; i <= 6; i++) {
            for (int edge : new int[]{-6, 6}) {
                BlockState beam = Math.abs(i) <= 1 ? air : butter;
                setIfInside(level, box, pos, this.cx + i, this.surfaceY + 9, this.cz + edge, beam);
                setIfInside(level, box, pos, this.cx + edge, this.surfaceY + 9, this.cz + i, beam);
            }
        }

        // 6. Central Butter Altar
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setIfInside(level, box, pos, this.cx + dx, this.surfaceY + 3, this.cz + dz,
                        (dx == 0 && dz == 0) ? lantern : condensed);
            }
        }
        setIfInside(level, box, pos, this.cx, this.surfaceY + 4, this.cz, butter);

        // 7. Spawn Mr. Butterman once when the center chunk processes
        BlockPos bossPos = new BlockPos(this.cx, this.surfaceY + 6, this.cz);
        if (!this.spawnedBoss && box.isInside(bossPos)) {
            this.spawnedBoss = true;
            MrButtermanEntity boss = ModEntities.MR_BUTTERMAN.create(level.getLevel());
            if (boss != null) {
                boss.moveTo(this.cx + 0.5, this.surfaceY + 6.5, this.cz + 0.5, random.nextFloat() * 360.0F, 0.0F);
                boss.setPersistenceRequired();
                boss.setHomeCenter(bossPos);
                level.addFreshEntityWithPassengers(boss);
            }
        }
    }

    private static void setIfInside(WorldGenLevel level, BoundingBox box, BlockPos.MutableBlockPos pos,
                                    int x, int y, int z, BlockState state) {
        if (box.isInside(x, y, z) && y > level.getMinBuildHeight() + 1 && y < level.getMaxBuildHeight() - 1) {
            pos.set(x, y, z);
            level.setBlock(pos, state, 2);
        }
    }
}