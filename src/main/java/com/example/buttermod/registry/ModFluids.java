package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.fluid.MeltedButterFluid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;

public final class ModFluids {
    public static final FlowingFluid MELTED_BUTTER =
            register("melted_butter", new MeltedButterFluid.Source());
    public static final FlowingFluid FLOWING_MELTED_BUTTER =
            register("flowing_melted_butter", new MeltedButterFluid.Flowing());

    private static <T extends FlowingFluid> T register(String name, T fluid) {
        return Registry.register(BuiltInRegistries.FLUID, ButterMod.id(name), fluid);
    }

    public static void register() {}

    private ModFluids() {}
}