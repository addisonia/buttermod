package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.worldgen.CreamSpireFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ModFeatures {
    public static final Feature<NoneFeatureConfiguration> CREAM_SPIRE = Registry.register(
            BuiltInRegistries.FEATURE,
            ButterMod.id("cream_spire"),
            new CreamSpireFeature(NoneFeatureConfiguration.CODEC));

    public static void register() {}

    private ModFeatures() {}
}