package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.StinkySpoonbillModel;
import com.example.buttermod.entity.StinkySpoonbillEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class StinkySpoonbillRenderer extends MobRenderer<StinkySpoonbillEntity, StinkySpoonbillModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/stinky_spoonbill.png");

    public StinkySpoonbillRenderer(EntityRendererProvider.Context context) {
        super(context, new StinkySpoonbillModel(context.bakeLayer(StinkySpoonbillModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(StinkySpoonbillEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(StinkySpoonbillEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isBaby() ? 0.55F : 1.05F;
        poseStack.scale(s, s, s);
    }
}