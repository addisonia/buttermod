package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.SlimyStagModel;
import com.example.buttermod.entity.SlimyStagEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SlimyStagRenderer extends MobRenderer<SlimyStagEntity, SlimyStagModel> {
    private static final ResourceLocation[] TEXTURES = {
            ButterMod.id("textures/entity/slimy_stag.png"),
            ButterMod.id("textures/entity/slimy_stag_frost.png"),
            ButterMod.id("textures/entity/slimy_stag_caramel.png"),
            ButterMod.id("textures/entity/slimy_stag_berry.png"),
            ButterMod.id("textures/entity/slimy_stag_velvet.png")
    };

    public SlimyStagRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimyStagModel(context.bakeLayer(SlimyStagModel.LAYER_LOCATION)), 0.85F);
    }

    @Override
    public ResourceLocation getTextureLocation(SlimyStagEntity entity) {
        int idx = Math.max(0, Math.min(TEXTURES.length - 1, entity.getVariant()));
        return TEXTURES[idx];
    }

    @Override
    protected void scale(SlimyStagEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isGiantVelvet() ? 2.25F : 1.15F;
        if (entity.isBaby()) {
            s *= 0.5F;
        }
        poseStack.scale(s, s, s);
    }
}