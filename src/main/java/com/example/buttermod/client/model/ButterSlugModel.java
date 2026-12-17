package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterSlugEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ButterSlugModel extends HierarchicalModel<ButterSlugEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butter_slug"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart leftStalk;
    private final ModelPart rightStalk;

    public ButterSlugModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.leftStalk = this.head.getChild("left_stalk");
        this.rightStalk = this.head.getChild("right_stalk");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, -4.0F, -4.5F, 6.0F, 4.0F, 9.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(32, 0)
                        .addBox(-2.5F, -3.5F, -4.0F, 5.0F, 3.5F, 4.0F),
                PartPose.offset(0.0F, 0.0F, -4.5F));

        head.addOrReplaceChild("left_stalk",
                CubeListBuilder.create()
                        .texOffs(18, 16)
                        .addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, -3.2F, -2.5F, 0.35F, 0.0F, 0.25F));

        head.addOrReplaceChild("right_stalk",
                CubeListBuilder.create()
                        .texOffs(24, 16)
                        .addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, -3.2F, -2.5F, 0.35F, 0.0F, -0.25F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-2.0F, -2.5F, 0.0F, 4.0F, 2.5F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 4.5F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButterSlugEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float crawl = Mth.sin(limbSwing * 0.9F) * 0.15F * limbSwingAmount;
        this.body.zScale = 1.0F + crawl;
        this.tail.yRot = Mth.sin(limbSwing * 0.9F - 1.0F) * 0.25F * limbSwingAmount;
        this.head.yRot = Mth.clamp(netHeadYaw, -30.0F, 30.0F) * ((float) Math.PI / 180.0F) * 0.5F;

        float wiggle = Mth.sin(ageInTicks * 0.16F) * 0.15F;
        this.leftStalk.xRot = 0.35F + wiggle;
        this.rightStalk.xRot = 0.35F - wiggle;
    }
}