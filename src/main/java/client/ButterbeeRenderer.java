package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterbeeEntity;
import net.minecraft.client.model.BeeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ButterbeeRenderer extends MobRenderer<ButterbeeEntity, BeeModel<ButterbeeEntity>> {
    private static final ResourceLocation NEUTRAL =
            ButterMod.id("textures/entity/butterbee/butterbee.png");
    private static final ResourceLocation NECTAR =
            ButterMod.id("textures/entity/butterbee/butterbee_nectar.png");
    private static final ResourceLocation ANGRY =
            ButterMod.id("textures/entity/butterbee/butterbee_angry.png");
    private static final ResourceLocation ANGRY_NECTAR =
            ButterMod.id("textures/entity/butterbee/butterbee_angry_nectar.png");

    public ButterbeeRenderer(EntityRendererProvider.Context context) {
        super(context, new BeeModel<>(context.bakeLayer(ModelLayers.BEE)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterbeeEntity entity) {
        if (entity.isAngry()) {
            return entity.hasNectar() ? ANGRY_NECTAR : ANGRY;
        }
        return entity.hasNectar() ? NECTAR : NEUTRAL;
    }
}