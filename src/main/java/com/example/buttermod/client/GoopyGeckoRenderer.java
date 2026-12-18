package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.GoopyGeckoModel;
import com.example.buttermod.entity.GoopyGeckoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GoopyGeckoRenderer extends MobRenderer<GoopyGeckoEntity, GoopyGeckoModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/goopy_gecko.png");

    public GoopyGeckoRenderer(EntityRendererProvider.Context context) {
        super(context, new GoopyGeckoModel(context.bakeLayer(GoopyGeckoModel.LAYER_LOCATION)), 0.32F);
    }

    @Override
    public ResourceLocation getTextureLocation(GoopyGeckoEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(GoopyGeckoEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isBaby() ? 0.55F : 1.0F;
        poseStack.scale(s, s, s);
    }
}