package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.FattyFalconModel;
import com.example.buttermod.entity.FattyFalconEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class FattyFalconRenderer extends MobRenderer<FattyFalconEntity, FattyFalconModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/fatty_falcon.png");

    public FattyFalconRenderer(EntityRendererProvider.Context context) {
        super(context, new FattyFalconModel(context.bakeLayer(FattyFalconModel.LAYER_LOCATION)), 0.75F);
    }

    @Override
    public ResourceLocation getTextureLocation(FattyFalconEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(FattyFalconEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.15F, 1.15F, 1.15F);
    }
}