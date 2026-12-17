package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.worldgen.ButterTemplePiece;
import com.example.buttermod.worldgen.ButterTempleStructure;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public final class ModStructures {
    public static final StructureType<ButterTempleStructure> BUTTER_TEMPLE = Registry.register(
            BuiltInRegistries.STRUCTURE_TYPE,
            ButterMod.id("butter_temple"),
            () -> ButterTempleStructure.CODEC);

    public static final StructurePieceType BUTTER_TEMPLE_PIECE = Registry.register(
            BuiltInRegistries.STRUCTURE_PIECE,
            ButterMod.id("butter_temple_piece"),
            ButterTemplePiece::new);

    public static void register() {}

    private ModStructures() {}
}