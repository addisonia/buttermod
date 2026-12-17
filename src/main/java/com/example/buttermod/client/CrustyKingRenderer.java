package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.CrustyKingModel;
import com.example.buttermod.entity.CrustyKingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CrustyKingRenderer extends MobRenderer<CrustyKingEntity, CrustyKingModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/crusty_king.png");

    public CrustyKingRenderer(EntityRendererProvider.Context context) {
        super(context, new CrustyKingModel(context.bakeLayer(CrustyKingModel.LAYER_LOCATION)), 4.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(CrustyKingEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(CrustyKingEntity entity, PoseStack poseStack, float partialTick) {
        // ~4x larger and ~5x longer than the Butteragon (~33 blocks long)
        poseStack.scale(2.2F, 2.2F, 2.2F);
    }
}