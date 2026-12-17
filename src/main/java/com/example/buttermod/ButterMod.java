package com.example.buttermod;

import com.example.buttermod.block.ButterPortalHelper;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModCreativeTabs;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModFeatures;
import com.example.buttermod.registry.ModFluids;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModBlockEntities;
import com.example.buttermod.registry.ModCauldronInteractions;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ButterMod implements ModInitializer {
    public static final String MOD_ID = "buttermod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // Keep this exact order: fluids -> blocks -> entities -> items -> tabs
        ModFluids.register();
        ModBlocks.register();
        ModEntities.register();
        ModItems.register();
        ModFeatures.register();
        ModCreativeTabs.register();
        ButterPortalHelper.registerPoi();
        ButterPortalHelper.registerIgnitionEvent();
        ModFluids.register();
        ModBlocks.register();
        ModBlockEntities.register();
        ModEntities.register();
        ModItems.register();
        ModCauldronInteractions.register();
        ModFeatures.register();
        ModCreativeTabs.register();
        ButterPortalHelper.registerPoi();
        ButterPortalHelper.registerIgnitionEvent();

        LOGGER.info("Loaded Butter Mod!");
    }
}