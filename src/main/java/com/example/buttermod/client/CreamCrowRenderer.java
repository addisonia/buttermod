package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.CreamCrowModel;
import com.example.buttermod.entity.CreamCrowEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CreamCrowRenderer extends MobRenderer<CreamCrowEntity, CreamCrowModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/cream_crow.png");

    public CreamCrowRenderer(EntityRendererProvider.Context context) {
        super(context, new CreamCrowModel(context.bakeLayer(CreamCrowModel.LAYER_LOCATION)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(CreamCrowEntity entity) {
        return TEXTURE;
    }
}