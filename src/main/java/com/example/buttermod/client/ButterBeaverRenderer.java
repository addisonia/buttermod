package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterBeaverModel;
import com.example.buttermod.entity.ButterBeaverEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ButterBeaverRenderer extends MobRenderer<ButterBeaverEntity, ButterBeaverModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/butter_beaver.png");

    public ButterBeaverRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterBeaverModel(context.bakeLayer(ButterBeaverModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterBeaverEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(ButterBeaverEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isBaby() ? 0.55F : 1.0F;
        poseStack.scale(s, s, s);
    }
}