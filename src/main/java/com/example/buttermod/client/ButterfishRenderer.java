package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterfishModel;
import com.example.buttermod.entity.ButterfishEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ButterfishRenderer extends MobRenderer<ButterfishEntity, ButterfishModel> {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[ButterfishEntity.VARIANT_COUNT];

    static {
        for (int i = 0; i < ButterfishEntity.VARIANT_COUNT; i++) {
            TEXTURES[i] = ButterMod.id("textures/entity/butterfish/" + ButterfishEntity.VARIANT_NAMES[i] + ".png");
        }
    }

    public ButterfishRenderer(EntityRendererProvider.Context context) {
        super(context, new ButterfishModel(context.bakeLayer(ButterfishModel.LAYER_LOCATION)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterfishEntity entity) {
        return TEXTURES[entity.getVariant()];
    }

    @Override
    protected void setupRotations(ButterfishEntity entity, PoseStack poseStack, float bob,
                                  float yBodyRot, float partialTick, float scale) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
        float flop = 4.3F * Mth.sin(0.6F * bob);
        poseStack.mulPose(Axis.YP.rotationDegrees(flop));
        if (!entity.isInWater()) {
            poseStack.translate(0.1F, 0.1F, -0.1F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        }
    }
}