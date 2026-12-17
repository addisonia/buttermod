package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.ButterMissileModel;
import com.example.buttermod.entity.ButterMissileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class ButterMissileRenderer extends EntityRenderer<ButterMissileEntity> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/butter_missile.png");
    private final ButterMissileModel model;

    public ButterMissileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ButterMissileModel(context.bakeLayer(ButterMissileModel.LAYER_LOCATION));
    }

    @Override
    public void render(ButterMissileEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.25F, 0.0F);

        Vec3 vel = entity.getDeltaMovement();
        double horiz = Math.sqrt(vel.x * vel.x + vel.z * vel.z);
        if (horiz > 1.0E-4 || Math.abs(vel.y) > 1.0E-4) {
            float yaw = (float) Math.atan2(vel.x, vel.z);
            float pitch = (float) Math.atan2(vel.y, horiz);
            poseStack.mulPose(Axis.YP.rotation(yaw));
            poseStack.mulPose(Axis.XP.rotation(-pitch));
        }
        poseStack.mulPose(Axis.ZP.rotationDegrees((entity.tickCount + partialTick) * 18.0F));
        poseStack.scale(1.15F, 1.15F, 1.15F);

        VertexConsumer consumer = buffer.getBuffer(this.model.renderType(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ButterMissileEntity entity) {
        return TEXTURE;
    }
}