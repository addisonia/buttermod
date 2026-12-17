package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.FattyFalconEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class FattyFalconModel extends HierarchicalModel<FattyFalconEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("fatty_falcon"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart leftWingInner;
    private final ModelPart leftWingOuter;
    private final ModelPart rightWingInner;
    private final ModelPart rightWingOuter;

    public FattyFalconModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.leftWingInner = this.body.getChild("left_wing_inner");
        this.leftWingOuter = this.leftWingInner.getChild("left_wing_outer");
        this.rightWingInner = this.body.getChild("right_wing_inner");
        this.rightWingOuter = this.rightWingInner.getChild("right_wing_outer");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Chubby, powerful raptor torso
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-5.0F, -4.0F, -8.0F, 10.0F, 8.0F, 16.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        // Golden-eagle skull + hooked raptor beak
        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(54, 0)
                        .addBox(-3.5F, -3.5F, -6.0F, 7.0F, 6.0F, 6.0F)
                        .texOffs(82, 0)
                        .addBox(-1.5F, -1.5F, -10.0F, 3.0F, 3.0F, 4.0F)
                        .texOffs(98, 0)
                        .addBox(-1.0F, 0.5F, -11.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -1.5F, -8.0F));

        // Broad fanned golden-eagle tail
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(54, 14)
                        .addBox(-4.5F, -1.0F, 0.0F, 9.0F, 2.0F, 10.0F),
                PartPose.offset(0.0F, -1.5F, 8.0F));

        // Wide soaring two-segment wings
        PartDefinition leftWingInner = body.addOrReplaceChild("left_wing_inner",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .addBox(0.0F, -1.0F, -5.0F, 14.0F, 2.0F, 10.0F),
                PartPose.offset(5.0F, -2.5F, -1.0F));

        leftWingInner.addOrReplaceChild("left_wing_outer",
                CubeListBuilder.create()
                        .texOffs(50, 28)
                        .addBox(0.0F, -1.0F, -4.0F, 12.0F, 2.0F, 8.0F),
                PartPose.offset(14.0F, 0.0F, 0.5F));

        PartDefinition rightWingInner = body.addOrReplaceChild("right_wing_inner",
                CubeListBuilder.create()
                        .texOffs(0, 40)
                        .addBox(-14.0F, -1.0F, -5.0F, 14.0F, 2.0F, 10.0F),
                PartPose.offset(-5.0F, -2.5F, -1.0F));

        rightWingInner.addOrReplaceChild("right_wing_outer",
                CubeListBuilder.create()
                        .texOffs(50, 40)
                        .addBox(-12.0F, -1.0F, -4.0F, 12.0F, 2.0F, 8.0F),
                PartPose.offset(-14.0F, 0.0F, 0.5F));

        // Tucked heavy talons
        body.addOrReplaceChild("left_talon",
                CubeListBuilder.create()
                        .texOffs(94, 28)
                        .addBox(-1.5F, 0.0F, -2.0F, 3.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(2.5F, 3.5F, 2.0F, 0.55F, 0.0F, 0.0F));

        body.addOrReplaceChild("right_talon",
                CubeListBuilder.create()
                        .texOffs(94, 38)
                        .addBox(-1.5F, 0.0F, -2.0F, 3.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-2.5F, 3.5F, 2.0F, 0.55F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(FattyFalconEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -35.0F, 35.0F) * ((float) Math.PI / 180.0F) * 0.5F;

        if (entity.isDiving()) {
            // Swept-back falcon stoop when diving on a Butter Slug
            this.body.xRot = 0.48F;
            this.leftWingInner.yRot = -0.52F;
            this.rightWingInner.yRot = 0.52F;
            this.leftWingInner.zRot = -0.25F;
            this.rightWingInner.zRot = 0.25F;
            this.leftWingOuter.zRot = 0.45F;
            this.rightWingOuter.zRot = -0.45F;
            this.tail.xRot = -0.18F;
        } else {
            // Slow majestic soaring glide with occasional wingbeats
            float beat = Mth.sin(ageInTicks * 0.16F);
            this.body.xRot = 0.04F;
            this.leftWingInner.yRot = -0.06F;
            this.rightWingInner.yRot = 0.06F;
            this.leftWingInner.zRot = -0.08F + beat * 0.22F;
            this.rightWingInner.zRot = 0.08F - beat * 0.22F;
            this.leftWingOuter.zRot = -0.12F + Mth.sin(ageInTicks * 0.16F - 0.5F) * 0.28F;
            this.rightWingOuter.zRot = 0.12F - Mth.sin(ageInTicks * 0.16F - 0.5F) * 0.28F;
            this.tail.xRot = 0.05F + Mth.cos(ageInTicks * 0.1F) * 0.06F;
        }
    }
}