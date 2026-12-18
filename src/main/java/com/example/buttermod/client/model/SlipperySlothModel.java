package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.SlipperySlothEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SlipperySlothModel extends HierarchicalModel<SlipperySlothEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("slippery_sloth"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart frontLeft;
    private final ModelPart frontRight;
    private final ModelPart backLeft;
    private final ModelPart backRight;

    public SlipperySlothModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.frontLeft = this.body.getChild("front_left");
        this.frontRight = this.body.getChild("front_right");
        this.backLeft = this.body.getChild("back_left");
        this.backRight = this.body.getChild("back_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -3.5F, -5.5F, 8.0F, 6.0F, 11.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(38, 0)
                        .addBox(-3.5F, -3.5F, -5.0F, 7.0F, 6.0F, 5.0F),
                PartPose.offset(0.0F, -1.0F, -5.5F));

        // Extra-long sloth climbing arms + hooked claws
        body.addOrReplaceChild("front_left",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(0.0F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offset(3.5F, -1.0F, -3.5F));

        body.addOrReplaceChild("front_right",
                CubeListBuilder.create()
                        .texOffs(14, 20)
                        .addBox(-3.0F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offset(-3.5F, -1.0F, -3.5F));

        body.addOrReplaceChild("back_left",
                CubeListBuilder.create()
                        .texOffs(28, 20)
                        .addBox(0.0F, -1.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(3.5F, -0.5F, 3.5F));

        body.addOrReplaceChild("back_right",
                CubeListBuilder.create()
                        .texOffs(42, 20)
                        .addBox(-3.0F, -1.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-3.5F, -0.5F, 3.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(SlipperySlothEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -40.0F, 40.0F) * ((float) Math.PI / 180.0F);
        this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F);

        if (entity.isClimbing()) {
            float hug = Mth.sin(ageInTicks * 0.25F) * 0.4F;
            this.frontLeft.xRot = -1.2F + hug;
            this.frontRight.xRot = -1.2F - hug;
            this.backLeft.xRot = -0.8F - hug;
            this.backRight.xRot = -0.8F + hug;
        } else {
            float walk = Mth.cos(limbSwing * 0.7F) * 0.85F * limbSwingAmount;
            this.frontLeft.xRot = walk;
            this.backRight.xRot = walk;
            this.frontRight.xRot = -walk;
            this.backLeft.xRot = -walk;
        }
    }
}