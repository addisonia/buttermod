package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.fluid.BoilingButterFluid;
import com.example.buttermod.fluid.ExpiredButterFluid;
import com.example.buttermod.fluid.HeavyCreamFluid;
import com.example.buttermod.fluid.HotCreamFluid;
import com.example.buttermod.fluid.LiquidMilkFluid;
import com.example.buttermod.fluid.MeltedButterFluid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;

public final class ModFluids {
        public static final FlowingFluid MELTED_BUTTER = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("melted_butter"),
                        new MeltedButterFluid.Source());

        public static final FlowingFluid FLOWING_MELTED_BUTTER = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("flowing_melted_butter"),
                        new MeltedButterFluid.Flowing());

        public static final FlowingFluid LIQUID_MILK = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("liquid_milk"),
                        new LiquidMilkFluid.Source());

        public static final FlowingFluid FLOWING_LIQUID_MILK = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("flowing_liquid_milk"),
                        new LiquidMilkFluid.Flowing());

        public static final FlowingFluid HOT_CREAM = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("hot_cream"),
                        new HotCreamFluid.Source());

        public static final FlowingFluid FLOWING_HOT_CREAM = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("flowing_hot_cream"),
                        new HotCreamFluid.Flowing());

        public static final FlowingFluid HEAVY_CREAM = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("heavy_cream"),
                        new HeavyCreamFluid.Source());

        public static final FlowingFluid FLOWING_HEAVY_CREAM = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("flowing_heavy_cream"),
                        new HeavyCreamFluid.Flowing());

        public static final FlowingFluid EXPIRED_BUTTER = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("expired_butter"),
                        new ExpiredButterFluid.Source());

        public static final FlowingFluid FLOWING_EXPIRED_BUTTER = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("flowing_expired_butter"),
                        new ExpiredButterFluid.Flowing());

        public static final FlowingFluid BOILING_BUTTER = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("boiling_butter"),
                        new BoilingButterFluid.Source());

        public static final FlowingFluid FLOWING_BOILING_BUTTER = Registry.register(
                        BuiltInRegistries.FLUID,
                        ButterMod.id("flowing_boiling_butter"),
                        new BoilingButterFluid.Flowing());

        public static void register() {
        }

        private ModFluids() {
        }
}