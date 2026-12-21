package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.client.model.CowonculusModel;
import com.example.buttermod.entity.CowonculusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class CowonculusRenderer extends MobRenderer<CowonculusEntity, CowonculusModel> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/entity/cowonculus.png");
    public static final ResourceLocation BEAM_TEX = ButterMod.id("textures/entity/cowonculus_beam.png");
    private static final ResourceLocation MILK_TEX = ButterMod.id("textures/entity/cowonculus_milk.png");

    public CowonculusRenderer(EntityRendererProvider.Context context) {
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
    protected void setupRotations(CowonculusEntity entity, PoseStack poseStack, float bob,
            float yBodyRot, float partialTick, float scale) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
        float rear = entity.getRearProgress(partialTick);
        if (rear > 0.001F) {
            poseStack.translate(0.0F, 0.0F, CowonculusEntity.HIND_PIVOT_Z);
            poseStack.mulPose(Axis.XP.rotationDegrees(rear * CowonculusEntity.MAX_REAR_DEGREES));
            poseStack.translate(0.0F, 0.0F, -CowonculusEntity.HIND_PIVOT_Z);
        }
    }

    @Override
    public void render(CowonculusEntity entity, float entityYaw, float partialTicks,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);

        Vec3 origin = entity.position();
        float age = entity.tickCount + partialTicks;

        int bt = entity.getBeamTicks();
        if (bt > 0 && bt <= 60) {
            Vec3 mouthRel = entity.getMouthWorldPos().subtract(origin);
            Vec3 targetRel = entity.getBeamTarget().subtract(origin);
            render3DBeaconBeam(poseStack, buffer, mouthRel, targetRel, age, 1.0F);
        }

        int mt = entity.getMilkSprayTicks();
        if (mt > 0) {
            Vec3 baseTarget = entity.getMilkSprayTarget();
            for (int i = 0; i < CowonculusEntity.TEAT_COUNT; i++) {
                Vec3 startRel = entity.getTeatWorldPos(i).subtract(origin);
                Vec3 endRel = entity.getMilkStreamEndPos(i, baseTarget, age).subtract(origin);
                render3DMilkStream(poseStack, buffer, startRel, endRel, age + i * 3.0F);
            }
        }
    }

    public static void render3DBeaconBeam(PoseStack poseStack, MultiBufferSource buffer,
            Vec3 start, Vec3 end, float age, float scale) {
        Vec3 delta = end.subtract(start);
        double len = delta.length();
        if (len < 0.1)
            return;

        poseStack.pushPose();
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(BEAM_TEX));

        float pulse = (1.0F + Mth.sin(age * 0.65F) * 0.12F) * scale;
        float scrollFast = -age * 0.18F;
        float scrollMed = -age * 0.11F;
        float vScale = (float) (len * (0.12 / Math.max(0.25F, scale)));

        draw3DCylinder(vc, pose, start, end, 1.55F * pulse, 1.85F * pulse, 12,
                age * 0.12F, scrollFast, scrollFast + vScale, 255, 252, 215, 245);
        draw3DCylinder(vc, pose, start, end, 3.10F * pulse, 3.90F * pulse, 12,
                -age * 0.08F, scrollMed, scrollMed + vScale, 255, 198, 38, 175);
        draw3DCylinder(vc, pose, start, end, 4.80F * pulse, 6.20F * pulse, 12,
                age * 0.05F, scrollMed * 0.6F, scrollMed * 0.6F + vScale * 0.7F, 182, 48, 224, 95);

        draw3DFlareSphere(vc, pose, start, 4.6F * pulse, 255, 232, 130, 190);
        draw3DFlareSphere(vc, pose, end, 5.8F * pulse, 255, 215, 85, 185);

        poseStack.popPose();
    }

    /**
     * Continuous, solid Cowmunculus-style 3D plasma beam for the Buttery Plasma
     * Cannon.
     */
    public static void render3DPlasmaLaser(PoseStack poseStack, MultiBufferSource buffer,
            Vec3 start, Vec3 end, float age) {
        Vec3 delta = end.subtract(start);
        double len = delta.length();
        if (len < 0.1)
            return;

        poseStack.pushPose();
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(BEAM_TEX));

        float pulse = 1.0F + Mth.sin(age * 0.85F) * 0.10F;
        float scrollFast = -age * 0.28F;
        float scrollMed = -age * 0.18F;
        float vScale = (float) (len * 0.22);

        // 1. Blinding white-gold solid inner core (widens naturally toward the impact
        // point)
        draw3DCylinder(vc, pose, start, end, 0.14F * pulse, 0.65F * pulse, 12,
                age * 0.20F, scrollFast, scrollFast + vScale, 255, 254, 224, 250);

        // 2. Molten golden-butter middle beam (matches Cowmunculus's beam glow)
        draw3DCylinder(vc, pose, start, end, 0.30F * pulse, 1.35F * pulse, 12,
                -age * 0.14F, scrollMed, scrollMed + vScale, 255, 202, 42, 190);

        // 3. Swirling corrupted purple outer plasma sheath
        draw3DCylinder(vc, pose, start, end, 0.48F * pulse, 2.25F * pulse, 12,
                age * 0.08F, scrollMed * 0.65F, scrollMed * 0.65F + vScale * 0.7F, 182, 48, 224, 105);

        // Solid outward-wound 3D plasma detonation glow at the impact point
        draw3DFlareSphere(vc, pose, end, 1.55F * pulse, 255, 240, 145, 220);
        draw3DFlareSphere(vc, pose, end, 2.55F * pulse, 188, 52, 228, 115);

        poseStack.popPose();
    }

    private void render3DMilkStream(PoseStack poseStack, MultiBufferSource buffer,
            Vec3 start, Vec3 end, float age) {
        Vec3 delta = end.subtract(start);
        double len = delta.length();
        if (len < 0.1)
            return;

        poseStack.pushPose();
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(MILK_TEX));

        float scroll = -age * 0.22F;
        float vScale = (float) (len * 0.25);

        draw3DCylinder(vc, pose, start, end, 0.72F, 1.15F, 8,
                age * 0.08F, scroll, scroll + vScale, 255, 255, 248, 240);
        draw3DCylinder(vc, pose, start, end, 1.10F, 1.75F, 8,
                -age * 0.06F, scroll * 0.8F, scroll * 0.8F + vScale, 245, 242, 232, 120);

        poseStack.popPose();
    }

    /**
     * Builds a properly outward-wound 3D N-sided cylinder tube between start and
     * end.
     */
    private static void draw3DCylinder(VertexConsumer vc, PoseStack.Pose pose,
            Vec3 start, Vec3 end, float rStart, float rEnd, int sides,
            float rotOffset, float v0, float v1,
            int r, int g, int b, int a) {
        Vec3 dir = end.subtract(start).normalize();
        Vec3 ref = Math.abs(dir.y) > 0.92 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 right = dir.cross(ref).normalize();
        Vec3 up = right.cross(dir).normalize();

        for (int i = 0; i < sides; i++) {
            float ang0 = rotOffset + (float) (i * Math.PI * 2.0 / sides);
            float ang1 = rotOffset + (float) ((i + 1) * Math.PI * 2.0 / sides);
            float u0 = (float) i / sides;
            float u1 = (float) (i + 1) / sides;

            Vec3 n0 = right.scale(Mth.cos(ang0)).add(up.scale(Mth.sin(ang0)));
            Vec3 n1 = right.scale(Mth.cos(ang1)).add(up.scale(Mth.sin(ang1)));

            Vec3 s0 = start.add(n0.scale(rStart));
            Vec3 s1 = start.add(n1.scale(rStart));
            Vec3 e1 = end.add(n1.scale(rEnd));
            Vec3 e0 = end.add(n0.scale(rEnd));

            // Outward-facing CCW quad winding: (s0 -> e0 -> e1 -> s1)
            putVertex(vc, pose, s0, n0, u0, v0, r, g, b, a);
            putVertex(vc, pose, e0, n0, u0, v1, r, g, b, a);
            putVertex(vc, pose, e1, n1, u1, v1, r, g, b, a);
            putVertex(vc, pose, s1, n1, u1, v0, r, g, b, a);
        }
    }

    /**
     * Properly outward-wound 3D sphere for beam energy cores and impact
     * detonations.
     */
    private static void draw3DFlareSphere(VertexConsumer vc, PoseStack.Pose pose, Vec3 center,
            float radius, int r, int g, int b, int a) {
        int rings = 6;
        int segs = 10;
        for (int i = 0; i < rings; i++) {
            float phi0 = (float) (Math.PI * i / rings);
            float phi1 = (float) (Math.PI * (i + 1) / rings);
            for (int j = 0; j < segs; j++) {
                float th0 = (float) (2.0 * Math.PI * j / segs);
                float th1 = (float) (2.0 * Math.PI * (j + 1) / segs);

                Vec3 n00 = sphereDir(phi0, th0);
                Vec3 n10 = sphereDir(phi1, th0);
                Vec3 n11 = sphereDir(phi1, th1);
                Vec3 n01 = sphereDir(phi0, th1);

                // Outward-facing CCW quad winding: (n00 -> n01 -> n11 -> n10)
                putVertex(vc, pose, center.add(n00.scale(radius)), n00, 0.0F, 0.0F, r, g, b, a);
                putVertex(vc, pose, center.add(n01.scale(radius)), n01, 1.0F, 0.0F, r, g, b, a);
                putVertex(vc, pose, center.add(n11.scale(radius)), n11, 1.0F, 1.0F, r, g, b, a);
                putVertex(vc, pose, center.add(n10.scale(radius)), n10, 0.0F, 1.0F, r, g, b, a);
            }
        }
    }

    private static Vec3 sphereDir(float phi, float theta) {
        double sinP = Mth.sin(phi);
        return new Vec3(sinP * Mth.cos(theta), Mth.cos(phi), sinP * Mth.sin(theta));
    }

    private static void putVertex(VertexConsumer vc, PoseStack.Pose pose, Vec3 pos, Vec3 normal,
            float u, float v, int r, int g, int b, int a) {
        vc.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    @Override
    public ResourceLocation getTextureLocation(CowonculusEntity entity) {
        return TEXTURE;
    }
}