package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterHogModel;
import com.example.buttermod.entity.ButterHogEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ButterHogRenderer extends MobRenderer<ButterHogEntity, ButterHogModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/butter_hog.png");

    public ButterHogRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterHogModel(context.bakeLayer(ButterHogModel.LAYER_LOCATION)), 1.05F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterHogEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(ButterHogEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isBaby() ? 0.55F : 1.15F;
        poseStack.scale(s, s, s);
    }
}