package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterOceanFishEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

public class ButterOceanFishModel extends HierarchicalModel<ButterOceanFishEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butter_ocean_fish"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart tailBase;
    private final ModelPart tailFin;
    private final ModelPart leftFin;
    private final ModelPart rightFin;

    public ButterOceanFishModel(ModelPart root) {
        super(RenderType::entityCutout);
        this.root = root;
        this.body = root.getChild("body");
        this.tailBase = this.body.getChild("tail_base");
        this.tailFin = this.tailBase.getChild("tail_fin");
        this.leftFin = this.body.getChild("left_fin");
        this.rightFin = this.body.getChild("right_fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2.0F, -2.5F, -5.0F, 4.0F, 5.0F, 10.0F),
                PartPose.offset(0.0F, 20.5F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(-1.5F, -2.0F, -3.0F, 3.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, -5.0F));

        body.addOrReplaceChild("dorsal_fin",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(0.0F, -3.0F, 0.0F, 0.0F, 3.0F, 7.0F),
                PartPose.offset(0.0F, -2.55F, -2.0F));

        body.addOrReplaceChild("pelvic_fin",
                CubeListBuilder.create()
                        .texOffs(16, 16)
                        .addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 4.0F),
                PartPose.offset(0.0F, 2.55F, 0.0F));

        body.addOrReplaceChild("right_fin",
                CubeListBuilder.create()
                        .texOffs(28, 8)
                        .addBox(-4.0F, 0.0F, 0.0F, 4.0F, 0.0F, 3.0F),
                PartPose.offsetAndRotation(-2.08F, 0.5F, -2.0F, 0.0F, 0.25F, -0.55F));

        body.addOrReplaceChild("left_fin",
                CubeListBuilder.create()
                        .texOffs(28, 12)
                        .addBox(0.0F, 0.0F, 0.0F, 4.0F, 0.0F, 3.0F),
                PartPose.offsetAndRotation(2.08F, 0.5F, -2.0F, 0.0F, -0.25F, 0.55F));

        PartDefinition tailBase = body.addOrReplaceChild("tail_base",
                CubeListBuilder.create()
                        .texOffs(44, 0)
                        .addBox(-1.0F, -1.5F, 0.0F, 2.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 5.0F));

        tailBase.addOrReplaceChild("tail_fin",
                CubeListBuilder.create()
                        .texOffs(44, 8)
                        .addBox(0.0F, -4.0F, 0.0F, 0.0F, 8.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 4.05F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButterOceanFishEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float swim = entity.isInWater() ? 1.0F : 1.65F;
        this.tailBase.yRot = -swim * 0.28F * Mth.sin(0.5F * ageInTicks);
        this.tailFin.yRot = -swim * 0.42F * Mth.sin(0.5F * ageInTicks - 0.7F);
        this.leftFin.zRot = 0.55F + 0.18F * Mth.cos(0.35F * ageInTicks);
        this.rightFin.zRot = -0.55F - 0.18F * Mth.cos(0.35F * ageInTicks);
    }
}