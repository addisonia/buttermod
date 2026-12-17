package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.MegaSlimerModel;
import com.example.buttermod.entity.MegaSlimerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MegaSlimerRenderer extends MobRenderer<MegaSlimerEntity, MegaSlimerModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/mega_slimer.png");

    public MegaSlimerRenderer(EntityRendererProvider.Context context) {
        super(context, new MegaSlimerModel(context.bakeLayer(MegaSlimerModel.LAYER_LOCATION)), 1.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(MegaSlimerEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(MegaSlimerEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(2.0F, 2.0F, 2.0F);
    }
}