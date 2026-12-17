package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.effect.ButteredEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
    public static final Holder<MobEffect> BUTTERED = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT,
            ButterMod.id("buttered"),
            new ButteredEffect());

    public static void register() {}

    private ModEffects() {}
}