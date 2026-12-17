package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.CreamCrowEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class CreamCrowModel extends HierarchicalModel<CreamCrowEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("cream_crow"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public CreamCrowModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.leftWing = this.body.getChild("left_wing");
        this.rightWing = this.body.getChild("right_wing");
        this.leftLeg = this.body.getChild("left_leg");
        this.rightLeg = this.body.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2.5F, -2.5F, -4.0F, 5.0F, 5.0F, 8.0F),
                PartPose.offset(0.0F, 18.5F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(-2.0F, -3.5F, -3.5F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, -2.0F, -3.5F));

        head.addOrReplaceChild("beak",
                CubeListBuilder.create()
                        .texOffs(46, 0)
                        .addBox(-1.0F, -2.0F, -6.5F, 2.0F, 2.0F, 3.0F),
                PartPose.ZERO);

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(28, 10)
                        .addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 4.0F, -0.2F, 0.0F, 0.0F));

        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create()
                        .texOffs(0, 15)
                        .addBox(0.0F, -0.5F, -2.5F, 6.0F, 1.0F, 5.0F),
                PartPose.offset(2.5F, -1.5F, 0.0F));

        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create()
                        .texOffs(24, 18)
                        .addBox(-6.0F, -0.5F, -2.5F, 6.0F, 1.0F, 5.0F),
                PartPose.offset(-2.5F, -1.5F, 0.0F));

        body.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(48, 10)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(1.25F, 2.5F, 0.5F));

        body.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(54, 10)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(-1.25F, 2.5F, 0.5F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(CreamCrowEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -45.0F, 45.0F) * ((float) Math.PI / 180.0F);
        this.head.xRot = Mth.clamp(headPitch, -30.0F, 30.0F) * ((float) Math.PI / 180.0F);

        if (entity.onGround()) {
            this.body.xRot = -0.22F;
            this.leftWing.zRot = 1.38F;
            this.rightWing.zRot = -1.38F;
            this.leftLeg.xRot = Mth.cos(limbSwing * 0.9F) * 0.85F * limbSwingAmount;
            this.rightLeg.xRot = -this.leftLeg.xRot;
            this.tail.xRot = -0.15F + Mth.sin(ageInTicks * 0.1F) * 0.08F;
        } else {
            this.body.xRot = 0.08F;
            float flap = Mth.sin(ageInTicks * 0.75F) * 0.65F;
            this.leftWing.zRot = flap;
            this.rightWing.zRot = -flap;
            this.leftLeg.xRot = 0.65F;
            this.rightLeg.xRot = 0.65F;
            this.tail.xRot = -0.05F;
        }
    }
}