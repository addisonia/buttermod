package com.example.buttermod.client;

import com.example.buttermod.entity.CowonculusPartEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

public class CowonculusPartRenderer extends EntityRenderer<CowonculusPartEntity> {
    public CowonculusPartRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(CowonculusPartEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}