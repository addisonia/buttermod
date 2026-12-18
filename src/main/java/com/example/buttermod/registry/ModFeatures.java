package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.worldgen.BoilingButterCaveFeature;
import com.example.buttermod.worldgen.ButterCaveFormationFeature;
import com.example.buttermod.worldgen.ButterTempleFeature;
import com.example.buttermod.worldgen.ButterscotchArchFeature;
import com.example.buttermod.worldgen.CarboniferousButterTreeFeature;
import com.example.buttermod.worldgen.ColdCreamSurfaceFeature;
import com.example.buttermod.worldgen.CreamSpireFeature;
import com.example.buttermod.worldgen.CreamyCactusFeature;
import com.example.buttermod.worldgen.ExpiredButterPondFeature;
import com.example.buttermod.worldgen.FloatingButterIslandFeature;
import com.example.buttermod.worldgen.GiantButterBlockFeature;
import com.example.buttermod.worldgen.GiantVerticalButterStickFeature;
import com.example.buttermod.worldgen.HighElevationMilkFeature;
import com.example.buttermod.worldgen.HotSpringFeature;
import com.example.buttermod.worldgen.IceCreamBlobFeature;
import com.example.buttermod.worldgen.MargarineMangroveFeature;
import com.example.buttermod.worldgen.SaltySpineFeature;
import com.example.buttermod.worldgen.SoftButterIslandFeature;
import com.example.buttermod.worldgen.SoggyButterSheetFeature;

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

        public static final Feature<NoneFeatureConfiguration> SALTY_SPINE = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("salty_spine"),
                        new SaltySpineFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> HIGH_ELEVATION_MILK = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("high_elevation_milk"),
                        new HighElevationMilkFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> HOT_SPRING = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("hot_spring"),
                        new HotSpringFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> FLOATING_BUTTER_ISLAND = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("floating_butter_island"),
                        new FloatingButterIslandFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> COLD_CREAM_SURFACE = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("cold_cream_surface"),
                        new ColdCreamSurfaceFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> ICE_CREAM_BLOB = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("ice_cream_blob"),
                        new IceCreamBlobFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> BUTTERSCOTCH_ARCH = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("butterscotch_arch"),
                        new ButterscotchArchFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> GIANT_VERTICAL_BUTTER_STICK = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("giant_vertical_butter_stick"),
                        new GiantVerticalButterStickFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> SOFT_BUTTER_ISLAND = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("soft_butter_island"),
                        new SoftButterIslandFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> EXPIRED_BUTTER_POND = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("expired_butter_pond"),
                        new ExpiredButterPondFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> MARGARINE_MANGROVE = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("margarine_mangrove"),
                        new MargarineMangroveFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> CREAMY_CACTUS = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("creamy_cactus"),
                        new CreamyCactusFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> BOILING_BUTTER_CAVE = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("boiling_butter_cave"),
                        new BoilingButterCaveFeature(NoneFeatureConfiguration.CODEC));

        public static final Feature<NoneFeatureConfiguration> SOGGY_BUTTER_SHEET = Registry.register(
                        BuiltInRegistries.FEATURE,
                        ButterMod.id("soggy_butter_sheet"),
                        new SoggyButterSheetFeature(NoneFeatureConfiguration.CODEC));

        public static void register() {
        }

        private ModFeatures() {
        }
}