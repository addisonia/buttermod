package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterHogEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ButterHogModel extends HierarchicalModel<ButterHogEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butter_hog"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftEar;
    private final ModelPart rightEar;
    private final ModelPart tail;
    private final ModelPart saddle;
    private final ModelPart frontLeftLeg;
    private final ModelPart frontRightLeg;
    private final ModelPart backLeftLeg;
    private final ModelPart backRightLeg;

    public ButterHogModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftEar = this.head.getChild("left_ear");
        this.rightEar = this.head.getChild("right_ear");
        this.tail = this.body.getChild("tail");
        this.saddle = this.body.getChild("saddle");
        this.frontLeftLeg = root.getChild("front_left_leg");
        this.frontRightLeg = root.getChild("front_right_leg");
        this.backLeftLeg = root.getChild("back_left_leg");
        this.backRightLeg = root.getChild("back_right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Massive wide barrel torso + lumpy melting butter hump + belly sag
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-9.0F, -12.0F, -12.0F, 18.0F, 13.0F, 24.0F)
                        .texOffs(0, 38)
                        .addBox(-6.0F, -15.5F, -9.0F, 12.0F, 4.0F, 10.0F)
                        .texOffs(48, 38)
                        .addBox(-7.5F, 0.5F, -8.0F, 15.0F, 3.0F, 16.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));

        // Two-seater Greasy Saddle (only visible when saddled!)
        body.addOrReplaceChild("saddle",
                CubeListBuilder.create()
                        .texOffs(0, 58)
                        .addBox(-9.5F, -12.8F, -8.5F, 19.0F, 6.0F, 18.0F)
                        .texOffs(76, 58)
                        .addBox(-6.5F, -15.0F, -1.0F, 13.0F, 2.5F, 3.0F)
                        .texOffs(76, 66)
                        .addBox(-6.5F, -15.0F, 7.0F, 13.0F, 2.5F, 2.5F),
                PartPose.ZERO);

        // Weird broad hog-hippo head + big bulbous snout + curved golden-butter tusks
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 84)
                        .addBox(-7.0F, -6.0F, -10.0F, 14.0F, 11.0F, 10.0F)
                        .texOffs(50, 84)
                        .addBox(-5.0F, -2.5F, -16.0F, 10.0F, 7.0F, 6.0F)
                        .texOffs(84, 84)
                        .addBox(4.5F, -5.5F, -14.5F, 2.5F, 7.0F, 2.5F)
                        .texOffs(96, 84)
                        .addBox(-7.0F, -5.5F, -14.5F, 2.5F, 7.0F, 2.5F),
                PartPose.offset(0.0F, -5.0F, -12.0F));

        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(84, 0)
                        .addBox(0.0F, -1.0F, -2.0F, 6.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(6.5F, -4.5F, -4.0F, 0.0F, 0.0F, 0.45F));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(84, 10)
                        .addBox(-6.0F, -1.0F, -2.0F, 6.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(-6.5F, -4.5F, -4.0F, 0.0F, 0.0F, -0.45F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(84, 20)
                        .addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 12.0F, -0.45F, 0.0F, 0.0F));

        // Four chunky butter-hooved legs
        root.addOrReplaceChild("front_left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 108)
                        .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F),
                PartPose.offset(6.0F, 14.0F, -8.0F));

        root.addOrReplaceChild("front_right_leg",
                CubeListBuilder.create()
                        .texOffs(22, 108)
                        .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F),
                PartPose.offset(-6.0F, 14.0F, -8.0F));

        root.addOrReplaceChild("back_left_leg",
                CubeListBuilder.create()
                        .texOffs(44, 108)
                        .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F),
                PartPose.offset(6.0F, 14.0F, 8.0F));

        root.addOrReplaceChild("back_right_leg",
                CubeListBuilder.create()
                        .texOffs(66, 108)
                        .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F),
                PartPose.offset(-6.0F, 14.0F, 8.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButterHogEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.saddle.visible = entity.isSaddled();

        this.head.yRot = Mth.clamp(netHeadYaw, -35.0F, 35.0F) * ((float) Math.PI / 180.0F);
        this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F);

        float walk = Mth.cos(limbSwing * 0.65F) * 0.9F * limbSwingAmount;
        this.frontLeftLeg.xRot = walk;
        this.backRightLeg.xRot = walk;
        this.frontRightLeg.xRot = -walk;
        this.backLeftLeg.xRot = -walk;

        // Floppy ear jiggle & tail wag
        float flop = Mth.sin(ageInTicks * 0.16F) * 0.12F + limbSwingAmount * 0.25F * Mth.sin(limbSwing * 0.65F);
        this.leftEar.zRot = 0.45F + flop;
        this.rightEar.zRot = -0.45F - flop;
        this.tail.yRot = Mth.sin(ageInTicks * 0.22F) * 0.35F;
    }
}