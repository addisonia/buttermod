package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterBeaverEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ButterBeaverModel extends HierarchicalModel<ButterBeaverEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butter_beaver"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart frontLeft;
    private final ModelPart frontRight;
    private final ModelPart backLeft;
    private final ModelPart backRight;

    public ButterBeaverModel(ModelPart root) {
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

        // Chubby rounded beaver body
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.5F, -4.0F, -6.0F, 9.0F, 7.0F, 12.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));

        // Round head + protruding buck teeth + tiny round ears
        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(-3.5F, -3.5F, -5.5F, 7.0F, 6.0F, 6.0F)
                        .texOffs(28, 20)
                        .addBox(-2.0F, -0.5F, -7.5F, 4.0F, 3.0F, 2.0F)
                        .texOffs(42, 20)
                        .addBox(-1.5F, 2.0F, -7.2F, 3.0F, 2.0F, 1.0F)
                        .texOffs(28, 26)
                        .addBox(2.5F, -4.5F, -2.5F, 2.0F, 2.0F, 1.0F)
                        .texOffs(36, 26)
                        .addBox(-4.5F, -4.5F, -2.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -1.0F, -6.0F));

        // Broad flat scaly paddle tail
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 34)
                        .addBox(-3.5F, -1.0F, 0.0F, 7.0F, 2.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 6.0F, -0.25F, 0.0F, 0.0F));

        // Stubby legs tucked neatly inside torso width
        root.addOrReplaceChild("front_left",
                CubeListBuilder.create().texOffs(0, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(2.8F, 20.0F, -4.0F));

        root.addOrReplaceChild("front_right",
                CubeListBuilder.create().texOffs(10, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(-2.8F, 20.0F, -4.0F));

        root.addOrReplaceChild("back_left",
                CubeListBuilder.create().texOffs(20, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(2.8F, 20.0F, 4.0F));

        root.addOrReplaceChild("back_right",
                CubeListBuilder.create().texOffs(30, 48).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(-2.8F, 20.0F, 4.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButterBeaverEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -40.0F, 40.0F) * ((float) Math.PI / 180.0F);
        this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F);

        if (entity.isInWater()) {
            this.tail.xRot = -0.15F + Mth.sin(ageInTicks * 0.35F) * 0.28F;
            float paddle = Mth.sin(ageInTicks * 0.35F) * 0.5F;
            this.frontLeft.xRot = 0.75F + paddle;
            this.frontRight.xRot = 0.75F - paddle;
            this.backLeft.xRot = 0.95F - paddle;
            this.backRight.xRot = 0.95F + paddle;
        } else {
            float walk = Mth.cos(limbSwing * 0.9F) * 1.0F * limbSwingAmount;
            this.frontLeft.xRot = walk;
            this.backRight.xRot = walk;
            this.frontRight.xRot = -walk;
            this.backLeft.xRot = -walk;
            this.tail.xRot = -0.25F + Mth.sin(ageInTicks * 0.14F) * 0.08F;
        }
    }
}