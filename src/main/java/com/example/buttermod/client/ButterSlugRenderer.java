package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterSlugModel;
import com.example.buttermod.entity.ButterSlugEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ButterSlugRenderer extends MobRenderer<ButterSlugEntity, ButterSlugModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/butter_slug.png");

    public ButterSlugRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterSlugModel(context.bakeLayer(ButterSlugModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterSlugEntity entity) {
        return TEXTURE;
    }
}