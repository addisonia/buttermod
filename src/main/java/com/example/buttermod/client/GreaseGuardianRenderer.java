package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.GreaseGuardianModel;
import com.example.buttermod.entity.GreaseGuardianEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GreaseGuardianRenderer extends MobRenderer<GreaseGuardianEntity, GreaseGuardianModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/grease_guardian.png");

    public GreaseGuardianRenderer(EntityRendererProvider.Context context) {
        super(context, new GreaseGuardianModel(context.bakeLayer(GreaseGuardianModel.LAYER_LOCATION)), 2.2F);
    }

    @Override
    public ResourceLocation getTextureLocation(GreaseGuardianEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(GreaseGuardianEntity entity, PoseStack poseStack, float partialTick) {
        // Exact 3x size of the Fatty Falcon (1.15 * 3 = 3.45)
        poseStack.scale(3.45F, 3.45F, 3.45F);
    }
}