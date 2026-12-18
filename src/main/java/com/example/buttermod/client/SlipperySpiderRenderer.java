package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.SlipperySpiderEntity;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SlipperySpiderRenderer extends MobRenderer<SlipperySpiderEntity, SpiderModel<SlipperySpiderEntity>> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/slippery_spider.png");

    public SlipperySpiderRenderer(EntityRendererProvider.Context context) {
        super(context, new SpiderModel<>(context.bakeLayer(ModelLayers.SPIDER)), 0.75F);
    }

    @Override
    public ResourceLocation getTextureLocation(SlipperySpiderEntity entity) {
        return TEXTURE;
    }
}