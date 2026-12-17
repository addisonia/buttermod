package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.MrButtermanModel;
import com.example.buttermod.entity.MrButtermanEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MrButtermanRenderer extends MobRenderer<MrButtermanEntity, MrButtermanModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/mr_butterman.png");

    public MrButtermanRenderer(EntityRendererProvider.Context context) {
        super(context, new MrButtermanModel(context.bakeLayer(MrButtermanModel.LAYER_LOCATION)), 0.9F);
    }

    @Override
    public ResourceLocation getTextureLocation(MrButtermanEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(MrButtermanEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.25F, 1.25F, 1.25F);
    }
}