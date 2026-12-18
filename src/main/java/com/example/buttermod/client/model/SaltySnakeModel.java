package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.SaltySnakeEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SaltySnakeModel extends HierarchicalModel<SaltySnakeEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("salty_snake"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tongue;
    private final ModelPart seg1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart tail;

    public SaltySnakeModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.tongue = this.head.getChild("tongue");
        this.seg1 = this.head.getChild("seg1");
        this.seg2 = this.seg1.getChild("seg2");
        this.seg3 = this.seg2.getChild("seg3");
        this.tail = this.seg3.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2.5F, -2.5F, -5.0F, 5.0F, 2.5F, 5.0F),
                PartPose.offset(0.0F, 24.0F, -9.0F));

        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(22, 0)
                        .addBox(-0.5F, -1.0F, -8.5F, 1.0F, 0.5F, 3.5F),
                PartPose.ZERO);

        PartDefinition seg1 = head.addOrReplaceChild("seg1",
                CubeListBuilder.create()
                        .texOffs(0, 10)
                        .addBox(-2.0F, -2.5F, 0.0F, 4.0F, 2.5F, 7.0F),
                PartPose.offset(0.0F, 0.0F, -0.5F));

        PartDefinition seg2 = seg1.addOrReplaceChild("seg2",
                CubeListBuilder.create()
                        .texOffs(24, 10)
                        .addBox(-2.0F, -2.5F, 0.0F, 4.0F, 2.5F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 6.5F));

        PartDefinition seg3 = seg2.addOrReplaceChild("seg3",
                CubeListBuilder.create()
                        .texOffs(0, 22)
                        .addBox(-1.5F, -2.0F, 0.0F, 3.0F, 2.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 6.5F));

        seg3.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(22, 22)
                        .addBox(-1.0F, -1.5F, 0.0F, 2.0F, 1.5F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 5.5F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(SaltySnakeEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -35.0F, 35.0F) * ((float) Math.PI / 180.0F) * 0.45F;
        this.tongue.visible = ((int) ageInTicks % 40) < 8;

        float amp = Math.max(0.22F, limbSwingAmount * 0.65F);
        float phase = ageInTicks * 0.34F + limbSwing * 1.1F;
        this.seg1.yRot = Mth.sin(phase) * amp;
        this.seg2.yRot = Mth.sin(phase - 1.1F) * amp * 1.15F;
        this.seg3.yRot = Mth.sin(phase - 2.2F) * amp * 1.25F;
        this.tail.yRot = Mth.sin(phase - 3.3F) * amp * 1.35F;
    }
}