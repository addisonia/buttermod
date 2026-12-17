package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.SlimerModel;
import com.example.buttermod.entity.SlimerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SlimerRenderer extends MobRenderer<SlimerEntity, SlimerModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/slimer.png");

    public SlimerRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimerModel(context.bakeLayer(SlimerModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(SlimerEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(SlimerEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isSmall() ? 0.58F : 0.96F; // Large = exact ~1.8 blocks long
        poseStack.scale(s, s, s);
    }

    @Override
    protected void setupRotations(SlimerEntity entity, PoseStack poseStack, float bob,
                                  float yBodyRot, float partialTick, float scale) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
        if (entity.isClimbing()) {
            // Tilt vertically to slither straight up Butter Tree trunks
            poseStack.translate(0.0F, 0.35F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(85.0F));
        }
    }
}