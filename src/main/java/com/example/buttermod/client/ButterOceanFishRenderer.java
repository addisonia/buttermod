package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterOceanFishModel;
import com.example.buttermod.entity.ButterOceanFishEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ButterOceanFishRenderer extends MobRenderer<ButterOceanFishEntity, ButterOceanFishModel> {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[ButterOceanFishEntity.VARIANT_COUNT];

    static {
        for (int i = 0; i < ButterOceanFishEntity.VARIANT_COUNT; i++) {
            TEXTURES[i] = ButterMod.id("textures/entity/butter_ocean_fish/" + ButterOceanFishEntity.VARIANT_NAMES[i] + ".png");
        }
    }

    public ButterOceanFishRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterOceanFishModel(context.bakeLayer(ButterOceanFishModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterOceanFishEntity entity) {
        return TEXTURES[entity.getVariant()];
    }

    @Override
    protected void setupRotations(ButterOceanFishEntity entity, PoseStack poseStack, float bob,
                                  float yBodyRot, float partialTick, float scale) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
        float flop = 3.5F * Mth.sin(0.5F * bob);
        poseStack.mulPose(Axis.YP.rotationDegrees(flop));
        if (!entity.isInWater()) {
            poseStack.translate(0.15F, 0.1F, -0.1F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        }
    }
}