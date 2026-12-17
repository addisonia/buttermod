package com.example.buttermod.client;

import com.example.buttermod.client.model.ButterBoyModel;
import com.example.buttermod.client.model.ButterBugModel;
import com.example.buttermod.client.model.ButterHogModel;
import com.example.buttermod.client.model.ButterMissileModel;
import com.example.buttermod.client.model.ButterOceanFishModel;
import com.example.buttermod.client.model.ButterSlugModel;
import com.example.buttermod.client.model.ButteragonModel;
import com.example.buttermod.client.model.ButterfishModel;
import com.example.buttermod.client.model.CreamCrowModel;
import com.example.buttermod.client.model.CrustyKingModel;
import com.example.buttermod.client.model.FattyFalconModel;
import com.example.buttermod.client.model.GreaseGuardianModel;
import com.example.buttermod.client.model.GreasyWormModel;
import com.example.buttermod.client.model.MegaSlimerModel;
import com.example.buttermod.client.model.MrButtermanModel;
import com.example.buttermod.client.model.SlimerModel;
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
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import com.example.buttermod.client.model.LardLeechModel;
import com.example.buttermod.client.model.OilyOtterModel;
import com.example.buttermod.client.model.SlimyStagModel;
import com.example.buttermod.registry.ModItems;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.LodestoneTracker;

public class ButterModClient implements ClientModInitializer {
        @Override
        public void onInitializeClient() {
                EntityModelLayerRegistry.registerModelLayer(ButterfishModel.LAYER_LOCATION,
                                ButterfishModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(ButterOceanFishModel.LAYER_LOCATION,
                                ButterOceanFishModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(ButteragonModel.LAYER_LOCATION,
                                ButteragonModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(CrustyKingModel.LAYER_LOCATION,
                                CrustyKingModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(MrButtermanModel.LAYER_LOCATION,
                                MrButtermanModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(ButterMissileModel.LAYER_LOCATION,
                                ButterMissileModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(ButterBugModel.LAYER_LOCATION,
                                ButterBugModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(ButterSlugModel.LAYER_LOCATION,
                                ButterSlugModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(SlimerModel.LAYER_LOCATION, SlimerModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(MegaSlimerModel.LAYER_LOCATION,
                                MegaSlimerModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(CreamCrowModel.LAYER_LOCATION,
                                CreamCrowModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(FattyFalconModel.LAYER_LOCATION,
                                FattyFalconModel::createBodyLayer);

                EntityRendererRegistry.register(ModEntities.BUTTERBEE, ButterbeeRenderer::new);
                EntityRendererRegistry.register(ModEntities.CREAM_COW, CreamCowRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTER_SLUG, ButterSlugRenderer::new);
                EntityRendererRegistry.register(ModEntities.SLIMER, SlimerRenderer::new);
                EntityRendererRegistry.register(ModEntities.MEGA_SLIMER, MegaSlimerRenderer::new);
                EntityRendererRegistry.register(ModEntities.CREAM_CROW, CreamCrowRenderer::new);
                EntityRendererRegistry.register(ModEntities.FATTY_FALCON, FattyFalconRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTERFISH, ButterfishRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTER_OCEAN_FISH, ButterOceanFishRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTERAGON, ButteragonRenderer::new);
                EntityRendererRegistry.register(ModEntities.CRUSTY_KING, CrustyKingRenderer::new);
                EntityRendererRegistry.register(ModEntities.MR_BUTTERMAN, MrButtermanRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTER_MISSILE, ButterMissileRenderer::new);
                EntityRendererRegistry.register(ModEntities.THROWN_BUTTERBALL, ThrownItemRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTER_BUG, ButterBugRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTER_BOAT, ButterBoatRenderer::new);
                EntityModelLayerRegistry.registerModelLayer(ButterBoyModel.LAYER_LOCATION,
                                ButterBoyModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(GreasyWormModel.LAYER_LOCATION,
                                GreasyWormModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(GreaseGuardianModel.LAYER_LOCATION,
                                GreaseGuardianModel::createBodyLayer);

                EntityRendererRegistry.register(ModEntities.BUTTER_BOY, ButterBoyRenderer::new);
                EntityRendererRegistry.register(ModEntities.GREASY_WORM, GreasyWormRenderer::new);
                EntityRendererRegistry.register(ModEntities.GREASE_GUARDIAN, GreaseGuardianRenderer::new);

                EntityModelLayerRegistry.registerModelLayer(ButterHogModel.LAYER_LOCATION,
                                ButterHogModel::createBodyLayer);
                EntityRendererRegistry.register(ModEntities.BUTTER_HOG, ButterHogRenderer::new);

                EntityModelLayerRegistry.registerModelLayer(LardLeechModel.LAYER_LOCATION,
                                LardLeechModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(OilyOtterModel.LAYER_LOCATION,
                                OilyOtterModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(SlimyStagModel.LAYER_LOCATION,
                                SlimyStagModel::createBodyLayer);

                EntityRendererRegistry.register(ModEntities.LARD_LEECH, LardLeechRenderer::new);
                EntityRendererRegistry.register(ModEntities.OILY_OTTER, OilyOtterRenderer::new);
                EntityRendererRegistry.register(ModEntities.SLIMY_STAG, SlimyStagRenderer::new);

                FluidRenderHandlerRegistry.INSTANCE.register(
                                ModFluids.HEAVY_CREAM,
                                ModFluids.FLOWING_HEAVY_CREAM,
                                SimpleFluidRenderHandler.coloredWater(0xFFF3D4));

                BlockRenderLayerMap.INSTANCE.putFluids(
                                RenderType.translucent(),
                                ModFluids.HEAVY_CREAM,
                                ModFluids.FLOWING_HEAVY_CREAM);

                ItemProperties.register(
                                ModItems.BUTTERBOY_COMPASS,
                                ResourceLocation.withDefaultNamespace("angle"),
                                new CompassItemPropertyFunction((level, stack, entity) -> {
                                        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
                                        return tracker != null ? tracker.target().orElse(null) : null;
                                }));

                FluidRenderHandlerRegistry.INSTANCE.register(
                                ModFluids.MELTED_BUTTER,
                                ModFluids.FLOWING_MELTED_BUTTER,
                                SimpleFluidRenderHandler.coloredWater(0xF5C842));

                FluidRenderHandlerRegistry.INSTANCE.register(
                                ModFluids.LIQUID_MILK,
                                ModFluids.FLOWING_LIQUID_MILK,
                                SimpleFluidRenderHandler.coloredWater(0xFFFDF5));

                FluidRenderHandlerRegistry.INSTANCE.register(
                                ModFluids.HOT_CREAM,
                                ModFluids.FLOWING_HOT_CREAM,
                                SimpleFluidRenderHandler.coloredWater(0xFFE9A8));

                BlockRenderLayerMap.INSTANCE.putFluids(
                                RenderType.translucent(),
                                ModFluids.MELTED_BUTTER,
                                ModFluids.FLOWING_MELTED_BUTTER,
                                ModFluids.LIQUID_MILK,
                                ModFluids.FLOWING_LIQUID_MILK,
                                ModFluids.HOT_CREAM,
                                ModFluids.FLOWING_HOT_CREAM);

                BlockRenderLayerMap.INSTANCE.putBlocks(
                                RenderType.cutout(),
                                ModBlocks.BUTTERGRASS,
                                ModBlocks.BUTTERCUP,
                                ModBlocks.BUTTER_SAPLING,
                                ModBlocks.BUTTER_SPLASH);

                BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BUTTER_LEAVES, RenderType.cutoutMipped());
                BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BUTTER_PORTAL, RenderType.translucent());
        }
}