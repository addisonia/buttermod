package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterBugModel;
import com.example.buttermod.entity.ButterBugEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ButterBugRenderer extends MobRenderer<ButterBugEntity, ButterBugModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/butter_bug.png");

    public ButterBugRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterBugModel(context.bakeLayer(ButterBugModel.LAYER_LOCATION)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterBugEntity entity) {
        return TEXTURE;
    }
}