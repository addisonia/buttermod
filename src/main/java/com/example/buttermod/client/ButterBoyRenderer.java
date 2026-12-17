package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterBoyModel;
import com.example.buttermod.entity.ButterBoyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ButterBoyRenderer extends MobRenderer<ButterBoyEntity, ButterBoyModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/butter_boy.png");

    public ButterBoyRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterBoyModel(context.bakeLayer(ButterBoyModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterBoyEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(ButterBoyEntity entity, PoseStack poseStack, float partialTick) {
        // Exact half-player height (~0.95 blocks tall)
        poseStack.scale(0.54F, 0.54F, 0.54F);
    }
}