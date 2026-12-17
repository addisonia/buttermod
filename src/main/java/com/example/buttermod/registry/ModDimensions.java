package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;

public final class ModDimensions {
    public static final ResourceKey<Level> BUTTER_DIMENSION_KEY =
            ResourceKey.create(Registries.DIMENSION, ButterMod.id("butter_dimension"));
    public static final ResourceKey<DimensionType> BUTTER_DIMENSION_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, ButterMod.id("butter_dimension"));
    public static final ResourceKey<LevelStem> BUTTER_LEVEL_STEM =
            ResourceKey.create(Registries.LEVEL_STEM, ButterMod.id("butter_dimension"));

    private ModDimensions() {}
}