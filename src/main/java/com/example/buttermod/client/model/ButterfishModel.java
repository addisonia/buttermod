package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterfishEntity;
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

public class ButterfishModel extends HierarchicalModel<ButterfishEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butterfish"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart leftFin;
    private final ModelPart rightFin;

    public ButterfishModel(ModelPart root) {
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
                        .addBox(-1.5F, -2.0F, -4.0F, 3.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 21.0F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(20, 0)
                        .addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, -4.0F));

        body.addOrReplaceChild("dorsal_fin",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(0.0F, -2.0F, 0.0F, 0.0F, 2.0F, 5.0F),
                PartPose.offset(0.0F, -2.05F, -1.5F));

        body.addOrReplaceChild("ventral_fin",
                CubeListBuilder.create()
                        .texOffs(12, 12)
                        .addBox(0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 2.05F, -0.5F));

        body.addOrReplaceChild("right_fin",
                CubeListBuilder.create()
                        .texOffs(20, 6)
                        .addBox(-2.0F, 0.0F, 0.0F, 2.0F, 0.0F, 2.0F),
                PartPose.offsetAndRotation(-1.58F, 0.5F, -1.5F, 0.0F, 0.0F, -0.65F));

        body.addOrReplaceChild("left_fin",
                CubeListBuilder.create()
                        .texOffs(20, 9)
                        .addBox(0.0F, 0.0F, 0.0F, 2.0F, 0.0F, 2.0F),
                PartPose.offsetAndRotation(1.58F, 0.5F, -1.5F, 0.0F, 0.0F, 0.65F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(0.0F, -2.5F, 0.0F, 0.0F, 5.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 3.05F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButterfishEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float swimSpeed = entity.isInWater() ? 1.0F : 1.7F;
        this.tail.yRot = -swimSpeed * 0.45F * Mth.sin(0.6F * ageInTicks);
        this.leftFin.zRot = 0.65F + 0.22F * Mth.cos(0.45F * ageInTicks);
        this.rightFin.zRot = -0.65F - 0.22F * Mth.cos(0.45F * ageInTicks);
    }
}