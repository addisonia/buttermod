package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.CowonculusModel;
import com.example.buttermod.entity.CowonculusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class CowonculusRenderer extends MobRenderer<CowonculusEntity, CowonculusModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/cowonculus.png");

    public CowonculusRenderer(EntityRendererProvider.Context context) {
        // shadowRadius MUST be 0.0F: large shadow radii scan O(r^3) blocks per frame
        // and tank FPS!
        super(context, new CowonculusModel(context.bakeLayer(CowonculusModel.LAYER_LOCATION)), 0.0F);
    }

    @Override
    public boolean shouldRender(CowonculusEntity entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    protected void scale(CowonculusEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(CowonculusEntity.SCALE, CowonculusEntity.SCALE, CowonculusEntity.SCALE);
    }

    @Override
    public void render(CowonculusEntity entity, float entityYaw, float partialTicks,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);

        int bt = entity.getBeamTicks();
        if (bt > 0 && bt <= 60) {
            Vec3 origin = entity.position();
            Vec3 mouthRel = entity.getMouthWorldPos().subtract(origin);
            Vec3 targetRel = entity.getBeamTarget().subtract(origin);
            renderBeaconBeam(poseStack, buffer, mouthRel, targetRel);
        }
    }

    private void renderBeaconBeam(PoseStack poseStack, MultiBufferSource buffer, Vec3 start, Vec3 end) {
        poseStack.pushPose();
        Matrix4f mat = poseStack.last().pose();
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());

        Vec3 dir = end.subtract(start);
        Vec3 up = Math.abs(dir.normalize().y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 side1 = dir.cross(up).normalize();
        Vec3 side2 = dir.cross(side1).normalize();

        drawBeamRibbon(vc, mat, start, end, side1.scale(5.2), 255, 210, 45, 165);
        drawBeamRibbon(vc, mat, start, end, side2.scale(5.2), 255, 210, 45, 165);
        drawBeamRibbon(vc, mat, start, end, side1.scale(2.4), 255, 252, 200, 240);
        drawBeamRibbon(vc, mat, start, end, side2.scale(2.4), 195, 55, 235, 200);

        poseStack.popPose();
    }

    private static void drawBeamRibbon(VertexConsumer vc, Matrix4f mat, Vec3 a, Vec3 b, Vec3 halfW,
            int r, int g, int bl, int alpha) {
        Vec3 a1 = a.subtract(halfW);
        Vec3 a2 = a.add(halfW);
        Vec3 b1 = b.subtract(halfW);
        Vec3 b2 = b.add(halfW);

        vc.addVertex(mat, (float) a1.x, (float) a1.y, (float) a1.z).setColor(r, g, bl, alpha);
        vc.addVertex(mat, (float) a2.x, (float) a2.y, (float) a2.z).setColor(r, g, bl, alpha);
        vc.addVertex(mat, (float) b2.x, (float) b2.y, (float) b2.z).setColor(r, g, bl, alpha);
        vc.addVertex(mat, (float) b1.x, (float) b1.y, (float) b1.z).setColor(r, g, bl, alpha);
    }

    @Override
    public ResourceLocation getTextureLocation(CowonculusEntity entity) {
        return TEXTURE;
    }
}