package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButteragonModel;
import com.example.buttermod.entity.ButteragonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ButteragonRenderer extends MobRenderer<ButteragonEntity, ButteragonModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/butteragon.png");

    public ButteragonRenderer(EntityRendererProvider.Context context) {
        super(context, new ButteragonModel(context.bakeLayer(ButteragonModel.LAYER_LOCATION)), 1.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButteragonEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(ButteragonEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.15F, 1.15F, 1.15F);
    }
}