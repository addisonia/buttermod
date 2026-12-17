package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.CrustyKingEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

public class CrustyKingModel extends HierarchicalModel<CrustyKingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("crusty_king"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart lowerJaw;
    private final ModelPart innerJaw;
    private final ModelPart leftPectoral;
    private final ModelPart rightPectoral;
    private final ModelPart seg1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart seg4;
    private final ModelPart seg5;
    private final ModelPart tailFin;

    public CrustyKingModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.lowerJaw = this.head.getChild("lower_jaw");
        this.innerJaw = this.head.getChild("inner_jaw");
        this.leftPectoral = this.body.getChild("left_pectoral");
        this.rightPectoral = this.body.getChild("right_pectoral");
        this.seg1 = this.body.getChild("seg1");
        this.seg2 = this.seg1.getChild("seg2");
        this.seg3 = this.seg2.getChild("seg3");
        this.seg4 = this.seg3.getChild("seg4");
        this.seg5 = this.seg4.getChild("seg5");
        this.tailFin = this.seg5.getChild("tail_fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Massive flattened whale-shark / wobbegong anterior trunk + moray dorsal ribbon
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 74)
                        .addBox(-17.0F, -9.0F, -15.0F, 34.0F, 18.0F, 30.0F)
                        .texOffs(132, 74)
                        .addBox(-1.5F, -20.0F, -14.0F, 3.0F, 12.0F, 28.0F),
                PartPose.offset(0.0F, 12.0F, -22.0F));

        // Broad wobbegong/whale-shark skull, fleshy whisker barbels, upper fangs & butter-spine crest
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-18.0F, -7.0F, -26.0F, 36.0F, 12.0F, 26.0F)
                        .texOffs(128, 0)
                        .addBox(-14.0F, -5.0F, -38.0F, 28.0F, 7.0F, 14.0F)
                        // Wobbegong fleshy mouth-fringe lobes on left, right, and front snout
                        .texOffs(216, 0)
                        .addBox(14.0F, 1.0F, -34.0F, 8.0F, 2.0F, 16.0F)
                        .texOffs(268, 0)
                        .addBox(-22.0F, 1.0F, -34.0F, 8.0F, 2.0F, 16.0F)
                        .texOffs(320, 0)
                        .addBox(-11.0F, 1.5F, -43.0F, 22.0F, 2.0F, 6.0F)
                        // Upper needle-like moray fangs
                        .texOffs(236, 26)
                        .addBox(-11.0F, 1.8F, -36.5F, 22.0F, 4.0F, 2.0F)
                        // Towering golden Butter Spine crest running down the crown of its head
                        .texOffs(0, 42)
                        .addBox(-3.0F, -11.5F, -24.0F, 6.0F, 5.0F, 22.0F)
                        .texOffs(60, 42)
                        .addBox(-2.0F, -22.0F, -25.0F, 4.0F, 12.0F, 5.0F)
                        .texOffs(82, 42)
                        .addBox(-2.5F, -27.0F, -17.0F, 5.0F, 16.0F, 6.0F)
                        .texOffs(108, 42)
                        .addBox(-2.0F, -21.5F, -9.0F, 4.0F, 11.0F, 6.0F),
                PartPose.offset(0.0F, -1.0F, -15.0F));

        // Cavernous hinged moray lower jaw
        head.addOrReplaceChild("lower_jaw",
                CubeListBuilder.create()
                        .texOffs(132, 26)
                        .addBox(-13.0F, 0.0F, -24.0F, 26.0F, 6.0F, 24.0F)
                        .texOffs(236, 36)
                        .addBox(-10.0F, -3.5F, -23.0F, 20.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, 3.5F, -12.0F));

        // Inner moray pharyngeal second jaw that thrusts out during bite/sonar
        head.addOrReplaceChild("inner_jaw",
                CubeListBuilder.create()
                        .texOffs(288, 26)
                        .addBox(-6.0F, -3.0F, -12.0F, 12.0F, 6.0F, 12.0F),
                PartPose.offset(0.0F, 2.0F, -10.0F));

        // Sweeping whale-shark / wobbegong carpet pectoral wings
        body.addOrReplaceChild("left_pectoral",
                CubeListBuilder.create()
                        .texOffs(200, 74)
                        .addBox(0.0F, -1.5F, -7.0F, 26.0F, 3.0F, 18.0F),
                PartPose.offsetAndRotation(16.0F, 4.0F, -4.0F, 0.0F, -0.25F, 0.22F));

        body.addOrReplaceChild("right_pectoral",
                CubeListBuilder.create()
                        .texOffs(200, 100)
                        .addBox(-26.0F, -1.5F, -7.0F, 26.0F, 3.0F, 18.0F),
                PartPose.offsetAndRotation(-16.0F, 4.0F, -4.0F, 0.0F, 0.25F, -0.22F));

        // 5-segment ultra-long serpentine moray eel body + continuous dorsal ribbon fin
        PartDefinition seg1 = body.addOrReplaceChild("seg1",
                CubeListBuilder.create()
                        .texOffs(0, 126)
                        .addBox(-14.0F, -8.0F, 0.0F, 28.0F, 16.0F, 28.0F)
                        .texOffs(116, 126)
                        .addBox(-1.0F, -18.0F, 0.0F, 2.0F, 11.0F, 28.0F)
                        .texOffs(380, 44)
                        .addBox(12.0F, 4.0F, 6.0F, 14.0F, 2.0F, 12.0F)
                        .texOffs(380, 62)
                        .addBox(-26.0F, 4.0F, 6.0F, 14.0F, 2.0F, 12.0F),
                PartPose.offset(0.0F, 0.0F, 15.0F));

        PartDefinition seg2 = seg1.addOrReplaceChild("seg2",
                CubeListBuilder.create()
                        .texOffs(180, 126)
                        .addBox(-12.0F, -7.0F, 0.0F, 24.0F, 14.0F, 28.0F)
                        .texOffs(288, 126)
                        .addBox(-1.0F, -16.0F, 0.0F, 2.0F, 10.0F, 28.0F),
                PartPose.offset(0.0F, 0.0F, 27.0F));

        PartDefinition seg3 = seg2.addOrReplaceChild("seg3",
                CubeListBuilder.create()
                        .texOffs(352, 126)
                        .addBox(-10.0F, -6.0F, 0.0F, 20.0F, 12.0F, 28.0F)
                        .texOffs(380, 0)
                        .addBox(-1.0F, -14.0F, 0.0F, 2.0F, 9.0F, 28.0F),
                PartPose.offset(0.0F, 0.0F, 27.0F));

        PartDefinition seg4 = seg3.addOrReplaceChild("seg4",
                CubeListBuilder.create()
                        .texOffs(0, 174)
                        .addBox(-8.0F, -5.0F, 0.0F, 16.0F, 10.0F, 28.0F)
                        .texOffs(92, 174)
                        .addBox(-1.0F, -12.0F, 0.0F, 2.0F, 8.0F, 28.0F),
                PartPose.offset(0.0F, 0.0F, 27.0F));

        PartDefinition seg5 = seg4.addOrReplaceChild("seg5",
                CubeListBuilder.create()
                        .texOffs(156, 174)
                        .addBox(-6.0F, -4.0F, 0.0F, 12.0F, 8.0F, 28.0F)
                        .texOffs(240, 174)
                        .addBox(-1.0F, -10.0F, 0.0F, 2.0F, 7.0F, 28.0F),
                PartPose.offset(0.0F, 0.0F, 27.0F));

        seg5.addOrReplaceChild("tail_fin",
                CubeListBuilder.create()
                        .texOffs(304, 174)
                        .addBox(-1.0F, -10.0F, 0.0F, 2.0F, 18.0F, 34.0F),
                PartPose.offset(0.0F, 0.0F, 27.0F));

        return LayerDefinition.create(mesh, 512, 256);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(CrustyKingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.body.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F) * 0.4F;

        // Traveling sine wave down the massive serpentine moray body
        float rate = entity.isInWater() ? 0.14F : 0.28F;
        this.body.yRot = Mth.sin(ageInTicks * rate) * 0.07F;
        this.head.yRot = -this.body.yRot * 0.8F
                + Mth.clamp(netHeadYaw, -25.0F, 25.0F) * ((float) Math.PI / 180.0F) * 0.35F;

        this.seg1.yRot = Mth.sin(ageInTicks * rate - 0.7F) * 0.20F;
        this.seg2.yRot = Mth.sin(ageInTicks * rate - 1.4F) * 0.24F;
        this.seg3.yRot = Mth.sin(ageInTicks * rate - 2.1F) * 0.28F;
        this.seg4.yRot = Mth.sin(ageInTicks * rate - 2.8F) * 0.32F;
        this.seg5.yRot = Mth.sin(ageInTicks * rate - 3.5F) * 0.36F;
        this.tailFin.yRot = Mth.sin(ageInTicks * rate - 4.2F) * 0.42F;

        float glide = Mth.cos(ageInTicks * 0.09F) * 0.12F;
        this.leftPectoral.zRot = 0.22F + glide;
        this.rightPectoral.zRot = -0.22F - glide;

        // Moray gaping breath + bite lunge + sonar roar
        float idleGape = 0.16F + 0.08F * Mth.sin(ageInTicks * 0.11F);
        float bite = entity.getBiteProgress();
        float sonar = entity.getSonarProgress();
        float jawOpen = Math.max(bite, sonar);

        this.lowerJaw.xRot = idleGape + jawOpen * 0.72F;
        this.innerJaw.z = -10.0F - bite * 12.0F - sonar * 6.0F;
    }
}