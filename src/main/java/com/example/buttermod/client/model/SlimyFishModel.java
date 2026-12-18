package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.SlimyFishEntity;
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

public class SlimyFishModel extends HierarchicalModel<SlimyFishEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("slimy_fish"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart leftFin;
    private final ModelPart rightFin;

    public SlimyFishModel(ModelPart root) {
        super(RenderType::entityCutout);
        this.root = root;
        this.body = root.getChild("body");
        this.tail = this.body.getChild("tail");
        this.leftFin = this.body.getChild("left_fin");
        this.rightFin = this.body.getChild("right_fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.5F, -2.5F, -4.5F, 3.0F, 5.0F, 8.0F),
                PartPose.offset(0.0F, 21.0F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(22, 0)
                        .addBox(-1.0F, -1.5F, -2.5F, 2.0F, 3.0F, 2.5F),
                PartPose.offset(0.0F, 0.0F, -4.5F));

        body.addOrReplaceChild("dorsal_fin",
                CubeListBuilder.create()
                        .texOffs(0, 14)
                        .addBox(0.0F, -2.5F, 0.0F, 0.0F, 2.5F, 6.0F),
                PartPose.offset(0.0F, -2.55F, -2.5F));

        body.addOrReplaceChild("right_fin",
                CubeListBuilder.create()
                        .texOffs(20, 8)
                        .addBox(-2.5F, 0.0F, 0.0F, 2.5F, 0.0F, 2.5F),
                PartPose.offsetAndRotation(-1.58F, 0.8F, -2.0F, 0.0F, 0.0F, -0.6F));

        body.addOrReplaceChild("left_fin",
                CubeListBuilder.create()
                        .texOffs(20, 12)
                        .addBox(0.0F, 0.0F, 0.0F, 2.5F, 0.0F, 2.5F),
                PartPose.offsetAndRotation(1.58F, 0.8F, -2.0F, 0.0F, 0.0F, 0.6F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 22)
                        .addBox(0.0F, -3.0F, 0.0F, 0.0F, 6.0F, 4.5F),
                PartPose.offset(0.0F, 0.0F, 3.55F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(SlimyFishEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float swimSpeed = entity.isInWater() ? 1.0F : 1.7F;
        this.tail.yRot = -swimSpeed * 0.45F * Mth.sin(0.55F * ageInTicks);
        this.leftFin.zRot = 0.6F + 0.22F * Mth.cos(0.42F * ageInTicks);
        this.rightFin.zRot = -0.6F - 0.22F * Mth.cos(0.42F * ageInTicks);
    }
}