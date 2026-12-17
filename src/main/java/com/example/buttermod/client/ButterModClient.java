package com.example.buttermod.client;

import com.example.buttermod.client.model.ButterBugModel;
import com.example.buttermod.client.model.ButterMissileModel;
import com.example.buttermod.client.model.ButterOceanFishModel;
import com.example.buttermod.client.model.ButteragonModel;
import com.example.buttermod.client.model.ButterfishModel;
import com.example.buttermod.client.model.CrustyKingModel;
import com.example.buttermod.client.model.MrButtermanModel;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModFluids;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;

public class ButterModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(ButterfishModel.LAYER_LOCATION, ButterfishModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ButterOceanFishModel.LAYER_LOCATION, ButterOceanFishModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ButteragonModel.LAYER_LOCATION, ButteragonModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CrustyKingModel.LAYER_LOCATION, CrustyKingModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MrButtermanModel.LAYER_LOCATION, MrButtermanModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ButterMissileModel.LAYER_LOCATION, ButterMissileModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ButterBugModel.LAYER_LOCATION, ButterBugModel::createBodyLayer);

        EntityRendererRegistry.register(ModEntities.BUTTERBEE, ButterbeeRenderer::new);
        EntityRendererRegistry.register(ModEntities.CREAM_COW, CreamCowRenderer::new);
        EntityRendererRegistry.register(ModEntities.BUTTERFISH, ButterfishRenderer::new);
        EntityRendererRegistry.register(ModEntities.BUTTER_OCEAN_FISH, ButterOceanFishRenderer::new);
        EntityRendererRegistry.register(ModEntities.BUTTERAGON, ButteragonRenderer::new);
        EntityRendererRegistry.register(ModEntities.CRUSTY_KING, CrustyKingRenderer::new);
        EntityRendererRegistry.register(ModEntities.MR_BUTTERMAN, MrButtermanRenderer::new);
        EntityRendererRegistry.register(ModEntities.BUTTER_MISSILE, ButterMissileRenderer::new);
        EntityRendererRegistry.register(ModEntities.BUTTER_BUG, ButterBugRenderer::new);
        EntityRendererRegistry.register(ModEntities.BUTTER_BOAT, ButterBoatRenderer::new);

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
                ModBlocks.BUTTERCUP,
                ModBlocks.BUTTER_SPLASH);

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BUTTER_LEAVES, RenderType.cutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BUTTER_PORTAL, RenderType.translucent());
    }
}