package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.OilyOtterModel;
import com.example.buttermod.entity.OilyOtterEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class OilyOtterRenderer extends MobRenderer<OilyOtterEntity, OilyOtterModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/oily_otter.png");

    public OilyOtterRenderer(EntityRendererProvider.Context context) {
        super(context, new OilyOtterModel(context.bakeLayer(OilyOtterModel.LAYER_LOCATION)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(OilyOtterEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(OilyOtterEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isBaby() ? 0.55F : 1.0F;
        poseStack.scale(s, s, s);
    }
}