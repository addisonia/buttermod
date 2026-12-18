package com.example.buttermod.worldgen;

import com.example.buttermod.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

public class ButterTempleStructure extends Structure {
    public static final MapCodec<ButterTempleStructure> CODEC = simpleCodec(ButterTempleStructure::new);

    public ButterTempleStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int baseX = context.chunkPos().getMiddleBlockX();
        int baseZ = context.chunkPos().getMiddleBlockZ();

        // Pick the highest point in a small cross around the chunk center to crown the
        // peak
        int bestX = baseX;
        int bestZ = baseZ;
        int bestY = context.chunkGenerator().getFirstOccupiedHeight(
                baseX, baseZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());

        int[][] samples = { { 6, 0 }, { -6, 0 }, { 0, 6 }, { 0, -6 } };
        for (int[] s : samples) {
            int sx = baseX + s[0];
            int sz = baseZ + s[1];
            int sy = context.chunkGenerator().getFirstOccupiedHeight(
                    sx, sz, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            if (sy > bestY) {
                bestY = sy;
                bestX = sx;
                bestZ = sz;
            }
        }

        // Only crown genuinely lofty peaks so not every Butter Mountain hosts a temple
        if (bestY < 108) {
            return Optional.empty();
        }

        int clampedY = Mth.clamp(bestY, 84, context.heightAccessor().getMaxBuildHeight() - 26);
        final int finalX = bestX;
        final int finalZ = bestZ;
        return Optional.of(new GenerationStub(
                new BlockPos(finalX, clampedY, finalZ),
                builder -> builder.addPiece(new ButterTemplePiece(finalX, clampedY, finalZ))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.BUTTER_TEMPLE;
    }
}