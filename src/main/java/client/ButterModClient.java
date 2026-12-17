package com.example.buttermod.client;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModFluids;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public class ButterModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.BUTTERBEE, ButterbeeRenderer::new);
        EntityRendererRegistry.register(ModEntities.CREAM_COW, CreamCowRenderer::new);

        FluidRenderHandlerRegistry.INSTANCE.register(
                ModFluids.MELTED_BUTTER,
                ModFluids.FLOWING_MELTED_BUTTER,
                SimpleFluidRenderHandler.coloredWater(0xF5C842));

        BlockRenderLayerMap.INSTANCE.putFluids(
                RenderType.translucent(),
                ModFluids.MELTED_BUTTER,
                ModFluids.FLOWING_MELTED_BUTTER);

        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.BUTTERGRASS,
                ModBlocks.BUTTERCUP);

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BUTTER_PORTAL, RenderType.translucent());
    }
}