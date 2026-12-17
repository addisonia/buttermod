package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.worldgen.ButterCaveFormationFeature;
import com.example.buttermod.worldgen.ButterTempleFeature;
import com.example.buttermod.worldgen.CarboniferousButterTreeFeature;
import com.example.buttermod.worldgen.CreamSpireFeature;
import com.example.buttermod.worldgen.GiantButterBlockFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ModFeatures {
    public static final Feature<NoneFeatureConfiguration> CREAM_SPIRE = Registry.register(
            BuiltInRegistries.FEATURE,
            ButterMod.id("cream_spire"),
            new CreamSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final Feature<NoneFeatureConfiguration> GIANT_BUTTER_BLOCK = Registry.register(
            BuiltInRegistries.FEATURE,
            ButterMod.id("giant_butter_block"),
            new GiantButterBlockFeature(NoneFeatureConfiguration.CODEC));

    public static final Feature<NoneFeatureConfiguration> BUTTER_CAVE_FORMATION = Registry.register(
            BuiltInRegistries.FEATURE,
            ButterMod.id("butter_cave_formation"),
            new ButterCaveFormationFeature(NoneFeatureConfiguration.CODEC));

    public static final Feature<NoneFeatureConfiguration> CARBONIFEROUS_BUTTER_TREE = Registry.register(
            BuiltInRegistries.FEATURE,
            ButterMod.id("carboniferous_butter_tree"),
            new CarboniferousButterTreeFeature(NoneFeatureConfiguration.CODEC));

    public static final Feature<NoneFeatureConfiguration> BUTTER_TEMPLE = Registry.register(
            BuiltInRegistries.FEATURE,
            ButterMod.id("butter_temple"),
            new ButterTempleFeature(NoneFeatureConfiguration.CODEC));

    public static void register() {}

    private ModFeatures() {}
}