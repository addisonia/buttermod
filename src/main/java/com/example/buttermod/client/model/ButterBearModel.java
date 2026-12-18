package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterBearEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ButterBearModel extends HierarchicalModel<ButterBearEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butter_bear"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart frontLeft;
    private final ModelPart frontRight;
    private final ModelPart backLeft;
    private final ModelPart backRight;

    public ButterBearModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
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
                        .addBox(-8.5F, -12.0F, -12.0F, 17.0F, 13.0F, 24.0F)
                        .texOffs(0, 38)
                        .addBox(-2.0F, -7.0F, 12.0F, 4.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 48)
                        .addBox(-5.5F, -5.5F, -9.0F, 11.0F, 10.0F, 9.0F)
                        .texOffs(42, 48)
                        .addBox(-3.5F, -1.0F, -13.0F, 7.0F, 5.0F, 4.0F)
                        .texOffs(42, 60)
                        .addBox(3.5F, -7.5F, -5.5F, 3.0F, 3.0F, 2.0F)
                        .texOffs(54, 60)
                        .addBox(-6.5F, -7.5F, -5.5F, 3.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, -6.5F, -12.0F));

        root.addOrReplaceChild("front_left",
                CubeListBuilder.create().texOffs(0, 72).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                PartPose.offset(5.5F, 14.0F, -8.0F));

        root.addOrReplaceChild("front_right",
                CubeListBuilder.create().texOffs(26, 72).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                PartPose.offset(-5.5F, 14.0F, -8.0F));

        root.addOrReplaceChild("back_left",
                CubeListBuilder.create().texOffs(52, 72).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                PartPose.offset(5.5F, 14.0F, 8.0F));

        root.addOrReplaceChild("back_right",
                CubeListBuilder.create().texOffs(78, 72).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                PartPose.offset(-5.5F, 14.0F, 8.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButterBearEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -35.0F, 35.0F) * ((float) Math.PI / 180.0F);
        this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F);

        if (entity.isStanding()) {
            this.body.xRot = -0.65F;
            this.frontLeft.xRot = -1.2F;
            this.frontRight.xRot = -1.2F;
            this.backLeft.xRot = 0.0F;
            this.backRight.xRot = 0.0F;
        } else {
            this.body.xRot = 0.0F;
            float walk = Mth.cos(limbSwing * 0.6F) * 0.9F * limbSwingAmount;
            this.frontLeft.xRot = walk;
            this.backRight.xRot = walk;
            this.frontRight.xRot = -walk;
            this.backLeft.xRot = -walk;
        }
    }
}