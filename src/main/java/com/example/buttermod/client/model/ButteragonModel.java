package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButteragonEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ButteragonModel extends HierarchicalModel<ButteragonEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butteragon"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jawAssembly;
    private final ModelPart upperJaw;
    private final ModelPart lowerJaw;
    private final ModelPart leftPectoral;
    private final ModelPart rightPectoral;
    private final ModelPart tailMid;
    private final ModelPart tailEnd;
    private final ModelPart tailFin;

    public ButteragonModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jawAssembly = this.head.getChild("jaw_assembly");
        this.upperJaw = this.jawAssembly.getChild("upper_jaw");
        this.lowerJaw = this.jawAssembly.getChild("lower_jaw");
        this.leftPectoral = this.body.getChild("left_pectoral");
        this.rightPectoral = this.body.getChild("right_pectoral");
        this.tailMid = this.body.getChild("tail_mid");
        this.tailEnd = this.tailMid.getChild("tail_end");
        this.tailFin = this.tailEnd.getChild("tail_fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Massive whale-shark-width torso with lumpy dorsal ridge, sagging belly, blubber cysts & flared gills
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-13.0F, -10.0F, -18.0F, 26.0F, 20.0F, 34.0F)
                        .texOffs(0, 56)
                        .addBox(-9.0F, -12.0F, -12.0F, 18.0F, 3.0F, 22.0F)
                        .texOffs(0, 84)
                        .addBox(-11.0F, 9.0F, -13.0F, 22.0F, 4.0F, 24.0F)
                        .texOffs(122, 0)
                        .addBox(12.0F, -5.0F, -8.0F, 3.0F, 6.0F, 8.0F)
                        .texOffs(122, 16)
                        .addBox(-15.0F, -3.0F, 2.0F, 3.0F, 5.0F, 7.0F)
                        .texOffs(148, 0)
                        .addBox(12.5F, -4.0F, -16.0F, 2.0F, 9.0F, 10.0F)
                        .texOffs(148, 22)
                        .addBox(-14.5F, -4.0F, -16.0F, 2.0F, 9.0F, 10.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        // Wide flattened whale-shark skull + jutting goblin-shark blade snout + brow ridges
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(96, 56)
                        .addBox(-12.0F, -8.0F, -13.0F, 24.0F, 11.0F, 14.0F)
                        .texOffs(96, 84)
                        .addBox(-5.0F, -6.5F, -31.0F, 10.0F, 4.0F, 20.0F)
                        .texOffs(160, 84)
                        .addBox(-3.0F, -5.5F, -37.0F, 6.0F, 3.0F, 7.0F)
                        .texOffs(176, 0)
                        .addBox(9.0F, -5.5F, -11.0F, 4.0F, 3.0F, 5.0F)
                        .texOffs(176, 10)
                        .addBox(-13.0F, -5.5F, -11.0F, 4.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, -1.0F, -18.0F));

        // Protruding goblin-shark / megalodon jaw assembly (slides forward during bite)
        PartDefinition jawAssembly = head.addOrReplaceChild("jaw_assembly",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 3.0F, -2.0F));

        jawAssembly.addOrReplaceChild("upper_jaw",
                CubeListBuilder.create()
                        .texOffs(0, 116)
                        .addBox(-9.5F, -2.0F, -14.0F, 19.0F, 4.0F, 14.0F)
                        .texOffs(68, 116)
                        .addBox(-8.0F, 1.5F, -13.5F, 16.0F, 4.0F, 2.0F)
                        .texOffs(68, 124)
                        .addBox(7.5F, 1.5F, -12.0F, 2.0F, 3.0F, 11.0F)
                        .texOffs(96, 124)
                        .addBox(-9.5F, 1.5F, -12.0F, 2.0F, 3.0F, 11.0F),
                PartPose.ZERO);

        jawAssembly.addOrReplaceChild("lower_jaw",
                CubeListBuilder.create()
                        .texOffs(0, 140)
                        .addBox(-9.0F, -1.0F, -14.0F, 18.0F, 5.0F, 15.0F)
                        .texOffs(68, 140)
                        .addBox(-7.5F, -4.0F, -13.5F, 15.0F, 3.0F, 2.0F)
                        .texOffs(68, 148)
                        .addBox(7.0F, -3.5F, -12.0F, 2.0F, 3.0F, 10.0F)
                        .texOffs(94, 148)
                        .addBox(-9.0F, -3.5F, -12.0F, 2.0F, 3.0F, 10.0F),
                PartPose.offset(0.0F, 4.5F, -1.0F));

        // Towering megalodon dorsal fin
        body.addOrReplaceChild("dorsal_fin",
                CubeListBuilder.create()
                        .texOffs(180, 22)
                        .addBox(-1.5F, -16.0F, -3.0F, 3.0F, 17.0F, 11.0F)
                        .texOffs(210, 22)
                        .addBox(-1.0F, -22.0F, 1.0F, 2.0F, 7.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -10.0F, -3.0F, -0.28F, 0.0F, 0.0F));

        // Huge sweeping whale-shark pectoral fins
        body.addOrReplaceChild("left_pectoral",
                CubeListBuilder.create()
                        .texOffs(130, 116)
                        .addBox(0.0F, -1.5F, -4.0F, 24.0F, 3.0F, 13.0F),
                PartPose.offsetAndRotation(12.0F, 4.0F, -10.0F, 0.0F, -0.32F, 0.32F));

        body.addOrReplaceChild("right_pectoral",
                CubeListBuilder.create()
                        .texOffs(130, 136)
                        .addBox(-24.0F, -1.5F, -4.0F, 24.0F, 3.0F, 13.0F),
                PartPose.offsetAndRotation(-12.0F, 4.0F, -10.0F, 0.0F, 0.32F, -0.32F));

        // Muscular rear body + pelvic fins + secondary dorsal
        PartDefinition tailMid = body.addOrReplaceChild("tail_mid",
                CubeListBuilder.create()
                        .texOffs(0, 166)
                        .addBox(-9.0F, -7.5F, 0.0F, 18.0F, 15.0F, 18.0F)
                        .texOffs(74, 166)
                        .addBox(-1.0F, -12.0F, 8.0F, 2.0F, 5.0F, 6.0F)
                        .texOffs(74, 180)
                        .addBox(8.0F, 4.0F, 4.0F, 9.0F, 2.0F, 7.0F)
                        .texOffs(74, 192)
                        .addBox(-17.0F, 4.0F, 4.0F, 9.0F, 2.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 16.0F));

        PartDefinition tailEnd = tailMid.addOrReplaceChild("tail_end",
                CubeListBuilder.create()
                        .texOffs(112, 166)
                        .addBox(-5.0F, -4.5F, 0.0F, 10.0F, 9.0F, 14.0F),
                PartPose.offset(0.0F, 0.0F, 18.0F));

        // Huge heterocercal shark tail (tall upper lobe + lower crescent lobe)
        tailEnd.addOrReplaceChild("tail_fin",
                CubeListBuilder.create()
                        .texOffs(166, 166)
                        .addBox(-1.5F, -22.0F, 0.0F, 3.0F, 24.0F, 10.0F)
                        .texOffs(196, 166)
                        .addBox(-1.5F, 0.0F, 0.0F, 3.0F, 14.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 13.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButteragonEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.body.xRot = Mth.clamp(headPitch, -30.0F, 30.0F) * ((float) Math.PI / 180.0F) * 0.45F;

        float swimRate = entity.isInWater() ? 0.16F : 0.35F;
        float sway = Mth.sin(ageInTicks * swimRate);
        this.body.yRot = sway * 0.06F;
        this.head.yRot = -sway * 0.08F + Mth.clamp(netHeadYaw, -25.0F, 25.0F) * ((float) Math.PI / 180.0F) * 0.25F;
        this.tailMid.yRot = Mth.sin(ageInTicks * swimRate - 0.8F) * 0.22F;
        this.tailEnd.yRot = Mth.sin(ageInTicks * swimRate - 1.6F) * 0.30F;
        this.tailFin.yRot = Mth.sin(ageInTicks * swimRate - 2.3F) * 0.38F;

        // Slow menacing pectoral gliding
        float finBeat = Mth.cos(ageInTicks * 0.11F) * 0.10F;
        this.leftPectoral.zRot = 0.32F + finBeat;
        this.rightPectoral.zRot = -0.32F - finBeat;

        // Goblin-shark protruding jaw lunge + breathing idle gape
        float idleGape = 0.10F + 0.06F * Mth.sin(ageInTicks * 0.09F);
        float bite = entity.getJawExtendProgress();

        this.jawAssembly.z = -2.0F - bite * 8.5F;
        this.jawAssembly.y = 3.0F + bite * 1.5F;
        this.upperJaw.xRot = -bite * 0.22F;
        this.lowerJaw.xRot = idleGape + bite * 0.62F;
    }
}