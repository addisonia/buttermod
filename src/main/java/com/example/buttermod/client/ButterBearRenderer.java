package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterBearModel;
import com.example.buttermod.entity.ButterBearEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ButterBearRenderer extends MobRenderer<ButterBearEntity, ButterBearModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/butter_bear.png");

    public ButterBearRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterBearModel(context.bakeLayer(ButterBearModel.LAYER_LOCATION)), 1.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterBearEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(ButterBearEntity entity, PoseStack poseStack, float partialTick) {
        // Very large hulking butter bear!
        float s = entity.isBaby() ? 0.65F : 1.55F;
        poseStack.scale(s, s, s);
    }
}