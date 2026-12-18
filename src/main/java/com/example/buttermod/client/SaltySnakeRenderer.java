package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.SaltySnakeModel;
import com.example.buttermod.entity.SaltySnakeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SaltySnakeRenderer extends MobRenderer<SaltySnakeEntity, SaltySnakeModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/salty_snake.png");

    public SaltySnakeRenderer(EntityRendererProvider.Context context) {
        super(context, new SaltySnakeModel(context.bakeLayer(SaltySnakeModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(SaltySnakeEntity entity) {
        return TEXTURE;
    }
}