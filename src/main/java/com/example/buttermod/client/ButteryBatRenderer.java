package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import net.minecraft.client.renderer.entity.BatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ambient.Bat;

public class ButteryBatRenderer extends BatRenderer {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/buttery_bat.png");

    public ButteryBatRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Bat entity) {
        return TEXTURE;
    }
}