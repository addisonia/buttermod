package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.effect.ButteredEffect;
import com.example.buttermod.effect.HeartDiseaseEffect;
import com.example.buttermod.effect.Type2DiabetesEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
    public static final Holder<MobEffect> BUTTERED = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT,
            ButterMod.id("buttered"),
            new ButteredEffect());

    public static final Holder<MobEffect> HEART_DISEASE = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT,
            ButterMod.id("heart_disease"),
            new HeartDiseaseEffect());

    public static final Holder<MobEffect> TYPE_2_DIABETES = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT,
            ButterMod.id("type_2_diabetes"),
            new Type2DiabetesEffect());

    public static void register() {}

    private ModEffects() {}
}