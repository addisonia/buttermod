package com.example.buttermod;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.block.ButterPortalHelper;
import com.example.buttermod.network.CowonculusAtmospherePayload;
import com.example.buttermod.registry.ModArmorMaterials;
import com.example.buttermod.registry.ModBlockEntities;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModCauldronInteractions;
import com.example.buttermod.registry.ModCreativeTabs;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModFeatures;
import com.example.buttermod.registry.ModFluids;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModMenus;
import com.example.buttermod.registry.ModStructures;
import com.example.buttermod.util.ButterHealthEvents;
import com.example.buttermod.registry.ButterCommands;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.buttermod.util.ButterInteractions;
import com.example.buttermod.util.ModAdvancements;

import com.example.buttermod.util.ButterWeatherEvents;
import com.example.buttermod.util.CowonculusEvents;

public class ButterMod implements ModInitializer {
    public static final String MOD_ID = "buttermod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModFluids.register();
        ModBlocks.register();
        ModBlockEntities.register();
        ModEffects.register();
        ModArmorMaterials.register();
        ModSounds.register();
        ModEntities.register();
        ModItems.register();
        ModCauldronInteractions.register();
        ModFeatures.register();
        ModStructures.register();
        ModCreativeTabs.register();
        ButterPortalHelper.registerPoi();
        ButterPortalHelper.registerIgnitionEvent();
        ModAdvancements.registerEvents();
        ButterInteractions.register();
        ButterHealthEvents.register();
        ButterCommands.register();
        ButterWeatherEvents.register();
        PayloadTypeRegistry.playS2C().register(
                CowonculusAtmospherePayload.TYPE,
                CowonculusAtmospherePayload.STREAM_CODEC);
        ModMenus.register();
        CowonculusEvents.register();

        LOGGER.info("Loaded Butter Mod!");
    }
}