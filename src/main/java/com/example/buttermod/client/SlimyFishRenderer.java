package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.SlimyFishModel;
import com.example.buttermod.entity.SlimyFishEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class SlimyFishRenderer extends MobRenderer<SlimyFishEntity, SlimyFishModel> {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[SlimyFishEntity.VARIANT_COUNT];

    static {
        for (int i = 0; i < SlimyFishEntity.VARIANT_COUNT; i++) {
            TEXTURES[i] = ButterMod.id("textures/entity/slimy_fish/" + SlimyFishEntity.VARIANT_NAMES[i] + ".png");
        }
    }

    public SlimyFishRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimyFishModel(context.bakeLayer(SlimyFishModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(SlimyFishEntity entity) {
        return TEXTURES[entity.getVariant()];
    }

    @Override
    protected void setupRotations(SlimyFishEntity entity, PoseStack poseStack, float bob,
                                  float yBodyRot, float partialTick, float scale) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
        float sway = 4.0F * Mth.sin(0.55F * bob);
        poseStack.mulPose(Axis.YP.rotationDegrees(sway));
        if (!entity.isInWater()) {
            poseStack.translate(0.1F, 0.1F, -0.1F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        }
    }
}