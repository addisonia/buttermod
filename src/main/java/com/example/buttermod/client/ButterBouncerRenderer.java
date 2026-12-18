package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterBouncerModel;
import com.example.buttermod.entity.ButterBouncerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ButterBouncerRenderer extends MobRenderer<ButterBouncerEntity, ButterBouncerModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/butter_bouncer.png");

    public ButterBouncerRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterBouncerModel(context.bakeLayer(ButterBouncerModel.LAYER_LOCATION)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterBouncerEntity entity) {
        return TEXTURE;
    }
}