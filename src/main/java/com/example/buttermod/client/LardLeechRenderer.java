package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.LardLeechModel;
import com.example.buttermod.entity.LardLeechEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LardLeechRenderer extends MobRenderer<LardLeechEntity, LardLeechModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/lard_leech.png");

    public LardLeechRenderer(EntityRendererProvider.Context context) {
        super(context, new LardLeechModel(context.bakeLayer(LardLeechModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(LardLeechEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void setupRotations(LardLeechEntity entity, PoseStack poseStack, float bob,
                                  float yBodyRot, float partialTick, float scale) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
        if (entity.isLatched()) {
            // Tilt vertically to cling flush against the victim's torso
            poseStack.translate(0.0F, 0.25F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(-75.0F));
        }
    }
}