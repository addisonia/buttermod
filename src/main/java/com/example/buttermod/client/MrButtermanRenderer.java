package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.MrButtermanModel;
import com.example.buttermod.entity.MrButtermanEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class MrButtermanRenderer extends MobRenderer<MrButtermanEntity, MrButtermanModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/mr_butterman.png");

    public MrButtermanRenderer(EntityRendererProvider.Context context) {
        super(context, new MrButtermanModel(context.bakeLayer(MrButtermanModel.LAYER_LOCATION)), 0.85F);
    }

    @Override
    public ResourceLocation getTextureLocation(MrButtermanEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(MrButtermanEntity entity, PoseStack poseStack, float partialTick) {
        // Larger, taller player-like build (~3.1 blocks tall)
        poseStack.scale(1.42F, 1.52F, 1.42F);
    }

    @Override
    public void render(MrButtermanEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);

        int state = entity.getBeaconState();
        if (state == MrButtermanEntity.BEACON_IDLE) {
            return;
        }

        Vec3 entityPos = entity.getPosition(partialTick);
        Vec3 startLocal = new Vec3(0.0, entity.getEyeHeight() - 0.55, 0.0);
        Vec3 worldTarget = entity.getBeamTarget();
        Vec3 toTarget = worldTarget.subtract(entityPos.add(startLocal));
        double len = toTarget.length();
        if (len < 0.2) {
            return;
        }
        Vec3 dir = toTarget.normalize();
        double beamLength = (state == MrButtermanEntity.BEACON_FIRING) ? 26.0 : Math.min(len, 22.0);
        Vec3 endLocal = startLocal.add(dir.scale(beamLength));

        // Build two perpendicular vectors for a thick 3D crossed-ribbon beam
        Vec3 upRef = Math.abs(dir.y) > 0.9 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 sideA = dir.cross(upRef).normalize();
        Vec3 sideB = dir.cross(sideA).normalize();

        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        Matrix4f mat = poseStack.last().pose();

        if (state == MrButtermanEntity.BEACON_CHARGING) {
            // Thin pulsing warning laser growing brighter across the 10-second charge
            float p = entity.getChargeProgress();
            float w = 0.08F + p * 0.22F;
            float alpha = 0.25F + p * 0.55F;
            drawRibbon(vc, mat, startLocal, endLocal, sideA, w, 1.0F, 0.92F, 0.35F, alpha);
            drawRibbon(vc, mat, startLocal, endLocal, sideB, w, 1.0F, 0.92F, 0.35F, alpha);
        } else {
            // Full wide spraying Butter Beacon beam (bright white-gold core + wide golden butter aura)
            float pulse = 0.9F + 0.15F * Mth.sin((entity.tickCount + partialTick) * 1.4F);
            float outerW = 1.15F * pulse;
            float innerW = 0.55F * pulse;
            drawRibbon(vc, mat, startLocal, endLocal, sideA, outerW, 0.98F, 0.78F, 0.14F, 0.55F);
            drawRibbon(vc, mat, startLocal, endLocal, sideB, outerW, 0.98F, 0.78F, 0.14F, 0.55F);
            drawRibbon(vc, mat, startLocal, endLocal, sideA, innerW, 1.0F, 0.97F, 0.68F, 0.85F);
            drawRibbon(vc, mat, startLocal, endLocal, sideB, innerW, 1.0F, 0.97F, 0.68F, 0.85F);
        }
    }

    private static void drawRibbon(VertexConsumer vc, Matrix4f mat, Vec3 start, Vec3 end,
                                   Vec3 perp, float halfWidth, float r, float g, float b, float a) {
        Vec3 off = perp.scale(halfWidth);
        Vec3 p1 = start.subtract(off);
        Vec3 p2 = start.add(off);
        Vec3 p3 = end.add(off);
        Vec3 p4 = end.subtract(off);

        vc.addVertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).setColor(r, g, b, a);
        vc.addVertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).setColor(r, g, b, a);
        vc.addVertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).setColor(r, g, b, a);
        vc.addVertex(mat, (float) p4.x, (float) p4.y, (float) p4.z).setColor(r, g, b, a);

        // Back face so the beam is visible from every angle
        vc.addVertex(mat, (float) p4.x, (float) p4.y, (float) p4.z).setColor(r, g, b, a);
        vc.addVertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).setColor(r, g, b, a);
        vc.addVertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).setColor(r, g, b, a);
        vc.addVertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).setColor(r, g, b, a);
    }
}