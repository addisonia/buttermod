package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.OilyOtterEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class OilyOtterModel extends HierarchicalModel<OilyOtterEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("oily_otter"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart frontLeft;
    private final ModelPart frontRight;
    private final ModelPart backLeft;
    private final ModelPart backRight;

    public OilyOtterModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.frontLeft = root.getChild("front_left");
        this.frontRight = root.getChild("front_right");
        this.backLeft = root.getChild("back_left");
        this.backRight = root.getChild("back_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, -2.5F, -5.0F, 6.0F, 5.0F, 11.0F),
                PartPose.offset(0.0F, 19.5F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(-2.5F, -2.5F, -5.0F, 5.0F, 4.0F, 5.0F)
                        .texOffs(22, 18)
                        .addBox(-1.5F, -0.5F, -7.0F, 3.0F, 2.0F, 2.0F)
                        .texOffs(22, 24)
                        .addBox(1.5F, -3.0F, -2.0F, 2.0F, 2.0F, 1.0F)
                        .texOffs(30, 24)
                        .addBox(-3.5F, -3.0F, -2.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -0.5F, -5.0F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 30)
                        .addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, -0.18F, 0.0F, 0.0F));

        root.addOrReplaceChild("front_left",
                CubeListBuilder.create().texOffs(36, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(2.0F, 20.0F, -3.5F));

        root.addOrReplaceChild("front_right",
                CubeListBuilder.create().texOffs(46, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(-2.0F, 20.0F, -3.5F));

        root.addOrReplaceChild("back_left",
                CubeListBuilder.create().texOffs(36, 8).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(2.0F, 20.0F, 4.0F));

        root.addOrReplaceChild("back_right",
                CubeListBuilder.create().texOffs(46, 8).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(-2.0F, 20.0F, 4.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(OilyOtterEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -40.0F, 40.0F) * ((float) Math.PI / 180.0F);
        this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F);

        if (entity.isInWater()) {
            // Sleek swimming undulation
            this.tail.yRot = Mth.sin(ageInTicks * 0.35F) * 0.45F;
            this.tail.xRot = -0.08F + Mth.cos(ageInTicks * 0.35F) * 0.15F;
            float paddle = Mth.sin(ageInTicks * 0.35F) * 0.45F;
            this.frontLeft.xRot = 0.85F + paddle;
            this.frontRight.xRot = 0.85F - paddle;
            this.backLeft.xRot = 1.05F - paddle;
            this.backRight.xRot = 1.05F + paddle;
        } else {
            float walk = Mth.cos(limbSwing * 0.9F) * 1.1F * limbSwingAmount;
            this.frontLeft.xRot = walk;
            this.backRight.xRot = walk;
            this.frontRight.xRot = -walk;
            this.backLeft.xRot = -walk;
            this.tail.yRot = Mth.sin(ageInTicks * 0.14F) * 0.2F;
            this.tail.xRot = -0.18F;
        }
    }
}