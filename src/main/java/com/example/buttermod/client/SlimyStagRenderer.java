package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.SlimyStagModel;
import com.example.buttermod.entity.SlimyStagEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SlimyStagRenderer extends MobRenderer<SlimyStagEntity, SlimyStagModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/slimy_stag.png");

    public SlimyStagRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimyStagModel(context.bakeLayer(SlimyStagModel.LAYER_LOCATION)), 0.75F);
    }

    @Override
    public ResourceLocation getTextureLocation(SlimyStagEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(SlimyStagEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isBaby() ? 0.55F : 1.15F;
        poseStack.scale(s, s, s);
    }
}