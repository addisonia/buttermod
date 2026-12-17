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
        int cx = context.chunkPos().getMiddleBlockX();
        int cz = context.chunkPos().getMiddleBlockZ();
        int surfaceY = context.chunkGenerator().getFirstOccupiedHeight(
                cx, cz, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());

        int clampedY = Mth.clamp(surfaceY, 96, context.heightAccessor().getMaxBuildHeight() - 26);
        return Optional.of(new GenerationStub(
                new BlockPos(cx, clampedY, cz),
                builder -> builder.addPiece(new ButterTemplePiece(cx, clampedY, cz))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.BUTTER_TEMPLE;
    }
}