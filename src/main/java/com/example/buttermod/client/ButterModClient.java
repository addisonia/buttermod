package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterBearModel;
import com.example.buttermod.client.model.ButterBeaverModel;
import com.example.buttermod.client.model.ButterBouncerModel;
import com.example.buttermod.client.model.ButterBoyModel;
import com.example.buttermod.client.model.ButterBugModel;
import com.example.buttermod.client.model.ButterHogModel;
import com.example.buttermod.client.model.ButterMissileModel;
import com.example.buttermod.client.model.ButterOceanFishModel;
import com.example.buttermod.client.model.ButterSlugModel;
import com.example.buttermod.client.model.ButteragonModel;
import com.example.buttermod.client.model.ButterfishModel;
import com.example.buttermod.client.model.CowonculusModel;
import com.example.buttermod.client.model.CreamCrowModel;
import com.example.buttermod.client.model.CreamyCoyoteModel;
import com.example.buttermod.client.model.CrustyKingModel;
import com.example.buttermod.client.model.FattyFalconModel;
import com.example.buttermod.client.model.GoopyGeckoModel;
import com.example.buttermod.client.model.GreaseGuardianModel;
import com.example.buttermod.client.model.GreasyWormModel;
import com.example.buttermod.client.model.MegaSlimerModel;
import com.example.buttermod.client.model.MrButtermanModel;
import com.example.buttermod.client.model.SlimerModel;
import com.example.buttermod.client.model.SlimyFishModel;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModFluids;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import com.example.buttermod.client.model.LardLeechModel;
import com.example.buttermod.client.model.OilyOtterModel;
import com.example.buttermod.client.model.SaltySnakeModel;
import com.example.buttermod.client.model.SlimyStagModel;
import com.example.buttermod.client.model.SlipperyScorpionModel;
import com.example.buttermod.client.model.SlipperySlothModel;
import com.example.buttermod.client.model.StinkySpoonbillModel;
import com.example.buttermod.network.CowonculusAtmospherePayload;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModMenus;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.LodestoneTracker;
import com.example.buttermod.item.ButteryPlasmaCannonItem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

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

                EntityModelLayerRegistry.registerModelLayer(ButterBouncerModel.LAYER_LOCATION,
                                ButterBouncerModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(SaltySnakeModel.LAYER_LOCATION,
                                SaltySnakeModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(ButterBearModel.LAYER_LOCATION,
                                ButterBearModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(SlipperySlothModel.LAYER_LOCATION,
                                SlipperySlothModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(CreamyCoyoteModel.LAYER_LOCATION,
                                CreamyCoyoteModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(SlipperyScorpionModel.LAYER_LOCATION,
                                SlipperyScorpionModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(SlimyFishModel.LAYER_LOCATION,
                                SlimyFishModel::createBodyLayer);

                EntityRendererRegistry.register(ModEntities.BUTTER_BOUNCER, ButterBouncerRenderer::new);
                EntityRendererRegistry.register(ModEntities.SALTY_SNAKE, SaltySnakeRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTER_BEAR, ButterBearRenderer::new);
                EntityRendererRegistry.register(ModEntities.SLIPPERY_SLOTH, SlipperySlothRenderer::new);
                EntityRendererRegistry.register(ModEntities.CREAMY_COYOTE, CreamyCoyoteRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTERY_BAT, ButteryBatRenderer::new);
                EntityRendererRegistry.register(ModEntities.SLIPPERY_SPIDER, SlipperySpiderRenderer::new);
                EntityRendererRegistry.register(ModEntities.SLIPPERY_SCORPION, SlipperyScorpionRenderer::new);
                EntityRendererRegistry.register(ModEntities.SLIMY_FISH, SlimyFishRenderer::new);

                EntityModelLayerRegistry.registerModelLayer(StinkySpoonbillModel.LAYER_LOCATION,
                                StinkySpoonbillModel::createBodyLayer);
                EntityModelLayerRegistry.registerModelLayer(ButterBeaverModel.LAYER_LOCATION,
                                ButterBeaverModel::createBodyLayer);

                EntityRendererRegistry.register(ModEntities.STINKY_SPOONBILL, StinkySpoonbillRenderer::new);
                EntityRendererRegistry.register(ModEntities.BUTTER_BEAVER, ButterBeaverRenderer::new);

                EntityModelLayerRegistry.registerModelLayer(GoopyGeckoModel.LAYER_LOCATION,
                                GoopyGeckoModel::createBodyLayer);
                EntityRendererRegistry.register(ModEntities.GOOPY_GECKO, GoopyGeckoRenderer::new);

                FluidRenderHandlerRegistry.INSTANCE.register(
                                ModFluids.EXPIRED_BUTTER,
                                ModFluids.FLOWING_EXPIRED_BUTTER,
                                SimpleFluidRenderHandler.coloredWater(0x8FA33B));

                FluidRenderHandlerRegistry.INSTANCE.register(
                                ModFluids.BOILING_BUTTER,
                                ModFluids.FLOWING_BOILING_BUTTER,
                                new SimpleFluidRenderHandler(
                                                ButterMod.id("block/boiling_butter_still"),
                                                ButterMod.id("block/boiling_butter_flow"),
                                                0xFFFFFF));

                BlockRenderLayerMap.INSTANCE.putFluids(
                                RenderType.translucent(),
                                ModFluids.EXPIRED_BUTTER,
                                ModFluids.FLOWING_EXPIRED_BUTTER);

                BlockRenderLayerMap.INSTANCE.putBlocks(
                                RenderType.cutout(),
                                ModBlocks.SLIMY_SHRUB,
                                ModBlocks.MARGARINE_MANGROVE_SAPLING);

                BlockRenderLayerMap.INSTANCE.putBlocks(
                                RenderType.cutoutMipped(),
                                ModBlocks.MARGARINE_MANGROVE_LEAVES,
                                ModBlocks.MARGARINE_MANGROVE_ROOTS);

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
                BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.SOGGY_BUTTER, RenderType.translucent());

                BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), ModBlocks.CRISPY_SHRUB);
                ButterRainClient.register();

                MenuScreens.register(ModMenus.SUMMONING_STATION, SummoningStationScreen::new);

                EntityModelLayerRegistry.registerModelLayer(CowonculusModel.LAYER_LOCATION,
                                CowonculusModel::createBodyLayer);
                EntityRendererRegistry.register(ModEntities.COWONCULUS, CowonculusRenderer::new);
                EntityRendererRegistry.register(ModEntities.COWONCULUS_PART, CowonculusPartRenderer::new);

                ClientPlayNetworking.registerGlobalReceiver(CowonculusAtmospherePayload.TYPE,
                                (payload, context) -> context.client().execute(() -> ClientAtmosphereState.applyPacket(
                                                payload.skyMode(), payload.butterfog(), payload.shake(),
                                                payload.beamBlind())));

                ClientTickEvents.END_CLIENT_TICK.register(client -> ClientAtmosphereState.tick());
                ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientAtmosphereState.reset());

                ClientPlayNetworking.registerGlobalReceiver(CowonculusAtmospherePayload.TYPE,
                                (payload, context) -> context.client().execute(() -> ClientAtmosphereState.applyPacket(
                                                payload.skyMode(), payload.butterfog(), payload.shake(),
                                                payload.beamBlind())));

                HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
                        float blind = ClientAtmosphereState.getBeamBlind();
                        if (blind > 0.01F) {
                                int w = guiGraphics.guiWidth();
                                int h = guiGraphics.guiHeight();
                                // Bright golden glare that dazzles without completely hiding the world
                                int goldAlpha = Math.min(145, (int) (blind * 145.0F));
                                int whiteAlpha = Math.min(95, (int) (Math.pow(blind, 1.6) * 95.0F));
                                guiGraphics.fill(0, 0, w, h, (goldAlpha << 24) | 0xFFD93B);
                                guiGraphics.fill(0, 0, w, h, (whiteAlpha << 24) | 0xFFFCE8);
                        }
                });

                WorldRenderEvents.AFTER_ENTITIES.register(context -> {
                        if (context.world() == null || context.consumers() == null || context.matrixStack() == null) {
                                return;
                        }
                        float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(false);
                        Vec3 camPos = context.camera().getPosition();
                        Minecraft mc = Minecraft.getInstance();
                        boolean renderedAny = false;

                        for (Player player : context.world().players()) {
                                if (!player.isUsingItem() || !player.getUseItem().is(ModItems.BUTTERY_PLASMA_CANNON)) {
                                        continue;
                                }
                                Vec3 eye = player.getEyePosition(partialTick);
                                Vec3 look = player.getViewVector(partialTick).normalize();
                                Vec3 worldRef = Math.abs(look.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0)
                                                : new Vec3(0.0, 1.0, 0.0);
                                Vec3 right = look.cross(worldRef).normalize();
                                Vec3 camUp = right.cross(look).normalize();

                                boolean rightSide = (player.getUsedItemHand() == InteractionHand.MAIN_HAND) == (player
                                                .getMainArm() == HumanoidArm.RIGHT);
                                double sideSign = rightSide ? 1.0 : -1.0;

                                boolean firstPerson = (player == mc.player)
                                                && mc.options.getCameraType().isFirstPerson();
                                // Tucked right behind the held gun barrel at the bottom-right edge so the front
                                // rim is never visible
                                Vec3 muzzle = firstPerson
                                                ? eye.add(look.scale(0.08))
                                                                .add(right.scale(sideSign * 0.46))
                                                                .add(camUp.scale(-0.34))
                                                : eye.add(look.scale(1.05))
                                                                .add(right.scale(sideSign * 0.42))
                                                                .add(camUp.scale(-0.18));

                                Vec3 muzzleRel = muzzle.subtract(camPos);
                                Vec3 endWorld = ButteryPlasmaCannonItem.computeBeamEnd(context.world(), player,
                                                partialTick);
                                Vec3 endRel = endWorld.subtract(camPos);
                                float age = player.tickCount + partialTick;

                                CowonculusRenderer.render3DPlasmaLaser(
                                                context.matrixStack(), context.consumers(), muzzleRel, endRel, age);
                                renderedAny = true;
                        }

                        if (renderedAny && context.consumers() instanceof MultiBufferSource.BufferSource bufferSource) {
                                bufferSource.endBatch(
                                                RenderType.entityTranslucentEmissive(CowonculusRenderer.BEAM_TEX));
                        }
                });
        }
}