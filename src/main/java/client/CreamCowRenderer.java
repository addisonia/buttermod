package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.CreamCowEntity;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CreamCowRenderer extends MobRenderer<CreamCowEntity, CowModel<CreamCowEntity>> {
    private static final ResourceLocation TEXTURE =
            ButterMod.id("textures/entity/cream_cow.png");

    public CreamCowRenderer(EntityRendererProvider.Context context) {
        super(context, new CowModel<>(context.bakeLayer(ModelLayers.COW)), 0.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(CreamCowEntity entity) {
        return TEXTURE;
    }
}