package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.GoopyGeckoModel;
import com.example.buttermod.entity.GoopyGeckoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class GoopyGeckoRenderer extends MobRenderer<GoopyGeckoEntity, GoopyGeckoModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/goopy_gecko.png");

    public GoopyGeckoRenderer(EntityRendererProvider.Context context) {
        super(context, new GoopyGeckoModel(context.bakeLayer(GoopyGeckoModel.LAYER_LOCATION)), 0.32F);
    }

    @Override
    public ResourceLocation getTextureLocation(GoopyGeckoEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(GoopyGeckoEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isBaby() ? 0.55F : 1.0F;
        poseStack.scale(s, s, s);
    }

    @Override
    protected void setupRotations(GoopyGeckoEntity entity, PoseStack poseStack, float bob,
            float yBodyRot, float partialTick, float scale) {
        Direction face = entity.getAttachFace();
        if (face == Direction.UP) {
            // Cling & scurry upside down along ceilings and leaf undersides!
            poseStack.translate(0.0F, entity.getBbHeight() + 0.04F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            return;
        }
        if (face.getAxis().isHorizontal()) {
            // Plant all 4 sticky feet flush against any of the 4 vertical block sides
            poseStack.translate(0.0F, 0.22F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - face.toYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.translate(0.0F, -0.18F, 0.0F);
            return;
        }
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
    }
}