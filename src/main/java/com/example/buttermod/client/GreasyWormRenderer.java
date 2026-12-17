package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.GreasyWormModel;
import com.example.buttermod.entity.GreasyWormEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GreasyWormRenderer extends MobRenderer<GreasyWormEntity, GreasyWormModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/greasy_worm.png");

    public GreasyWormRenderer(EntityRendererProvider.Context context) {
        super(context, new GreasyWormModel(context.bakeLayer(GreasyWormModel.LAYER_LOCATION)), 0.85F);
    }

    @Override
    public ResourceLocation getTextureLocation(GreasyWormEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(GreasyWormEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.45F, 1.45F, 1.45F);
    }
}