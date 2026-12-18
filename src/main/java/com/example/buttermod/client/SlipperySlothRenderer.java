package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.SlipperySlothModel;
import com.example.buttermod.entity.SlipperySlothEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SlipperySlothRenderer extends MobRenderer<SlipperySlothEntity, SlipperySlothModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/slippery_sloth.png");

    public SlipperySlothRenderer(EntityRendererProvider.Context context) {
        super(context, new SlipperySlothModel(context.bakeLayer(SlipperySlothModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(SlipperySlothEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void setupRotations(SlipperySlothEntity entity, PoseStack poseStack, float bob,
                                  float yBodyRot, float partialTick, float scale) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
        if (entity.isClimbing()) {
            poseStack.translate(0.0F, 0.45F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(85.0F));
        }
    }
}