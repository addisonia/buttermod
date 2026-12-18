package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterBouncerEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ButterBouncerModel extends HierarchicalModel<ButterBouncerEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butter_bouncer"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart leftBackLeg;
    private final ModelPart rightBackLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;

    public ButterBouncerModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.leftBackLeg = this.body.getChild("left_back_leg");
        this.rightBackLeg = this.body.getChild("right_back_leg");
        this.leftFrontLeg = this.body.getChild("left_front_leg");
        this.rightFrontLeg = this.body.getChild("right_front_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Rectangular stick-of-butter frog torso + twin bulging frog eyes on top
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.5F, -4.0F, -6.0F, 7.0F, 4.0F, 12.0F)
                        .texOffs(38, 0)
                        .addBox(1.5F, -6.5F, -5.0F, 2.5F, 2.5F, 2.5F)
                        .texOffs(50, 0)
                        .addBox(-4.0F, -6.5F, -5.0F, 2.5F, 2.5F, 2.5F),
                PartPose.offset(0.0F, 22.0F, 0.0F));

        body.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(0.0F, 0.0F, -1.5F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(3.0F, -1.0F, -4.0F));

        body.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create()
                        .texOffs(10, 18)
                        .addBox(-2.0F, 0.0F, -1.5F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-3.0F, -1.0F, -4.0F));

        body.addOrReplaceChild("left_back_leg",
                CubeListBuilder.create()
                        .texOffs(22, 18)
                        .addBox(0.0F, -1.5F, -2.0F, 3.0F, 3.5F, 5.0F)
                        .texOffs(22, 27)
                        .addBox(0.5F, 1.0F, -3.5F, 3.0F, 1.0F, 4.0F),
                PartPose.offset(3.5F, -0.5F, 3.5F));

        body.addOrReplaceChild("right_back_leg",
                CubeListBuilder.create()
                        .texOffs(40, 18)
                        .addBox(-3.0F, -1.5F, -2.0F, 3.0F, 3.5F, 5.0F)
                        .texOffs(40, 27)
                        .addBox(-3.5F, 1.0F, -3.5F, 3.0F, 1.0F, 4.0F),
                PartPose.offset(-3.5F, -0.5F, 3.5F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButterBouncerEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isLeaping()) {
            this.body.xRot = -0.35F;
            this.leftBackLeg.xRot = 1.15F;
            this.rightBackLeg.xRot = 1.15F;
            this.leftFrontLeg.xRot = -0.75F;
            this.rightFrontLeg.xRot = -0.75F;
        } else {
            this.body.xRot = Mth.sin(ageInTicks * 0.14F) * 0.05F;
            this.leftBackLeg.xRot = 0.0F;
            this.rightBackLeg.xRot = 0.0F;
            this.leftFrontLeg.xRot = 0.0F;
            this.rightFrontLeg.xRot = 0.0F;
        }
    }
}