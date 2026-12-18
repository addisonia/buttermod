package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.SlipperyScorpionModel;
import com.example.buttermod.entity.SlipperyScorpionEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SlipperyScorpionRenderer extends MobRenderer<SlipperyScorpionEntity, SlipperyScorpionModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/slippery_scorpion.png");

    public SlipperyScorpionRenderer(EntityRendererProvider.Context context) {
        super(context, new SlipperyScorpionModel(context.bakeLayer(SlipperyScorpionModel.LAYER_LOCATION)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(SlipperyScorpionEntity entity) {
        return TEXTURE;
    }
}